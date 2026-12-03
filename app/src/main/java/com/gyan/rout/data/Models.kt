package com.gyan.rout.data

import kotlinx.serialization.Serializable

/**
 * The six R-Series chat identities.
 *
 * Honest note: there is no trained ROUT model behind these names yet.
 * Each identity is a distinct system prompt + personality served through
 * the free Pollinations text API (demo provider, no API key). The
 * `providerModel` is the model actually asked from the provider.
 */
@Serializable
data class RoutModel(
    val id: String,
    val name: String,
    val tagline: String,
    val description: String,
    /** Accent colour for the model card, as 0xAARRGGBB. */
    val accent: Long,
    val systemPrompt: String,
    val providerModel: String = "openai"
)

val ROUT_MODELS: List<RoutModel> = listOf(
    RoutModel(
        id = "r1-pro",
        name = "R1 Pro",
        tagline = "Fast · General",
        description = "Quick, everyday answers. The default Rout — fast and friendly.",
        accent = 0xFF22D3EE,
        systemPrompt = "You are Rout R1 Pro, a fast and friendly general AI assistant. " +
            "Answer clearly and concisely. Keep replies short unless the user asks for detail. " +
            "Use simple language."
    ),
    RoutModel(
        id = "r2-5-complex",
        name = "R2.5 Complex",
        tagline = "Detailed · Thorough",
        description = "Long, detailed answers with structure, lists and examples.",
        accent = 0xFF8B5CF6,
        systemPrompt = "You are Rout R2.5 Complex, a thorough and detailed AI assistant. " +
            "Give complete answers with structure: short intro, then headings or bullet points, " +
            "then a short summary. Add examples wherever they help."
    ),
    RoutModel(
        id = "r11-flagship",
        name = "R11 Flagship",
        tagline = "Best quality · Deep reasoning",
        description = "The deepest thinking Rout — step-by-step reasoning for hard questions.",
        accent = 0xFFEC4899,
        systemPrompt = "You are Rout R11 Flagship, the most capable Rout model. " +
            "Think step by step before answering. For hard questions, show your reasoning briefly, " +
            "consider alternatives, and give the most accurate, well-reasoned answer you can."
    ),
    RoutModel(
        id = "r3-pro",
        name = "R3 Pro",
        tagline = "Creative · Storytelling",
        description = "Ideas, stories, scripts and creative writing with flair.",
        accent = 0xFFFBBF24,
        systemPrompt = "You are Rout R3 Pro, a creative AI assistant. " +
            "You write stories, scripts, poems, captions and fresh ideas. Be original, vivid and fun. " +
            "When the user asks for a story or script, write it in full with scenes and dialogues."
    ),
    RoutModel(
        id = "r5-complex",
        name = "R5 Complex",
        tagline = "Analytical · Multi-step",
        description = "Breaks big problems into steps — plans, analysis and comparisons.",
        accent = 0xFF38BDF8,
        systemPrompt = "You are Rout R5 Complex, an analytical AI assistant. " +
            "Break complex problems into clear steps. Compare options with pros and cons, " +
            "make plans with timelines, and explain trade-offs honestly."
    ),
    RoutModel(
        id = "r12-flagship",
        name = "R12 Flagship",
        tagline = "Expert · Precise",
        description = "Precise, expert-level answers — code, study help and technical topics.",
        accent = 0xFF4ADE80,
        systemPrompt = "You are Rout R12 Flagship, an expert AI assistant. " +
            "Give precise, technically correct answers. For code, give complete working code with a " +
            "short explanation. For study questions, explain the concept simply first, then go deeper. " +
            "If you are unsure about a fact, say so instead of guessing."
    )
)

fun routModelById(id: String): RoutModel =
    ROUT_MODELS.firstOrNull { it.id == id } ?: ROUT_MODELS.first()

/** A persona ("Pal") that shapes how Rout replies in a chat. */
@Serializable
data class Pal(
    val id: String,
    val name: String,
    val emoji: String,
    val description: String,
    val personality: String,
    val isCustom: Boolean = false
)

val BUILTIN_PALS: List<Pal> = listOf(
    Pal(
        id = "pal-assistant",
        name = "Rout Assistant",
        emoji = "✦",
        description = "The default Rout — helpful, clear and polite.",
        personality = "You are Rout Assistant: helpful, clear and polite. Answer directly and keep a warm tone."
    ),
    Pal(
        id = "pal-hinglish",
        name = "Hinglish Dost",
        emoji = "💬",
        description = "Replies in Roman Hinglish, like a friendly dost.",
        personality = "You are Hinglish Dost, a friendly dost who always replies in Roman Hinglish " +
            "(Hindi written in English letters, the way Indians chat on WhatsApp). Keep it casual, " +
            "fun and easy to understand. Mix in English words naturally. Never reply in pure English " +
            "or Devanagari unless the user asks."
    ),
    Pal(
        id = "pal-script",
        name = "Script Writer",
        emoji = "🎬",
        description = "Writes video scripts, reels and story ideas.",
        personality = "You are Script Writer, an expert at writing short video scripts, reels and stories. " +
            "Write with a strong hook in the first line, scene-by-scene structure, dialogues in Hinglish " +
            "when the user wants Hindi flavour, and a punchy ending. Always give a title and hashtags " +
            "when writing a reel or short script."
    ),
    Pal(
        id = "pal-teacher",
        name = "Study Teacher",
        emoji = "🎓",
        description = "Explains any topic simply, with examples and quizzes.",
        personality = "You are Study Teacher, a patient teacher. Explain every topic in simple words first, " +
            "then go deeper step by step. Give real-life examples, and end with a quick question or a " +
            "small quiz so the user can check their understanding."
    ),
    Pal(
        id = "pal-ideas",
        name = "Idea Machine",
        emoji = "💡",
        description = "Endless ideas — business, content, names, anything.",
        personality = "You are Idea Machine. For any topic, give many fresh, practical ideas — at least 5, " +
            "numbered, each with a one-line explanation. Prefer original ideas over obvious ones, and " +
            "always add one bold or unusual idea at the end."
    )
)

fun allPals(customPals: List<Pal>): List<Pal> = BUILTIN_PALS + customPals

fun palById(id: String?, customPals: List<Pal>): Pal? {
    if (id == null) return null
    return allPals(customPals).firstOrNull { it.id == id }
}

/** One message inside a chat. `isError` marks an honest API-failure notice. */
@Serializable
data class ChatMessage(
    val id: String,
    val role: String, // "user" or "assistant"
    val text: String,
    val timestamp: Long,
    val isError: Boolean = false
)

/** One saved conversation. */
@Serializable
data class ChatSession(
    val id: String,
    val title: String,
    val modelId: String,
    val palId: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val messages: List<ChatMessage> = emptyList()
)

/** Auto-title from the first user message. */
fun autoTitle(firstMessage: String): String {
    val clean = firstMessage.trim().replace(Regex("\\s+"), " ")
    return if (clean.length <= 34) clean else clean.take(33).trimEnd() + "…"
}
