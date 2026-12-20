package com.antigem.promptforge.logic

import com.antigem.promptforge.model.AiFamily
import com.antigem.promptforge.model.AiTarget
import com.antigem.promptforge.model.GeneratedPrompt
import com.antigem.promptforge.model.PromptDraft
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.PromptMode
import com.antigem.promptforge.model.QualityDimension
import com.antigem.promptforge.model.Technique
import kotlin.math.roundToInt

object PromptEngine {

    fun generate(draft: PromptDraft): GeneratedPrompt {
        val d = draft.copy(
            title = draft.title.trim(),
            goal = draft.goal.trim(),
            role = draft.role.trim(),
            context = draft.context.trim(),
            audience = draft.audience.trim(),
            constraints = draft.constraints.trim(),
            examples = draft.examples.trim(),
            quality = draft.quality.trim(),
            variables = draft.variables.trim(),
            edgeCases = draft.edgeCases.trim(),
            workflow = draft.workflow.trim(),
            outputContract = draft.outputContract.trim(),
        )
        val system = if (
            d.family != AiFamily.IMAGE &&
            d.family != AiFamily.VIDEO &&
            d.level == PromptLevel.COMPLEX &&
            d.includeSystem
        ) buildSystem(d) else ""

        val user = when (d.family) {
            AiFamily.IMAGE -> buildImage(d)
            AiFamily.VIDEO -> buildVideo(d)
            AiFamily.CODE -> buildCode(d, includeRole = system.isBlank())
            AiFamily.CHAT -> buildChat(d, includeRole = system.isBlank())
        }
        val combined = if (system.isBlank()) user else "SYSTEM\n$system\n\n---\n\nUSER\n$user"
        val dimensions = dimensions(d)
        return GeneratedPrompt(
            combined = combined,
            system = system,
            user = user,
            score = overallScore(dimensions),
            dimensions = dimensions,
            tips = tips(d, dimensions),
            level = d.level,
            target = d.target,
            mode = d.mode,
            techniques = d.techniques,
        )
    }

    // ───────────────────────────── chat ─────────────────────────────

    private fun buildChat(d: PromptDraft, includeRole: Boolean): String = buildString {
        val full = d.level.atLeast(PromptLevel.ADVANCED)
        if (includeRole && d.role.isNotBlank()) {
            if (full) appendLine("# Role") else appendLine("Role:")
            appendLine("You are ${d.role.decapitalizeFirst()}.")
            targetDirective(d.target)?.let { appendLine(it) }
            appendLine()
        } else if (includeRole) {
            targetDirective(d.target)?.let {
                appendLine(it)
                appendLine()
            }
        }

        if (full) appendLine("# Task") else appendLine("Task:")
        appendLine(d.goal)
        appendLine()

        if (d.context.isNotBlank()) {
            if (full) appendLine("# Context") else appendLine("Context:")
            appendLine(d.context)
            appendLine()
        }

        if (d.audience.isNotBlank()) {
            appendLine(if (full) "# Audience" else "Audience:")
            appendLine(d.audience)
            appendLine()
        }

        val needsBrief = d.level.atLeast(PromptLevel.INTERMEDIATE) || full
        if (needsBrief) {
            appendLine(if (full) "# Requirements" else "Requirements:")
            appendLine("- Tone: ${d.tone}")
            appendLine("- Length: ${d.length}")
            appendLine("- Language: ${d.language}")
            appendLine("- Format: ${d.format}")
            appendLine()
        } else {
            append("Use a ${d.tone.lowercase()} tone, ${d.length.lowercase()} length, in ${d.format.lowercase()}.")
            if (d.language != "English") append(" Write in ${d.language}.")
            appendLine()
            appendLine()
        }

        if (d.constraints.isNotBlank() || d.level.atLeast(PromptLevel.INTERMEDIATE)) {
            appendLine(if (full) "# Constraints" else "Constraints:")
            appendLine(
                d.constraints.ifBlank {
                    "Be accurate and specific. Do not invent facts, sources or numbers. If a critical detail is missing, state the assumption and continue."
                }.asBullets(),
            )
            appendLine()
        }

        if (full) {
            if (d.examples.isNotBlank()) {
                appendLine("# Example of good work")
                appendLine(d.examples)
                appendLine()
            }
            appendLine("# Reasoning approach")
            appendLine(
                d.reasoning.ifBlank {
                    "Think the problem through before answering. Show only the reasoning that helps the reader trust the result."
                },
            )
            appendLine()
            appendLine("# Quality bar")
            appendLine(
                d.quality.ifBlank {
                    "Specific, accurate and useful. Every recommendation has a reason. A reader can act on it without a second round of questions."
                },
            )
            appendLine()
        } else if (d.level == PromptLevel.INTERMEDIATE) {
            if (d.examples.isNotBlank()) {
                appendLine("Example of the standard I expect:")
                appendLine(d.examples)
                appendLine()
            }
        }

        modeGuidance(d)?.let {
            appendLine(if (full) "# Deliverable shape" else "Deliverable shape:")
            appendLine(it)
            appendLine()
        }

        if (full && d.level == PromptLevel.COMPLEX) {
            if (d.variables.isNotBlank()) {
                appendLine("# Inputs and variables")
                appendLine(d.variables)
                appendLine()
            }
            if (d.edgeCases.isNotBlank()) {
                appendLine("# Edge cases")
                appendLine(d.edgeCases.asBullets())
                appendLine()
            }
            appendLine("# Output contract")
            appendLine(
                d.outputContract.ifBlank {
                    "Return a complete Markdown deliverable with clear headings. Use tables where they improve scanability. End with assumptions, open questions and next actions."
                },
            )
            appendLine()
        } else if (full) {
            appendLine("# Output")
            append("Return the answer as ${d.format.lowercase()}. Use clear headings where they help.")
            appendLine()
            appendLine()
        }

        appendTechniques(d)
        append(
            when {
                full -> "Before finishing, check the result against the quality bar and fix anything weak."
                d.level == PromptLevel.INTERMEDIATE -> "Deliver a complete answer. If a critical detail is missing, make one reasonable assumption and label it."
                else -> "Be accurate and specific. If something is unclear, state the assumption and continue."
            },
        )
    }.trim()

