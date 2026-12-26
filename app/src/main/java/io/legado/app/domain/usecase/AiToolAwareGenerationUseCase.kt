package io.legado.app.domain.usecase

import io.legado.app.domain.gateway.AiStreamEvent
import io.legado.app.domain.gateway.AiTextGateway
import io.legado.app.domain.gateway.AiToolGateway
import io.legado.app.domain.model.AiGenerateRequest
import io.legado.app.domain.model.AiMessage
import io.legado.app.domain.model.AiMessageRole
import io.legado.app.domain.model.AiToolCall
import io.legado.app.domain.model.AiToolContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AiToolAwareGenerationUseCase(
    private val aiTextGateway: AiTextGateway,
    private val aiToolGateway: AiToolGateway,
) {

    suspend fun generate(request: AiGenerateRequest): String {
        val output = StringBuilder()
        generateStream(request).collect { event ->
            if (event is AiStreamEvent.Content) {
                output.append(event.text)
            }
        }
        return output.toString().trim()
            .ifEmpty { error("AI returned empty text") }
    }

    fun generateStream(request: AiGenerateRequest): Flow<AiStreamEvent> = flow {
        var currentRequest = request.withReadOnlyTools()
        while (true) {
            val toolTrace = ToolTraceBuilder()
            val roundContent = StringBuilder()
            toolTrace.beginResponse()

            aiTextGateway.generateStream(currentRequest).collect { event ->
                when (event) {
                    is AiStreamEvent.Content -> {
                        roundContent.append(event.text)
                        emit(event)
                    }

                    is AiStreamEvent.Reasoning -> emit(event)
                    is AiStreamEvent.ToolCallDelta -> {
                        toolTrace.append(event)
                        emit(event)
                    }
                }
            }

            val toolCalls = toolTrace.pendingToolCalls()
            if (toolCalls.isEmpty()) {
                return@flow
            }

            val toolResultMessages = toolCalls.map { toolCall ->
                val result = aiToolGateway.execute(toolCall)
                AiMessage(
                    role = AiMessageRole.TOOL,
                    content = result.content.truncateToolOutput(),
                    toolCallId = result.callId,
                    name = result.name,
                )
            }
            currentRequest = currentRequest.copy(
                messages = currentRequest.messages +
                    AiMessage(
                        role = AiMessageRole.ASSISTANT,
                        content = roundContent.toString(),
                        toolCalls = toolCalls,
                    ) +
                    toolResultMessages,
            )
        }
    }

    private fun AiGenerateRequest.withReadOnlyTools(): AiGenerateRequest {
        val readOnlyTools = aiToolGateway.availableTools()
            .filterNot { aiToolGateway.requiresConfirmation(it.name) }
        if (readOnlyTools.isEmpty()) return this
        return copy(
            messages = buildList {
                add(TOOL_CONTEXT_MESSAGE)
                toolContext?.toMessage()?.let { add(it) }
                addAll(messages)
            },
            tools = readOnlyTools,
        )
    }

    private fun AiToolContext.toMessage(): AiMessage? {
        val lines = buildList {
            bookUrl?.takeIf { it.isNotBlank() }?.let { add("bookUrl: $it") }
            bookName?.takeIf { it.isNotBlank() }?.let { add("bookName: $it") }
            chapterIndex?.let { add("chapterIndex: $it") }
            chapterTitle?.takeIf { it.isNotBlank() }?.let { add("chapterTitle: $it") }
        }
        if (lines.isEmpty()) return null
        return AiMessage(
            role = AiMessageRole.SYSTEM,
            content = "Current local book context for read-only tools:\n" +
                lines.joinToString("\n") +
                "\nWhen calling book tools, prefer these exact identifiers unless the user explicitly asks for another book.",
        )
    }

    private fun String.truncateToolOutput(): String {
        if (length <= MAX_TOOL_OUTPUT_CHARS) return this
        return take(MAX_TOOL_OUTPUT_CHARS) + "\n\n[...truncated from $length chars]"
    }

    companion object {
        const val CACHE_PROMPT_VERSION = "tool-aware-generation-v1"
        private const val MAX_TOOL_OUTPUT_CHARS = 8_000

        private val TOOL_CONTEXT_MESSAGE = AiMessage(
            role = AiMessageRole.SYSTEM,
            content = "Read-only local book tools are available. Use them when needed to inspect the current book, list chapters, search cached chapter text by character or plot keyword, read cached neighboring chapters for continuity, or look up saved character profiles, relationships, world-book entries, and outlines. Use tools silently; the final response must still follow the original task output format.",
        )
    }
}

private class ToolTraceBuilder {
    private val calls = linkedMapOf<String, ToolCallTrace>()
    private val indexKeys = mutableMapOf<Int, String>()

    fun beginResponse() {
        indexKeys.clear()
    }

    fun append(event: AiStreamEvent.ToolCallDelta) {
        val eventId = event.id?.takeIf { it.isNotBlank() }
        if (eventId != null && event.index != null) {
            indexKeys[event.index] = eventId
        }
        val baseId = eventId
            ?: event.index?.let { indexKeys[it] ?: "tool_index_$it" }
            ?: "tool_${calls.size + 1}"
        val id = if (eventId == null && calls[baseId]?.result != null) {
            "${baseId}_${calls.size + 1}"
        } else {
            baseId
        }
        val call = calls.getOrPut(id) { ToolCallTrace(id = id, rawType = event.rawType) }
        event.name?.takeIf { it.isNotBlank() }?.let { call.name = it }
        event.argumentsDelta?.takeIf { it.isNotEmpty() }?.let { call.arguments.append(it) }
        if (call.rawType.isBlank()) call.rawType = event.rawType
    }

    fun pendingToolCalls(): List<AiToolCall> {
        return calls.values.filter { it.result == null }.mapNotNull { call ->
            val name = call.name.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            AiToolCall(
                id = call.id,
                name = name,
                arguments = call.arguments.toString().ifBlank { "{}" }
            )
        }
    }
}

private data class ToolCallTrace(
    val id: String,
    var rawType: String,
    var name: String = "",
    val arguments: StringBuilder = StringBuilder(),
    var result: String? = null,
)
