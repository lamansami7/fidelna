package com.lamansami7.fidelna.data

import com.lamansami7.fidelna.domain.CurriculumLesson
import com.lamansami7.fidelna.domain.CurriculumLevel
import com.lamansami7.fidelna.domain.LessonExample
import com.lamansami7.fidelna.domain.LessonSection
import com.lamansami7.fidelna.domain.PracticeTask
import com.lamansami7.fidelna.domain.QuizQuestion
import com.lamansami7.fidelna.domain.ReviewStatus

/**
 * A deliberately small, structured curriculum. Every lesson is marked PENDING_NATIVE_REVIEW
 * because no qualified Tigrinya reviewer was available in this environment. Grammar points are
 * limited to forms documented in standard references and existing app content; nothing is
 * labelled Eritrean or Tigray unless that label has been verified.
 */
object CurriculumContent {

    private fun q(
        id: String,
        prompt: String,
        tigrinya: String?,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
    ) = QuizQuestion(id, prompt, tigrinya, options, correctIndex, explanation)

    val lessons: List<CurriculumLesson> = listOf(
        CurriculumLesson(
            id = "curriculum_l1_fidel",
            level = CurriculumLevel.ONE,
            title = "The fidel and its seven orders",
            subtitle = "Meet the abugida that writes Tigrinya.",
            minutes = 8,
            objectives = listOf(
                "Understand that each fidel base letter represents a consonant family.",
                "Recognise the seven vowel orders and how the shape changes.",
                "Read the h and s families as a first example.",
            ),
            sections = listOf(
                LessonSection(
                    "One family, seven shapes",
                    "Tigrinya uses the Ge'ez script, called fidel. A base character represents a consonant plus a vowel. The same consonant appears in seven forms, called orders. Learn the family shape once, then learn the vowel pattern.",
                ),
                LessonSection(
                    "The vowel pattern",
                    "The seven orders are commonly introduced as ä, u, i, a, e, ə and o. The first order introduces the family; the sixth is the consonant without a full vowel.",
                ),
            ),
            examples = listOf(
                LessonExample("ሀ ሁ ሂ ሃ ሄ ህ ሆ", "hä hu hi ha he hə ho", "The h family in all seven orders"),
                LessonExample("ሰ ሱ ሲ ሳ ሴ ስ ሶ", "sä su si sa se sə so", "The s family in all seven orders"),
            ),
            practice = PracticeTask(
                prompt = "Write the seven forms of ሰ from memory, then reveal the model.",
                hint = "Start with the base shape and change the vowel mark systematically.",
                modelAnswer = "ሰ ሱ ሲ ሳ ሴ ስ ሶ",
            ),
            questions = listOf(
                q("cur_l1_q1", "How many vowel orders does each base letter have?", null, listOf("5", "6", "7", "8"), 2, "Each base letter has seven vowel orders."),
                q("cur_l1_q2", "Which is the “i” form of ሰ?", null, listOf("ሳ", "ሲ", "ሱ", "ሴ"), 1, "The third order is the “i” form: ሰ → ሲ."),
                q("cur_l1_q3", "Which consonant family is መ?", null, listOf("m", "b", "s", "t"), 0, "መ is the first order of the m family."),
            ),
            reviewPoints = listOf(
                "A fidel character already contains a vowel.",
                "The family shape stays recognisable across the seven orders.",
                "Learn one full family before collecting isolated shapes.",
            ),
            dialectNote = "The script is shared. Pronunciation and some vocabulary vary by region; this lesson is script-level content pending native audio review.",
        ),
        CurriculumLesson(
            id = "curriculum_l1_greetings",
            level = CurriculumLevel.ONE,
            title = "Your first conversation",
            subtitle = "Greet someone, ask how they are, and introduce yourself.",
            minutes = 8,
            objectives = listOf(
                "Use ሰላም as a greeting.",
                "Ask how a man or woman is doing.",
                "Reply that you are well and say thank you.",
            ),
            sections = listOf(
                LessonSection(
                    "Hello",
                    "ሰላም (selam) means peace and is the usual greeting. It works at any time of day.",
                ),
                LessonSection(
                    "How are you?",
                    "Tigrinya marks the gender of the person addressed. Use ከመይ ኣለኻ? (kemey aleka?) to a man and ከመይ ኣለኺ? (kemey aleki?) to a woman.",
                ),
            ),
            examples = listOf(
                LessonExample("ሰላም!", "selam!", "Hello!"),
                LessonExample("ከመይ ኣለኻ?", "kemey aleka?", "How are you? (to a man)"),
                LessonExample("ከመይ ኣለኺ?", "kemey aleki?", "How are you? (to a woman)"),
                LessonExample("ደሓን እየ።", "dehan iye.", "I am well."),
                LessonExample("ኣመሰግናለይ።", "ameseginaley.", "Thank you."),
            ),
            practice = PracticeTask(
                prompt = "Greet a friend, ask how they are, and reply as yourself.",
                hint = "Use the form that matches the gender of the person you are speaking to.",
                modelAnswer = "ሰላም! ከመይ ኣለኻ? — ደሓን እየ።",
            ),
            questions = listOf(
                q("cur_l1g_q1", "Which word is the everyday greeting?", null, listOf("ደሓን", "ሰላም", "ኣመሰግናለይ", "ቤት"), 1, "ሰላም (selam) means peace and is used as hello."),
                q("cur_l1g_q2", "Which reply means “I am well”?", null, listOf("ከመይ ኣለኻ?", "ደሓን እየ", "ኣመሰግናለይ", "ስመይ"), 1, "ደሓን እየ (dehan iye) means I am well."),
                q("cur_l1g_q3", "You are speaking to a woman. Which question fits?", null, listOf("ከመይ ኣለኻ?", "ከመይ ኣለኺ?", "ኣበይ ኣሎ?", "ክንደይ እዩ?"), 1, "The feminine addressed form is ከመይ ኣለኺ?."),
            ),
            reviewPoints = listOf(
                "Address forms change with gender.",
                "A simple greeting plus a name is enough to begin.",
                "Listen for the whole phrase rhythm rather than isolated words.",
            ),
            dialectNote = "Greetings are widely understood, but native audio is not yet verified for any dialect.",
        ),
        CurriculumLesson(
            id = "curriculum_l2_people",
            level = CurriculumLevel.TWO,
            title = "People and family",
            subtitle = "Talk about the people closest to you.",
            minutes = 9,
            objectives = listOf(
                "Name core family members.",
                "Use the copula forms እዩ and እያ.",
                "Build a short sentence about a family member.",
            ),
            sections = listOf(
                LessonSection(
                    "Family words",
                    "ኣደ (ade) is mother and ኣቦ (abo) is father. ሓው (haw) is brother and ሓብቲ (habti) is sister.",
                ),
                LessonSection(
                    "He is / she is",
                    "Use እዩ (iyu) for “he is” or “it is”, and እያ (iya) for “she is”. The same difference appears in a sentence such as “My brother is a student” and “My sister is a teacher”.",
                ),
            ),
            examples = listOf(
                LessonExample("ኣደ", "ade", "mother"),
                LessonExample("ኣቦ", "abo", "father"),
                LessonExample("ሓው", "haw", "brother"),
                LessonExample("ሓብቲ", "habti", "sister"),
                LessonExample("ሓው ተምሃራይ እዩ።", "haw temharay iyu.", "My brother is a student."),
                LessonExample("ሓብቲ መምህር እያ።", "habti memhir iya.", "My sister is a teacher."),
            ),
            practice = PracticeTask(
                prompt = "Introduce one family member in a complete Tigrinya sentence.",
                hint = "Use a family word + a role + እዩ/እያ.",
                modelAnswer = "ሓው ተምሃራይ እዩ።",
            ),
            questions = listOf(
                q("cur_l2p_q1", "What does ኣደ mean?", null, listOf("father", "mother", "sister", "teacher"), 1, "ኣደ (ade) means mother."),
                q("cur_l2p_q2", "Which sentence means “She is a teacher”?", null, listOf("ንሱ መምህር እዩ።", "ንሳ መምህር እያ።", "ሓው ተምሃራይ እዩ።", "ኣቦ ኣብ ቤት እዩ።"), 1, "እያ (iya) is the feminine “she is” form."),
                q("cur_l2p_q3", "Which word means brother?", null, listOf("ሓብቲ", "ሓው", "ኣቦ", "ቆልዓ"), 1, "ሓው (haw) means brother."),
            ),
            reviewPoints = listOf("Family words are useful anchors for first sentences.", "Match እዩ/እያ to the gender of the person."),
            dialectNote = "Core family words are widely shared. Regional usage is not verified here.",
        ),
        CurriculumLesson(
            id = "curriculum_l2_numbers",
            level = CurriculumLevel.TWO,
            title = "Numbers, water and coffee",
            subtitle = "Count to ten and make a simple request.",
            minutes = 9,
            objectives = listOf(
                "Recognise numbers one to ten.",
                "Use ክንደይ እዩ? to ask a price.",
                "Ask for water politely.",
            ),
            sections = listOf(
                LessonSection(
                    "Counting",
                    "The first ten numbers are ሓደ, ክልተ, ሰለስተ, ኣርባዕተ, ሓሙሽተ, ሽዱሽተ, ሸውዓተ, ሸሞንተ, ትሽዓተ and ዓሰርተ.",
                ),
                LessonSection(
                    "At a shop",
                    "ክንደይ እዩ? (kindey iyu?) means “How much is it?”. ማይ በጃኻ (may bejaka) means “Water, please” when speaking to a man.",
                ),
            ),
            examples = listOf(
                LessonExample("ሓደ · ክልተ · ሰለስተ", "hade · kilte · seleste", "one · two · three"),
                LessonExample("ሓሙሽተ ብር", "hamushte birr", "five birr"),
                LessonExample("ክንደይ እዩ?", "kindey iyu?", "How much is it?"),
                LessonExample("ማይ በጃኻ።", "may bejaka.", "Water, please. (to a man)"),
                LessonExample("ቡን እደሊ።", "bun ideli.", "I would like coffee."),
            ),
            practice = PracticeTask(
                prompt = "Ask for coffee and water in one short exchange.",
                hint = "Use እደሊ for “I would like” and በጃኻ for “please” to a man.",
                modelAnswer = "ቡን እደሊ። ማይ በጃኻ።",
            ),
            questions = listOf(
                q("cur_l2n_q1", "What is ሰለስተ?", null, listOf("two", "three", "five", "seven"), 1, "ሰለስተ is three."),
                q("cur_l2n_q2", "Which word means five?", null, listOf("ሓሙሽተ", "ሽዱሽተ", "ሸሞንተ", "ዓሰርተ"), 0, "ሓሙሽተ (hamushte) is five."),
                q("cur_l2n_q3", "How do you ask “How much is it?”", null, listOf("እዚ እንታይ እዩ?", "ክንደይ እዩ?", "ናበይ ትኸይድ?", "ስምካ እንታይ እዩ?"), 1, "ክንደይ እዩ? asks the price."),
            ),
            reviewPoints = listOf("Numbers combine with nouns for prices and quantities.", "Polite requests mark the gender of the listener."),
            dialectNote = "Currency and service vocabulary vary; review pending.",
        ),
        CurriculumLesson(
            id = "curriculum_l3_tobe",
            level = CurriculumLevel.THREE,
            title = "Pronouns and “to be”",
            subtitle = "Say who you are and who someone else is.",
            minutes = 10,
            objectives = listOf(
                "Use ኣነ, ንስኻ, ንሱ and ንሳ.",
                "Match the copula: እየ, ኢኻ, እዩ, እያ.",
                "Build a simple identity sentence.",
            ),
            sections = listOf(
                LessonSection(
                    "Pronouns",
                    "ኣነ (ane) means I, ንስኻ (neska) you to a man, ንሱ (nesu) he and ንሳ (nesa) she. Tigrinya distinguishes gender in the second and third person.",
                ),
                LessonSection(
                    "The present copula",
                    "The copula changes with the subject: እየ (I am), ኢኻ (you are, to a man), እዩ (he/it is), እያ (she is). The order is subject then complement then copula.",
                ),
            ),
            examples = listOf(
                LessonExample("ኣነ ተምሃራይ እየ።", "ane temharay iye.", "I am a student."),
                LessonExample("ንስኻ መምህር ኢኻ።", "neska memhir ikha.", "You are a teacher. (to a man)"),
                LessonExample("ንሱ ተምሃራይ እዩ።", "nesu temharay iyu.", "He is a student."),
                LessonExample("ንሳ መምህር እያ።", "nesa memhir iya.", "She is a teacher."),
            ),
            practice = PracticeTask(
                prompt = "Write “I am a student” and “She is a teacher”.",
                hint = "The complement comes before the final copula.",
                modelAnswer = "ኣነ ተምሃራይ እየ። ንሳ መምህር እያ።",
            ),
            questions = listOf(
                q("cur_l3t_q1", "Which copula completes “ኣነ ተምሃራይ ___”?", null, listOf("ኢኻ", "እዩ", "እየ", "እያ"), 2, "First person uses እየ."),
                q("cur_l3t_q2", "Which pronoun means “she”?", null, listOf("ንሱ", "ንሳ", "ንስኻ", "ኣነ"), 1, "ንሳ (nesa) means she."),
                q("cur_l3t_q3", "Which copula agrees with ንስኻ (you, man)?", null, listOf("ኢኻ", "እያ", "እየ", "እዮም"), 0, "Masculine singular “you are” is ኢኻ."),
            ),
            reviewPoints = listOf("Pronoun gender must match the person.", "Tigrinya places the copula at the end."),
            dialectNote = "Copula forms are standard grammar, but pronunciation and some usage need native review.",
        ),
        CurriculumLesson(
            id = "curriculum_l3_possession",
            level = CurriculumLevel.THREE,
            title = "Possession: my, your, heart, house",
            subtitle = "Attach possession directly to a noun.",
            minutes = 10,
            objectives = listOf(
                "Recognise possessive suffixes.",
                "Use ገዛይ and ገዛኺ.",
                "Read ልበይ and ልብኻ in context.",
            ),
            sections = listOf(
                LessonSection(
                    "Suffixes, not separate words",
                    "Tigrinya usually expresses possession with a suffix on the noun: ገዛ (house) becomes ገዛይ (my house). The suffix changes with the possessor.",
                ),
                LessonSection(
                    "Examples from standard descriptions",
                    "Reference descriptions give ገዛይ (my house), ገዛኺ (your house, to a woman), ልበይ (my heart) and ልብኻ (your heart, to a man).",
                ),
            ),
            examples = listOf(
                LessonExample("ገዛ", "geza", "house"),
                LessonExample("ገዛይ", "gezay", "my house"),
                LessonExample("ገዛኺ", "gezakhi", "your house (to a woman)"),
                LessonExample("ልቢ", "libi", "heart"),
                LessonExample("ልበይ", "libey", "my heart"),
                LessonExample("ልብኻ", "libkha", "your heart (to a man)"),
            ),
            practice = PracticeTask(
                prompt = "Write “my house” and “your heart” to a man.",
                hint = "The possessive is a suffix; do not add a separate “my” word.",
                modelAnswer = "ገዛይ · ልብኻ",
            ),
            questions = listOf(
                q("cur_l3s_q1", "What does ገዛይ mean?", null, listOf("my house", "your house", "the house", "at home"), 0, "ገዛ + ይ expresses “my house”."),
                q("cur_l3s_q2", "Which form means “your house” to a woman?", null, listOf("ገዛይ", "ገዛኺ", "ገዛ", "ልበይ"), 1, "The documented feminine possessive form is ገዛኺ."),
                q("cur_l3s_q3", "What does ልበይ mean?", null, listOf("my heart", "my house", "your heart", "heart"), 0, "ልቢ (heart) + ይ gives ልበይ (my heart)."),
            ),
            reviewPoints = listOf("Possession is usually suffixal.", "Gender of the possessor affects the suffix."),
            dialectNote = "Suffix forms vary in everyday speech; these documented examples are pending native review.",
        ),
        CurriculumLesson(
            id = "curriculum_l4_negation",
            level = CurriculumLevel.FOUR,
            title = "Saying no: negation",
            subtitle = "Use the ay-…-n pattern with care.",
            minutes = 11,
            objectives = listOf(
                "Recognise the negative circumfix ኣይ- … -ን.",
                "Understand ኣይኰነን and ኣይፈለጠን.",
                "Avoid translating English negation word-for-word.",
            ),
            sections = listOf(
                LessonSection(
                    "The pattern",
                    "In independent clauses, Tigrinya negates with the prefix ኣይ- (ay-) and a final -ን (-n). The verb sits inside this frame; English “not” is not a separate word in the same position.",
                ),
                LessonSection(
                    "Documented examples",
                    "Standard grammar descriptions give ኣይፈለጠን (he did not know) and ኣይኰነን (he/it is not). Treat these as patterns, not as a licence to negate every verb by guesswork.",
                ),
            ),
            examples = listOf(
                LessonExample("ኣይፈለጠን።", "ayfelet'en.", "He did not know."),
                LessonExample("ኣይኰነን።", "aykwenen.", "He/it is not."),
                LessonExample("እወ · ኣይ", "ewe · ay", "yes · no (short answer)"),
            ),
            practice = PracticeTask(
                prompt = "Mark the two parts of the negative frame in ኣይፈለጠን.",
                hint = "Look for the prefix at the start and the suffix at the end.",
                modelAnswer = "Prefix ኣይ- + verb ፈለጠ + suffix -ን",
            ),
            questions = listOf(
                q("cur_l4n_q1", "Which pair marks negation in an independent clause?", null, listOf("ኣይ- … -ን", "ኢ- … -ካ", "ይ- … -ዎ", "ተ- … -ኣ"), 0, "The circumfix is ኣይ- … -ን."),
                q("cur_l4n_q2", "What does ኣይኰነን mean?", null, listOf("he is", "he is not", "he went", "he knows"), 1, "ኣይኰነን means he/it is not."),
                q("cur_l4n_q3", "What does ኣይፈለጠን mean?", null, listOf("he knew", "he did not know", "he will know", "he is known"), 1, "The documented meaning is “he did not know”."),
            ),
            reviewPoints = listOf("Negation frames the verb.", "Do not invent a negative form without checking the verb pattern."),
            dialectNote = "Grammar is standard, but forms must be checked with speakers before production approval.",
        ),
        CurriculumLesson(
            id = "curriculum_l4_adjectives",
            level = CurriculumLevel.FOUR,
            title = "Adjectives that agree",
            subtitle = "Good, better descriptions, and gender agreement.",
            minutes = 10,
            objectives = listOf(
                "Recognise masculine, feminine and plural adjective forms.",
                "Place a descriptive modifier before a noun.",
                "Use ጽቡቕ, ጽብቕቲ and ጽቡቓት.",
            ),
            sections = listOf(
                LessonSection(
                    "Agreement",
                    "Tigrinya adjectives often agree with the noun in gender and number. A standard example is ጽቡቕ (good, masculine singular), ጽብቕቲ (good, feminine singular) and ጽቡቓት (good, plural).",
                ),
                LessonSection(
                    "Modifier order",
                    "Noun modifiers normally come before the noun they describe: ጽቡቕ ቤት is a good house.",
                ),
            ),
            examples = listOf(
                LessonExample("ጽቡቕ", "tsibuq", "good (masculine singular)"),
                LessonExample("ጽብቕቲ", "tsibqti", "good (feminine singular)"),
                LessonExample("ጽቡቓት", "tsibuqat", "good (plural)"),
                LessonExample("ጽቡቕ ቤት", "tsibuq bet", "a good house"),
            ),
            practice = PracticeTask(
                prompt = "Match the adjective to a house, a female teacher, and children.",
                hint = "Choose masculine singular, feminine singular, or plural.",
                modelAnswer = "ጽቡቕ ቤት · ጽብቕቲ መምህር · ጽቡቓት ቆልዑ",
            ),
            questions = listOf(
                q("cur_l4a_q1", "Which form is feminine singular “good”?", null, listOf("ጽቡቕ", "ጽብቕቲ", "ጽቡቓት", "ዓቢ"), 1, "ጽብቕቲ is the feminine singular form."),
                q("cur_l4a_q2", "Which form is plural “good”?", null, listOf("ጽቡቕ", "ጽብቕቲ", "ጽቡቓት", "ሓደ"), 2, "ጽቡቓት is the plural form."),
                q("cur_l4a_q3", "Where does the modifier normally sit?", null, listOf("after the noun", "before the noun", "after the verb", "at the end of the sentence"), 1, "Noun modifiers usually precede the noun."),
            ),
            reviewPoints = listOf("Adjectives can carry gender/number agreement.", "Modifier before noun is the default pattern."),
            dialectNote = "Agreement patterns are standard; everyday adjective choices vary. Review pending.",
        ),
        CurriculumLesson(
            id = "curriculum_l5_word_order",
            level = CurriculumLevel.FIVE,
            title = "Sentence architecture",
            subtitle = "Subject, object, verb — and the question words around it.",
            minutes = 12,
            objectives = listOf(
                "Use the default SOV order.",
                "Ask questions with መን, እንታይ, ኣበይ and ክንደይ.",
                "Read a connected sentence without translating word-for-word.",
            ),
            sections = listOf(
                LessonSection(
                    "The verb lands last",
                    "The default clause order is subject–object–verb. English “Father went to the market” becomes a Tigrinya sentence whose verb ከደ comes after the destination.",
                ),
                LessonSection(
                    "Question words",
                    "Useful question words include መን (who), እንታይ (what), ኣበይ (where), መዓስ (when), ከመይ (how) and ክንደይ (how much/many).",
                ),
            ),
            examples = listOf(
                LessonExample("ኣቦ ናብ ዕዳጋ ከደ።", "abo nab idaga kede.", "Father went to the market."),
                LessonExample("እዚ እንታይ እዩ?", "izi entay iyu?", "What is this?"),
                LessonExample("ኣበይ ኣሎ?", "abey alo?", "Where is it?"),
                LessonExample("ክንደይ እዩ?", "kindey iyu?", "How much is it?"),
                LessonExample("መን እዩ?", "men iyu?", "Who is it?"),
            ),
            practice = PracticeTask(
                prompt = "Build a sentence meaning “Father went to the market”.",
                hint = "Put the verb at the end.",
                modelAnswer = "ኣቦ ናብ ዕዳጋ ከደ።",
            ),
            questions = listOf(
                q("cur_l5w_q1", "What is the default Tigrinya clause order?", null, listOf("SVO", "SOV", "VSO", "OVS"), 1, "Tigrinya normally places the verb last: subject–object–verb."),
                q("cur_l5w_q2", "Which word asks “where”?", null, listOf("መን", "እንታይ", "ኣበይ", "ክንደይ"), 2, "ኣበይ (abey) asks where."),
                q("cur_l5w_q3", "Which sentence means “Father went to the market”?", null, listOf("ኣቦ ናብ ዕዳጋ ከደ።", "እዚ ቤት እዩ።", "ኣደ ኣብ ቤት እያ።", "ቡን እደሊ።"), 0, "The verb ከደ (went) comes last."),
            ),
            reviewPoints = listOf("Read to the end for the verb.", "Question words do not necessarily sit at the start in the English order."),
            dialectNote = "Question forms are widely shared; intonation and lexical choices need native review.",
        ),
        CurriculumLesson(
            id = "curriculum_l5_reading",
            level = CurriculumLevel.FIVE,
            title = "Reading connected text",
            subtitle = "Hold several sentences together and notice the references.",
            minutes = 14,
            objectives = listOf(
                "Read a short connected passage.",
                "Track pronouns and demonstratives.",
                "Answer inference questions from the passage.",
            ),
            sections = listOf(
                LessonSection(
                    "The passage",
                    "እዚ ቤት እዩ። እቲ ቤት ዓቢ እዩ። ኣብ ቤት ክልተ መጻሕፍቲ ኣለዉ። This means: This is a house. That house is big. There are two books in the house.",
                ),
                LessonSection(
                    "Reading strategy",
                    "Do not translate each word. First find the topic (house), then the description (big), then the new information (two books). The verb ኣለዉ signals existence/plural presence.",
                ),
            ),
            examples = listOf(
                LessonExample("እዚ ቤት እዩ።", "izi bet iyu.", "This is a house."),
                LessonExample("እቲ ቤት ዓቢ እዩ።", "iti bet abi iyu.", "That house is big."),
                LessonExample("ኣብ ቤት ክልተ መጻሕፍቲ ኣለዉ።", "ab bet kilte metsahifti alewu.", "There are two books in the house."),
            ),
            practice = PracticeTask(
                prompt = "Read the passage aloud twice, then summarise it in one English sentence.",
                hint = "Start with the topic, then add the two details.",
                modelAnswer = "This is a big house with two books in it.",
            ),
            questions = listOf(
                q("cur_l5r_q1", "What is the passage mainly about?", null, listOf("A school", "A house and books", "A market", "A teacher"), 1, "The passage describes a house and two books."),
                q("cur_l5r_q2", "How many books are in the house?", null, listOf("one", "two", "three", "five"), 1, "ክልተ means two."),
                q("cur_l5r_q3", "Which sentence describes the house as big?", null, listOf("እዚ ቤት እዩ።", "እቲ ቤት ዓቢ እዩ።", "ኣብ ቤት ክልተ መጻሕፍቲ ኣለዉ።", "ቡን እደሊ።"), 1, "እቲ ቤት ዓቢ እዩ means that house is big."),
            ),
            reviewPoints = listOf("Read for structure before vocabulary.", "Demonstratives እዚ and እቲ orient the reader."),
            dialectNote = "Passage is built from standard beginner patterns; native review pending.",
        ),
        CurriculumLesson(
            id = "curriculum_l5_dialects",
            level = CurriculumLevel.FIVE,
            title = "Listening across regions",
            subtitle = "Why the same language can sound different.",
            minutes = 10,
            objectives = listOf(
                "Understand that Tigrinya varies phonetically, lexically and grammatically.",
                "Know that Fidelna defaults to Eritrean Tigrinya but does not invent dialect labels.",
                "Ask a speaker which variety they use instead of guessing.",
            ),
            sections = listOf(
                LessonSection(
                    "Two named varieties",
                    "Reference sources commonly distinguish an Asmara variety associated with Eritrea and a Tigray variety associated with northern Ethiopia. They are described as mutually intelligible, but no single variety is universally treated as the only standard.",
                ),
                LessonSection(
                    "What the app will do",
                    "Fidelna’s default learning direction is Eritrean Tigrinya. A clip or lesson is labelled Tigray only after a speaker identifies the variety and a reviewer approves the recording. Otherwise the item is ‘dialect not verified’.",
                ),
            ),
            examples = listOf(
                LessonExample("ትግርኛ", "tigrinya", "the Tigrinya language"),
                LessonExample("ሰላም", "selam", "a greeting understood across varieties"),
                LessonExample("ከመይ ኣለኻ?", "kemey aleka?", "How are you? (to a man) — learning-standard form"),
            ),
            practice = PracticeTask(
                prompt = "Listen to two Tigrinya speakers when you can. Note one sound or word that differs, without deciding that one is ‘wrong’.",
                hint = "Record the exact clip, speaker region and what you heard. That is how verified comparison entries begin.",
                modelAnswer = "A useful note: speaker region + exact word + audio timestamp + your observation.",
            ),
            questions = listOf(
                q("cur_l5d_q1", "Which variety does Fidelna use as its default learning direction?", null, listOf("Tigray Tigrinya", "Eritrean Tigrinya", "Amharic", "Ge'ez"), 1, "The product default is Eritrean Tigrinya."),
                q("cur_l5d_q2", "When may a clip be labelled Tigray?", null, listOf("Whenever the text looks different", "After speaker identification and reviewer approval", "If the recorded voice is synthetic", "If a learner guesses"), 1, "A dialect label requires verified speaker and review."),
                q("cur_l5d_q3", "How do the named varieties relate?", null, listOf("They are unrelated languages", "They are mutually intelligible varieties with real differences", "One has no speakers", "They use different scripts"), 1, "Sources describe them as mutually intelligible varieties that differ phonetically, lexically and grammatically."),
            ),
            reviewPoints = listOf("Do not equate difference with error.", "Label only what has been verified.", "Ask speakers about their variety."),
            dialectNote = "This lesson is about dialect awareness, not a claim that any specific audio has been verified.",
        ),
    )

    val lessonById: Map<String, CurriculumLesson> = lessons.associateBy { it.id }

    fun lesson(id: String?): CurriculumLesson? = lessonById[id]

    fun lessonsFor(level: CurriculumLevel): List<CurriculumLesson> = lessons.filter { it.level == level }

    fun nextLesson(completed: Set<String>): CurriculumLesson? =
        lessons.firstOrNull { it.id !in completed }

    fun levelProgress(level: CurriculumLevel, completed: Set<String>): Float {
        val levelLessons = lessonsFor(level)
        if (levelLessons.isEmpty()) return 0f
        return levelLessons.count { it.id in completed }.toFloat() / levelLessons.size
    }

    fun totalReviewPending(): Int = lessons.count { it.reviewStatus == ReviewStatus.PENDING_NATIVE_REVIEW }
}
