package com.blackoutzone.triage.LLM

import android.content.Context
import com.google.mediapipe.tasks.genai.llminference.LlmInference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

class GemmaInferenceEngine(
    private val context: Context,
    private val modelPath: String,
    private val bridge: TriageFunctionBridge
) {
    private var llmInference: LlmInference? = null
    private val inferenceMutex = Mutex()

    init {
    val modelFile = File(modelPath)
    if (!modelFile.exists()) {
        throw IllegalArgumentException("Model file not found at: $modelPath")
    }

    val options = LlmInference.LlmInferenceOptions.builder()
        .setModelPath(modelPath)
        // .setDelegate(LlmInference.Delegate.GPU) // <-- If this line causes errors, comment it out!
        .setMaxTokens(1024)
        .setTemperature(0.2f)
        .build()
    llmInference = LlmInference.createFromOptions(context, options)
}

    suspend fun generateTriageResponse(userPrompt: String): String = withContext(Dispatchers.Default) {
        inferenceMutex.withLock {
            val initialPrompt = "${TriageFunctionBridge.SYSTEM_PROMPT_TOOL_BLOCK}\n\nUser: $userPrompt"
            val firstResponse = llmInference?.generateResponse(initialPrompt) ?: "Inference failed."

            if (firstResponse.contains("{\"name\":") || firstResponse.contains("\"arguments\":")) {
                val toolResult = bridge.dispatch(firstResponse)
                val finalPrompt = "$initialPrompt\nModel Call: $firstResponse\nTool Result: $toolResult\nAssistant:"
                return@withLock llmInference?.generateResponse(finalPrompt) ?: "Error processing tool result."
            }

            return@withLock firstResponse
        }
    }
}
