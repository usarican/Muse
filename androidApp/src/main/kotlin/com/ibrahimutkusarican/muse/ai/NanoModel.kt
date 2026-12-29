package com.ibrahimutkusarican.muse.ai

import com.google.mlkit.genai.common.DownloadStatus
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Feature
import com.google.mlkit.genai.prompt.GenerateContentRequest
import com.google.mlkit.genai.prompt.GenerateContentResponse
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.SystemInstruction
import com.google.mlkit.genai.prompt.TextPart
import com.google.mlkit.genai.prompt.generateContentRequest
import com.ibrahimutkusarican.muse.core.ai.GuidePrompt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/** The few ML Kit calls [MlKitArtGuide] needs. ML Kit's own interface is too wide to fake in a test. */
internal interface NanoModel {
    @FeatureStatus
    suspend fun status(): Int
    fun download(): Flow<DownloadStatus>

    /** Each item is only the new piece of the answer. */
    fun stream(prompt: GuidePrompt): Flow<String>
    suspend fun answer(prompt: GuidePrompt): String
}

/** Gemini Nano through ML Kit. Holds no logic, because it cannot run in a test or on the emulator. */
internal class GeminiNano : NanoModel {

    // Lazy, so a device where ML Kit cannot start fails in prepare() and not while Koin builds the app.
    // Never closed: the app has one, for as long as it runs.
    private val client by lazy { Generation.getClient() }

    override suspend fun status(): Int = client.checkStatus()

    override fun download(): Flow<DownloadStatus> = client.download()

    override fun stream(prompt: GuidePrompt): Flow<String> = flow {
        emitAll(client.generateContentStream(request(prompt)).map { it.text })
    }

    override suspend fun answer(prompt: GuidePrompt): String = client.generateContent(request(prompt)).text

    // Gemini Nano before v3 has no system instruction. There the rules go in front of the material.
    private suspend fun request(prompt: GuidePrompt): GenerateContentRequest =
        if (Feature.SYSTEM_PROMPT in client.getAvailableFeatures()) {
            generateContentRequest(SystemInstruction(prompt.instructions), TextPart(prompt.content)) {
                maxOutputTokens = MAX_OUTPUT_TOKENS
            }
        } else {
            generateContentRequest(TextPart("${prompt.instructions}\n\n${prompt.content}")) {
                maxOutputTokens = MAX_OUTPUT_TOKENS
            }
        }

    private val GenerateContentResponse.text: String
        get() = candidates.firstOrNull()?.text.orEmpty()

    private companion object {
        // Above the longest answer CheckedArtGuide keeps (3,000 characters, about 750 tokens). Together
        // with the longest prompt it still fits the model's 4,000 tokens.
        const val MAX_OUTPUT_TOKENS = 1_024
    }
}
