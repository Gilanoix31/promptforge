package com.antigem.promptforge.model

import android.content.Context

enum class PromptLevel(
    val label: String,
    val number: String,
    val tagline: String,
    val description: String,
    val controls: Int,
    val symbol: String,
) {
    SIMPLE(
        label = "Simple",
        number = "01",
        tagline = "Fast, clean prompts for everyday asks.",
        description = "A goal, a tone and a format. Perfect for quick drafts and everyday questions.",
        controls = 4,
        symbol = "●",
    ),
    INTERMEDIATE(
        label = "Intermediate",
        number = "02",
        tagline = "Add role, context and audience.",
        description = "Give the AI a role and enough context to produce a focused, on-target answer.",
        controls = 8,
        symbol = "◆",
    ),
    ADVANCED(
        label = "Advanced",
        number = "03",
        tagline = "Shape reasoning, examples and quality.",
        description = "Add examples, a reasoning approach and a quality bar for nuanced, reliable work.",
        controls = 12,
        symbol = "▲",
    ),
    COMPLEX(
        label = "Complex",
        number = "04",
        tagline = "Full system + user prompt architecture.",
        description = "A complete prompt system: workflow, variables, edge cases, output contract and self-check.",
        controls = 15,
        symbol = "✦",
    );

    fun atLeast(other: PromptLevel): Boolean = ordinal >= other.ordinal
}

enum class ThemeMode(val label: String, val key: String) {
    SYSTEM("System", "system"),
    LIGHT("Light", "light"),
    DARK("Dark", "dark");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

enum class Tab(val label: String) {
    HOME("Home"),
    TEMPLATES("Templates"),
    LIBRARY("Library"),
    SETTINGS("Settings"),
}

data class PromptDraft(
    val level: PromptLevel = PromptLevel.SIMPLE,
    val title: String = "",
    val goal: String = "",
    val role: String = "",
    val context: String = "",
    val audience: String = "",
    val tone: String = "Clear & helpful",
    val format: String = "Short paragraphs",
    val length: String = "Medium",
    val language: String = "English",
    val constraints: String = "",
    val examples: String = "",
    val reasoning: String = "Think step by step, then give the final answer",
    val quality: String = "",
    val variables: String = "",
    val edgeCases: String = "",
    val workflow: String = "",
    val outputContract: String = "",
    val includeSystem: Boolean = true,
)

data class PromptTemplate(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val symbol: String,
    val level: PromptLevel,
    val goal: String,
    val role: String = "",
    val context: String = "",
    val audience: String = "",
    val tone: String = "Clear & helpful",
    val format: String = "Markdown",
    val length: String = "Medium",
    val language: String = "English",
    val constraints: String = "",
    val examples: String = "",
    val reasoning: String = "",
    val quality: String = "",
    val variables: String = "",
    val edgeCases: String = "",
    val workflow: String = "",
    val outputContract: String = "",
    val tags: List<String> = emptyList(),
) {
    fun toDraft(): PromptDraft = PromptDraft(
        level = level,
        title = title,
        goal = goal,
        role = role,
        context = context,
        audience = audience,
        tone = tone,
        format = format,
        length = length,
        language = language,
        constraints = constraints,
        examples = examples,
        reasoning = reasoning.ifBlank { "Think step by step, then give the final answer" },
        quality = quality,
        variables = variables,
        edgeCases = edgeCases,
        workflow = workflow,
        outputContract = outputContract,
        includeSystem = true,
    )
}

data class GeneratedPrompt(
    val combined: String,
    val system: String,
    val user: String,
    val score: Int,
    val tips: List<String>,
    val level: PromptLevel,
) {
    val wordCount: Int get() = combined.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    val charCount: Int get() = combined.length
    val tokenEstimate: Int get() = (combined.length / 4).coerceAtLeast(1)

    fun qualityLabel(): String = when {
        score >= 90 -> "Expert"
        score >= 75 -> "Strong"
        score >= 55 -> "Solid"
        else -> "Needs detail"
    }
}

data class SavedPrompt(
    val id: String,
    val title: String,
    val level: PromptLevel,
    val prompt: String,
    val system: String?,
    val user: String?,
    val score: Int,
    val createdAt: Long,
    val isFavorite: Boolean = false,
) {
    fun toGeneratedPrompt(): GeneratedPrompt = GeneratedPrompt(
        combined = prompt,
        system = system.orEmpty(),
        user = user.orEmpty(),
        score = score,
        tips = emptyList(),
        level = level,
    )
}

val TONE_OPTIONS = listOf(
    "Clear & helpful",
    "Professional",
    "Friendly",
    "Confident",
    "Direct",
    "Playful",
    "Empathetic",
    "Persuasive",
    "Academic",
    "Encouraging",
    "Cinematic",
)

val FORMAT_OPTIONS = listOf(
    "Short paragraphs",
    "Bulleted list",
    "Step-by-step",
    "Markdown",
    "Table",
    "Email",
    "JSON",
    "Code + explanation",
    "Script",
)

val LENGTH_OPTIONS = listOf("Short", "Medium", "Long")

val LANGUAGE_OPTIONS = listOf(
    "English",
    "Hinglish",
    "Hindi",
    "Spanish",
    "French",
    "German",
    "Arabic",
    "Japanese",
    "Chinese",
)

fun formatSavedDate(timestamp: Long): String {
    return try {
        java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault()).format(java.util.Date(timestamp))
    } catch (_: Exception) {
        ""
    }
}

fun defaultSavedTitle(draft: PromptDraft): String {
    val raw = draft.title.ifBlank { draft.goal }
    val clean = raw.trim().lineSequence().firstOrNull().orEmpty().trim().trimEnd('.', '!', '?', ',')
    if (clean.isBlank()) return "Untitled prompt"
    return if (clean.length <= 48) clean else clean.take(45).trimEnd() + "…"
}

fun sharePrompt(context: Context, title: String, text: String) {
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(android.content.Intent.EXTRA_SUBJECT, title)
        putExtra(android.content.Intent.EXTRA_TEXT, text)
    }
    context.startActivity(android.content.Intent.createChooser(intent, "Share prompt"))
}
