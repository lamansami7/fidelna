package com.lamansami7.fidelna.data

import com.lamansami7.fidelna.domain.AchievementDef
import com.lamansami7.fidelna.domain.AppState
import com.lamansami7.fidelna.domain.DailyTaskDef
import com.lamansami7.fidelna.domain.FidelLetter
import com.lamansami7.fidelna.domain.Quiz
import com.lamansami7.fidelna.domain.QuizQuestion
import com.lamansami7.fidelna.domain.ReadingLesson
import com.lamansami7.fidelna.domain.ReadingQuestion
import com.lamansami7.fidelna.domain.ReadingSentence
import com.lamansami7.fidelna.domain.VocabCategory
import com.lamansami7.fidelna.domain.VocabWord
import com.lamansami7.fidelna.domain.WordExample
import com.lamansami7.fidelna.domain.WordGloss

/**
 * All learning content lives here so it can be reviewed, extended and tested independently of the UI.
 * Tigrinya entries use the modern 32-letter fidel. Transliterations are intentionally simple and
 * learner-friendly; the seven orders are labelled ä, u, i, a, e, ə, o.
 */
object FidelContent {

    private val suffixes = listOf("ä", "u", "i", "a", "e", "ə", "o")

    private data class Row(
        val id: String,
        val forms: List<String>,
        val family: String,
        val latin: String,
        val sound: String,
        val description: String,
        val examples: List<WordExample> = emptyList(),
    )