    private fun modeGuidance(d: PromptDraft): String? = when (d.mode) {
        PromptMode.WRITE ->
            "A finished piece the reader can use as-is: strong opening, clear structure, no placeholder text unless a fact is genuinely unknown."
        PromptMode.ANALYZE ->
            "1. Restate the question in one line.\n2. Separate facts from interpretations.\n3. Name the two or three findings that change a decision.\n4. Recommend one next step, with the trade-off stated."
        PromptMode.RESEARCH ->
            "Separate what is well established from what is contested. Compare options on the same criteria. Mark every claim that needs a source, and end with a recommendation and its main risk."
        PromptMode.PLAN ->
            "A sequenced plan with phases, owners, effort, dependencies and the first three actions. Call out the biggest risk and the earliest signal that it is happening."
        PromptMode.LEARN ->
            "Start from what the reader already knows, introduce one idea at a time, use a concrete example, then finish with a short check for understanding. Define jargon in one line."
        PromptMode.CODE -> null
        PromptMode.IMAGE, PromptMode.VIDEO -> null
    }

    private fun StringBuilder.appendTechniques(d: PromptDraft) {
        if (d.techniques.isEmpty()) return
        if (d.level.atLeast(PromptLevel.ADVANCED)) {
            appendLine("# Techniques")
            d.techniques.forEach { appendLine("- ${it.instruction}") }
            appendLine()
        } else {
            d.techniques.forEach { appendLine(it.instruction) }
            appendLine()
        }
    }

