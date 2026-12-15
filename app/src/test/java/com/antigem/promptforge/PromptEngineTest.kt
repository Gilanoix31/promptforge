package com.antigem.promptforge

import com.antigem.promptforge.data.TemplateLibrary
import com.antigem.promptforge.logic.PromptEngine
import com.antigem.promptforge.model.AiTarget
import com.antigem.promptforge.model.PromptDraft
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.PromptMode
import com.antigem.promptforge.model.Technique
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptEngineTest {

    private fun base(level: PromptLevel = PromptLevel.SIMPLE) = PromptDraft(
        level = level,
        goal = "Write a 120-word launch email for our new offline mode that gets one demo booked.",
        tone = "Friendly",
        format = "Email",
        length = "Short",
    )

    @Test
    fun simplePromptCarriesTaskToneAndFormat() {
        val out = PromptEngine.generate(base()).combined
        assertTrue(out.contains("launch email"))
        assertTrue(out.contains("friendly tone"))
        assertTrue(out.contains("in email"))
        assertFalse(out.contains("SYSTEM"))
    }

    @Test
    fun complexPromptSplitsSystemAndUser() {
        val draft = base(PromptLevel.COMPLEX).copy(
            role = "A product marketing lead",
            context = "A two-person startup shipping an offline mode to a privacy-sensitive audience.",
            audience = "Existing users on the free plan",
            constraints = "No hype. No invented statistics.",
            examples = "A launch note that names the problem in one line.",
            variables = "{{feature}} = offline mode",
            edgeCases = "Feature is delayed by a week.",
            workflow = "1. Restate the promise\n2. Write the email\n3. Cut it by 20%",
            outputContract = "Return subject line, preview text and body.",
        )
        val result = PromptEngine.generate(draft)
        assertTrue(result.combined.startsWith("SYSTEM"))
        assertTrue(result.combined.contains("USER"))
        assertTrue(result.system.contains("## Workflow"))
        assertTrue(result.user.contains("# Output contract"))
        assertTrue(result.user.contains("subject line"))
    }

    @Test
    fun midjourneyPromptUsesVisualFormatAndParameters() {
        val draft = PromptDraft(
            level = PromptLevel.INTERMEDIATE,
            target = AiTarget.MIDJOURNEY,
            mode = PromptMode.IMAGE,
            goal = "A quiet reading room at dusk, rain on the glass, one lamp on.",
            tone = "Cinematic",
            format = "16:9 landscape",
            length = "Detailed",
            context = "A 1930s public library",
        )
        val out = PromptEngine.generate(draft).combined
        assertTrue(out.contains("Aspect ratio: 16:9 landscape"))
        assertTrue(out.contains("--ar 16:9"))
        assertTrue(out.contains("Avoid:"))
        assertFalse(out.contains("SYSTEM"))
    }

    @Test
    fun videoPromptPlansShots() {
        val draft = PromptDraft(
            level = PromptLevel.INTERMEDIATE,
            target = AiTarget.SORA,
            mode = PromptMode.VIDEO,
            goal = "A cyclist crosses a neon city at night.",
            tone = "Cinematic",
            format = "3-shot sequence",
            length = "10s",
        )
        val out = PromptEngine.generate(draft).combined
        assertTrue(out.contains("10-second 3-shot sequence"))
        assertTrue(out.contains("Shot plan:"))
        assertTrue(out.contains("Camera:"))
    }

    @Test
    fun codePromptAddsAcceptanceCriteria() {
        val draft = PromptDraft(
            level = PromptLevel.ADVANCED,
            target = AiTarget.COPILOT,
            mode = PromptMode.CODE,
            goal = "Fix the race condition in the upload queue.",
            context = "Kotlin, coroutines, a single-worker queue.",
            format = "Patch + explanation",
            tone = "Direct",
            reasoning = "Find the root cause first, then make the smallest correct change. Explain why it works.",
        )
        val out = PromptEngine.generate(draft).combined
        assertTrue(out.contains("# Acceptance criteria"))
        assertTrue(out.contains("smallest correct change"))
        assertTrue(out.contains("diff"))
    }

    @Test
    fun techniquesAreWrittenIntoThePrompt() {
        val draft = base(PromptLevel.ADVANCED).copy(
            constraints = "No invented statistics.",
            techniques = setOf(Technique.SELF_CHECK, Technique.NO_FILLER),
        )
        val out = PromptEngine.generate(draft).combined
        assertTrue(out.contains("check the draft against the quality bar"))
        assertTrue(out.contains("Skip the preamble"))
    }

    @Test
    fun moreDetailScoresHigher() {
        val thin = PromptEngine.generate(base()).score
        val full = PromptEngine.generate(
            base(PromptLevel.ADVANCED).copy(
                role = "A product marketing lead",
                context = "A two-person startup shipping to privacy-sensitive users who already pay.",
                audience = "Existing free-plan users",
                constraints = "No hype. No invented statistics. Under 120 words.",
                examples = "A short launch note that names the problem first.",
                quality = "Specific, calm and free of filler.",
            ),
        ).score
        assertTrue("expected $full > $thin", full > thin)
    }

    @Test
    fun blankGoalProducesTips() {
        val result = PromptEngine.generate(PromptDraft(level = PromptLevel.SIMPLE, goal = ""))
        assertTrue(result.tips.isNotEmpty())
        assertTrue(result.tips.any { it.contains("outcome", ignoreCase = true) || it.contains("Spell out", ignoreCase = true) })
        assertTrue(result.score < 45)
    }

    @Test
    fun targetDirectivesReachThePrompt() {
        val draft = base(PromptLevel.INTERMEDIATE).copy(target = AiTarget.GROK, role = "")
        val out = PromptEngine.generate(draft).combined
        assertTrue(out.contains("Skip the preamble"))
    }

    @Test
    fun everyTemplateBuildsAUsableDraft() {
        TemplateLibrary.all.forEach { template ->
            val generated = PromptEngine.generate(template.toDraft())
            assertTrue("empty prompt for ${template.id}", generated.combined.isNotBlank())
            assertEquals("level mismatch for ${template.id}", template.level, generated.level)
            assertEquals("mode mismatch for ${template.id}", template.resolvedMode, generated.mode)
        }
    }

    @Test
    fun qualityLabelFollowsTheScore() {
        assertTrue(PromptEngine.generate(base()).qualityLabel() in listOf("Thin", "Solid", "Strong", "Sharp"))
    }
}
