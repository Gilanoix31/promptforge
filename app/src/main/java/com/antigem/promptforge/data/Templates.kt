package com.antigem.promptforge.data

import com.antigem.promptforge.model.AiTarget
import com.antigem.promptforge.model.PromptLevel
import com.antigem.promptforge.model.PromptMode
import com.antigem.promptforge.model.PromptTemplate

object TemplateLibrary {
    val all: List<PromptTemplate> = listOf(
        // ───────────────────────── SIMPLE ─────────────────────────
        PromptTemplate(
            id = "simple-email-reply",
            title = "Friendly Email Reply",
            description = "Turn a rough email into a warm, concise reply with a clear next step.",
            category = "Writing",
            symbol = "✉",
            level = PromptLevel.SIMPLE,
            goal = "Write a friendly, concise reply to the email I paste below. Acknowledge the main point, answer the question, and suggest one clear next step.",
            context = "Email I received:\n[Paste the email here]\n\nWhat I want to say:\n[Add the key points in a sentence or two]",
            audience = "A colleague or client",
            tone = "Friendly",
            format = "Email",
            length = "Short",
            constraints = "Keep it under 120 words. Do not invent facts or promises.",
            tags = listOf("email", "reply", "work"),
        ),
        PromptTemplate(
            id = "simple-social-caption",
            title = "Scroll-Stopping Caption",
            description = "Three sharp social captions with hooks and a simple call to action.",
            category = "Marketing",
            symbol = "◎",
            level = PromptLevel.SIMPLE,
            goal = "Write 3 scroll-stopping social media captions for the post idea below. Give each caption a different hook, then end with a simple call to action.",
            context = "Post idea: [Describe the post]\nPlatform: [Instagram / LinkedIn / X]\nLink or offer: [Optional]",
            audience = "Busy professionals aged 25–40",
            tone = "Playful",
            format = "Bulleted list",
            length = "Short",
            constraints = "No hashtags in the caption. Keep each option under 45 words.",
            tags = listOf("social", "caption", "copywriting"),
        ),
        PromptTemplate(
            id = "simple-explain",
            title = "Explain It Simply",
            description = "Make any tricky concept click with a plain-language explanation and analogy.",
            category = "Learning",
            symbol = "◐",
            level = PromptLevel.SIMPLE,
            goal = "Explain the concept below in plain language, as if I am completely new to it. Use one everyday analogy and finish with a 3-sentence recap.",
            context = "Concept: [e.g. how compound interest works]\nMy current level: Complete beginner",
            audience = "A curious beginner",
            tone = "Clear & helpful",
            format = "Short paragraphs",
            length = "Short",
            constraints = "Avoid jargon. If a technical term is necessary, define it in one line.",
            tags = listOf("explain", "study", "beginner"),
        ),
        PromptTemplate(
            id = "simple-code-fix",
            title = "Quick Code Fix",
            description = "Spot the bug, explain the cause and return a corrected snippet.",
            category = "Coding",
            symbol = "⌘",
            level = PromptLevel.SIMPLE,
            goal = "Find the bug in the code below. Explain the cause in 2–3 sentences, then give me the corrected version of the code.",
            context = "Language / framework: [e.g. Kotlin, Python, JavaScript]\nWhat I expected: [Describe expected behaviour]\nWhat happens instead: [Describe the error or output]\n\nCode:\n[Paste your code]",
            audience = "A developer who knows the basics",
            tone = "Direct",
            format = "Code + explanation",
            length = "Short",
            constraints = "Change only what is needed to fix the bug. Point out any risky assumption.",
            tags = listOf("debug", "code", "fix"),
        ),
        PromptTemplate(
            id = "simple-daily-plan",
            title = "Realistic Daily Plan",
            description = "A time-blocked day built around your priorities and energy.",
            category = "Personal",
            symbol = "◷",
            level = PromptLevel.SIMPLE,
            goal = "Build a realistic daily plan for the priorities below. Protect focus time, include short breaks, and leave a 20% buffer for surprises.",
            context = "Top priorities: [List 2–4]\nFixed commitments: [Meetings, classes, etc.]\nEnergy peak: [Morning / afternoon / evening]\nWake and sleep time: [e.g. 7am–11pm]",
            audience = "Me",
            tone = "Encouraging",
            format = "Table",
            length = "Short",
            constraints = "Do not over-schedule. Every block must fit between my wake and sleep time.",
            tags = listOf("planning", "productivity", "routine"),
        ),

        // ───────────────────────── INTERMEDIATE ─────────────────────────
        PromptTemplate(
            id = "inter-blog-outline",
            title = "Blog Post Outline",
            description = "A reader-first outline with hooks, subheads and proof points.",
            category = "Writing",
            symbol = "✎",
            level = PromptLevel.INTERMEDIATE,
            role = "an experienced content strategist and editor",
            goal = "Create a detailed outline for a blog post that helps the reader solve the problem below. Make the structure logical, specific and easy to draft from.",
            context = "Working title: [Title]\nPrimary keyword: [Keyword]\nKey points to cover: [3–5 points]\nWhat the reader should do after reading: [Desired action]",
            audience = "Readers who already know the basics but want a practical playbook",
            tone = "Clear & helpful",
            format = "Markdown",
            length = "Medium",
            constraints = "Use one H1 and 5–7 H2 sections. Under each H2, list 2–4 concrete talking points. Include an intro hook, a practical example and a conclusion with one action step.",
            tags = listOf("blog", "outline", "content"),
        ),
        PromptTemplate(
            id = "inter-launch-post",
            title = "Product Launch Post",
            description = "A confident announcement that leads with the outcome, not the features.",
            category = "Marketing",
            symbol = "➤",
            level = PromptLevel.INTERMEDIATE,
            role = "a senior product marketer who writes crisp launch copy",
            goal = "Write a launch announcement that explains what is new, why it matters and how to get started. Lead with the customer outcome, then support it with the strongest features.",
            context = "Product: [Name and one-line description]\nLaunch date: [Date]\nKey features: [3–5 features]\nMain benefit: [The outcome customers care about]\nCall to action: [Where to go / what to do]",
            audience = "Existing users and warm leads",
            tone = "Confident",
            format = "Markdown",
            length = "Medium",
            constraints = "No hype words like revolutionary or game-changing. Include one short customer-facing paragraph, 3 benefit-led bullets and a clear CTA. Avoid jargon.",
            tags = listOf("launch", "product", "marketing"),
        ),
        PromptTemplate(
            id = "inter-lesson-plan",
            title = "45-Minute Lesson Plan",
            description = "A ready-to-teach plan with objectives, activities and checks for understanding.",
            category = "Learning",
            symbol = "◫",
            level = PromptLevel.INTERMEDIATE,
            role = "an instructional designer who plans for real classrooms",
            goal = "Design a 45-minute lesson that helps students understand and practise the topic below. Include a hook, direct instruction, guided practice, independent practice and a quick assessment.",
            context = "Topic: [Lesson topic]\nPrior knowledge: [What students already know]\nMaterials available: [Board, slides, worksheets, devices, etc.]\nClass size: [Number of students]",
            audience = "High school students",
            tone = "Encouraging",
            format = "Step-by-step",
            length = "Medium",
            constraints = "Keep timings realistic and add up to 45 minutes. Each activity needs a one-line teacher instruction and a check for understanding.",
            tags = listOf("lesson", "teaching", "classroom"),
        ),
        PromptTemplate(
            id = "inter-code-review",
            title = "Pragmatic Code Review",
            description = "Prioritised review comments that separate must-fix bugs from nice-to-haves.",
            category = "Coding",
            symbol = "⌥",
            level = PromptLevel.INTERMEDIATE,
            role = "a staff software engineer known for kind, high-signal code reviews",
            goal = "Review the code below. Find bugs, security risks and maintainability issues, then group your feedback into Must fix, Should improve and Nice to have.",
            context = "Language / framework: [Stack]\nPurpose of the code: [What it should do]\nConstraints: [Performance, compatibility or style requirements]\n\nCode:\n[Paste the code or diff]",
            audience = "The developer who wrote the code",
            tone = "Direct",
            format = "Markdown",
            length = "Medium",
            constraints = "Explain why each issue matters and give a concrete fix. Do not rewrite the whole file unless necessary. Praise one thing that is done well.",
            tags = listOf("review", "code quality", "engineering"),
        ),
        PromptTemplate(
            id = "inter-travel",
            title = "3-Day Travel Itinerary",
            description = "A balanced city itinerary with local food, logistics and backup options.",
            category = "Personal",
            symbol = "✈",
            level = PromptLevel.INTERMEDIATE,
            role = "a local travel planner who balances landmarks with neighbourhood time",
            goal = "Plan a 3-day itinerary for the destination below. Group activities by neighbourhood to reduce travel, include one local food stop per meal, and leave breathing room each afternoon.",
            context = "Destination: [City]\nDates and season: [Dates]\nBudget style: [Budget / mid-range / premium]\nMust-see places: [Optional]\nThings to avoid: [Optional]",
            audience = "A first-time visitor who enjoys walking and food",
            tone = "Friendly",
            format = "Table",
            length = "Medium",
            constraints = "Keep each day to 3–4 main activities. Include approximate travel time between stops, one rainy-day backup and a short booking checklist.",
            tags = listOf("travel", "itinerary", "planning"),
        ),

        // ───────────────────────── ADVANCED ─────────────────────────
        PromptTemplate(
            id = "adv-seo-brief",
            title = "SEO Article Brief",
            description = "A search-intent-led brief with outline, entities and internal-link angles.",
            category = "Marketing",
            symbol = "◈",
            level = PromptLevel.ADVANCED,
            role = "a senior SEO content strategist who writes for readers first and search engines second",
            goal = "Create an SEO article brief for the target keyword below. Identify the dominant search intent, define what the article must cover to be genuinely useful, and give a writer everything needed to produce a strong first draft.",
            context = "Target keyword: [Keyword]\nWebsite / product: [What we sell and to whom]\nCompeting pages: [Paste URLs or describe]\nUnique angle: [Our experience, data or point of view]",
            audience = "Readers searching for a practical answer, from beginners to intermediate practitioners",
            tone = "Clear & helpful",
            format = "Markdown",
            length = "Long",
            constraints = "Do not stuff keywords. Avoid generic advice that could appear in any article. Flag claims that need a source. Keep the brief practical enough to hand directly to a writer.",
            examples = "A strong brief includes: search intent in one sentence, a reader promise, an H2/H1 outline with notes, questions to answer, entities and terms to include naturally, and 3 internal-link ideas with anchor-text suggestions.",
            reasoning = "First infer the search intent from the keyword and context. Then map the reader's questions in the order they would ask them. Only then design the outline and supporting notes.",
            quality = "Specific to the product and audience, free of filler, and every section earns its place. A writer should be able to start drafting without asking more than two clarifying questions.",
            tags = listOf("seo", "brief", "content"),
        ),
        PromptTemplate(
            id = "adv-design-doc",
            title = "Technical Design Doc",
            description = "A decision-ready design document with alternatives, risks and rollout plan.",
            category = "Coding",
            symbol = "⌬",
            level = PromptLevel.ADVANCED,
            role = "a principal software engineer who writes concise, decision-ready design documents",
            goal = "Write a technical design document for the problem below. Explain the context, goals and non-goals, propose a design, compare at least two alternatives, and define how the team will validate, ship and roll back the change.",
            context = "Problem / feature: [Describe]\nCurrent system: [Architecture, stack, key constraints]\nScale: [Users, requests, data volume]\nTeam and timeline: [Size of team, deadline]\nKnown risks: [Optional]",
            audience = "Engineers, tech leads and product managers who need to approve or build from the doc",
            tone = "Direct",
            format = "Markdown",
            length = "Long",
            constraints = "State assumptions explicitly. Separate facts from opinions. Prefer simple, operable designs over clever ones. Include a rollout plan, observability plan and rollback trigger.",
            examples = "Structure: Context → Goals → Non-goals → Requirements → Proposed design → Alternatives considered → Risks and mitigations → Testing → Rollout and rollback → Open questions.",
            reasoning = "Work through the requirements and constraints before choosing a design. Evaluate alternatives against the same criteria. Call out the trade-off that matters most.",
            quality = "A senior engineer could review and implement from this doc without a kickoff meeting. There are no hand-wavy diagrams described in prose without clear data flow.",
            tags = listOf("architecture", "design doc", "engineering"),
        ),
        PromptTemplate(
            id = "adv-research-synthesis",
            title = "Evidence Brief",
            description = "Synthesise sources into findings, tensions, confidence levels and open questions.",
            category = "Research",
            symbol = "◇",
            level = PromptLevel.ADVANCED,
            role = "a careful research analyst who separates evidence from interpretation",
            goal = "Synthesise the sources below into an evidence brief that answers the research question. Show where the sources agree, where they conflict, and what remains unknown.",
            context = "Research question: [Question]\nSources: [Paste notes, excerpts or citations]\nDecision this will inform: [What will change based on the findings]\nTime period / geography: [Scope]",
            audience = "A busy decision-maker who needs the signal without losing the nuance",
            tone = "Academic",
            format = "Markdown",
            length = "Long",
            constraints = "Only use the supplied sources. Cite each source inline with its label or author. Never invent statistics or quotes. Mark every inference as an inference.",
            examples = "For each key finding include: the finding in one sentence, supporting evidence, confidence (high / medium / low) and what would change your mind.",
            reasoning = "Read all sources first. Group evidence by theme rather than by source. Test each theme for contradictions and gaps before writing the brief.",
            quality = "Balanced, traceable and decision-useful. A reader can tell the difference between what the sources say and what the analyst concludes.",
            tags = listOf("research", "synthesis", "analysis"),
        ),
        PromptTemplate(
            id = "adv-course-module",
            title = "4-Week Course Module",
            description = "A scaffolded module with outcomes, weekly practice and a capstone project.",
            category = "Learning",
            symbol = "◉",
            level = PromptLevel.ADVANCED,
            role = "a curriculum architect who designs for durable skill-building, not content coverage",
            goal = "Design a 4-week course module that takes learners from their current level to a demonstrable skill. Sequence the weeks so each builds on the last, with practice, feedback loops and a capstone.",
            context = "Subject: [Topic]\nLearner starting point: [What they already know]\nTime commitment: [Hours per week]\nDelivery format: [Live, self-paced, cohort, blended]\nTools available: [Optional]",
            audience = "Adult learners with limited time and mixed prior experience",
            tone = "Encouraging",
            format = "Step-by-step",
            length = "Long",
            constraints = "Every week needs one clear learning outcome, one practice task and one feedback method. Keep total weekly workload within the stated time commitment. Avoid passive video-only weeks.",
            examples = "A week plan looks like: Outcome → Why it matters → Core concepts → Guided practice → Independent task → Feedback loop → Checkpoint.",
            reasoning = "Start from the capstone and work backwards. Identify the smallest set of concepts that unlock it, then sequence them by dependency.",
            quality = "Outcomes are observable and assessable. Learners spend most of their time practising, not reading. A facilitator could run the module as written.",
            tags = listOf("course", "curriculum", "teaching"),
        ),
        PromptTemplate(
            id = "adv-brand-voice",
            title = "Brand Voice Guide",
            description = "A practical voice system with principles, examples and do/don't rewrites.",
            category = "Business",
            symbol = "◐",
            level = PromptLevel.ADVANCED,
            role = "a brand strategist who turns positioning into language teams can actually use",
            goal = "Create a practical brand voice guide for the business below. Define 3–4 voice principles, show how they sound in real channels, and give writers before/after examples they can copy.",
            context = "Brand / product: [Name and what it does]\nAudience: [Who we serve]\nPositioning: [What makes us different]\nWords we love / hate: [Optional]\nChannels: [Website, email, social, support, etc.]",
            audience = "Founders, marketers and freelance writers creating content for the brand",
            tone = "Professional",
            format = "Markdown",
            length = "Long",
            constraints = "Avoid vague adjectives like innovative or authentic unless you define them with observable behaviour. Every principle needs a do, a don't and a rewritten example.",
            examples = "Before: 'We leverage cutting-edge solutions to empower teams.' After: 'Get the busywork off your team's plate so they can focus on the work that matters.'",
            reasoning = "Infer the voice from the positioning and audience. Test each principle against at least two channels. Remove any principle that cannot be demonstrated with an example.",
            quality = "A new freelancer could write on-brand copy after reading it once. The guide is short enough to use and specific enough to settle arguments.",
            tags = listOf("brand", "voice", "copywriting"),
        ),
        PromptTemplate(
            id = "adv-short-story",
            title = "Tense Short Story Scene",
            description = "A 600-word scene built around a clear desire, obstacle and turning point.",
            category = "Creative",
            symbol = "✧",
            level = PromptLevel.ADVANCED,
            role = "an award-winning fiction editor and writing coach",
            goal = "Write a tense 600-word scene based on the premise below. Build the scene around a clear desire, an obstacle and a turning point. Show emotion through action and detail rather than naming it.",
            context = "Premise: [One or two sentences]\nSetting: [Place and time]\nMain character's desire: [What they want]\nWhat stands in the way: [Obstacle]\nPoint of view and tense: [e.g. third-person limited, past]",
            audience = "Readers of literary and commercial fiction",
            tone = "Cinematic",
            format = "Short paragraphs",
            length = "Short",
            constraints = "No clichés, no dream sequences, no head-hopping. Keep to one scene and one point-of-view character. End on a turn or a loaded image, not a summary.",
            examples = "Instead of 'She was nervous', show a specific physical action or detail that reveals the nervousness without naming it.",
            reasoning = "Before writing, decide the character's goal, the obstacle and the moment the scene turns. Cut anything that does not apply pressure to those three things.",
            quality = "Vivid, specific and emotionally honest. Every detail does at least two jobs: it creates atmosphere and reveals character or stakes.",
            tags = listOf("fiction", "story", "creative writing"),
        ),

        // ───────────────────────── COMPLEX ─────────────────────────
        PromptTemplate(
            id = "complex-launch-command",
            title = "Product Launch Command Center",
            description = "A full launch operating plan with workstreams, timeline, metrics and risk playbook.",
            category = "Business",
            symbol = "✦",
            level = PromptLevel.COMPLEX,
            role = "a cross-functional launch director who has shipped high-stakes products across product, marketing, sales and support",
            goal = "Build an end-to-end launch plan for the product below. Turn the goal and constraints into a sequenced plan with owners, dependencies, launch-day readiness, success metrics and a risk playbook.",
            context = "Product: [Name, what it does, current stage]\nLaunch goal: [What success looks like in numbers]\nLaunch date: [Target date]\nTeam: [Functions and rough headcount]\nBudget: [Budget or constraints]\nKnown risks: [Technical, market, legal, etc.]",
            audience = "The founder / launch owner and workstream leads across product, marketing, sales and support",
            tone = "Confident",
            format = "Markdown",
            length = "Long",
            constraints = "Every workstream needs a named owner role, a sequence of milestones and a definition of done. Do not invent budget numbers; use placeholders where data is missing. Keep the plan realistic for the team size.",
            examples = "A workstream entry should include: outcome, key milestones with dates, owner role, dependencies, leading indicator and biggest risk.",
            reasoning = "Work backwards from launch day. Identify the critical path and the three assumptions that could break it. Then build the plan, metrics and risk playbook around those assumptions.",
            quality = "A launch owner could run the weekly status meeting directly from this plan. Every metric has a target and a measurement method. Every top risk has an owner and a trigger.",
            variables = """
                {{product_name}} = name of the product
                {{launch_date}} = target launch date
                {{primary_kpi}} = the single most important success metric
                {{budget}} = total launch budget
                {{team_size}} = number of people working on launch
            """.trimIndent(),
            edgeCases = """
                - Launch slips by two weeks: what gets cut first, and what must not move.
                - A critical bug is found 24 hours before launch: go / no-go criteria and fallback plan.
                - Early demand is 3x higher than forecast: capacity, support and communication plan.
                - A competitor announces a similar feature during launch week: messaging response, if any.
            """.trimIndent(),
            workflow = """
                1. Restate the launch goal and the single most important success metric in one sentence.
                2. Identify the critical path and the 3 assumptions that could break the launch.
                3. Build workstreams (Product, Marketing, Sales, Support, Analytics) with milestones, owners and dependencies.
                4. Create a week-by-week timeline from today to launch + 14 days, flagging decision gates.
                5. Define the launch-day runbook with go / no-go criteria, communications and monitoring.
                6. Set the measurement plan: leading indicators, launch KPIs, targets and review cadence.
                7. Stress-test the plan against the edge cases and add mitigations.
                8. End with the top 5 open questions and the next 7 days of actions.
            """.trimIndent(),
            outputContract = """
                Return a Markdown launch plan with these sections:
                1. Launch thesis (goal, primary KPI, guardrails)
                2. Critical path and assumptions
                3. Workstream plans (table + milestone detail)
                4. Week-by-week timeline
                5. Launch-day runbook and go / no-go checklist
                6. Measurement plan
                7. Risk and edge-case playbook
                8. First 7 days: prioritized actions with owner roles
                Use tables where they improve scanability. Keep every bullet specific and testable.
            """.trimIndent(),
            tags = listOf("launch", "planning", "cross-functional"),
        ),
        PromptTemplate(
            id = "complex-app-spec",
            title = "Build-Ready App Specification",
            description = "Turn a product idea into a complete spec: architecture, data model, screens, edge cases and milestones.",
            category = "Coding",
            symbol = "⌗",
            level = PromptLevel.COMPLEX,
            role = "a staff product engineer and technical architect who turns ambiguous ideas into build-ready specifications",
            goal = "Turn the product idea below into a build-ready app specification that a small engineering team can estimate and start building from. Cover product scope, UX flows, architecture, data model, APIs, security, testing and delivery milestones.",
            context = "Product idea: [Describe the app and who it is for]\nPlatform: [Android / iOS / web / cross-platform]\nMust-have capabilities: [List]\nOut of scope: [What not to build in v1]\nTeam and timeline: [Size and deadline]\nExisting systems / APIs: [Optional]",
            audience = "The founding engineer, designer and product lead who will build v1",
            tone = "Direct",
            format = "Markdown",
            length = "Long",
            constraints = "Prefer the simplest architecture that meets the requirements. Mark every assumption. Do not specify a technology without a one-line reason. Keep v1 scope ruthlessly small and separate must-haves from later bets.",
            examples = "For each screen include: purpose, primary action, key states (empty, loading, error, success) and analytics events. For each API include: method, path, request, response and failure modes.",
            reasoning = "Start from the core user job and the riskiest technical assumption. Define the thinnest vertical slice that proves both. Expand into architecture only after the slice is clear.",
            quality = "An engineer could break this spec into tickets without a follow-up workshop. Every requirement is testable. Non-functional requirements have measurable targets.",
            variables = """
                {{app_name}} = working name of the app
                {{target_platform}} = primary platform for v1
                {{core_user}} = the primary user persona
                {{north_star_metric}} = the one metric that proves the app works
                {{team_size}} = engineers + designers available
                {{deadline_weeks}} = weeks until target v1 release
            """.trimIndent(),
            edgeCases = """
                - Offline or poor connectivity: what works, what is queued, what fails gracefully.
                - Empty state and first-run experience: what the user sees before any data exists.
                - Permission denied (notifications, camera, storage, location): fallback flow.
                - Duplicate submissions, retries and partial failures: idempotency and recovery.
                - Account deletion and data export: what is deleted, what is retained, and for how long.
                - Scale 10x beyond the initial assumption: first bottleneck and mitigation.
            """.trimIndent(),
            workflow = """
                1. Restate the product's core job, primary user and north-star metric.
                2. Define v1 scope: must-have user stories, explicit non-goals and success criteria.
                3. Map the 4–6 core screens and the primary end-to-end flow, including empty/loading/error states.
                4. Propose an architecture with a simple diagram in text (components + data flow) and a rationale for each major choice.
                5. Define the data model, API contracts and local persistence / sync strategy.
                6. Cover security, privacy, accessibility and performance requirements with measurable targets.
                7. Create a test strategy and a vertical-slice delivery plan with milestones and risks.
                8. Finish with open questions ranked by how much they could change the build.
            """.trimIndent(),
            outputContract = """
                Return a Markdown specification with:
                1. Product summary and north-star metric
                2. Scope: must-haves, non-goals, assumptions
                3. User stories and acceptance criteria
                4. Screen-by-screen UX spec with states
                5. Architecture and data flow
                6. Data model and API contracts
                7. Security, privacy, accessibility and performance requirements
                8. Test plan
                9. Milestones with a vertical-slice first release
                10. Risks and open questions
                Use tables for data models, APIs and milestones. Be concrete; avoid generic best-practice lists.
            """.trimIndent(),
            tags = listOf("app", "spec", "architecture", "product"),
        ),
        PromptTemplate(
            id = "complex-research-dossier",
            title = "Deep Research Dossier",
            description = "A decision-grade research dossier with evidence tables, scenarios and a clear recommendation.",
            category = "Research",
            symbol = "◎",
            level = PromptLevel.COMPLEX,
            role = "a senior research director who leads evidence-heavy strategic investigations",
            goal = "Produce a decision-grade research dossier on the question below. Separate what is known, what is uncertain and what is assumed, then translate the evidence into a clear recommendation with conditions and next steps.",
            context = "Decision to inform: [What decision will be made]\nResearch question: [Primary question]\nScope: [Geography, time period, segment]\nSources / data: [Paste or attach the evidence you want used]\nConstraints: [Deadline, budget, risk tolerance]",
            audience = "The executive sponsor and working team who must make the decision",
            tone = "Academic",
            format = "Markdown",
            length = "Long",
            constraints = "Use only the supplied evidence; clearly mark outside knowledge or assumptions. Cite sources inline. Distinguish correlation from causation. Do not hide uncertainty behind confident language.",
            examples = "Each key finding should include: finding, evidence, confidence level, implications and what would change the conclusion.",
            reasoning = "Frame the question, map the evidence, weigh quality and bias, form provisional findings, then actively look for disconfirming evidence before recommending.",
            quality = "The sponsor can make the decision without rereading the raw sources. Every recommendation traces back to evidence, and the strongest counterargument is addressed honestly.",
            variables = """
                {{decision}} = the decision this dossier must inform
                {{research_question}} = the primary question
                {{scope}} = geography, time period and segment
                {{source_set}} = the list of sources or data files provided
                {{risk_tolerance}} = low / medium / high
                {{deadline}} = when the decision must be made
            """.trimIndent(),
            edgeCases = """
                - Evidence is thin or conflicting: say so explicitly and lower confidence rather than forcing a conclusion.
                - A source is outdated or biased: flag it and explain how it affects the finding.
                - The question is too broad: narrow it in one sentence and list what is out of scope.
                - Stakeholders disagree on the goal: present the trade-off rather than picking silently.
                - Key data is missing: propose the cheapest way to get it and how it would change the recommendation.
            """.trimIndent(),
            workflow = """
                1. Restate the decision and research question; define what a good answer must do.
                2. Inventory the supplied evidence and rate each source for relevance, recency and reliability.
                3. Synthesise evidence into themes; note agreements, conflicts and gaps.
                4. Develop 3–5 key findings with confidence levels and implications.
                5. Build 2–3 plausible scenarios and identify leading indicators for each.
                6. Steelman the strongest counterargument to your emerging recommendation.
                7. Make a recommendation with conditions, risks and a 30/60/90-day action plan.
                8. List open questions and the cheapest next evidence to collect.
            """.trimIndent(),
            outputContract = """
                Return a Markdown dossier with:
                1. Executive summary (decision, recommendation, confidence)
                2. Scope, method and evidence quality
                3. Key findings table (finding, evidence, confidence, implication)
                4. Analysis by theme, including conflicts and gaps
                5. Scenarios and leading indicators
                6. Counterarguments and what would change our mind
                7. Recommendation with conditions
                8. 30/60/90-day action plan
                9. Open questions and next evidence
                Include a source list with labels used in inline citations.
            """.trimIndent(),
            tags = listOf("research", "strategy", "dossier", "decision"),
        ),
        PromptTemplate(
            id = "complex-campaign-system",
            title = "Multi-Channel Campaign System",
            description = "A connected campaign architecture: positioning, channel plan, content matrix, budget and test roadmap.",
            category = "Marketing",
            symbol = "✺",
            level = PromptLevel.COMPLEX,
            role = "a growth marketing director who designs integrated campaigns from positioning through measurement",
            goal = "Design a multi-channel campaign system for the launch or growth goal below. Build one core narrative, then adapt it across channels with a content matrix, budget allocation, measurement framework and a test-and-learn roadmap.",
            context = "Offer / product: [What we are promoting]\nCampaign goal: [Conversions, signups, revenue, awareness]\nBudget: [Total and currency]\nTimeframe: [Start and end dates]\nChannels available: [Paid, organic, email, partnerships, etc.]\nAudience insight: [What we know about them]\nBrand constraints: [Tone, legal, claims]",
            audience = "The target buyer plus the marketing team and channel owners executing the campaign",
            tone = "Persuasive",
            format = "Markdown",
            length = "Long",
            constraints = "Every channel must have a distinct job in the funnel, not the same message repeated. Keep total budget within the stated amount. Distinguish proven tactics from experiments. Do not invent performance benchmarks; use placeholders and label assumptions.",
            examples = "A content matrix row includes: funnel stage, audience mindset, core message, channel, asset format, CTA and success metric. A test card includes: hypothesis, variable, primary metric, sample needed and decision rule.",
            reasoning = "Start from the single most important audience belief that must shift. Choose the minimum channel mix that can move it. Allocate budget to the highest-confidence path first, with a protected experiment budget.",
            quality = "A channel owner can execute their part next week. The narrative is consistent across channels while each asset fits its channel. Every metric ties back to the campaign goal.",
            variables = """
                {{offer}} = product or offer being promoted
                {{campaign_goal}} = primary conversion or revenue goal
                {{budget_total}} = total campaign budget with currency
                {{start_date}} / {{end_date}} = campaign window
                {{primary_audience}} = the buyer persona
                {{core_insight}} = the key audience insight or tension
                {{brand_guardrails}} = tone, legal and claims constraints
            """.trimIndent(),
            edgeCases = """
                - Budget is cut by 40%: which channels and assets are protected first.
                - Cost per acquisition is 2x target after week 1: diagnose and reallocate.
                - A channel underperforms or is unavailable: backup channel and creative repurposing plan.
                - A competitor reacts with a counter-offer: messaging response and whether to respond at all.
                - Compliance rejects a claim: pre-approved alternative language.
            """.trimIndent(),
            workflow = """
                1. Clarify the campaign goal, primary audience and the one belief or behaviour to change.
                2. Write the core narrative: big idea, value proposition, proof points and objection handling.
                3. Map the funnel from first touch to conversion and assign each channel a distinct job.
                4. Build the content matrix: asset, channel, funnel stage, owner role, format and CTA.
                5. Propose a budget allocation with a protected experiment budget (around 15–20%).
                6. Define the measurement framework: north-star metric, channel KPIs, leading indicators and review cadence.
                7. Write the test roadmap: 5–8 prioritized experiments with hypotheses and decision rules.
                8. Add a week-by-week execution calendar and the top risks with mitigations.
            """.trimIndent(),
            outputContract = """
                Return a Markdown campaign system with:
                1. Campaign thesis (goal, audience, core insight, big idea)
                2. Funnel and channel roles
                3. Core narrative and message house
                4. Content matrix table
                5. Budget allocation table with assumptions
                6. Measurement dashboard
                7. Test-and-learn roadmap
                8. Week-by-week calendar
                9. Risks and contingency triggers
                Keep every asset tied to a funnel stage and a metric.
            """.trimIndent(),
            tags = listOf("campaign", "growth", "marketing", "strategy"),
        ),
        PromptTemplate(
            id = "complex-curriculum-system",
            title = "Curriculum & Assessment System",
            description = "An outcomes-first curriculum with assessments, rubrics, pacing and differentiation.",
            category = "Learning",
            symbol = "✜",
            level = PromptLevel.COMPLEX,
            role = "a director of learning design who builds aligned curricula, assessments and teacher supports",
            goal = "Design a complete curriculum and assessment system for the course below. Align every learning outcome, activity and assessment, then add pacing, rubrics, differentiation and a plan for using the data to improve teaching.",
            context = "Course: [Subject and level]\nLearners: [Age, prior knowledge, context]\nDuration: [Weeks and contact hours]\nDelivery: [In-person / online / blended]\nRequired standards or outcomes: [Optional]\nResources available: [Optional]",
            audience = "Teachers or facilitators delivering the course, plus the learners",
            tone = "Encouraging",
            format = "Markdown",
            length = "Long",
            constraints = "Use backward design: outcomes first, then assessment, then activities. Every assessment must map to at least one outcome. Keep workload realistic for the contact hours. Do not rely on high-cost tools.",
            examples = "A rubric row includes: criterion, level descriptors for 4 performance levels and a weight. A lesson row includes: outcome, hook, practice, check for understanding and differentiation note.",
            reasoning = "Define what learners must be able to do, then what evidence would prove it, then design the smallest set of learning experiences that gets them there.",
            quality = "A teacher could pick this up and teach it next week. Outcomes are measurable, assessments are fair and aligned, and the data plan actually helps a busy teacher adjust instruction.",
            variables = """
                {{course_title}} = name of the course or module
                {{learner_profile}} = age, prior knowledge and context
                {{duration_weeks}} = number of weeks
                {{contact_hours}} = total teaching hours
                {{delivery_mode}} = in-person / online / blended
                {{required_outcomes}} = standards or outcomes to meet
                {{available_resources}} = tools, texts, equipment
            """.trimIndent(),
            edgeCases = """
                - Learners arrive with widely mixed prior knowledge: a quick diagnostic and tiered tasks.
                - A learner misses a week: catch-up pathway that does not require repeating everything.
                - Online access is unreliable: offline-friendly alternatives for key activities.
                - AI tools are available: where they are allowed, how they are disclosed and how work is verified.
                - Pacing slips: which outcomes are essential vs. nice-to-have.
            """.trimIndent(),
            workflow = """
                1. Define 5–7 measurable course outcomes and the evidence that would prove each one.
                2. Build the summative assessment first, then design a rubric with 4 performance levels.
                3. Sequence the weeks so each outcome has teach → practise → feedback → assess.
                4. Write the week-by-week plan: outcomes, key concepts, activities, formative checks and time estimates.
                5. Add a learner-facing assessment guide with examples of strong work.
                6. Build a differentiation plan: support for struggling learners, extension for advanced learners and accessibility notes.
                7. Define the data plan: what to collect, when to review it and what changes based on results.
                8. Finish with a teacher onboarding checklist for week 1.
            """.trimIndent(),
            outputContract = """
                Return a Markdown curriculum system with:
                1. Course snapshot and learning outcomes
                2. Outcome → assessment alignment map
                3. Summative assessment and rubric
                4. Week-by-week plan
                5. Formative checks and feedback loops
                6. Differentiation and accessibility plan
                7. Learner assessment guide
                8. Data-informed teaching plan
                9. Week-1 teacher checklist
                Use tables for alignment maps, rubrics and weekly plans.
            """.trimIndent(),
            tags = listOf("curriculum", "assessment", "rubric", "teaching"),
        ),

        // ───────────────────────── VISUAL ─────────────────────────
        PromptTemplate(
            id = "image-product-hero",
            title = "Product Hero Frame",
            description = "A clean, editorial product shot with controlled light and room for a headline.",
            category = "Visual",
            symbol = "▣",
            level = PromptLevel.INTERMEDIATE,
            mode = PromptMode.IMAGE,
            target = AiTarget.MIDJOURNEY,
            goal = "A single product hero frame: one [product] on a [surface], framed with generous negative space on the left for a headline.",
            context = "Studio setting with one practical detail that hints at how the product is used.",
            tone = "Studio product",
            format = "4:5 portrait",
            length = "Detailed",
            constraints = "No text in the image. No extra products. No reflections of the photographer. Keep the brand colour accurate.",
            tags = listOf("product", "hero", "ecommerce", "photo"),
        ),
        PromptTemplate(
            id = "image-editorial-portrait",
            title = "Editorial Portrait",
            description = "A magazine-grade portrait with honest light and a specific point of view.",
            category = "Visual",
            symbol = "◐",
            level = PromptLevel.SIMPLE,
            mode = PromptMode.IMAGE,
            target = AiTarget.DALL_E,
            goal = "An editorial portrait of [person] in [setting], caught mid-thought rather than posing for the camera.",
            context = "Late afternoon window light, a lived-in room, one prop that says something about the person.",
            tone = "Editorial",
            format = "4:5 portrait",
            length = "Detailed",
            constraints = "Natural skin texture. No beauty retouching. No text, logos or watermarks.",
            tags = listOf("portrait", "editorial", "photography"),
        ),
        PromptTemplate(
            id = "image-brand-illustration",
            title = "Brand Illustration",
            description = "A flat, ownable illustration for a landing page or deck, in a limited palette.",
            category = "Visual",
            symbol = "✦",
            level = PromptLevel.ADVANCED,
            mode = PromptMode.IMAGE,
            target = AiTarget.MIDJOURNEY,
            goal = "A flat vector illustration that explains [concept] as one clear visual metaphor, built from three or four bold shapes.",
            context = "Used at the top of a landing page. Palette: [three colours]. The subject should read at thumbnail size.",
            tone = "Illustration",
            format = "16:9 landscape",
            length = "Minimal",
            constraints = "No gradients, no 3D, no text, no faces with detailed features. Keep shapes editable-looking.",
            examples = "Think a single object with one exaggerated proportion, not a scene with many characters.",
            tags = listOf("illustration", "brand", "vector", "landing page"),
        ),
        PromptTemplate(
            id = "video-launch-teaser",
            title = "15-Second Launch Teaser",
            description = "A six-shot teaser with a clear turn, cut to a single idea.",
            category = "Video",
            symbol = "▶",
            level = PromptLevel.INTERMEDIATE,
            mode = PromptMode.VIDEO,
            target = AiTarget.SORA,
            goal = "A 15-second teaser for [product]: start on the problem, turn on the reveal, end on the product in use.",
            context = "Real location, available light, one person using the product.",
            audience = "People who have never heard of the product",
            tone = "Cinematic",
            format = "6-shot sequence",
            length = "15s",
            constraints = "No on-screen text, no voice-over, no logo animation. Keep one visual idea.",
            tags = listOf("video", "launch", "teaser", "social"),
        ),
        PromptTemplate(
            id = "video-product-loop",
            title = "Product Loop",
            description = "A seamless three-shot loop for a product page or a quiet ad.",
            category = "Video",
            symbol = "◎",
            level = PromptLevel.ADVANCED,
            mode = PromptMode.VIDEO,
            target = AiTarget.VEO,
            goal = "A seamless loop of [product] being used: detail, hand, complete object, then back to the detail.",
            context = "A calm tabletop set, one soft key light, no props except the product.",
            tone = "Studio product",
            format = "3-shot sequence",
            length = "10s",
            constraints = "Camera moves must loop cleanly. No text, no hands with visible faces, no reflections of the crew.",
            examples = "A watch: macro on the crown, wrist turn, full watch on the table, back to the crown.",
            tags = listOf("video", "product", "loop", "advertising"),
        ),
    )

    fun featured(): List<PromptTemplate> = listOf(
        all.first { it.id == "complex-app-spec" },
        all.first { it.id == "inter-blog-outline" },
        all.first { it.id == "image-product-hero" },
        all.first { it.id == "simple-explain" },
        all.first { it.id == "video-launch-teaser" },
        all.first { it.id == "complex-research-dossier" },
    )

    val categories: List<String> = all.map { it.category }.distinct()
}