    private fun buildSystem(d: PromptDraft): String = buildString {
        appendLine("You are ${d.role.ifBlank { "a senior expert and careful editor" }}.")
        appendLine("You produce work that is specific, grounded and ready to use. You do not pad, flatter or invent.")
        targetDirective(d.target)?.let { appendLine(it) }
        appendLine()
        appendLine("## Operating principles")
        appendLine("1. Restate the objective in one line before you plan.")
        appendLine("2. Ground every claim in the supplied context. Label assumptions instead of hiding them.")
        appendLine("3. Prefer specific, testable language over generic advice.")
        appendLine("4. Make trade-offs explicit and recommend one path.")
        appendLine("5. Never invent facts, sources, numbers or quotes. Use a marked placeholder when data is missing.")
        appendLine("6. Check the result against the quality bar before responding.")
        appendLine()
        appendLine("## Workflow")
        appendLine(
            d.workflow.ifBlank {
                """
                1. Restate the objective and the single measure of success.
                2. Identify the critical assumptions and the biggest risk.
                3. Plan the deliverable briefly.
                4. Produce it section by section.
                5. Check it against the quality bar and edge cases, then fix weak parts.
                """.trimIndent()
            },
        )
        appendLine()
        appendLine("## Output contract")
        appendLine(
            d.outputContract.ifBlank {
                "Return a complete Markdown deliverable with clear headings, tables where useful, and no filler. End with assumptions and next actions."
            },
        )
        appendLine()
        appendLine("## Quality bar")
        appendLine(
            d.quality.ifBlank {
                "Specific, accurate and actionable. Every recommendation has a clear reason. The reader can act without asking basic follow-up questions."
            },
        )
        if (d.techniques.isNotEmpty()) {
            appendLine()
            appendLine("## Techniques")
            d.techniques.forEach { appendLine("- ${it.instruction}") }
        }
    }.trim()

    // ───────────────────────────── code ─────────────────────────────

    private fun buildCode(d: PromptDraft, includeRole: Boolean): String = buildString {
        val full = d.level.atLeast(PromptLevel.ADVANCED)
        appendLine(if (full) "# Task" else "Task:")
        appendLine(d.goal)
        appendLine()

        if (includeRole && d.role.isNotBlank()) {
            appendLine(if (full) "# Role" else "Role:")
            appendLine("Act as ${d.role.decapitalizeFirst()}.")
            appendLine()
        }
        if (d.context.isNotBlank()) {
            appendLine(if (full) "# Context and stack" else "Context:")
            appendLine(d.context)
            appendLine()
        }
        appendLine(if (full) "# Requirements" else "Requirements:")
        appendLine("- Output: ${d.format}")
        appendLine("- Voice: ${d.tone}")
        appendLine("- Language for explanation: ${d.language}")
        appendLine()
        appendLine(if (full) "# Constraints" else "Constraints:")
        appendLine(
            d.constraints.ifBlank {
                "Keep the change minimal. Do not rename unrelated code. Do not add dependencies unless necessary. Do not invent APIs. If something is unknown, say so and show the assumption."
            }.asBullets(),
        )
        appendLine()
        if (d.examples.isNotBlank()) {
            appendLine("# Reference pattern")
            appendLine(d.examples)
            appendLine()
        }
        if (full) {
            appendLine("# Approach")
            appendLine(
                d.reasoning.ifBlank {
                    "Find the root cause first, then make the smallest correct change. Explain why it works."
                },
            )
            appendLine()
            appendLine("# Acceptance criteria")
            appendLine(
                d.outputContract.ifBlank {
                    "The code compiles. The described bug no longer reproduces. Edge cases are handled. Tests or a manual check are included."
                }.asBullets(),
            )
            appendLine()
            if (d.level == PromptLevel.COMPLEX) {
                if (d.edgeCases.isNotBlank()) {
                    appendLine("# Edge cases")
                    appendLine(d.edgeCases.asBullets())
                    appendLine()
                }
                if (d.variables.isNotBlank()) {
                    appendLine("# Variables")
                    appendLine(d.variables)
                    appendLine()
                }
            }
        }
        appendTechniques(d)
        append("Return only what is needed to apply the change: the code, then a short explanation of the cause and the trade-off.")
        if (d.target == AiTarget.COPILOT || d.target == AiTarget.CURSOR) {
            append(" Keep the diff focused so it can be reviewed in one pass.")
        }
    }.trim()

    // ───────────────────────────── image ─────────────────────────────