    private val rows = listOf(
        Row(
            "ha", listOf("ሀ", "ሁ", "ሂ", "ሃ", "ሄ", "ህ", "ሆ"), "h", "h",
            "A light h, like the h in “hello”.",
            "One of the friendliest letters in the script. Let the breath flow softly through the h.",
            listOf(WordExample("ሃገር", "hager", "country")),
        ),
        Row(
            "la", listOf("ለ", "ሉ", "ሊ", "ላ", "ሌ", "ል", "ሎ"), "l", "l",
            "Like the l in “lamp”.",
            "Place the tip of your tongue behind your top teeth and let the voice hum.",
            listOf(WordExample("ልቢ", "libi", "heart")),
        ),
        Row(
            "hha", listOf("ሐ", "ሑ", "ሒ", "ሓ", "ሔ", "ሕ", "ሖ"), "ḥ", "ḥ",
            "A deeper h, produced further back in the throat.",
            "Think of a breathy h that comes from the back of the mouth. It is related to ሀ but darker in colour.",
            listOf(WordExample("ሓው", "haw", "brother")),
        ),
        Row(
            "ma", listOf("መ", "ሙ", "ሚ", "ማ", "ሜ", "ም", "ሞ"), "m", "m",
            "Like the m in “moon”.",
            "Press the lips together and let the sound resonate. መ is the m family.",
            listOf(WordExample("ማይ", "may", "water")),
        ),
        Row(
            "ra", listOf("ረ", "ሩ", "ሪ", "ራ", "ሬ", "ር", "ሮ"), "r", "r",
            "A lightly rolled r, as in Spanish “pero”.",
            "Tap the tongue once or twice behind the top teeth. Keep it light rather than growly.",
        ),
        Row(
            "sa", listOf("ሰ", "ሱ", "ሲ", "ሳ", "ሴ", "ስ", "ሶ"), "s", "s",
            "Like the s in “sun”.",
            "A clean hiss with no vibration in the throat. ሰ opens many everyday Tigrinya words.",
            listOf(WordExample("ሰላም", "selam", "hello / peace")),
        ),
        Row(
            "sha", listOf("ሸ", "ሹ", "ሺ", "ሻ", "ሼ", "ሽ", "ሾ"), "sh", "sh",
            "Like the sh in “ship”.",
            "Round the lips a little and release a soft sh. It is the “sh” partner of ሰ.",
        ),
        Row(
            "qa", listOf("ቀ", "ቁ", "ቂ", "ቃ", "ቄ", "ቅ", "ቆ"), "q", "q",
            "A k-like sound made further back in the mouth.",
            "Pull the back of the tongue toward the soft palate. In Tigrinya this is an emphatic consonant.",
            listOf(WordExample("ቁርሲ", "qursi", "breakfast")),
        ),
        Row(
            "qha", listOf("ቐ", "ቑ", "ቒ", "ቓ", "ቔ", "ቕ", "ቖ"), "qh", "qh",
            "An emphatic q, pronounced with a sharp release.",
            "This is a Tigrinya-specific letter. Build pressure behind the tongue and release it crisply.",
        ),
        Row(
            "ba", listOf("በ", "ቡ", "ቢ", "ባ", "ቤ", "ብ", "ቦ"), "b", "b",
            "Like the b in “book”.",
            "Bring the lips together, then release with voice. The sixth form ብ is the plain consonant.",
            listOf(WordExample("ቤት", "bet", "house")),
        ),
        Row(
            "ta", listOf("ተ", "ቱ", "ቲ", "ታ", "ቴ", "ት", "ቶ"), "t", "t",
            "Like the t in “tea”.",
            "Touch the tongue to the ridge behind the top teeth and release cleanly.",
            listOf(WordExample("ትግርኛ", "tigrinya", "Tigrinya")),
        ),
        Row(
            "cha", listOf("ቸ", "ቹ", "ቺ", "ቻ", "ቼ", "ች", "ቾ"), "ch", "ch",
            "Like the ch in “chair”.",
            "Start with a t-like contact and release into a soft sh.",
        ),
        Row(
            "kha", listOf("ኀ", "ኁ", "ኂ", "ኃ", "ኄ", "ኅ", "ኆ"), "ḫ", "kh",
            "A breathy consonant made far back in the throat.",
            "Pronunciation of this letter varies by region. Listen to a speaker, and treat it as a reading letter while you learn the core sounds.",
        ),
        Row(
            "na", listOf("ነ", "ኑ", "ኒ", "ና", "ኔ", "ን", "ኖ"), "n", "n",
            "Like the n in “noon”.",
            "The tongue touches behind the top teeth and the voice flows through the nose.",
        ),
        Row(
            "nya", listOf("ኘ", "ኙ", "ኚ", "ኛ", "ኜ", "ኝ", "ኞ"), "ny", "ny",
            "Like the ny in “canyon”.",
            "Blend n and y into one smooth sound. It is a distinct letter, not two letters.",
        ),
        Row(
            "a", listOf("አ", "ኡ", "ኢ", "ኣ", "ኤ", "እ", "ኦ"), "ʾ", "ʾ",
            "A glottal catch followed by a vowel.",
            "The sound begins with a tiny catch in the throat, as between the syllables of “uh-oh”.",
            listOf(
                WordExample("ኣደ", "ade", "mother"),
                WordExample("ኣቦ", "abo", "father"),
            ),
        ),
        Row(
            "ka", listOf("ከ", "ኩ", "ኪ", "ካ", "ኬ", "ክ", "ኮ"), "k", "k",
            "Like the k in “kite”.",
            "A crisp k from the back of the mouth, without the puff of an emphatic consonant.",
            listOf(WordExample("ከተማ", "ketema", "city")),
        ),
        Row(
            "kkha", listOf("ኸ", "ኹ", "ኺ", "ኻ", "ኼ", "ኽ", "ኾ"), "kh", "kh",
            "A strong kh, like the ch in “Bach”.",
            "Keep the tongue back and let the breath scrape gently. This is the fricative partner of ከ.",
        ),
        Row(
            "wa", listOf("ወ", "ዉ", "ዊ", "ዋ", "ዌ", "ው", "ዎ"), "w", "w",
            "Like the w in “water”.",
            "Round the lips and glide into the vowel. The sixth form ው is the bare w.",
            listOf(WordExample("ወንድም", "wondim", "brother")),
        ),
        Row(
            "ayn", listOf("ዐ", "ዑ", "ዒ", "ዓ", "ዔ", "ዕ", "ዖ"), "ʿ", "ʿ",
            "A deep, voiced tightening in the throat.",
            "This pharyngeal sound is made lower in the throat than አ. Listen for a slightly pressed voice.",
            listOf(WordExample("ዓሰርተ", "aserte", "ten")),
        ),
        Row(
            "za", listOf("ዘ", "ዙ", "ዚ", "ዛ", "ዜ", "ዝ", "ዞ"), "z", "z",
            "Like the z in “zebra”.",
            "A buzzing s with voice. The sixth form ዝ is the bare z.",
            listOf(WordExample("ዘይቲ", "zeyti", "oil")),
        ),
        Row(
            "zha", listOf("ዠ", "ዡ", "ዢ", "ዣ", "ዤ", "ዥ", "ዦ"), "zh", "zh",
            "Like the zh in “measure”.",
            "The voiced partner of sh, used in a number of Tigrinya words.",
        ),
        Row(
            "ya", listOf("የ", "ዩ", "ዪ", "ያ", "ዬ", "ይ", "ዮ"), "y", "y",
            "Like the y in “yes”.",
            "Start with the tongue high and glide quickly into the vowel.",
        ),
        Row(
            "da", listOf("ደ", "ዱ", "ዲ", "ዳ", "ዴ", "ድ", "ዶ"), "d", "d",
            "Like the d in “door”.",
            "Touch the tongue behind the top teeth and release with voice.",
            listOf(WordExample("ደሓን", "dehan", "well / fine")),
        ),
        Row(
            "ja", listOf("ጀ", "ጁ", "ጂ", "ጃ", "ጄ", "ጅ", "ጆ"), "j", "j",
            "Like the j in “jam”.",
            "A voiced ch: begin like ቸ but let the voice buzz through.",
        ),
        Row(
            "ga", listOf("ገ", "ጉ", "ጊ", "ጋ", "ጌ", "ግ", "ጎ"), "g", "g",
            "Like the g in “go”.",
            "A hard g from the back of the mouth. The sixth form ግ is the bare consonant.",
            listOf(
                WordExample("ገዛ", "geza", "home"),
                WordExample("ጽቡቕ", "tsibuq", "good"),
            ),
        ),
        Row(
            "taa", listOf("ጠ", "ጡ", "ጢ", "ጣ", "ጤ", "ጥ", "ጦ"), "ṭ", "ṭ",
            "An emphatic t, said with a sharp release.",
            "Like ተ but with the tongue pulled slightly back and a crisp, percussive finish.",
        ),
        Row(
            "chaa", listOf("ጨ", "ጩ", "ጪ", "ጫ", "ጬ", "ጭ", "ጮ"), "č̣", "ch'",
            "An emphatic ch, with a sharp release.",
            "Start like ቸ, then release the sound decisively.",
        ),
        Row(
            "paa", listOf("ጰ", "ጱ", "ጲ", "ጳ", "ጴ", "ጵ", "ጶ"), "p̣", "p'",
            "An emphatic p, made with a crisp pop.",
            "Close the lips, build a little pressure, and release. It is stronger than English p.",
        ),
        Row(
            "tsaa", listOf("ጸ", "ጹ", "ጺ", "ጻ", "ጼ", "ጽ", "ጾ"), "ṣ", "ts'",
            "A ts sound with an emphatic release, like “ts” in “cats”.",
            "Put t and s together. The emphatic quality comes from a sharp, energetic release.",
            listOf(WordExample("ጽቡቕ", "tsibuq", "good")),
        ),
        Row(
            "fa", listOf("ፈ", "ፉ", "ፊ", "ፋ", "ፌ", "ፍ", "ፎ"), "f", "f",
            "Like the f in “feather”.",
            "Top teeth meet the lower lip and air flows steadily.",
            listOf(WordExample("ፊደል", "fidel", "letter / alphabet")),
        ),
        Row(
            "pa", listOf("ፐ", "ፑ", "ፒ", "ፓ", "ፔ", "ፕ", "ፖ"), "p", "p",
            "Like the p in “pen”.",
            "Close the lips and release a light puff of air. It is the plain partner of ጰ.",
        ),
    )

