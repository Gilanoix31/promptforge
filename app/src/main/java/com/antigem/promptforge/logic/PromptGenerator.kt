package com.antigem.promptforge.logic

import com.antigem.promptforge.model.GeneratedPrompt
import com.antigem.promptforge.model.PromptDraft
import com.antigem.promptforge.model.PromptLevel
import kotlin.math.roundToInt

object PromptGenerator {

    fun generate(draft: PromptDraft): GeneratedPrompt {
        val clean = draft.copy(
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
        val system = if (clean.level == PromptLevel.COMPLEX && clean.includeSystem) {
            buildComplexSystem(clean)
        } else {
            ""
        }
        val user = when (clean.level) {
            PromptLevel.SIMPLE -> buildSimple(clean)
            PromptLevel.INTERMEDIATE -> buildIntermediate(clean)
            PromptLevel.ADVANCED -> buildAdvanced(clean)
            PromptLevel.COMPLEX -> buildComplexUser(clean, includeRole = system.isBlank())
        }
        val combined = if (system.isBlank()) user else "SYSTEM\n$system\n\n---\n\nUSER\n$user"
        return GeneratedPrompt(
            combined = combined,
            system = system,
            user = user,
            score = score(clean),
            tips = tips(clean),
            level = clean.level,
        )
    }

    private fun buildSimple(d: PromptDraft): String = buildString {
        appendLine(d.goal)
        if (d.context.isNotBlank()) {
            appendLine()
            appendLine("Context:")
            appendLine(d.context)
        }
        appendLine()
        if (d.audience.isNotBlank()) {
            append("Write this for ${d.audience.decapitalizeFirst()}. ")
        }
        append("Use a ${d.tone.lowercase()} tone and keep the answer ${d.length.lowercase()}.")
        if (d.language.isNotBlank() && d.language != "English") {
            append(" Respond in ${d.language}.")
        }
        appendLine()
        appendLine("Format: ${d.format}.")
        if (d.constraints.isNotBlank()) {
            appendLine()
            appendLine("Constraints:")
            appendLine(d.constraints.asBullets())
        }
        appendLine()
        append("Be accurate and specific. If something important is unclear, state your assumption briefly and continue.")
    }.trim()

    private fun buildIntermediate(d: PromptDraft): String = buildString {
        appendLine("Role: You are ${d.role.ifBlank { "a knowledgeable, practical assistant" }}.")
        appendLine()
        appendLine("Task:")
        appendLine(d.goal)
        appendLine()
        appendLine("Context:")
        appendLine(d.context.ifBlank { "No extra context was provided. State any assumptions you make." })
        appendLine()
        appendLine("Audience: ${d.audience.ifBlank { "A general audience" }}")
        appendLine()
        appendLine("Requirements:")
        appendLine("- Tone: ${d.tone}")
        appendLine("- Length: ${d.length}")
        appendLine("- Language: ${d.language}")
        appendLine("- Format: ${d.format}")
        appendLine()
        appendLine("Constraints:")
        appendLine(d.constraints.ifBlank { "Be accurate and specific. Do not invent facts, sources or numbers." }.asBullets())
        appendLine()
        append("Deliver a complete, ready-to-use answer. If a critical detail is missing, make a reasonable assumption and label it clearly.")
    }.trim()

    private fun buildAdvanced(d: PromptDraft): String = buildString {
        appendLine("# Role")
        appendLine("You are ${d.role.ifBlank { "a senior expert in the subject below" }}.")
        appendLine()
        appendLine("# Objective")
        appendLine(d.goal)
        appendLine()
        appendLine("# Context")
        appendLine(d.context.ifBlank { "No extra context was provided. Make reasonable assumptions explicit before you begin." })
        appendLine()
        appendLine("# Audience")
        appendLine(d.audience.ifBlank { "A general audience" })
        appendLine()
        appendLine("# Requirements")
        appendLine("- Tone: ${d.tone}")
        appendLine("- Length: ${d.length}")
        appendLine("- Language: ${d.language}")
        appendLine("- Format: ${d.format}")
        appendLine()
        appendLine("# Constraints")
        appendLine(d.constraints.ifBlank { "Be accurate and specific. Do not invent facts, sources or numbers." }.asBullets())
        appendLine()
        appendLine("# Reasoning approach")
        appendLine(d.reasoning.ifBlank { "Think through the problem carefully before answering. Show only the reasoning that helps the reader trust the result." })
        appendLine()
        if (d.examples.isNotBlank()) {
            appendLine("# Examples / references")
            appendLine(d.examples)
            appendLine()
        }
        appendLine("# Quality bar")
        appendLine(d.quality.ifBlank { "Specific, accurate, well-structured and free of filler. Every claim should be useful and every recommendation should have a clear rationale." })
        appendLine()
        appendLine("# Output format")
        appendLine("Return the final answer in this format: ${d.format}. Use clear headings and scannable structure where it helps.")
        appendLine()
        append("Before finishing, check your draft against the quality bar and fix any weak sections.")
    }.trim()

    private fun buildComplexSystem(d: PromptDraft): String = buildString {
        appendLine("You are ${d.role.ifBlank { "a senior multidisciplinary strategist and systems thinker" }}.")
        appendLine("You operate as a high-reliability expert assistant. Your work must be specific, grounded, and ready to use without a second round of editing.")
        appendLine()
        appendLine("## Operating principles")
        appendLine("1. Restate the objective in one sentence before planning.")
        appendLine("2. Ground every claim in the provided context. Label assumptions clearly instead of hiding them.")
        appendLine("3. Prefer specific, testable language over generic advice.")
        appendLine("4. Make trade-offs explicit and recommend one path rather than listing options without a decision.")
        appendLine("5. Check the final deliverable against the quality rubric before responding.")
        appendLine("6. Never invent facts, sources, numbers, quotes or commitments. Use a clearly marked placeholder when data is missing.")
        appendLine()
        appendLine("## Workflow")
        appendLine(d.workflow.ifBlank { defaultWorkflow() })
        appendLine()
        appendLine("## Output contract")
        appendLine(d.outputContract.ifBlank { defaultOutputContract() })
        appendLine()
        appendLine("## Quality rubric")
        appendLine(d.quality.ifBlank { defaultQuality() })
    }.trim()

    private fun buildComplexUser(d: PromptDraft, includeRole: Boolean): String = buildString {
        if (includeRole) {
            appendLine("# Role")
            appendLine("You are ${d.role.ifBlank { "a senior multidisciplinary strategist and systems thinker" }}.")
            appendLine("Ground every claim in the context, label assumptions, and do not invent facts, sources or numbers.")
            appendLine()
        }
        appendLine("# Objective")
        appendLine(d.goal)
        appendLine()
        appendLine("# Context")
        appendLine(d.context.ifBlank { "No extra context was provided. Make reasonable assumptions explicit at the start of your answer." })
        appendLine()
        appendLine("# Audience")
        appendLine(d.audience.ifBlank { "A general audience" })
        appendLine()
        appendLine("# Inputs and variables")
        appendLine(d.variables.ifBlank { "No external variables were provided. Use the context above and label any missing inputs." })
        appendLine()
        appendLine("# Constraints")
        appendLine(d.constraints.ifBlank { "Be accurate and specific. Do not invent facts, sources or numbers." }.asBullets())
        appendLine()
        appendLine("# Edge cases to handle")
        appendLine(d.edgeCases.ifBlank { "Handle missing information, ambiguous inputs and conflicting requirements gracefully. State the assumption you made and continue." }.asBullets())
        appendLine()
        if (d.examples.isNotBlank()) {
            appendLine("# Examples and references")
            appendLine(d.examples)
            appendLine()
        }
        appendLine("# Deliverable")
        appendLine("- Tone: ${d.tone}")
        appendLine("- Length: ${d.length}")
        appendLine("- Language: ${d.language}")
        appendLine("- Format: ${d.format}")
        appendLine()
        appendLine("# Self-check before responding")
        appendLine("- Does the deliverable directly answer the objective?")
        appendLine("- Is every recommendation specific, justified and grounded?")
        appendLine("- Are assumptions, risks and open questions clearly marked?")
        appendLine("- Is the structure easy for the audience to act on?")
        appendLine()
        append("If any check fails, fix the answer before sending it.")
    }.trim()

    private fun defaultWorkflow(): String = """
        1. Restate the objective and the single most important measure of success.
        2. Identify the critical assumptions and the biggest risk to getting it right.
        3. Build a concise plan before producing the deliverable.
        4. Produce the deliverable section by section, making every point specific and testable.
        5. Review the result against the quality rubric and edge cases, then revise weak parts.
        6. End with assumptions, open questions and the next actions.
    """.trimIndent()

    private fun defaultOutputContract(): String =
        "Return a complete, ready-to-use deliverable in Markdown with clear headings, tables where they improve scanability, and no filler. End with a short list of assumptions and next steps."

    private fun defaultQuality(): String =
        "Specific, accurate, actionable and well-structured. Every recommendation has a clear rationale. A reader can act on the deliverable without asking for basic clarifications."

    private fun score(d: PromptDraft): Int {
        val required: List<String> = when (d.level) {
            PromptLevel.SIMPLE -> listOf(d.goal, d.tone, d.format, d.length)
            PromptLevel.INTERMEDIATE -> listOf(d.goal, d.role, d.context, d.audience, d.tone, d.format, d.constraints)
            PromptLevel.ADVANCED -> listOf(d.goal, d.role, d.context, d.audience, d.tone, d.format, d.constraints, d.examples, d.quality, d.language)
            PromptLevel.COMPLEX -> listOf(d.goal, d.role, d.context, d.audience, d.tone, d.format, d.constraints, d.examples, d.quality, d.variables, d.edgeCases, d.workflow, d.outputContract, d.language)
        }
        val filled = required.count { it.isNotBlank() }
        val ratio = if (required.isEmpty()) 0.0 else filled.toDouble() / required.size
        var result = 35 + (ratio * 50).roundToInt()
        if (d.goal.length >= 70) result += 4
        if (d.context.length >= 80) result += 3
        if (d.constraints.length >= 50) result += 3
        if (d.examples.isNotBlank() && d.examples.length >= 50) result += 2
        return result.coerceIn(0, 98)
    }

    private fun tips(d: PromptDraft): List<String> {
        val tips = mutableListOf<String>()
        if (d.goal.isBlank()) {
            tips += "Add the task you want done."
        } else if (d.goal.length < 50) {
            tips += "Spell out the outcome you want, not just the topic. What should the reader know or do after?"
        }
        if (d.level.atLeast(PromptLevel.INTERMEDIATE)) {
            if (d.role.isBlank()) tips += "Give the AI a specific role or point of view, such as \"a skeptical editor\" or \"a staff Android engineer\"."
            if (d.context.isBlank()) tips += "Add context the AI cannot guess: your product, audience, constraints or prior attempts."
            if (d.audience.isBlank()) tips += "Name the audience. The same answer should sound different for a CFO and a first-time user."
            if (d.constraints.isBlank()) tips += "Add guardrails: what to avoid, what must be true, and how long the answer should be."
        }
        if (d.level.atLeast(PromptLevel.ADVANCED)) {
            if (d.examples.isBlank()) tips += "Include one example of what good looks like, or a before/after rewrite that shows the standard."
            if (d.quality.isBlank()) tips += "Define a quality bar so the model can check its own work before answering."
        }
        if (d.level == PromptLevel.COMPLEX) {
            if (d.variables.isBlank()) tips += "List the inputs or variables the prompt will reuse, so you can swap them without rewriting."
            if (d.edgeCases.isBlank()) tips += "Name the edge cases that matter: missing data, conflicting requirements, low budget or tight deadlines."
            if (d.workflow.isBlank()) tips += "Add a short workflow so the model plans, produces and checks its work in a sensible order."
            if (d.outputContract.isBlank()) tips += "Describe the exact output contract: sections, tables and what belongs in each one."
        }
        if (tips.isEmpty()) {
            tips += "This prompt has the essentials. Test it once, then tighten any part of the output that felt generic."
        }
        return tips.take(4)
    }

    private fun String.asBullets(): String {
        val lines = lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (lines.isEmpty()) return ""
        return lines.joinToString("\n") { line ->
            if (line.startsWith("- ") || line.startsWith("* ") || line.startsWith("•")) line
            else "- $line"
        }
    }

    private fun String.decapitalizeFirst(): String {
        if (isEmpty()) return this
        if (length > 1 && this[0].isUpperCase() && this[1].isUpperCase()) return this
        return this[0].lowercaseChar() + substring(1)
    }
}