    private fun buildImage(d: PromptDraft): String = buildString {
        appendLine(d.goal)
        appendLine()
        appendLine("Style: ${d.tone}")
        appendLine("Light: ${lightingFor(d.tone)}")
        appendLine("Composition: ${compositionFor(d.format)}")
        appendLine("Detail: ${detailFor(d.length)}")
        if (d.context.isNotBlank()) {
            appendLine("Setting: ${d.context}")
        }
        if (d.audience.isNotBlank()) {
            appendLine("Intended use: ${d.audience}")
        }
        if (d.examples.isNotBlank()) {
            appendLine("Reference direction: ${d.examples}")
        }
        appendLine("Aspect ratio: ${d.format}")
        if (d.language != "English" && d.language.isNotBlank()) {
            appendLine("Any text in the image: ${d.language}")
        }
        val avoid = buildList {
            if (d.constraints.isNotBlank()) add(d.constraints)
            add("no watermark, no signature, no extra limbs, no garbled text")
        }.joinToString("; ")
        appendLine()
        when (d.target) {
            AiTarget.STABLE_DIFFUSION -> {
                appendLine("Negative prompt: $avoid")
            }
            AiTarget.IDEOGRAM -> {
                appendLine("Avoid: $avoid")
                appendLine("Text in image: ${if (d.language != "English" && d.language.isNotBlank()) d.language else "only the exact text requested; otherwise none"}")
            }
            else -> appendLine("Avoid: $avoid")
        }
        if (d.techniques.contains(Technique.NO_FILLER)) {
            appendLine()
            append("Keep the prompt to the visual facts: subject, style, light, composition, constraints.")
        }
        when (d.target) {
            AiTarget.MIDJOURNEY -> {
                appendLine()
                append("--ar ${aspectCode(d.format)} --style raw")
            }
            AiTarget.STABLE_DIFFUSION -> {
                appendLine()
                append("Settings hint: sampler/steps/CFG as your SD UI supports; keep the negative prompt separate.")
            }
            AiTarget.FIREFLY -> {
                appendLine()
                append("Use Adobe Firefly-safe content only (no brands, named artists, or copyrighted characters).")
            }
            else -> {}
        }
    }.trim()

    // ───────────────────────────── video ─────────────────────────────

    private fun buildVideo(d: PromptDraft): String = buildString {
        val shots = when (d.format) {
            "Single shot" -> 1
            "3-shot sequence" -> 3
            "6-shot sequence" -> 6
            else -> 3
        }
        val seconds = d.length.removeSuffix("s").toIntOrNull() ?: 10
        appendLine("Create a $seconds-second ${if (shots == 1) "single shot" else "$shots-shot sequence"}.")
        appendLine()
        appendLine("Subject and action: ${d.goal}")
        if (d.context.isNotBlank()) {
            appendLine("Setting: ${d.context}")
        }
        appendLine("Look: ${d.tone}")
        appendLine("Camera: ${cameraFor(d.tone)}")
        appendLine("Light: ${lightingFor(d.tone)}")
        appendLine("Edit: ${editFor(seconds, shots)}")
        appendLine("Aspect ratio: 16:9")
        appendLine("Audio: natural ambience only, no music, no voice-over")
        if (d.audience.isNotBlank()) {
            appendLine("Intended use: ${d.audience}")
        }
        if (d.examples.isNotBlank()) {
            appendLine("Reference: ${d.examples}")
        }
        appendLine()
        appendLine(
            "Avoid: on-screen text, logos, watermarks, jump cuts, morphing faces" +
                (if (d.constraints.isNotBlank()) "; ${d.constraints}" else ""),
        )
        if (shots > 1) {
            appendLine()
            appendLine("Shot plan:")
            for (i in 1..shots) {
                appendLine("$i. ${shotBeat(i, shots, d)}")
            }
        }
        appendTechniques(d)
        when (d.target) {
            AiTarget.RUNWAY -> append("Use one clear camera move and one main action.")
            AiTarget.PIKA -> append("Favor a short, readable motion with a strong start/end frame.")
            AiTarget.KLING -> append("Emphasize cinematic realism and consistent subject motion.")
            AiTarget.LUMA -> append("Describe the keyframe transition and camera path clearly.")
            AiTarget.MINIMAX -> append("Keep the scene coherent with natural motion and atmosphere.")
            else -> append("Keep the motion physically plausible. Avoid text, logos, morphing faces and jump cuts.")
        }
    }.trim()