    val letters: List<FidelLetter> = rows.map { row ->
        FidelLetter(
            id = row.id,
            base = row.forms.first(),
            forms = row.forms,
            transliterations = suffixes.map { row.family + it },
            family = row.family,
            name = row.family + "ä",
            latin = row.latin,
            sound = row.sound,
            description = row.description,
            examples = row.examples,
        )
    }

    val letterById: Map<String, FidelLetter> = letters.associateBy { it.id }

    fun letter(id: String?): FidelLetter? = letterById[id]

    fun nextLetter(id: String): FidelLetter {
        val index = letters.indexOfFirst { it.id == id }
        return letters[(index + 1).mod(letters.size)]
    }

    fun previousLetter(id: String): FidelLetter {
        val index = letters.indexOfFirst { it.id == id }
        return letters[(index - 1).mod(letters.size)]
    }

    val oldLettersNote = "Older texts also contain ሠ and ፀ. The modern 32-letter Tigrinya fidel taught here does not use them."

    // ---------------------------------------------------------------------------------------------
    // Vocabulary
    // ---------------------------------------------------------------------------------------------

    private fun word(
        id: String,
        tigrinya: String,
        transliteration: String,
        english: String,
        category: VocabCategory,
        note: String? = null,
        example: WordExample? = null,
    ) = VocabWord(id, tigrinya, transliteration, english, category, note, example)

