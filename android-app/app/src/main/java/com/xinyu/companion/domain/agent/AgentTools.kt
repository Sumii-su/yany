package com.xinyu.companion.domain.agent

import kotlinx.coroutines.withTimeout

enum class ToolEffect {
    READ_ONLY,
    SIDE_EFFECT,
}

enum class ToolPermission {
    NONE,
    USER_CONFIRM,
    SYSTEM_GRANT_REQUIRED,
}

data class ToolSpec(
    val id: String,
    val description: String,
    val inputSchemaJson: String,
    val effect: ToolEffect = ToolEffect.READ_ONLY,
    val permission: ToolPermission = ToolPermission.NONE,
    val timeoutMillis: Long = 20_000L,
)

data class AgentToolCall(
    val id: String,
    val name: String,
    val argumentsJson: String,
    val index: Int = 0,
)

sealed interface AgentProposedAction {
    val proposalId: String

    data class CreateReminder(
        override val proposalId: String,
        val message: String,
        val triggerAtMillis: Long,
        val companionName: String? = null,
    ) : AgentProposedAction
}

data class AgentToolResult(
    val callId: String,
    val toolId: String,
    val ok: Boolean,
    val content: String,
    val displayText: String? = null,
    val errorCode: String? = null,
    val retryable: Boolean = false,
    val proposedAction: AgentProposedAction? = null,
) {
    fun asPromptObservation(): String = buildString {
        append("<tool_result tool=\"")
        append(escape(toolId))
        append("\" ok=\"")
        append(ok)
        if (errorCode != null) {
            append("\" error=\"")
            append(errorCode)
        }
        append("\">")
        append(escape(content))
        append("</tool_result>")
    }

    private fun escape(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
}

data class ToolExecutionContext(
    val approvedSideEffect: Boolean = false,
)

interface AgentTool {
    val spec: ToolSpec

    suspend fun execute(
        call: AgentToolCall,
        context: ToolExecutionContext,
    ): AgentToolResult
}

class AgentToolRegistry(
    tools: List<AgentTool>,
) {
    private val tools = tools.associateBy { it.spec.id }

    fun specs(): List<ToolSpec> = tools.values.map(AgentTool::spec)

    suspend fun execute(
        call: AgentToolCall,
        context: ToolExecutionContext = ToolExecutionContext(),
    ): AgentToolResult {
        val tool = tools[call.name]
            ?: return AgentToolResult(
                callId = call.id,
                toolId = call.name,
                ok = false,
                content = "Tool is not available.",
                errorCode = "unknown_tool",
            )
        if (tool.spec.permission == ToolPermission.SYSTEM_GRANT_REQUIRED) {
            return AgentToolResult(
                callId = call.id,
                toolId = tool.spec.id,
                ok = false,
                content = "A required Android permission has not been granted.",
                errorCode = "system_grant_required",
            )
        }
        val requiresApproval =
            tool.spec.effect == ToolEffect.SIDE_EFFECT ||
                tool.spec.permission == ToolPermission.USER_CONFIRM
        if (requiresApproval && !context.approvedSideEffect) {
            return AgentToolResult(
                callId = call.id,
                toolId = tool.spec.id,
                ok = false,
                content = "User confirmation is required before this action.",
                errorCode = "approval_required",
            )
        }
        return runCatching {
            withTimeout(tool.spec.timeoutMillis) {
                tool.execute(call, context)
            }
        }.getOrElse { error ->
            AgentToolResult(
                callId = call.id,
                toolId = tool.spec.id,
                ok = false,
                content = error.message ?: "Tool execution failed.",
                errorCode = "tool_error",
                retryable = false,
            )
        }
    }
}

object AgentBudgets {
    const val MAX_TOOL_ROUNDS = 2
    const val MAX_TOOL_CALLS_PER_TURN = 3
    const val MAX_TOOL_RESULT_CHARS = 8_000
}