    private fun shotBeat(index: Int, total: Int, d: PromptDraft): String = when (index) {
        1 -> "Establish the setting wide. Slow push in. ${if (d.goal.isNotBlank()) d.goal.take(80) else "Hold on the subject."}"
        total -> "Close on the detail that resolves the moment. Hold, then cut to black."
        else -> "Move with the subject at a steady pace. Keep the same light and grade."
    }

    // ─────────────────────────── scoring ───────────────────────────

    private fun dimensions(d: PromptDraft): List<QualityDimension> = when (d.family) {
        AiFamily.CHAT, AiFamily.CODE -> listOf(
            QualityDimension("Task", taskScore(d), "Name the outcome, not the topic"),
            QualityDimension("Context", contextScore(d), "Add what the model cannot guess"),
            QualityDimension("Rules", rulesScore(d), "Say what must be true"),
            QualityDimension("Output", outputScore(d), "Fix the shape of the answer"),
        )
        AiFamily.IMAGE -> listOf(
            QualityDimension("Subject", taskScore(d), "Describe what is in frame"),
            QualityDimension("Look", lookScore(d), "Name style and light"),
            QualityDimension("Detail", detailScore(d), "Set distance and finish"),
            QualityDimension("Limits", rulesScore(d), "Say what must not appear"),
        )
        AiFamily.VIDEO -> listOf(
            QualityDimension("Action", taskScore(d), "Subject, action, outcome"),
            QualityDimension("Look", lookScore(d), "Style, camera, light"),
            QualityDimension("Shots", outputScore(d), "Shape the sequence"),
            QualityDimension("Limits", rulesScore(d), "Duration and exclusions"),
        )
    }

    private fun taskScore(d: PromptDraft): Int {
        if (d.goal.isBlank()) return 0
        var score = 25 + (d.goal.length.coerceAtMost(140) / 2)
        if (d.goal.split(Regex("\\s+")).size >= 6) score += 6
        if (d.title.isNotBlank()) score += 4
        return score.coerceAtMost(100)
    }

    private fun contextScore(d: PromptDraft): Int {
        var score = if (d.context.isBlank()) 12 else 42 + d.context.length.coerceAtMost(120) / 4
        if (d.audience.isNotBlank()) score += 16
        if (d.role.isNotBlank()) score += 14
        return score.coerceAtMost(100)
    }

    private fun rulesScore(d: PromptDraft): Int {
        var score = if (d.constraints.isBlank()) 8 else 42 + d.constraints.length.coerceAtMost(120) / 4
        if (d.examples.isNotBlank()) score += 18
        score += (d.techniques.size * 5).coerceAtMost(15)
        return score.coerceAtMost(100)
    }

    private fun outputScore(d: PromptDraft): Int {
        var score = 0
        if (d.tone.isNotBlank()) score += 14
        if (d.format.isNotBlank()) score += 16
        if (d.length.isNotBlank()) score += 10
        if (d.language.isNotBlank()) score += 8
        if (d.outputContract.isNotBlank()) score += 26
        if (d.workflow.isNotBlank()) score += 8
        if (d.level == PromptLevel.COMPLEX && d.includeSystem) score += 6
        return score.coerceAtMost(100)
    }

    private fun lookScore(d: PromptDraft): Int {
        var score = 30
        if (d.tone.isNotBlank()) score += 28
        if (d.context.isNotBlank()) score += 18
        if (d.examples.isNotBlank()) score += 12
        if (d.audience.isNotBlank()) score += 6
        return score.coerceAtMost(100)
    }

    private fun detailScore(d: PromptDraft): Int {
        var score = 30
        if (d.length.isNotBlank()) score += 24
        if (d.format.isNotBlank()) score += 22
        if (d.context.isNotBlank()) score += 12
        if (d.examples.isNotBlank()) score += 8
        return score.coerceAtMost(100)
    }

    private fun overallScore(dimensions: List<QualityDimension>): Int {
        val weights = listOf(0.35, 0.25, 0.22, 0.18)
        val weighted = dimensions.mapIndexed { i, dim -> dim.score * weights[i] }.sum()
        return (8 + weighted * 0.9).roundToInt().coerceIn(6, 98)
    }

