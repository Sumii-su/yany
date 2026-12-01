package com.xinyu.companion.domain.agent

import com.google.common.truth.Truth.assertThat
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Test

class ProposeReminderToolTest {
    private val tool = ProposeReminderTool(Json)

    @Test
    fun `valid request produces an unconfirmed reminder proposal`() = runTest {
        val trigger = ZonedDateTime.now().plusHours(2).withSecond(0).withNano(0)
        val result = tool.execute(
            call = AgentToolCall(
                id = "call-1",
                name = tool.spec.id,
                argumentsJson = reminderArguments(
                    "取快递",
                    trigger.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                ),
            ),
            context = ToolExecutionContext(),
        )

        assertThat(result.ok).isTrue()
        assertThat(result.content).contains("No reminder has been scheduled")
        val proposal = result.proposedAction as AgentProposedAction.CreateReminder
        assertThat(proposal.message).isEqualTo("取快递")
        assertThat(proposal.triggerAtMillis).isEqualTo(trigger.toInstant().toEpochMilli())
    }

    @Test
    fun `timestamp without an explicit offset is rejected`() = runTest {
        val trigger = ZonedDateTime.now().plusHours(2)
            .format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        val result = tool.execute(
            call = AgentToolCall(
                id = "call-2",
                name = tool.spec.id,
                argumentsJson = reminderArguments("取快递", trigger),
            ),
            context = ToolExecutionContext(),
        )

        assertThat(result.ok).isFalse()
        assertThat(result.errorCode).isEqualTo("invalid_trigger_time")
        assertThat(result.proposedAction).isNull()
    }

    @Test
    fun `past reminder is rejected before it reaches the UI`() = runTest {
        val result = tool.execute(
            call = AgentToolCall(
                id = "call-3",
                name = tool.spec.id,
                argumentsJson = reminderArguments(
                    "已经错过的事",
                    ZonedDateTime.now().minusMinutes(5)
                        .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME),
                ),
            ),
            context = ToolExecutionContext(),
        )

        assertThat(result.ok).isFalse()
        assertThat(result.errorCode).isEqualTo("invalid_reminder")
        assertThat(result.proposedAction).isNull()
    }

    private fun reminderArguments(message: String, triggerAt: String): String =
        buildJsonObject {
            put("message", message)
            put("trigger_at", triggerAt)
        }.toString()
}
