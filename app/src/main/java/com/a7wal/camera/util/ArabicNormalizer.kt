package com.a7wal.camera.util

object ArabicNormalizer {
    private val DIACRITICS_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u0640]")

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            when (ch) {
                in '٠'..'٩' -> sb.append(('0' + (ch - '٠')))
                in '۰'..'۹' -> sb.append(('0' + (ch - '۰')))
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun normalize(input: String): String {
        val withoutDiacritics = DIACRITICS_REGEX.replace(normalizeDigits(input), "")
        val sb = StringBuilder(withoutDiacritics.length)
        for (ch in withoutDiacritics) {
            when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                'ى' -> sb.append('ي')
                'ة' -> sb.append('ه')
                'ؤ' -> sb.append('و')
                'ئ' -> sb.append('ي')
                else -> sb.append(ch.lowercaseChar())
            }
        }
        return sb.toString().trim().replace(Regex("\\s+"), " ")
    }
}