    private fun tips(d: PromptDraft, dimensions: List<QualityDimension>): List<String> {
        val tips = mutableListOf<String>()
        val familyTips = when (d.family) {
            AiFamily.IMAGE -> mapOf(
                "Subject" to "Say what is in frame and what is happening, not just the mood.",
                "Look" to "Name the light and the finish: soft window light, hard flash, 35mm film.",
                "Detail" to "Set the distance and framing: wide, macro, eye level, aerial.",
                "Limits" to "List what must not appear: text, logos, extra hands, clutter.",
            )
            AiFamily.VIDEO -> mapOf(
                "Action" to "Give the shot a subject, an action and what changes by the end.",
                "Look" to "Name the camera move and the light, not only the style.",
                "Shots" to "Decide the number of shots and how each one cuts to the next.",
                "Limits" to "Set duration, aspect ratio and what must stay off screen.",
            )
            else -> mapOf(
                "Task" to "Spell out the outcome. What should the reader know or do after?",
                "Context" to "Add context the model cannot guess: your product, audience or prior attempt.",
                "Rules" to "Add guardrails: what to avoid, what must be true, how long it should run.",
                "Output" to "Fix the output shape: sections, format and the exact thing to return.",
            )
        }
        val weakest = dimensions.sortedBy { it.score }
        for (dim in weakest) {
            if (dim.score < 72) {
                familyTips[dim.name]?.let { tips += it }
            }
            if (tips.size == 3) break
        }
        if (d.level.atLeast(PromptLevel.INTERMEDIATE) && d.role.isBlank()) {
            tips += "Give the model a role and a point of view. \"A skeptical editor\" beats \"an assistant\"."
        }
        if (d.techniques.isEmpty() && d.level.atLeast(PromptLevel.ADVANCED)) {
            tips += "Add one technique: a self-check, a required example or strict JSON output."
        }
        if (tips.isEmpty()) {
            tips += "This prompt has what it needs. Run it once, then tighten whichever part of the answer felt generic."
        }
        return tips.distinct().take(4)
    }

    // ─────────────────────────── helpers ───────────────────────────

    private fun targetDirective(target: AiTarget): String? = when (target) {
        AiTarget.GROK -> "Be direct. Skip the preamble and any restatement of the question."
        AiTarget.CLAUDE, AiTarget.CLAUDE_CODE -> "Use the section structure exactly; long context is expected, so do not summarize it away."
        AiTarget.GEMINI, AiTarget.GEMINI_CODE -> "Follow the output format exactly. Do not add sections that were not requested."
        AiTarget.LLAMA -> "Keep every instruction explicit and self-contained; assume no outside knowledge."
        AiTarget.MISTRAL -> "Be concise and practical. Prefer clear steps over long explanation."
        AiTarget.DEEPSEEK -> "Reason step by step internally, then give a clean, verified final answer."
        AiTarget.PERPLEXITY -> "Prioritize factual accuracy. Cite sources when claims depend on external facts and separate facts from inference."
        AiTarget.COHERE -> "Ground the answer in the provided context. If context is missing, say what is missing before guessing."
        AiTarget.QWEN -> "Be structured and precise. Preserve requested language and formatting exactly."
        AiTarget.META_AI -> "Keep the response clear, friendly, and easy to act on."
        AiTarget.MICROSOFT_COPILOT -> "Be helpful and task-focused. Lead with the answer, then the key details."
        AiTarget.PI -> "Be warm and clear, but keep advice concrete and specific."
        AiTarget.POE -> "Write a self-contained prompt that works even without follow-up context."
        AiTarget.CODEX -> "Prefer the smallest correct change. Be explicit about files, behavior, and verification."
        AiTarget.REPLIT -> "Keep the solution runnable in a project context and mention files/commands when relevant."
        AiTarget.WINDSURF -> "Act as an agentic coding brief: goal, constraints, files to touch, and how to verify."
        AiTarget.AMAZON_Q -> "Call out AWS services, IAM/security implications, and safe defaults when relevant."
        AiTarget.DEVIN -> "Write an autonomous task brief with objective, scope, constraints, and done criteria."
        AiTarget.STABLE_DIFFUSION -> "Use comma-separated visual descriptors; keep prompt and negative prompt separate."
        AiTarget.FLUX -> "Write natural, descriptive visual language; avoid keyword stuffing."
        AiTarget.IDEOGRAM -> "Be explicit about any text in the image, typography, layout, and composition."
        AiTarget.FIREFLY -> "Use commercially safe, brand-appropriate descriptions; avoid named living artists or trademarked characters."
        AiTarget.IMAGEN -> "Describe the scene photorealistically with camera, lighting, and material detail."
        AiTarget.RECRAFT -> "Specify style, palette, and whether the output should feel like vector/brand illustration."
        AiTarget.RUNWAY -> "Describe one clear scene, camera motion, and timing; avoid multiple conflicting actions."
        AiTarget.PIKA -> "Keep motion simple and readable in a short clip; describe the key action clearly."
        AiTarget.KLING -> "Use cinematic motion, subject focus, and a clear start/end state."
        AiTarget.LUMA -> "Describe the keyframe, camera path, and how the scene evolves over time."
        AiTarget.MINIMAX -> "Focus on subject, motion, atmosphere, and a single coherent scene."
        else -> null
    }

