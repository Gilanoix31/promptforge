package com.antigem.promptforge.model

import android.content.Context

enum class PromptLevel(
    val label: String,
    val number: String,
    val tagline: String,
    val description: String,
    val symbol: String,
) {
    SIMPLE(
        label = "Simple",
        number = "01",
        tagline = "One ask, a clean answer.",
        description = "Task, tone, format. The fastest useful prompt.",
        symbol = "—",
    ),
    INTERMEDIATE(
        label = "Intermediate",
        number = "02",
        tagline = "Add a role and real context.",
        description = "Role, context and audience so the answer fits your situation.",
        symbol = "＋",
    ),
    ADVANCED(
        label = "Advanced",
        number = "03",
        tagline = "Set rules, examples, reasoning.",
        description = "Guardrails, examples and a reasoning approach for nuanced work.",
        symbol = "＋＋",
    ),
    COMPLEX(
        label = "Complex",
        number = "04",
        tagline = "A full system + user prompt.",
        description = "Workflow, variables, edge cases and an explicit output contract.",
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

enum class Tab(val label: String, val short: String) {
    STUDIO("Studio", "Build"),
    TEMPLATES("Templates", "Start"),
    LIBRARY("Library", "Keep"),
    SETTINGS("Settings", "Tune"),
}

enum class AiFamily { CHAT, CODE, IMAGE, VIDEO }

enum class AiTarget(
    val label: String,
    val short: String,
    val family: AiFamily,
    val hint: String,
) {
    // Chat / reasoning models
    CHATGPT("ChatGPT", "GPT", AiFamily.CHAT, "System + user prompt"),
    CLAUDE("Claude", "CLD", AiFamily.CHAT, "Sections with long context"),
    GEMINI("Gemini", "GEM", AiFamily.CHAT, "Brief with a fixed output"),
    GROK("Grok", "GRK", AiFamily.CHAT, "Direct, no preamble"),
    LLAMA("Llama", "LLA", AiFamily.CHAT, "Local-model friendly"),
    MISTRAL("Mistral", "MST", AiFamily.CHAT, "Concise instruction prompt"),
    DEEPSEEK("DeepSeek", "DSK", AiFamily.CHAT, "Stepwise reasoning prompt"),
    PERPLEXITY("Perplexity", "PPX", AiFamily.CHAT, "Research prompt with sources"),
    COHERE("Cohere", "COH", AiFamily.CHAT, "Grounded RAG-ready prompt"),
    QWEN("Qwen", "QWN", AiFamily.CHAT, "Structured multilingual prompt"),
    META_AI("Meta AI", "MAI", AiFamily.CHAT, "Clear conversational prompt"),
    MICROSOFT_COPILOT("Microsoft Copilot", "MCP", AiFamily.CHAT, "Task + context prompt"),
    PI("Pi", "PI", AiFamily.CHAT, "Supportive conversational prompt"),
    POE("Poe", "POE", AiFamily.CHAT, "Model-agnostic chat prompt"),

    // Code models / assistants
    COPILOT("GitHub Copilot", "CPL", AiFamily.CODE, "Spec + acceptance tests"),
    CURSOR("Cursor", "CUR", AiFamily.CODE, "Repo-aware coding task"),
    CLAUDE_CODE("Claude Code", "CC", AiFamily.CODE, "Repo task + constraints"),
    GEMINI_CODE("Gemini Code Assist", "GCA", AiFamily.CODE, "Code task with context"),
    CODEX("Codex", "CDX", AiFamily.CODE, "Precise coding instructions"),
    REPLIT("Replit AI", "RPL", AiFamily.CODE, "Project-aware coding prompt"),
    WINDSURF("Windsurf", "WND", AiFamily.CODE, "Agentic coding task"),
    AMAZON_Q("Amazon Q", "AMQ", AiFamily.CODE, "AWS-aware coding prompt"),
    DEVIN("Devin", "DVN", AiFamily.CODE, "Autonomous task brief"),

    // Image models
    MIDJOURNEY("Midjourney", "MJ", AiFamily.IMAGE, "Visual prompt + parameters"),
    DALL_E("DALL-E", "DE", AiFamily.IMAGE, "Descriptive image brief"),
    STABLE_DIFFUSION("Stable Diffusion", "SD", AiFamily.IMAGE, "Prompt + negative prompt"),
    FLUX("Flux", "FLX", AiFamily.IMAGE, "Natural image prompt"),
    IDEOGRAM("Ideogram", "IDG", AiFamily.IMAGE, "Design/text-aware image prompt"),
    LEONARDO("Leonardo AI", "LEO", AiFamily.IMAGE, "Styled image prompt"),
    FIREFLY("Adobe Firefly", "FF", AiFamily.IMAGE, "Commercial-safe image brief"),
    IMAGEN("Imagen", "IMG", AiFamily.IMAGE, "Photorealistic image prompt"),
    RECRAFT("Recraft", "RCF", AiFamily.IMAGE, "Brand/vector image prompt"),

    // Video models
    SORA("Sora", "SOR", AiFamily.VIDEO, "Shot list with motion"),
    VEO("Veo", "VEO", AiFamily.VIDEO, "Cinematic clip brief"),
    RUNWAY("Runway", "RWY", AiFamily.VIDEO, "Scene + camera prompt"),
    PIKA("Pika", "PKA", AiFamily.VIDEO, "Short motion prompt"),
    KLING("Kling", "KLG", AiFamily.VIDEO, "Cinematic motion prompt"),
    LUMA("Luma Dream Machine", "LMA", AiFamily.VIDEO, "Keyframe/motion prompt"),
    MINIMAX("MiniMax Hailuo", "MMX", AiFamily.VIDEO, "Subject + motion prompt");

    val isImage: Boolean get() = family == AiFamily.IMAGE
    val isVideo: Boolean get() = family == AiFamily.VIDEO
    val isCode: Boolean get() = family == AiFamily.CODE
}

enum class PromptMode(
    val label: String,
    val symbol: String,
    val blurb: String,
    val placeholder: String,
) {
    WRITE(
        label = "Write",
        symbol = "¶",
        blurb = "Draft, rewrite and edit",
        placeholder = "Draft a launch email for our new offline mode…",
    ),
    CODE(
        label = "Code",
        symbol = "</>",
        blurb = "Build, fix and review",
        placeholder = "Fix the race condition in my upload queue…",
    ),
    ANALYZE(
        label = "Analyze",
        symbol = "◔",
        blurb = "Read data, find decisions",
        placeholder = "Analyze this churn table and tell me what to fix first…",
    ),
    RESEARCH(
        label = "Research",
        symbol = "⌕",
        blurb = "Compare and summarize",
        placeholder = "Compare three note-taking apps for a small design team…",
    ),
    PLAN(
        label = "Plan",
        symbol = "▤",
        blurb = "Turn a goal into steps",
        placeholder = "Plan a six-week launch for a two-person team…",
    ),
    LEARN(
        label = "Learn",
        symbol = "◇",
        blurb = "Explain and teach",
        placeholder = "Teach me how database indexes work, with one example…",
    ),
    IMAGE(
        label = "Image",
        symbol = "▣",
        blurb = "Describe a still frame",
        placeholder = "A quiet reading room at dusk, warm lamps, rain on glass…",
    ),
    VIDEO(
        label = "Video",
        symbol = "▶",
        blurb = "Script a shot or clip",
        placeholder = "A cyclist crossing a neon city at night, slow tracking shot…",
    );

    /** Which kind of model this mode writes for. */
    val family: AiFamily
        get() = when (this) {
            IMAGE -> AiFamily.IMAGE
            VIDEO -> AiFamily.VIDEO
            CODE -> AiFamily.CODE
            WRITE, ANALYZE, RESEARCH, PLAN, LEARN -> AiFamily.CHAT
        }
}

enum class Technique(
    val label: String,
    val detail: String,
    val instruction: String,
) {
    DELIBERATE(
        "Deliberate",
        "Reason before answering",
        "Work through the problem carefully before you answer. Show only the reasoning that helps the reader trust the result; keep private deliberation out of the final response.",
    ),
    FEW_SHOT(
        "Pattern",
        "Follow an example",
        "Follow the structure and level of detail in the example. Match its shape, not its content.",
    ),
    STRICT_JSON(
        "Strict JSON",
        "Machine-readable output",
        "Return valid JSON only, with no Markdown fences and no commentary before or after it. Use the keys defined in the output contract.",
    ),
    SELF_CHECK(
        "Self-check",
        "Critique, then fix",
        "Before you finish, check the draft against the quality bar and the constraints. Fix weak sections instead of describing them. Then return only the corrected result.",
    ),
    FIRST_PRINCIPLES(
        "First principles",
        "State the principle first",
        "Start by naming the general principle or framework that governs this problem, then apply it to the specifics.",
    ),
    SOURCES(
        "Evidence",
        "Cite, never invent",
        "Support factual claims with sources. If you are not certain, say what is uncertain and what would confirm it. Never invent a source, number or quote.",
    ),
    NO_FILLER(
        "No filler",
        "Skip the preamble",
        "Skip the preamble, the restatement of the question and generic closing lines. Start with the substance.",
    ),
    PERSONA(
        "Persona",
        "Hold one point of view",
        "Stay in the defined role for the whole response. Do not break character to explain what you are doing.",
    ),
}

data class PromptDraft(
    val level: PromptLevel = PromptLevel.SIMPLE,
    val target: AiTarget = AiTarget.CHATGPT,
    val mode: PromptMode = PromptMode.WRITE,
    val title: String = "",
    val goal: String = "",
    val role: String = "",
    val context: String = "",
    val audience: String = "",
    val tone: String = defaultToneFor(PromptMode.WRITE),
    val format: String = defaultFormatFor(PromptMode.WRITE),
    val length: String = defaultLengthFor(PromptMode.WRITE),
    val language: String = "English",
    val constraints: String = "",
    val examples: String = "",
    val reasoning: String = "Think the problem through, then give the final answer.",
    val quality: String = "",
    val variables: String = "",
    val edgeCases: String = "",
    val workflow: String = "",
    val outputContract: String = "",
    val includeSystem: Boolean = true,
    val techniques: Set<Technique> = emptySet(),
) {
    val family: AiFamily get() = target.family
}

data class PromptTemplate(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val symbol: String,
    val level: PromptLevel,
    val goal: String,
    val mode: PromptMode? = null,
    val target: AiTarget = AiTarget.CHATGPT,
    val role: String = "",
    val context: String = "",
    val audience: String = "",
    val tone: String = defaultToneFor(mode ?: PromptMode.WRITE),
    val format: String = defaultFormatFor(mode ?: PromptMode.WRITE),
    val length: String = defaultLengthFor(mode ?: PromptMode.WRITE),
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
    val resolvedMode: PromptMode get() = mode ?: modeForCategory(category)

    fun toDraft(): PromptDraft {
        val resolved = resolvedMode
        return PromptDraft(
            level = level,
            target = target,
            mode = resolved,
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
            reasoning = reasoning.ifBlank { "Think the problem through, then give the final answer." },
            quality = quality,
            variables = variables,
            edgeCases = edgeCases,
            workflow = workflow,
            outputContract = outputContract,
            includeSystem = true,
        )
    }
}

data class QualityDimension(
    val name: String,
    val score: Int,
    val hint: String,
)

data class GeneratedPrompt(
    val combined: String,
    val system: String,
    val user: String,
    val score: Int,
    val dimensions: List<QualityDimension>,
    val tips: List<String>,
    val level: PromptLevel,
    val target: AiTarget,
    val mode: PromptMode,
    val techniques: Set<Technique>,
) {
    val wordCount: Int get() = combined.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    val charCount: Int get() = combined.length
    val tokenEstimate: Int get() = (combined.length / 4).coerceAtLeast(1)

    fun qualityLabel(): String = when {
        score >= 88 -> "Sharp"
        score >= 70 -> "Strong"
        score >= 52 -> "Solid"
        else -> "Thin"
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
    val target: AiTarget = AiTarget.CHATGPT,
    val mode: PromptMode = PromptMode.WRITE,
) {
    fun toGeneratedPrompt(): GeneratedPrompt = GeneratedPrompt(
        combined = prompt,
        system = system.orEmpty(),
        user = user.orEmpty(),
        score = score,
        dimensions = emptyList(),
        tips = emptyList(),
        level = level,
        target = target,
        mode = mode,
        techniques = emptySet(),
    )
}

val WRITING_TONES = listOf(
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
)

val IMAGE_STYLES = listOf(
    "Cinematic",
    "Editorial",
    "Documentary",
    "Analog film",
    "Studio product",
    "Illustration",
    "3D render",
    "Minimal",
)

val VIDEO_STYLES = listOf(
    "Cinematic",
    "Documentary",
    "Handheld",
    "Dreamlike",
    "Retro",
    "Corporate",
    "Playful",
)

val CODE_TONES = listOf("Direct", "Explanatory", "Pair-programmer", "Reviewer")

val ANALYZE_TONES = listOf("Analytical", "Executive", "Skeptical", "Plain")

val WRITING_FORMATS = listOf(
    "Markdown",
    "Short paragraphs",
    "Bulleted list",
    "Step-by-step",
    "Table",
    "Email",
    "JSON",
    "Code + explanation",
    "Script",
)

val IMAGE_FORMATS = listOf(
    "16:9 landscape",
    "1:1 square",
    "9:16 vertical",
    "4:5 portrait",
    "21:9 cinematic",
)

val VIDEO_FORMATS = listOf(
    "Single shot",
    "3-shot sequence",
    "6-shot sequence",
    "15-second clip",
    "30-second clip",
)

val CODE_FORMATS = listOf(
    "Patch + explanation",
    "Complete file",
    "Diff only",
    "Code + tests",
)

val LENGTH_OPTIONS = listOf("Short", "Medium", "Long")
val IMAGE_DETAIL_OPTIONS = listOf("Minimal", "Detailed", "Rich")
val VIDEO_DURATION_OPTIONS = listOf("5s", "10s", "15s", "30s")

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

val ROLE_SUGGESTIONS = listOf(
    "A senior editor",
    "A staff Android engineer",
    "A product strategist",
    "A skeptical data analyst",
    "A patient tutor",
    "An art director",
)

fun toneOptionsFor(mode: PromptMode): List<String> = when (mode) {
    PromptMode.IMAGE -> IMAGE_STYLES
    PromptMode.VIDEO -> VIDEO_STYLES
    PromptMode.CODE -> CODE_TONES
    PromptMode.ANALYZE, PromptMode.RESEARCH -> ANALYZE_TONES
    else -> WRITING_TONES
}

fun formatOptionsFor(mode: PromptMode): List<String> = when (mode) {
    PromptMode.IMAGE -> IMAGE_FORMATS
    PromptMode.VIDEO -> VIDEO_FORMATS
    PromptMode.CODE -> CODE_FORMATS
    PromptMode.ANALYZE -> listOf("Summary + table", "Bulleted findings", "Decision memo", "Markdown report")
    PromptMode.RESEARCH -> listOf("Markdown report", "Comparison table", "Annotated list", "Decision brief")
    PromptMode.PLAN -> listOf("Step-by-step", "Phased plan", "Timeline", "Checklist")
    else -> WRITING_FORMATS
}

fun lengthOptionsFor(mode: PromptMode): List<String> = when (mode) {
    PromptMode.IMAGE -> IMAGE_DETAIL_OPTIONS
    PromptMode.VIDEO -> VIDEO_DURATION_OPTIONS
    else -> LENGTH_OPTIONS
}

fun defaultToneFor(mode: PromptMode): String = when (mode) {
    PromptMode.IMAGE, PromptMode.VIDEO -> "Cinematic"
    PromptMode.CODE -> "Direct"
    PromptMode.ANALYZE, PromptMode.RESEARCH -> "Analytical"
    else -> "Clear & helpful"
}

fun defaultFormatFor(mode: PromptMode): String = when (mode) {
    PromptMode.IMAGE -> "16:9 landscape"
    PromptMode.VIDEO -> "3-shot sequence"
    PromptMode.CODE -> "Patch + explanation"
    PromptMode.ANALYZE -> "Summary + table"
    PromptMode.RESEARCH -> "Markdown report"
    PromptMode.PLAN -> "Step-by-step"
    else -> "Markdown"
}

fun defaultLengthFor(mode: PromptMode): String = when (mode) {
    PromptMode.IMAGE -> "Detailed"
    PromptMode.VIDEO -> "10s"
    else -> "Medium"
}

fun toneLabelFor(mode: PromptMode): String = when (mode) {
    PromptMode.IMAGE, PromptMode.VIDEO -> "Style"
    PromptMode.CODE -> "Voice"
    else -> "Tone"
}

fun formatLabelFor(mode: PromptMode): String = when (mode) {
    PromptMode.IMAGE -> "Aspect"
    PromptMode.VIDEO -> "Shots"
    else -> "Format"
}

fun lengthLabelFor(mode: PromptMode): String = when (mode) {
    PromptMode.IMAGE -> "Detail"
    PromptMode.VIDEO -> "Duration"
    else -> "Length"
}

fun modeForCategory(category: String): PromptMode = when (category) {
    "Coding" -> PromptMode.CODE
    "Research" -> PromptMode.RESEARCH
    "Learning" -> PromptMode.LEARN
    "Product", "Strategy", "Business", "Personal" -> PromptMode.PLAN
    "Visual" -> PromptMode.IMAGE
    else -> PromptMode.WRITE
}

fun formatSavedDate(timestamp: Long): String = try {
    java.text.SimpleDateFormat("MMM d", java.util.Locale.getDefault())
        .format(java.util.Date(timestamp))
} catch (_: Exception) {
    ""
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