    val vocabulary: List<VocabWord> = listOf(
        word("g_selam", "ሰላም", "selam", "Hello / peace", VocabCategory.GREETINGS),
        word("g_kemey_m", "ከመይ ኣለኻ?", "kemey aleka?", "How are you? (to a man)", VocabCategory.GREETINGS),
        word("g_kemey_f", "ከመይ ኣለኺ?", "kemey aleki?", "How are you? (to a woman)", VocabCategory.GREETINGS),
        word("g_dehan", "ደሓን እየ", "dehan iye", "I am well", VocabCategory.GREETINGS, "A warm, common reply to “how are you?”"),
        word("g_thanks", "ኣመሰግናለይ", "ameseginaley", "Thank you", VocabCategory.GREETINGS),
        word("g_please", "በጃኻ", "bejaka", "Please (to a man)", VocabCategory.GREETINGS),
        word("g_sorry", "ይቕረታ", "yikreta", "Sorry / excuse me", VocabCategory.GREETINGS),
        word("g_yes", "እወ", "ewe", "Yes", VocabCategory.GREETINGS),
        word("g_no", "ኣይ", "ay", "No", VocabCategory.GREETINGS),
        word("g_bye", "ደሓን ኩን", "dehan kun", "Goodbye (to a man)", VocabCategory.GREETINGS),

        word("p_ade", "ኣደ", "ade", "Mother", VocabCategory.PEOPLE),
        word("p_abo", "ኣቦ", "abo", "Father", VocabCategory.PEOPLE),
        word("p_haw", "ሓው", "haw", "Brother", VocabCategory.PEOPLE),
        word("p_habti", "ሓብቲ", "habti", "Sister", VocabCategory.PEOPLE),
        word("p_wedi", "ወዲ", "wedi", "Boy / son", VocabCategory.PEOPLE),
        word("p_gwal", "ጓል", "gwal", "Girl / daughter", VocabCategory.PEOPLE),
        word("p_sebay", "ሰብኣይ", "seb'ay", "Man", VocabCategory.PEOPLE),
        word("p_sebeyti", "ሰበይቲ", "sebeyti", "Woman", VocabCategory.PEOPLE),
        word("p_qola", "ቆልዓ", "qol'a", "Child", VocabCategory.PEOPLE),
        word("p_beteseb", "ቤተሰብ", "beteseb", "Family", VocabCategory.PEOPLE),
        word("p_memhir", "መምህር", "memhir", "Teacher", VocabCategory.PEOPLE),
        word("p_temharay", "ተምሃራይ", "temharay", "Student", VocabCategory.PEOPLE),

        word("n_one", "ሓደ", "hade", "One", VocabCategory.NUMBERS),
        word("n_two", "ክልተ", "kilte", "Two", VocabCategory.NUMBERS),
        word("n_three", "ሰለስተ", "seleste", "Three", VocabCategory.NUMBERS),
        word("n_four", "ኣርባዕተ", "arba'ete", "Four", VocabCategory.NUMBERS),
        word("n_five", "ሓሙሽተ", "hamushte", "Five", VocabCategory.NUMBERS),
        word("n_six", "ሽዱሽተ", "shudushte", "Six", VocabCategory.NUMBERS),
        word("n_seven", "ሸውዓተ", "shew'ate", "Seven", VocabCategory.NUMBERS),
        word("n_eight", "ሸሞንተ", "shemonte", "Eight", VocabCategory.NUMBERS),
        word("n_nine", "ትሽዓተ", "tish'ate", "Nine", VocabCategory.NUMBERS),
        word("n_ten", "ዓሰርተ", "aserte", "Ten", VocabCategory.NUMBERS),

        word("f_may", "ማይ", "may", "Water", VocabCategory.FOOD),
        word("f_bun", "ቡን", "bun", "Coffee", VocabCategory.FOOD),
        word("f_shahi", "ሻሂ", "shahi", "Tea", VocabCategory.FOOD),
        word("f_injera", "እንጀራ", "injera", "Injera (flatbread)", VocabCategory.FOOD),
        word("f_shiro", "ሽሮ", "shiro", "Shiro (chickpea stew)", VocabCategory.FOOD),
        word("f_zeyti", "ዘይቲ", "zeyti", "Oil", VocabCategory.FOOD),
        word("f_siga", "ስጋ", "siga", "Meat", VocabCategory.FOOD),
        word("f_doro", "ዶሮ", "doro", "Chicken", VocabCategory.FOOD),
        word("f_tseba", "ጸባ", "tseba", "Milk", VocabCategory.FOOD),
        word("f_qursi", "ቁርሲ", "qursi", "Breakfast", VocabCategory.FOOD),

        word("pl_bet", "ቤት", "bet", "House", VocabCategory.PLACES),
        word("pl_geza", "ገዛ", "geza", "Home", VocabCategory.PLACES),
        word("pl_school", "ቤት ትምህርቲ", "bet timhirti", "School", VocabCategory.PLACES),
        word("pl_adi", "ዓዲ", "adi", "Village / town", VocabCategory.PLACES),
        word("pl_ketema", "ከተማ", "ketema", "City", VocabCategory.PLACES),
        word("pl_idaga", "ዕዳጋ", "idaga", "Market", VocabCategory.PLACES),

        word("t_lomi", "ሎሚ", "lomi", "Today", VocabCategory.TIME),
        word("t_tsibah", "ጽባሕ", "tsibah", "Tomorrow", VocabCategory.TIME),
        word("t_timali", "ትማሊ", "timali", "Yesterday", VocabCategory.TIME),
        word("t_saat", "ሰዓት", "sa'at", "Hour / clock", VocabCategory.TIME),
        word("t_mealti", "መዓልቲ", "me'alti", "Day", VocabCategory.TIME),
        word("t_leyti", "ለይቲ", "leyti", "Night", VocabCategory.TIME),
        word("t_senbet", "ሰንበት", "senbet", "Sunday", VocabCategory.TIME),
        word("t_senuy", "ሰኑይ", "senuy", "Monday", VocabCategory.TIME),
        word("t_semun", "ሰሙን", "semun", "Week", VocabCategory.TIME),

        word("na_tsehay", "ጸሓይ", "tsehay", "Sun", VocabCategory.NATURE),
        word("na_werhi", "ወርሒ", "werhi", "Moon / month", VocabCategory.NATURE),
        word("na_kokob", "ኮኾብ", "kokob", "Star", VocabCategory.NATURE),
        word("na_imba", "እምባ", "imba", "Mountain", VocabCategory.NATURE),
        word("na_bahri", "ባሕሪ", "bahri", "Sea", VocabCategory.NATURE),
        word("na_meret", "መሬት", "meret", "Land / ground", VocabCategory.NATURE),

        word("th_book", "መጽሓፍ", "metshaf", "Book", VocabCategory.THINGS),
        word("th_key", "ቁልፊ", "qulfi", "Key", VocabCategory.THINGS),
        word("th_name", "ስም", "sim", "Name", VocabCategory.THINGS),
        word("th_word", "ቃል", "qal", "Word", VocabCategory.THINGS),
        word("th_language", "ቋንቋ", "qwanqwa", "Language", VocabCategory.THINGS),
        word("th_letter", "ፊደል", "fidel", "Letter of the alphabet", VocabCategory.THINGS),
        word("th_tigrinya", "ትግርኛ", "tigrinya", "Tigrinya language", VocabCategory.THINGS),

        word("a_eat", "ብላዕ", "bla'", "Eat! (to a man)", VocabCategory.ACTIONS, "An imperative form"),
        word("a_drink", "ስተ", "site", "Drink! (to a man)", VocabCategory.ACTIONS, "An imperative form"),
        word("a_go", "ኪድ", "kid", "Go! (to a man)", VocabCategory.ACTIONS, "An imperative form"),
        word("a_speak", "ተዛረብ", "tezareb", "Speak! (to a man)", VocabCategory.ACTIONS, "An imperative form"),
        word("a_read", "ኣንብብ", "anbib", "Read! (to a man)", VocabCategory.ACTIONS, "An imperative form"),
        word("a_write", "ጻሕፍ", "tsahif", "Write! (to a man)", VocabCategory.ACTIONS, "An imperative form"),

        word("ph_name_q", "ስምካ እንታይ እዩ?", "simka entay iyu?", "What is your name? (to a man)", VocabCategory.PHRASES),
        word("ph_name_a", "ስመይ … እዩ", "simey … iyu", "My name is …", VocabCategory.PHRASES),
        word("ph_what", "እዚ እንታይ እዩ?", "izi entay iyu?", "What is this?", VocabCategory.PHRASES),
        word("ph_price", "ክንደይ እዩ?", "kindey iyu?", "How much is it?", VocabCategory.PHRASES),
        word("ph_water", "ማይ በጃኻ", "may bejaka", "Water, please (to a man)", VocabCategory.PHRASES),
        word("ph_coffee", "ቡን እደሊ", "bun ideli", "I would like coffee", VocabCategory.PHRASES),
        word("ph_where", "ናበይ ትኸይድ?", "nabey tikheyid?", "Where are you going? (to a man)", VocabCategory.PHRASES),
    )

    val wordById: Map<String, VocabWord> = vocabulary.associateBy { it.id }

    fun wordsIn(category: VocabCategory): List<VocabWord> = vocabulary.filter { it.category == category }

    fun vocabularyWord(id: String?): VocabWord? = wordById[id]

    // ---------------------------------------------------------------------------------------------
    // Reading
    // ---------------------------------------------------------------------------------------------

    private fun sentence(
        tigrinya: String,
        transliteration: String,
        english: String,
        vararg glosses: WordGloss,
    ) = ReadingSentence(tigrinya, transliteration, english, glosses.toList())