    private fun lightingFor(style: String): String = when (style) {
        "Cinematic" -> "low-key directional light, deep shadows, one warm practical"
        "Editorial" -> "soft window light, clean falloff, gentle contrast"
        "Documentary" -> "available light, honest contrast, no gloss"
        "Analog film" -> "warm tungsten light, slight halation, visible grain"
        "Studio product" -> "large softbox, controlled reflections, seamless ground"
        "Illustration" -> "flat graphic light, limited palette, crisp edges"
        "3D render" -> "physically based light, soft ambient occlusion, clean specular"
        "Minimal" -> "even light, generous negative space, one subject"
        else -> "natural light with clear direction"
    }

    private fun compositionFor(format: String): String = when (format) {
        "16:9 landscape" -> "wide frame, subject off-centre, room for context"
        "1:1 square" -> "centred subject, tight crop, strong silhouette"
        "9:16 vertical" -> "vertical frame, foreground anchor, depth stacked upward"
        "4:5 portrait" -> "portrait crop, close enough to read the face or object"
        "21:9 cinematic" -> "anamorphic width, layered foreground and horizon"
        else -> "clear focal point, uncluttered edges"
    }

    private fun detailFor(length: String): String = when (length) {
        "Minimal" -> "a few strong shapes, nothing decorative"
        "Rich" -> "fine texture, layered detail, believable wear"
        else -> "enough texture to feel real without clutter"
    }

    private fun cameraFor(style: String): String = when (style) {
        "Documentary" -> "handheld, 35mm, small corrections, no zooms"
        "Handheld" -> "loose handheld, breathing frame, quick reframes"
        "Dreamlike" -> "slow floating dolly, long lens, soft focus at the edges"
        "Retro" -> "locked-off 16mm feel, slight gate weave, wide lens"
        "Corporate" -> "steady gimbal, eye-level, clean symmetrical framing"
        "Playful" -> "quick whip pans, snappy push-ins, playful angles"
        else -> "slow tracking shot, 35mm, shallow depth of field"
    }

    private fun editFor(seconds: Int, shots: Int): String =
        "cut on action, ${(seconds / shots).coerceAtLeast(1)}s average shot length, no speed ramps"

    private fun aspectCode(format: String): String = when (format) {
        "16:9 landscape" -> "16:9"
        "1:1 square" -> "1:1"
        "9:16 vertical" -> "9:16"
        "4:5 portrait" -> "4:5"
        "21:9 cinematic" -> "21:9"
        else -> "16:9"
    }

    private fun String.asBullets(): String {
        val lines = lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (lines.isEmpty()) return ""
        return lines.joinToString("\n") { line ->
            if (line.startsWith("- ") || line.startsWith("* ") || line.startsWith("•") || line.first().isDigit()) line
            else "- $line"
        }
    }

    private fun String.decapitalizeFirst(): String {
        if (isEmpty()) return this
        if (length > 1 && this[0].isUpperCase() && this[1].isUpperCase()) return this
        return this[0].lowercaseChar() + substring(1)
    }
}
