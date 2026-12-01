package com.xinyu.companion.domain.agent

import com.xinyu.companion.domain.perception.CoarseNetworkLocationProvider
import com.xinyu.companion.domain.perception.PerceptionSettingsStore
import com.xinyu.companion.domain.perception.WeatherProvider
import com.xinyu.companion.domain.reminder.ReminderPolicy
import java.time.Duration
import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

class CurrentTimeTool @Inject constructor() : AgentTool {
    override val spec = ToolSpec(
        id = "get_current_time",
        description = "Read the current local date and time on this phone.",
        inputSchemaJson = """{"type":"object","properties":{}}""",
    )

    override suspend fun execute(
        call: AgentToolCall,
        context: ToolExecutionContext,
    ): AgentToolResult = AgentToolResult(
        callId = call.id,
        toolId = spec.id,
        ok = true,
        content = ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
        displayText = "已读取本机时间",
    )
}

class WeatherLookupTool @Inject constructor(
    private val settings: PerceptionSettingsStore,
    private val weatherProvider: WeatherProvider,
    private val locationProvider: CoarseNetworkLocationProvider,
    private val json: Json,
) : AgentTool {
    override val spec = ToolSpec(
        id = "get_weather",
        description = "Read current weather for the configured city or a coarse network city.",
        inputSchemaJson = """
            {
              "type": "object",
              "properties": {
                "city": {"type": "string", "description": "Optional city name"}
              }
            }
        """.trimIndent(),
    )

    override suspend fun execute(
        call: AgentToolCall,
        context: ToolExecutionContext,
    ): AgentToolResult {
        val requestedCity = runCatching {
            (json.parseToJsonElement(call.argumentsJson) as? JsonObject)
                ?.get("city")
                ?.jsonPrimitive
                ?.contentOrNull
        }.getOrNull().orEmpty().trim()
        val settingsSnapshot = settings.load()
        val city = requestedCity.ifBlank { settingsSnapshot.preferredCity }
            .ifBlank {
                if (settingsSnapshot.coarseLocationEnabled) {
                    locationProvider.current()?.city.orEmpty()
                } else {
                    ""
                }
            }
        if (city.isBlank()) {
            return AgentToolResult(
                callId = call.id,
                toolId = spec.id,
                ok = false,
                content = "No city is configured and no coarse-location city is available.",
                errorCode = "city_unavailable",
            )
        }
        return weatherProvider.current(city).fold(
            onSuccess = { weather ->
                AgentToolResult(
                    callId = call.id,
                    toolId = spec.id,
                    ok = true,
                    content = weather.conciseText() + "\nSource: ${weather.source}",
                    displayText = "已读取 ${weather.city} 天气",
                )
            },
            onFailure = { error ->
                AgentToolResult(
                    callId = call.id,
                    toolId = spec.id,
                    ok = false,
                    content = error.message ?: "Weather service unavailable.",
                    errorCode = "weather_unavailable",
                    retryable = true,
                )
            },
        )
    }
}

class ProposeReminderTool @Inject constructor(
    private val json: Json,
) : AgentTool {
    override val spec = ToolSpec(
        id = "propose_reminder",
        description = """
            Prepare a local reminder proposal when the user explicitly asks to be reminded.
            This never schedules anything. The user must confirm the proposal in the app first.
            Use an ISO-8601 timestamp with an explicit UTC offset in trigger_at,
            for example 2026-12-02T08:30:00+08:00.
        """.trimIndent(),
        inputSchemaJson = """
            {
              "type": "object",
              "properties": {
                "message": {
                  "type": "string",
                  "description": "The concise reminder text shown in the notification",
                  "maxLength": ${ReminderPolicy.MAX_MESSAGE_LENGTH}
                },
                "trigger_at": {
                  "type": "string",
                  "description": "Future ISO-8601 date-time including a UTC offset"
                }
              },
              "required": ["message", "trigger_at"],
              "additionalProperties": false
            }
        """.trimIndent(),
    )

    override suspend fun execute(
        call: AgentToolCall,
        context: ToolExecutionContext,
    ): AgentToolResult {
        val arguments = runCatching {
            json.parseToJsonElement(call.argumentsJson) as? JsonObject
        }.getOrNull() ?: return failure(
            call = call,
            code = "invalid_arguments",
            content = "Reminder arguments must be a JSON object.",
        )
        val message = arguments.stringValue("message").trim()
        val triggerAt = arguments.stringValue("trigger_at").trim()
        val triggerAtMillis = parseInstant(triggerAt)?.toEpochMilli()
            ?: return failure(
                call = call,
                code = "invalid_trigger_time",
                content = "trigger_at must be an ISO-8601 date-time with a UTC offset.",
            )
        val now = System.currentTimeMillis()
        val earliest = now + MINIMUM_LEAD_TIME.toMillis()
        val latest = now + MAXIMUM_LEAD_TIME.toMillis()

        val error = when {
            message.isBlank() -> "Reminder text cannot be blank."
            message.length > ReminderPolicy.MAX_MESSAGE_LENGTH ->
                "Reminder text exceeds ${ReminderPolicy.MAX_MESSAGE_LENGTH} characters."
            triggerAtMillis <= earliest ->
                "Reminder time must be at least one minute in the future."
            triggerAtMillis > latest ->
                "Reminder time must be within one year."
            else -> null
        }
        if (error != null) {
            return failure(
                call = call,
                code = "invalid_reminder",
                content = error,
            )
        }

        return AgentToolResult(
            callId = call.id,
            toolId = spec.id,
            ok = true,
            content = "A reminder proposal is ready for user confirmation. " +
                "No reminder has been scheduled yet. Do not claim it is scheduled until " +
                "the app confirms the creation.",
            displayText = "已拟好一条提醒，等待确认",
            proposedAction = AgentProposedAction.CreateReminder(
                proposalId = UUID.randomUUID().toString(),
                message = message,
                triggerAtMillis = triggerAtMillis,
            ),
        )
    }

    private fun failure(
        call: AgentToolCall,
        code: String,
        content: String,
    ) = AgentToolResult(
        callId = call.id,
        toolId = spec.id,
        ok = false,
        content = content,
        errorCode = code,
    )

    private fun JsonObject.stringValue(key: String): String =
        get(key)?.jsonPrimitive?.contentOrNull.orEmpty()

    private fun parseInstant(value: String): Instant? = runCatching {
        Instant.parse(value)
    }.recoverCatching {
        OffsetDateTime.parse(value).toInstant()
    }.getOrNull()

    private companion object {
        val MINIMUM_LEAD_TIME: Duration = Duration.ofMinutes(1)
        val MAXIMUM_LEAD_TIME: Duration = Duration.ofDays(365)
    }
}