    val readings: List<ReadingLesson> = listOf(
        ReadingLesson(
            id = "reading_first_sentences",
            title = "First sentences",
            subtitle = "Meet the little word እዩ and the rhythm of Tigrinya sentences.",
            level = "Beginner",
            minutes = 5,
            accent = 0xFFE9F0E9,
            paragraphs = listOf(
                sentence(
                    "እዚ ቤት እዩ።", "izi bet iyu.", "This is a house.",
                    WordGloss("እዚ", "this"), WordGloss("ቤት", "house"), WordGloss("እዩ", "is"),
                ),
                sentence(
                    "እቲ ቤት ዓቢ እዩ።", "iti bet abi iyu.", "That house is big.",
                    WordGloss("እቲ", "that"), WordGloss("ዓቢ", "big"),
                ),
                sentence(
                    "እዚ መጽሓፍ እዩ።", "izi metshaf iyu.", "This is a book.",
                    WordGloss("መጽሓፍ", "book"),
                ),
            ),
            questions = listOf(
                ReadingQuestion(
                    "What does እዚ mean?",
                    listOf("this", "that", "house", "book"),
                    0,
                    "እዚ (izi) means “this”. You will see it at the start of many beginner sentences.",
                ),
                ReadingQuestion(
                    "Which word tells us a house is big?",
                    listOf("ቤት", "ዓቢ", "እዚ", "እዩ"),
                    1,
                    "ዓቢ (abi) means “big”. እቲ ቤት ዓቢ እዩ = “That house is big.”",
                ),
                ReadingQuestion(
                    "What is እቲ መጽሓፍ?",
                    listOf("A house", "A book", "A teacher", "Water"),
                    1,
                    "መጽሓፍ (metshaf) means “book”.",
                ),
            ),
        ),
        ReadingLesson(
            id = "reading_family_home",
            title = "Family at home",
            subtitle = "Notice how እዩ and እያ agree with the person being described.",
            level = "Beginner",
            minutes = 6,
            accent = 0xFFF4EBD7,
            paragraphs = listOf(
                sentence(
                    "ኣደ ኣብ ቤት እያ።", "ade ab bet iya.", "Mother is at home.",
                    WordGloss("ኣደ", "mother"), WordGloss("ኣብ", "at / in"), WordGloss("እያ", "she is"),
                ),
                sentence(
                    "ኣቦ ኣብ ቤት እዩ።", "abo ab bet iyu.", "Father is at home.",
                    WordGloss("ኣቦ", "father"), WordGloss("እዩ", "he / it is"),
                ),
                sentence(
                    "ሓው ተምሃራይ እዩ።", "haw temharay iyu.", "My brother is a student.",
                    WordGloss("ሓው", "brother"), WordGloss("ተምሃራይ", "student"),
                ),
                sentence(
                    "ሓብቲ መምህር እያ።", "habti memhir iya.", "My sister is a teacher.",
                    WordGloss("ሓብቲ", "sister"), WordGloss("መምህር", "teacher"),
                ),
            ),
            questions = listOf(
                ReadingQuestion(
                    "Where is mother?",
                    listOf("At the market", "At home", "At school", "In the city"),
                    1,
                    "ኣደ ኣብ ቤት እያ = “Mother is at home.”",
                ),
                ReadingQuestion(
                    "Who is the teacher?",
                    listOf("The brother", "The father", "The sister", "The student"),
                    2,
                    "ሓብቲ መምህር እያ = “My sister is a teacher.”",
                ),
                ReadingQuestion(
                    "Which word means “student”?",
                    listOf("መምህር", "ተምሃራይ", "ሓው", "ቤት"),
                    1,
                    "ተምሃራይ (temharay) means student; መምህር (memhir) means teacher.",
                ),
            ),
        ),
        ReadingLesson(
            id = "reading_market",
            title = "At the market",
            subtitle = "Practise the phrase ናብ … ከደ and the word ኣሎ.",
            level = "Beginner +",
            minutes = 7,
            accent = 0xFFEFE7F0,
            paragraphs = listOf(
                sentence(
                    "ኣቦ ናብ ዕዳጋ ከደ።", "abo nab idaga kede.", "Father went to the market.",
                    WordGloss("ናብ", "to"), WordGloss("ዕዳጋ", "market"), WordGloss("ከደ", "went"),
                ),
                sentence(
                    "ዕዳጋ ዓቢ እዩ።", "idaga abi iyu.", "The market is big.",
                    WordGloss("ዓቢ", "big"),
                ),
                sentence(
                    "ኣብ ዕዳጋ እንጀራ ኣሎ።", "ab idaga injera alo.", "There is injera at the market.",
                    WordGloss("ኣብ", "at"), WordGloss("ኣሎ", "there is"),
                ),
                sentence(
                    "ቡን ኣብ ዕዳጋ ኣሎ።", "bun ab idaga alo.", "There is coffee at the market.",
                    WordGloss("ቡን", "coffee"),
                ),
            ),
            questions = listOf(
                ReadingQuestion(
                    "Where did father go?",
                    listOf("Home", "The market", "School", "The city"),
                    1,
                    "ናብ ዕዳጋ ከደ means “went to the market”.",
                ),
                ReadingQuestion(
                    "What does ኣሎ mean?",
                    listOf("there is", "there is not", "went", "big"),
                    0,
                    "ኣሎ (alo) means “there is / there are”.",
                ),
                ReadingQuestion(
                    "Which two things are at the market?",
                    listOf("Water and tea", "Injera and coffee", "Milk and bread", "Books and keys"),
                    1,
                    "The passage mentions እንጀራ (injera) and ቡን (coffee).",
                ),
            ),
        ),
        ReadingLesson(
            id = "reading_greetings",
            title = "A first conversation",
            subtitle = "Read a short greeting exchange and learn how to introduce yourself.",
            level = "Beginner",
            minutes = 5,
            accent = 0xFFEAF1F4,
            paragraphs = listOf(
                sentence("ሰላም! ከመይ ኣለኻ?", "selam! kemey aleka?", "Hello! How are you? (to a man)"),
                sentence("ደሓን እየ።", "dehan iye.", "I am well."),
                sentence("ስመይ ሳምሶን እዩ።", "simey Samson iyu.", "My name is Samson."),
                sentence("ኣመሰግናለይ።", "ameseginaley.", "Thank you."),
            ),
            questions = listOf(
                ReadingQuestion(
                    "Which phrase means “Hello”?",
                    listOf("ኣመሰግናለይ", "ሰላም", "ደሓን እየ", "ስመይ"),
                    1,
                    "ሰላም (selam) literally means “peace” and is the usual greeting.",
                ),
                ReadingQuestion(
                    "What is the speaker's name?",
                    listOf("Selam", "Samson", "Dehan", "Tigrinya"),
                    1,
                    "ስመይ ሳምሶን እዩ = “My name is Samson.”",
                ),
                ReadingQuestion(
                    "How does the speaker say “I am well”?",
                    listOf("ከመይ ኣለኻ?", "ደሓን እየ", "ኣመሰግናለይ", "ሰላም"),
                    1,
                    "ደሓን እየ (dehan iye) is a common way to say “I am well.”",
                ),
            ),
        ),
        ReadingLesson(
            id = "reading_days_numbers",
            title = "Days and numbers",
            subtitle = "Put your first numbers to work with days of the week.",
            level = "Beginner +",
            minutes = 8,
            accent = 0xFFF3EFE3,
            paragraphs = listOf(
                sentence(
                    "ሎሚ ሰንበት እዩ።", "lomi senbet iyu.", "Today is Sunday.",
                    WordGloss("ሎሚ", "today"), WordGloss("ሰንበት", "Sunday"),
                ),
                sentence(
                    "ጽባሕ ሰኑይ እዩ።", "tsibah senuy iyu.", "Tomorrow is Monday.",
                    WordGloss("ጽባሕ", "tomorrow"), WordGloss("ሰኑይ", "Monday"),
                ),
                sentence(
                    "ኣብ ቤት ክልተ መጻሕፍቲ ኣለዉ።", "ab bet kilte metsahifti alewu.", "There are two books at home.",
                    WordGloss("ክልተ", "two"), WordGloss("መጻሕፍቲ", "books"),
                ),
                sentence(
                    "ሓሙሽተ ቆልዑ ኣብ ቤት ኣለዉ።", "hamushte qol'u ab bet alewu.", "There are five children at home.",
                    WordGloss("ሓሙሽተ", "five"), WordGloss("ቆልዑ", "children"),
                ),
            ),
            questions = listOf(
                ReadingQuestion(
                    "What day is it today?",
                    listOf("Monday", "Sunday", "Friday", "Saturday"),
                    1,
                    "ሎሚ ሰንበት እዩ = “Today is Sunday.”",
                ),
                ReadingQuestion(
                    "How many books are at home?",
                    listOf("Five", "Three", "Two", "Ten"),
                    2,
                    "ክልተ (kilte) means two.",
                ),
                ReadingQuestion(
                    "How many children are at home?",
                    listOf("Five", "Two", "Eight", "One"),
                    0,
                    "ሓሙሽተ (hamushte) means five.",
                ),
            ),
        ),
    )

