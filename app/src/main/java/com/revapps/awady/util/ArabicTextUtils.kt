package com.revapps.awady.util

private val DIACRITICS_REGEX =
    Regex("[\u064B-\u065F\u0610-\u061A\u06D6-\u06DC\u06DF-\u06E8\u06EA-\u06ED\u0670]")
private val WHITESPACE_REGEX = Regex("\\s+")

/**
 * Normalizes Arabic text for search matching: strips diacritics (tashkeel),
 * unifies alef/hamza forms and taa marbuta/alef maqsura, collapses whitespace.
 *
 * Apply this to BOTH stored text (title/keywords, at sync time — see
 * ManifestSyncRepository) and the user's search query (at query time, see
 * LectureListViewModel) so a search for "تكيس المبايض" still matches text
 * stored as "تكيّس المبايض" or "تكيس المبايِض".
 */
fun normalizeArabic(input: String): String {
    return input
        .replace(DIACRITICS_REGEX, "")
        .replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ٱ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .replace('ؤ', 'و')
        .replace('ئ', 'ي')
        .lowercase()
        .replace(WHITESPACE_REGEX, " ")
        .trim()
}
