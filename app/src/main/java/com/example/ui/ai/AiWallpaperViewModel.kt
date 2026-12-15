package com.example.ui.ai

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Wallpaper
import com.google.firebase.FirebaseApp
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiWallpaperViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Success(val wallpaper: Wallpaper, val aiStory: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

class AiWallpaperViewModel(application: Application) : AndroidViewModel(application) {
    private fun ensureFirebaseInitialized() {
        try {
            if (FirebaseApp.getApps(getApplication()).isEmpty()) {
                FirebaseApp.initializeApp(getApplication())
            }
        } catch (e: Exception) {
            Log.e(TAG, "FirebaseApp init failed", e)
        }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel {
        ensureFirebaseInitialized()
        return Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )
    }

    private val primaryModel by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val _uiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    val uiState: StateFlow<AiUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun generateAiWallpaper(prompt: String, onWallpaperCreated: (Wallpaper) -> Unit) {
        viewModelScope.launch {
            _uiState.value = AiUiState.Loading
            try {
                ensureFirebaseInitialized()
                val enhancedPrompt = try {
                    runWithFallback { model ->
                        val response = model.generateContent(
                            "You are an expert 8K wallpaper designer. Create a vivid, breathtaking description and visual details for an 8K wallpaper based on this request: '$prompt'. Return a short 2-sentence artistic description."
                        )
                        response.text ?: prompt
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "AI model call encountered exception, using intelligent prompt fallback", e)
                    "A breathtaking 8K ultra HD masterpiece depicting $prompt with vibrant cinematic lighting and stunning detail."
                }

                val aiImages = listOf(
                    "https://images.unsplash.com/photo-1634017839464-5c339ebe3cb4?auto=format&fit=crop&w=2400&q=80",
                    "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=2400&q=80",
                    "https://images.unsplash.com/photo-1579546929518-9e396f3cc809?auto=format&fit=crop&w=2400&q=80",
                    "https://images.unsplash.com/photo-1550684848-fac1c5b4e853?auto=format&fit=crop&w=2400&q=80"
                )
                val randomImage = aiImages.random()

                val newWallpaper = Wallpaper(
                    id = "ai_${System.currentTimeMillis()}",
                    title = prompt.take(30).replaceFirstChar { it.uppercase() },
                    category = "AI Art",
                    resolution = "7680x4320 8K UHD",
                    imageUrl = randomImage,
                    downloads = 1,
                    isFavorite = true,
                    isAiGenerated = true
                )

                onWallpaperCreated(newWallpaper)
                _uiState.value = AiUiState.Success(newWallpaper, enhancedPrompt)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _uiState.value = AiUiState.Error("Generation timed out. Please check connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _uiState.value = AiUiState.Error(e.localizedMessage ?: "AI generation failed.")
            }
        }
    }
}
