package com.lamansami7.fidelna.data

import com.lamansami7.fidelna.domain.Conversation
import com.lamansami7.fidelna.domain.ConversationPractice
import com.lamansami7.fidelna.domain.ConversationTurn
import com.lamansami7.fidelna.domain.CurriculumLevel
import com.lamansami7.fidelna.domain.QuizQuestion
import com.lamansami7.fidelna.domain.ReviewStatus

/**
 * Short, deliberately conservative conversations built from standard beginner patterns.
 * They are NOT labelled Eritrean or Tigray and are pending native review. Speaker audio is
 * absent until a verified recording is attached.
 */
object ConversationContent {

    private fun turn(
        speaker: String,
        role: String,
        tigrinya: String,
        transliteration: String,
        english: String,
    ) = ConversationTurn(
        speaker = speaker,
        role = role,
        tigrinya = tigrinya,
        transliteration = transliteration,
        english = english,
        reviewStatus = ReviewStatus.PENDING_NATIVE_REVIEW,
    )

    private fun q(
        id: String,
        prompt: String,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
    ) = QuizQuestion(id, prompt, null, options, correctIndex, explanation)

    val conversations: List<Conversation> = listOf(
        Conversation(
            id = "conversation_first_meeting",
            title = "First meeting",
            setting = "Two people meet and exchange names.",
            level = CurriculumLevel.ONE,
            description = "A short greeting exchange. Notice the masculine forms used for Samson.",
            turns = listOf(
                turn("A", "Visitor", "ሰላም! ከመይ ኣለኻ?", "selam! kemey aleka?", "Hello! How are you? (to a man)"),
                turn("B", "Samson", "ደሓን እየ። ኣመሰግናለይ።", "dehan iye. ameseginaley.", "I am well. Thank you."),
                turn("A", "Visitor", "ስምካ እንታይ እዩ?", "simka entay iyu?", "What is your name? (to a man)"),
                turn("B", "Samson", "ስመይ ሳምሶን እዩ።", "simey Samson iyu.", "My name is Samson."),
                turn("A", "Visitor", "ጽቡቕ! ስመይ ሰላማዊት እየ።", "tsibuq! simey Selamawit iye.", "Nice! My name is Selamawit."),
            ),
            questions = listOf(
                q("conv_meet_q1", "What does the first speaker ask?", listOf("Where are you going?", "How are you?", "How much is it?", "What is this?"), 1, "ከመይ ኣለኻ? asks how a man is doing."),
                q("conv_meet_q2", "What is the second speaker's name?", listOf("Selamawit", "Samson", "Samri", "Saba"), 1, "ስመይ ሳምሶን እዩ = My name is Samson."),
                q("conv_meet_q3", "Which phrase means “thank you”?", listOf("ሰላም", "ደሓን እየ", "ኣመሰግናለይ", "ጽቡቕ"), 2, "ኣመሰግናለይ (ameseginaley) means thank you."),
            ),
            practice = ConversationPractice(
                prompt = "The visitor asks: ስምካ እንታይ እዩ? Choose the natural reply.",
                options = listOf("ስመይ ሳምሶን እዩ።", "ክንደይ እዩ?", "ናብ ዕዳጋ ከደ።", "ማይ በጃኻ።"),
                correctIndex = 0,
                explanation = "ስመይ … እዩ means “My name is …”. Use it to answer the name question.",
                replyText = "ስመይ ሳምሶን እዩ።",
            ),
        ),
        Conversation(
            id = "conversation_family_home",
            title = "At home",
            setting = "A friend asks about the family.",
            level = CurriculumLevel.TWO,
            description = "Practise family words, ኣሎ/ኣላ and the masculine possessive suffix -ኻ.",
            turns = listOf(
                turn("A", "Friend", "ኣደኻ ኣበይ ኣላ?", "adeka abey ala?", "Where is your mother? (to a man)"),
                turn("B", "Host", "ኣደይ ኣብ ቤት ኣላ።", "adey ab bet ala.", "My mother is at home."),
                turn("A", "Friend", "ኣቦኻ ኣብ ቤት ኣሎ?", "aboka ab bet alo?", "Is your father at home? (to a man)"),
                turn("B", "Host", "እወ፣ ኣቦይ ኣብ ቤት ኣሎ።", "ewe, aboy ab bet alo.", "Yes, my father is at home."),
                turn("A", "Friend", "ሓውኻ ተምሃራይ እዩ?", "hawka temharay iyu?", "Is your brother a student? (to a man)"),
                turn("B", "Host", "እወ፣ ተምሃራይ እዩ።", "ewe, temharay iyu.", "Yes, he is a student."),
            ),
            questions = listOf(
                q("conv_home_q1", "Where is the host's mother?", listOf("At the market", "At home", "At school", "At the café"), 1, "ኣብ ቤት ኣላ = she is at home."),
                q("conv_home_q2", "Who is a student?", listOf("The mother", "The father", "The brother", "The friend"), 2, "ሓውኻ ተምሃራይ እዩ = your brother is a student."),
                q("conv_home_q3", "Which word means “mother”?", listOf("ኣቦ", "ኣደ", "ሓው", "ሓብቲ"), 1, "ኣደ (ade) means mother."),
            ),
            practice = ConversationPractice(
                prompt = "Your friend asks: ኣቦኻ ኣብ ቤት ኣሎ? Choose a natural reply.",
                options = listOf("እወ፣ ኣቦይ ኣብ ቤት ኣሎ።", "ሰላም ከመይ ኣለኻ?", "ሓሙሽተ ብር እዩ።", "እዚ መጽሓፍ እዩ።"),
                correctIndex = 0,
                explanation = "Yes + my father + at home + is = እወ፣ ኣቦይ ኣብ ቤት ኣሎ።",
                replyText = "እወ፣ ኣቦይ ኣብ ቤት ኣሎ።",
            ),
        ),
        Conversation(
            id = "conversation_market",
            title = "At the market",
            setting = "Asking what something is and how much it costs.",
            level = CurriculumLevel.TWO,
            description = "A simple buying exchange with food vocabulary and numbers.",
            turns = listOf(
                turn("A", "Buyer", "ሰላም። እዚ እንታይ እዩ?", "selam. izi entay iyu?", "Hello. What is this?"),
                turn("B", "Seller", "እዚ እንጀራ እዩ።", "izi injera iyu.", "This is injera."),
                turn("A", "Buyer", "ክንደይ እዩ?", "kindey iyu?", "How much is it?"),
                turn("B", "Seller", "ሓሙሽተ ብር እዩ።", "hamushte birr iyu.", "It is five birr."),
                turn("A", "Buyer", "ጽቡቕ። ኣመሰግናለይ።", "tsibuq. ameseginaley.", "Good. Thank you."),
            ),
            questions = listOf(
                q("conv_market_q1", "What is being sold?", listOf("Coffee", "Injera", "A book", "Water"), 1, "The seller says እዚ እንጀራ እዩ — this is injera."),
                q("conv_market_q2", "How much does it cost?", listOf("Two birr", "Three birr", "Five birr", "Ten birr"), 2, "ሓሙሽተ ብር = five birr."),
                q("conv_market_q3", "Which question asks the price?", listOf("እንታይ እዩ?", "ክንደይ እዩ?", "ኣበይ ኣሎ?", "መን እዩ?"), 1, "ክንደይ እዩ? asks how much."),
            ),
            practice = ConversationPractice(
                prompt = "You want to know the price. What do you ask?",
                options = listOf("ክንደይ እዩ?", "ስምካ እንታይ እዩ?", "ናበይ ትኸይድ?", "ከመይ ኣለኻ?"),
                correctIndex = 0,
                explanation = "ክንደይ እዩ? is the standard beginner question for a price.",
                replyText = "ክንደይ እዩ?",
            ),
        ),
        Conversation(
            id = "conversation_cafe",
            title = "Coffee and water",
            setting = "Ordering at a small café.",
            level = CurriculumLevel.TWO,
            description = "Practise desire, polite requests and simple service language.",
            turns = listOf(
                turn("A", "Server", "ሰላም። ቡን ትደሊ?", "selam. bun tideli?", "Hello. Do you want coffee? (to a man)"),
                turn("B", "Guest", "እወ፣ ቡን እደሊ።", "ewe, bun ideli.", "Yes, I want coffee."),
                turn("B", "Guest", "ማይ በጃኻ።", "may bejaka.", "Water, please. (to a man)"),
                turn("A", "Server", "ጽቡቕ።", "tsibuq.", "Good."),
                turn("B", "Guest", "ኣመሰግናለይ።", "ameseginaley.", "Thank you."),
            ),
            questions = listOf(
                q("conv_cafe_q1", "What does the server ask?", listOf("Do you want coffee?", "Where is the market?", "What is your name?", "How much is it?"), 0, "ቡን ትደሊ? = Do you want coffee? (to a man)"),
                q("conv_cafe_q2", "What does the guest order?", listOf("Tea and bread", "Coffee and water", "Injera and shiro", "Milk and honey"), 1, "The guest asks for ቡን (coffee) and ማይ (water)."),
                q("conv_cafe_q3", "Which word means water?", listOf("ቡን", "ማይ", "ሻሂ", "ጸባ"), 1, "ማይ (may) means water."),
            ),
            practice = ConversationPractice(
                prompt = "The server asks: ቡን ትደሊ? Choose your reply.",
                options = listOf("እወ፣ ቡን እደሊ።", "ኣብ ቤት ኣላ።", "ሓሙሽተ ብር።", "እዚ መጽሓፍ እዩ።"),
                correctIndex = 0,
                explanation = "Accept with እወ and use እደሊ for “I want”.",
                replyText = "እወ፣ ቡን እደሊ።",
            ),
        ),
        Conversation(
            id = "conversation_school",
            title = "On the way to school",
            setting = "Two people meet in the morning.",
            level = CurriculumLevel.THREE,
            description = "Practise destination, occupation and the student/teacher pair.",
            turns = listOf(
                turn("A", "Neighbour", "ሰላም። ናበይ ትኸይድ?", "selam. nabey tikheyid?", "Hello. Where are you going? (to a man)"),
                turn("B", "Student", "ናብ ቤት ትምህርቲ እኸይድ።", "nab bet timhirti ekheyid.", "I am going to school."),
                turn("A", "Neighbour", "ተምሃራይ ኢኻ?", "temharay ikha?", "Are you a student? (to a man)"),
                turn("B", "Student", "እወ፣ ተምሃራይ እየ።", "ewe, temharay iye.", "Yes, I am a student."),
                turn("A", "Neighbour", "ጽቡቕ! ደሓን ኩን።", "tsibuq! dehan kun.", "Good! Goodbye. (to a man)"),
            ),
            questions = listOf(
                q("conv_school_q1", "Where is the student going?", listOf("Home", "The market", "School", "The café"), 2, "ናብ ቤት ትምህርቲ = to school."),
                q("conv_school_q2", "What is the student's role?", listOf("Teacher", "Student", "Seller", "Visitor"), 1, "ተምሃራይ = student."),
                q("conv_school_q3", "Which phrase means goodbye to a man?", listOf("ሰላም", "ደሓን ኩን", "ኣመሰግናለይ", "ክንደይ እዩ?"), 1, "ደሓን ኩን = stay well / goodbye to a man."),
            ),
            practice = ConversationPractice(
                prompt = "Someone asks: ናበይ ትኸይድ? Choose the answer that says “I am going to school”.",
                options = listOf("ናብ ቤት ትምህርቲ እኸይድ።", "ኣብ ቤት ኣላ።", "ቡን እደሊ።", "ክንደይ እዩ?"),
                correctIndex = 0,
                explanation = "ናብ (to) + ቤት ትምህርቲ (school) + እኸይድ (I go/am going).",
                replyText = "ናብ ቤት ትምህርት እኸይድ።",
            ),
        ),
    )

    val byId: Map<String, Conversation> = conversations.associateBy { it.id }

    fun conversation(id: String?): Conversation? = byId[id]

    fun nextConversation(completed: Set<String>): Conversation? =
        conversations.firstOrNull { it.id !in completed }
}
