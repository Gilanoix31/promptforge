package com.antigem.promptforge

import com.antigem.promptforge.data.TemplateLibrary
import com.antigem.promptforge.logic.PromptGenerator
import com.antigem.promptforge.model.PromptDraft
import com.antigem.promptforge.model.PromptLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptGeneratorTest {

    @Test
    fun simplePromptUsesGoalToneAndFormat() {
        val prompt = PromptGenerator.generate(
            PromptDraft(
                level = PromptLevel.SIMPLE,
                goal = "Write a warm reply to a client who wants to reschedule Friday's demo.",
                context = "The client is travelling and suggested next Tuesday.",
                audience = "A long-term client",
                tone = "Friendly",
                format = "Email",
                length = "Short",
            )
        )

        assertTrue(prompt.combined.contains("reschedule Friday's demo"))
        assertTrue(prompt.combined.contains("friendly tone"))
        assertTrue(prompt.combined.contains("Format: Email"))
        assertTrue(prompt.system.isBlank())
        assertTrue(prompt.score >= 80)
    }

    @Test
    fun intermediatePromptAddsRoleAndGuardrails() {
        val prompt = PromptGenerator.generate(
            PromptDraft(
                level = PromptLevel.INTERMEDIATE,
                goal = "Write a launch email for a habit tracker.",
                role = "a senior product marketer",
                context = "The product helps busy people build one small habit at a time.",
                audience = "Existing users",
                constraints = "Keep it under 150 words.\nNo hype words.",
                format = "Email",
            )
        )

        assertTrue(prompt.combined.contains("a senior product marketer"))
        assertTrue(prompt.combined.contains("Audience: Existing users"))
        assertTrue(prompt.combined.contains("- Keep it under 150 words."))
        assertTrue(prompt.combined.contains("- No hype words."))
        assertTrue(prompt.tips.isNotEmpty())
    }

    @Test
    fun advancedPromptIncludesQualityAndReasoning() {
        val prompt = PromptGenerator.generate(
            PromptDraft(
                level = PromptLevel.ADVANCED,
                goal = "Create an SEO brief for an Android habit tracker.",
                role = "a senior SEO strategist",
                context = "We sell a habit tracker with streaks and reminders.",
                audience = "Busy professionals",
                constraints = "Do not invent search volume.",
                examples = "Good briefs include search intent and an H2 outline.",
                reasoning = "Infer intent, then map reader questions.",
                quality = "Specific, useful and free of filler.",
            )
        )

        assertTrue(prompt.combined.contains("# Reasoning approach"))
        assertTrue(prompt.combined.contains("# Quality bar"))
        assertTrue(prompt.combined.contains("Infer intent"))
        assertTrue(prompt.combined.contains("Specific, useful"))
        assertTrue(prompt.score >= 85)
    }

    @Test
    fun complexPromptCreatesSystemAndUserSections() {
        val prompt = PromptGenerator.generate(
            PromptDraft(
                level = PromptLevel.COMPLEX,
                goal = "Build a six-week launch plan for our habit-tracking app so the founder and workstream leads can run the launch from one shared document.",
                role = "a launch director",
                context = "A five-person team with a six-week runway is launching a freemium habit tracker that already has 4,000 beta users, no paid marketing budget and one engineer on call for launch day.",
                audience = "Founder and workstream leads",
                constraints = "Do not invent budget numbers or deadlines.\nKeep every recommendation doable within six weeks.\nLabel any assumption clearly.",
                examples = "A strong plan names one owner per workstream, lists the critical path in order, and calls out the single biggest launch risk with a mitigation.",
                variables = "{{launch_date}} = 15 March\n{{budget}} = $20k",
                edgeCases = "Launch slips by two weeks.\nA critical bug appears on launch day.",
                workflow = "1. Restate the goal.\n2. Build the critical path.",
                outputContract = "Return a Markdown plan with a timeline table.",
                quality = "A launch owner can run the weekly meeting from it without extra translation.",
                includeSystem = true,
            )
        )

        assertFalse(prompt.system.isBlank())
        assertTrue(prompt.user.contains("# Objective"))
        assertTrue(prompt.system.contains("## Operating principles"))
        assertTrue(prompt.combined.startsWith("SYSTEM"))
        assertTrue(prompt.combined.contains("USER"))
        assertTrue(prompt.combined.contains("{{launch_date}}"))
        assertTrue(prompt.score >= 90)
    }

    @Test
    fun missingGoalProducesUsefulTip() {
        val prompt = PromptGenerator.generate(PromptDraft(level = PromptLevel.INTERMEDIATE))
        assertTrue(prompt.tips.first().contains("task"))
        assertTrue(prompt.score < 55)
    }

    @Test
    fun everyDepthHasMultipleStarters() {
        PromptLevel.entries.forEach { level ->
            val count = TemplateLibrary.all.count { it.level == level }
            assertTrue("Expected at least 4 templates for $level, found $count", count >= 4)
        }
        assertTrue(TemplateLibrary.all.size >= 20)
        assertEquals(TemplateLibrary.all.size, TemplateLibrary.all.map { it.id }.distinct().size)
    }

    @Test
    fun templatesConvertToUsableDrafts() {
        TemplateLibrary.all.forEach { template ->
            val draft = template.toDraft()
            assertEquals(template.level, draft.level)
            assertTrue("Template ${template.id} has no goal", draft.goal.isNotBlank())
            val prompt = PromptGenerator.generate(draft)
            assertTrue("Template ${template.id} produced an empty prompt", prompt.combined.isNotBlank())
        }
    }
}
