package com.antigem.promptforge.ui.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Returns a launcher that opens the system speech recognition activity.
 *
 * The recognizer is a system activity (not a runtime permission of this app),
 * so no RECORD_AUDIO permission or network permission is required.
 */
@Composable
fun rememberVoiceInput(onResult: (String) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) onResult(spoken)
        }
    }
    return {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Say what you want the prompt to do")
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            launcher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            // No speech recognition app installed on this device.
        }
    }
}

/**
 * A small mic glyph button that opens the system speech input.
 */
@Composable
fun VoiceMicButton(
    onResult: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val launch = rememberVoiceInput(onResult)
    return GlyphAction(
        glyph = "🎤",
        contentDescription = "Speak your prompt",
        onClick = launch,
        modifier = modifier,
    )
}
