package com.lamansami7.fidelna.data

import com.lamansami7.fidelna.domain.CurriculumLevel
import com.lamansami7.fidelna.domain.PlacementQuestion
import com.lamansami7.fidelna.domain.PlacementResult
import com.lamansami7.fidelna.domain.ProgressMath
import com.lamansami7.fidelna.domain.QuizQuestion

/**
 * A short placement check, not a formal proficiency exam. It samples fidel, vocabulary,
 * copula/possession, negation and reading from the curriculum. The recommendation is a starting
 * point that the learner can override.
 */
object PlacementContent {

    private fun q(
        level: CurriculumLevel,
        id: String,
        prompt: String,
        tigrinya: String?,
        options: List<String>,
        correctIndex: Int,
        explanation: String,
    ) = PlacementQuestion(
        level,
        QuizQuestion(id, prompt, tigrinya, options, correctIndex, explanation),
    )

    val questions: List<PlacementQuestion> = listOf(
        q(CurriculumLevel.ONE, "place_01", "Which is the “i” form of ሰ?", null, listOf("ሳ", "ሲ", "ሱ", "ሴ"), 1, "The third order is the i form."),
        q(CurriculumLevel.ONE, "place_02", "What does ሰላም mean?", "ሰላም", listOf("thank you", "hello / peace", "water", "book"), 1, "ሰላም is the everyday greeting."),
        q(CurriculumLevel.ONE, "place_03", "Which word means mother?", null, listOf("ኣቦ", "ኣደ", "ሓው", "ቤት"), 1, "ኣደ means mother."),
        q(CurriculumLevel.TWO, "place_04", "What is ሓሙሽተ?", null, listOf("three", "five", "seven", "ten"), 1, "ሓሙሽተ is five."),
        q(CurriculumLevel.TWO, "place_05", "Which sentence means “My brother is a student”?", null, listOf("ሓው ተምሃራይ እዩ።", "ኣደ ኣብ ቤት እያ።", "ቡን እደሊ።", "እዚ ቤት እዩ።"), 0, "ሓው = brother, ተምሃራይ = student, እዩ = he is."),
        q(CurriculumLevel.TWO, "place_06", "How do you ask “How much is it?”", null, listOf("እንታይ እዩ?", "ክንደይ እዩ?", "ኣበይ ኣሎ?", "መን እዩ?"), 1, "ክንደይ እዩ? asks a price."),
        q(CurriculumLevel.THREE, "place_07", "Complete: ኣነ ተምሃራይ ___.", null, listOf("ኢኻ", "እዩ", "እየ", "እያ"), 2, "First person copula is እየ."),
        q(CurriculumLevel.THREE, "place_08", "What does ገዛይ mean?", null, listOf("my house", "your house", "the house", "at home"), 0, "ገዛ + ይ = my house."),
        q(CurriculumLevel.FOUR, "place_09", "Which pair marks negation in an independent clause?", null, listOf("ኣይ- … -ን", "ኢ- … -ካ", "ተ- … -ኣ", "ይ- … -ዎ"), 0, "Tigrinya uses the circumfix ኣይ- … -ን."),
        q(CurriculumLevel.FOUR, "place_10", "Which is the feminine singular of “good”?", null, listOf("ጽቡቕ", "ጽብቕቲ", "ጽቡቓት", "ዓቢ"), 1, "ጽብቕቲ is feminine singular."),
        q(CurriculumLevel.FIVE, "place_11", "What is the default Tigrinya clause order?", null, listOf("SVO", "SOV", "VSO", "OVS"), 1, "The verb normally comes last."),
        q(CurriculumLevel.FIVE, "place_12", "In እቲ ቤት ዓቢ እዩ, what is described as big?", null, listOf("the book", "the house", "the market", "the teacher"), 1, "እቲ ቤት = that house."),
    )

    fun result(correct: Int, total: Int = questions.size): PlacementResult {
        val levelOrder = ProgressMath.placementLevel(correct, total)
        return PlacementResult(
            recommendedLevel = CurriculumLevel.entries.first { it.order == levelOrder }
                ?: CurriculumLevel.ONE,
            correct = correct,
            total = total,
        )
    }
}
