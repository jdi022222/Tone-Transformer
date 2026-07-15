package com.example.service

object ProfanityFilter {
    // List of common Korean slang or informal inappropriate terms in office settings
    private val badWords = listOf(
        "존나", "졸라", "빡치", "빡치네", "빡침", "개꿀", "개사기", "쓰레기", "개같", "귀찮", 
        "시발", "씨발", "미친", "지랄", "존맛", "존예", "존멋", "새끼", "극혐", "개짜증"
    )

    /**
     * Checks if the text contains any pre-defined slang or inappropriate words.
     * Returns a list of matched inappropriate words.
     */
    fun detectSlang(text: String): List<String> {
        val detected = mutableListOf<String>()
        val lowercaseText = text.lowercase()
        for (word in badWords) {
            if (lowercaseText.contains(word)) {
                detected.add(word)
            }
        }
        return detected.distinct()
    }

    /**
     * Replaces common slang with polite equivalents client-side for immediate visual assistance
     */
    fun softenText(text: String): String {
        var softened = text
        val replacements = mapOf(
            "존나" to "매우",
            "졸라" to "매우",
            "빡치네" to "화가 나네요",
            "빡침" to "곤란함",
            "개꿀" to "매우 유용함",
            "개사기" to "믿기 힘듦",
            "쓰레기" to "미흡한 수준",
            "귀찮" to "번거롭",
            "개짜증" to "많이 우려스럽"
        )
        for ((slang, polite) in replacements) {
            softened = softened.replace(slang, polite)
        }
        return softened
    }
}
