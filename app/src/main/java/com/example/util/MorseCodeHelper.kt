package com.example.util

object MorseCodeHelper {

    private val MORSE_MAP = mapOf(
        // Latin
        'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".",
        'F' to "..-.", 'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---",
        'K' to "-.-", 'L' to ".-..", 'M' to "--", 'N' to "-.", 'O' to "---",
        'P' to ".--.", 'Q' to "--.-", 'R' to ".-.", 'S' to "...", 'T' to "-",
        'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-", 'Y' to "-.--",
        'Z' to "--..",

        // Russian / Cyrillic
        'А' to ".-", 'Б' to "-...", 'В' to ".--", 'Г' to "--.", 'Д' to "-..",
        'Е' to ".", 'Ё' to ".", 'Ж' to "...-", 'З' to "--..", 'И' to "..",
        'Й' to ".---", 'К' to "-.-", 'Л' to ".-..", 'М' to "--", 'Н' to "-.",
        'О' to "---", 'П' to ".--.", 'Р' to ".-.", 'С' to "...", 'Т' to "-",
        'У' to "..-", 'Ф' to "..-.", 'Х' to "....", 'Ц' to "-.-.", 'Ч' to "---.",
        'Ш' to "----", 'Щ' to "--.-", 'Ъ' to "--.--", 'Ы' to "-.--", 'Ь' to "-..-",
        'Э' to "..-..", 'Ю' to "..--", 'Я' to ".-.-",

        // Digits
        '1' to ".----", '2' to "..---", '3' to "...--", '4' to "....-", '5' to ".....",
        '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.", '0' to "-----",

        // Common Punctuation
        '.' to ".-.-.-", ',' to "--..--", '?' to "..--..", '!' to "-.-.--",
        '-' to "-....-", '/' to "-..-.", '@' to ".--.-."
    )

    fun encodeToMorse(text: String): String {
        return text.trim().uppercase().mapNotNull { ch ->
            when {
                ch == ' ' -> "/"
                MORSE_MAP.containsKey(ch) -> MORSE_MAP[ch]
                else -> null
            }
        }.joinToString(" ")
    }

    fun getMorseForChar(ch: Char): String? {
        return MORSE_MAP[ch.uppercaseChar()]
    }
}
