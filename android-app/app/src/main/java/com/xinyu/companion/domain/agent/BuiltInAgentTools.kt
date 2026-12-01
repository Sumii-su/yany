package com.xinyu.companion.domain.agent

import com.xinyu.companion.domain.perception.CoarseNetworkLocationProvider
import com.xinyu.companion.domain.perception.PerceptionSettingsStore
import com.xinyu.companion.domain.perception.WeatherProvider
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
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