    val readingById: Map<String, ReadingLesson> = readings.associateBy { it.id }

    fun reading(id: String?): ReadingLesson? = readingById[id]

    // ---------------------------------------------------------------------------------------------
    // Quizzes
    // ---------------------------------------------------------------------------------------------

    private fun question(
        id: String,
        prompt: String,
        tigrinya: String?,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
    ) = QuizQuestion(id, prompt, tigrinya, options, correctIndex, explanation)

    private fun soundQuestions(): List<QuizQuestion> {
        val chosen = listOf(0, 3, 6, 9, 12, 15, 18, 21, 24, 27).map { letters[it] }
        return chosen.mapIndexed { index, letter ->
            val correct = letter.transliterations[0]
            val distractors = listOf(
                letters[(index + 5) % letters.size].transliterations[0],
                letters[(index + 11) % letters.size].transliterations[0],
                letters[(index + 17) % letters.size].transliterations[0],
            ).filter { it != correct }.distinct()
            val position = index % 4
            val options = distractors.toMutableList().also { it.add(position.coerceAtMost(it.size), correct) }
            question(
                "sounds_${letter.id}",
                "Which sound does this letter make in its first order?",
                letter.base,
                options,
                options.indexOf(correct),
                "${letter.base} is the first order of the ${letter.name} family — ${letter.transliterations.first()}.",
            )
        }
    }

    private fun formQuestions(): List<QuizQuestion> {
        val chosen = listOf(1, 4, 7, 10, 13, 16, 19, 22, 25, 28).map { letters[it] }
        return chosen.mapIndexed { index, letter ->
            val order = if (index % 2 == 0) 2 else 3
            val orderName = if (order == 2) "i" else "a"
            val distractors = listOf(
                letters[(index + 3) % letters.size],
                letters[(index + 8) % letters.size],
                letters[(index + 15) % letters.size],
            ).map { it.forms[order] }
            val correct = letter.forms[order]
            val position = index % 4
            val options = distractors.toMutableList().also { it.add(position, correct) }
            question(
                "forms_${letter.id}_$orderName",
                "Which character is the “$orderName” form of the ${letter.name} family?",
                null,
                options,
                position,
                "${letter.base} is the first order. Its “$orderName” form is $correct (${letter.transliterations[order]}).",
            )
        }
    }

    private fun vocabQuestions(): List<QuizQuestion> {
        val chosen = listOf(
            "g_selam", "g_thanks", "p_ade", "p_memhir", "f_may", "f_bun",
            "pl_bet", "pl_idaga", "t_lomi", "th_book",
        ).mapNotNull { wordById[it] }
        return chosen.mapIndexed { index, word ->
            val pool = vocabulary.filter { it.category != VocabCategory.PHRASES && it.id != word.id }
            val distractors = listOf(
                pool[(index + 7) % pool.size],
                pool[(index + 17) % pool.size],
                pool[(index + 27) % pool.size],
            ).map { it.english }.filter { it != word.english }.distinct()
            val options = (distractors + word.english).distinct()
            if (options.size < 4) {
                question(
                    "vocab_${word.id}", "What does this word mean?", word.tigrinya,
                    listOf(word.english, "Teacher", "Market", "Water").distinct(), 0,
                    "${word.tigrinya} (${word.transliteration}) means “${word.english}”.",
                )
            } else {
                val correctPosition = index % options.size
                val reordered = options.filter { it != word.english }.toMutableList()
                reordered.add(correctPosition.coerceAtMost(reordered.size), word.english)
                question(
                    "vocab_${word.id}", "What does this word mean?", word.tigrinya,
                    reordered, reordered.indexOf(word.english),
                    "${word.tigrinya} (${word.transliteration}) means “${word.english}”.",
                )
            }
        }
    }

