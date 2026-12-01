package io.github.hlaolil.greekparadigms

/** A New Testament word with its dictionary entry, a short gloss and how often it occurs. */
data class VocabEntry(val lemma: String, val entry: String, val gloss: String, val count: Int)

/** Every word used at least 20 times in the NT, most frequent first (see VocabularyData.kt). */
val vocabulary: List<VocabEntry> by lazy {
    VOCABULARY_DATA.map { line ->
        val f = line.split("|")
        VocabEntry(f[0], f[1], f[2], f[3].toInt())
    }
}

const val VOCAB_DECK_SIZE = 50

/**
 * The vocabulary as decks of [VOCAB_DECK_SIZE] words, most frequent first, so the
 * first deck alone covers most of the words in any verse. Each word is a [Form]
 * whose "parse" is its English gloss, so every study mode works on words too:
 * see the Greek and recall the meaning, or see the meaning and produce the Greek.
 */
val vocabParadigms: List<Paradigm> by lazy {
    vocabulary.chunked(VOCAB_DECK_SIZE).mapIndexed { i, words ->
        val id = "vocab${i + 1}"
        val forms = words.mapIndexed { r, w -> Form(vocabFormId(w.lemma), id, r, 0, w.gloss, listOf(w.lemma)) }
        Paradigm(
            id = id,
            lemma = words.take(3).joinToString(" · ") { it.lemma },
            gloss = words.take(3).joinToString(", ") { it.gloss.substringBefore(",") } + "…",
            title = "Vocabulary ${i + 1} · words used ${"%,d".format(words.last().count)}+ times",
            category = Category.VOCABULARY,
            rowLabels = words.map { it.lemma },
            colLabels = listOf("Meaning"),
            forms = forms,
            note = if (i == 0) {
                "The 50 most frequent words in the Greek New Testament. Together they make up well over half of every page."
            } else {
                "Words ${i * VOCAB_DECK_SIZE + 1}–${i * VOCAB_DECK_SIZE + words.size} by frequency. " +
                    "Learn the dictionary entry: a noun's genitive ending and article tell you its declension and gender."
            },
        )
    }
}

fun vocabFormId(lemma: String) = "v:$lemma"

val vocabByFormId: Map<String, VocabEntry> by lazy { vocabulary.associateBy { vocabFormId(it.lemma) } }

val Form.isVocab: Boolean get() = id.startsWith("v:")

/** The next deck with words not yet seen. */
fun Progress.nextVocabDeck(): Paradigm? =
    vocabParadigms.firstOrNull { p -> p.forms.any { state(it.id)?.seen != true } }

/** Where a form comes from, for lists: the paradigm's lemma, or for vocabulary the word itself. */
fun Form.source(): String = if (isVocab) display else paradigmById.getValue(paradigmId).lemma