    private fun phraseQuestions(): List<QuizQuestion> {
        val chosen = listOf(
            "g_kemey_m", "g_thanks", "g_please", "p_memhir",
            "ph_name_q", "ph_what", "ph_price", "ph_water", "ph_where",
        ).mapNotNull { wordById[it] }
        return chosen.mapIndexed { index, word ->
            val distractors = chosen.filter { it.id != word.id }.map { it.english }
            val picks = (0..2).map { distractors[(index + it * 3) % distractors.size] }
            val options = picks.toMutableList().also { it.add(index % 4, word.english) }
            question(
                "phrase_${word.id}",
                "How would you say this in Tigrinya?",
                null,
                options,
                options.indexOf(word.english),
                "${word.tigrinya} (${word.transliteration}) = “${word.english}”.",
            )
        }
    }

    private fun numberQuestions(): List<QuizQuestion> {
        val numbers = wordsIn(VocabCategory.NUMBERS)
        return numbers.mapIndexed { index, word ->
            val others = numbers.filter { it.id != word.id }
            val picks = (0..2).map { others[(index + it * 2) % others.size].english }
            val options = picks.toMutableList().also { it.add(index % 4, word.english) }
            question(
                "number_${word.id}",
                "What number is this?",
                word.tigrinya,
                options,
                options.indexOf(word.english),
                "${word.tigrinya} (${word.transliteration}) is ${word.english.lowercase()}.",
            )
        }
    }

    private fun readingQuestions(): List<QuizQuestion> {
        val lesson = reading("reading_family_home") ?: return emptyList()
        return lesson.questions.mapIndexed { index, q ->
            question(
                "reading_check_$index",
                q.prompt,
                null,
                q.options,
                q.correctIndex,
                q.explanation,
            )
        } + listOf(
            question(
                "reading_check_extra",
                "Which sentence means “Father is at home”?",
                null,
                listOf("ኣቦ ኣብ ቤት እዩ።", "ኣደ ኣብ ቤት እያ።", "ሓው ተምሃራይ እዩ።", "እዚ ቤት እዩ።"),
                0,
                "ኣቦ (father) + ኣብ ቤት (at home) + እዩ (he is) = Father is at home.",
            ),
            question(
                "reading_check_extra_two",
                "Which word means “book”?",
                null,
                listOf("ቤት", "መጽሓፍ", "ዓቢ", "እዚ"),
                1,
                "መጽሓፍ (metshaf) is “book”. እዚ መጽሓፍ እዩ = “This is a book.”",
            ),
        )
    }

    val quizzes: List<Quiz> = listOf(
        Quiz(
            id = "fidel-sounds",
            title = "Fidel sounds",
            subtitle = "Look at a character and recognise its consonant family.",
            category = "Fidel",
            minutes = 4,
            accent = 0xFFE9F0E9,
            questions = soundQuestions(),
        ),
        Quiz(
            id = "fidel-forms",
            title = "Seven orders",
            subtitle = "Find the right vowel form inside a consonant family.",
            category = "Fidel",
            minutes = 5,
            accent = 0xFFF4EBD7,
            questions = formQuestions(),
        ),
        Quiz(
            id = "words-basics",
            title = "Everyday words",
            subtitle = "Ten words you will meet again and again.",
            category = "Vocabulary",
            minutes = 4,
            accent = 0xFFEAF1F4,
            questions = vocabQuestions(),
        ),
        Quiz(
            id = "phrases",
            title = "Phrases in action",
            subtitle = "Choose the Tigrinya that fits the moment.",
            category = "Phrases",
            minutes = 5,
            accent = 0xFFEFE7F0,
            questions = phraseQuestions(),
        ),
        Quiz(
            id = "numbers",
            title = "Count on it",
            subtitle = "One to ten, read and recognised.",
            category = "Numbers",
            minutes = 3,
            accent = 0xFFF3EFE3,
            questions = numberQuestions(),
        ),
        Quiz(
            id = "reading-check",
            title = "Reading check",
            subtitle = "Short sentences, careful reading, real understanding.",
            category = "Reading",
            minutes = 5,
            accent = 0xFFE9F0E9,
            questions = readingQuestions(),
        ),
    )

    val quizById: Map<String, Quiz> = quizzes.associateBy { it.id }

    fun quiz(id: String?): Quiz? = quizById[id]

    val recognitionQuiz: Quiz = Quiz(
        id = "recognition",
        title = "Character recognition",
        subtitle = "See it, say it, remember it.",
        category = "Fidel",
        minutes = 4,
        accent = 0xFFE9F0E9,
        questions = listOf(2, 9, 16, 23, 30, 5, 12, 19, 26, 1).mapIndexed { index, letterIndex ->
            val letter = letters[letterIndex % letters.size]
            val others = listOf(
                letters[(letterIndex + 4) % letters.size],
                letters[(letterIndex + 9) % letters.size],
                letters[(letterIndex + 14) % letters.size],
            )
            val options = others.map { it.base }.toMutableList().also { it.add(index % 4, letter.base) }
            question(
                "recognition_${letter.id}",
                "Which character is the ${letter.name} family?",
                null,
                options,
                options.indexOf(letter.base),
                "${letter.base} is the first order of the ${letter.name} family. All seven forms: ${letter.forms.joinToString(" ")}.",
            )
        },
    )

    // ---------------------------------------------------------------------------------------------
    // Daily challenge
    // ---------------------------------------------------------------------------------------------

    val dailyTasks: List<DailyTaskDef> = listOf(
        DailyTaskDef("characters", "Learn two characters", "Open the fidel and mark two letters as learned.", 2, "alphabet"),
        DailyTaskDef("quiz", "Finish one quiz", "Any quiz counts — accuracy comes with practice.", 1, "quiz"),
        DailyTaskDef("flashcards", "Review five cards", "Flip through a set and mark what you know.", 5, "flashcards"),
        DailyTaskDef("minutes", "Study for your daily goal", "Every completed activity adds learning minutes.", 10, "learn"),
    )

    fun dailyTarget(task: DailyTaskDef, state: AppState): Int =
        if (task.id == "minutes") state.dailyGoalMinutes else task.target

    fun dailyProgress(task: DailyTaskDef, state: AppState): Int = when (task.id) {
        "characters" -> state.daily.characters.size
        "quiz" -> state.daily.quizzes
        "flashcards" -> state.daily.flashcards
        "minutes" -> state.daily.minutes
        else -> 0
    }

    fun dailyComplete(state: AppState): Boolean =
        dailyTasks.all { dailyProgress(it, state) >= dailyTarget(it, state) }

    // ---------------------------------------------------------------------------------------------
    // Achievements
    // ---------------------------------------------------------------------------------------------

    val achievements: List<AchievementDef> = listOf(
        AchievementDef(
            "first_steps", "First steps", "Complete your first reading lesson.", 1, "flag", 20,
        ) { it.completedReadings.size },
        AchievementDef(
            "alphabet_ten", "Alphabet explorer", "Learn ten fidel characters.", 10, "alphabet", 40,
        ) { it.learnedCharacters.size },
        AchievementDef(
            "alphabet_all", "Fidel master", "Learn all 32 fidel characters.", letters.size, "crown", 150,
        ) { it.learnedCharacters.size },
        AchievementDef(
            "words_twenty", "Word collector", "Mark twenty vocabulary words as learned.", 20, "book", 60,
        ) { it.learnedWords.size },
        AchievementDef(
            "flash_twenty", "Memory keeper", "Know twenty flashcards by heart.", 20, "cards", 50,
        ) { it.flashKnown.size },
        AchievementDef(
            "streak_three", "Three-day rhythm", "Study three days in a row.", 3, "flame", 50,
        ) { it.bestStreak },
        AchievementDef(
            "streak_seven", "Unstoppable week", "Study seven days in a row.", 7, "fire", 120,
        ) { it.bestStreak },
        AchievementDef(
            "perfect_quiz", "Perfect score", "Get every question right in a quiz.", 1, "target", 60,
        ) { state ->
            state.quizBest.values.count { it >= 100 }
        },
        AchievementDef(
            "quiz_five", "Quiz regular", "Complete five different quizzes.", 5, "quiz", 50,
        ) { it.quizAttempts.size },
        AchievementDef(
            "reader", "Bookworm", "Finish every reading lesson.", readings.size, "reader", 100,
        ) { it.completedReadings.size },
        AchievementDef(
            "writer", "Steady hand", "Practise writing eight characters.", 8, "pen", 70,
        ) { it.writingPractices.size },
        AchievementDef(
            "listener", "Good ear", "Finish five listening sessions.", 5, "headphones", 60,
        ) { it.listeningSessions },
        AchievementDef(
            "speaker", "Clear voice", "Finish five pronunciation sessions.", 5, "mic", 60,
        ) { it.pronunciationSessions },
        AchievementDef(
            "daily_first", "Daily champion", "Complete a daily challenge.", 1, "sun", 40,
        ) { it.challengesCompleted },
        AchievementDef(
            "daily_seven", "Seven suns", "Complete seven daily challenges.", 7, "calendar", 140,
        ) { it.challengesCompleted },
        AchievementDef(
            "curriculum_first", "Path opener", "Complete your first structured lesson.", 1, "school", 25,
        ) { it.completedCurriculum.size },
        AchievementDef(
            "curriculum_five", "Level climber", "Complete five structured lessons.", 5, "route", 70,
        ) { it.completedCurriculum.size },
        AchievementDef(
            "curriculum_all", "Path finisher", "Complete the full learning path.", CurriculumContent.lessons.size, "crown", 180,
        ) { it.completedCurriculum.size },
        AchievementDef(
            "conversations_three", "Conversation ready", "Practise three conversations.", 3, "people", 70,
        ) { it.completedConversations.size },
        AchievementDef(
            "voice_three", "Voice explorer", "Complete three pronunciation sessions.", 3, "mic", 45,
        ) { it.pronunciationSessions },
        AchievementDef(
            "placement_done", "Find your start", "Complete a placement check.", 1, "compass", 25,
        ) { if (it.placementLevel != null) 1 else 0 },
        AchievementDef(
            "level_five", "Rising star", "Reach level five.", 5, "star", 0,
        ) { it.level },
        AchievementDef(
            "xp_thousand", "Thousand-mile journey", "Earn 1,000 XP.", 1000, "spark", 0,
        ) { it.xp },
    )

    /** The next reading lesson that has not been completed yet, used by the home dashboard. */
    fun nextReading(state: AppState): ReadingLesson? =
        readings.firstOrNull { it.id !in state.completedReadings }

    val curriculumSize: Int get() = CurriculumContent.lessons.size
    val conversationCount: Int get() = ConversationContent.conversations.size

    fun greetingFor(hourOfDay: Int): String = when (hourOfDay) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Selam"
    }

    val skillSummaries = listOf(
        Triple("Fidel", "Recognise every character", "alphabet"),
        Triple("Vocabulary", "Build a useful word bank", "vocabulary"),
        Triple("Reading", "Read real Tigrinya", "reading"),
        Triple("Writing", "Form each character", "writing"),
        Triple("Listening", "Train your ear", "listening"),
        Triple("Pronunciation", "Find your voice", "pronunciation"),
        Triple("Flashcards", "Lock words into memory", "flashcards"),
        Triple("Quizzes", "Check what you know", "quiz"),
    )
}
