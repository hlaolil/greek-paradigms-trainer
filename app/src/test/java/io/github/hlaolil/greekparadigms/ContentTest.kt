package io.github.hlaolil.greekparadigms

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

/** Vocabulary, the alphabet and ending charts, English meanings, chart records and case names. */
class ContentTest {

    @Test
    fun vocabularyIsEveryWordUsedTwentyTimesMostFrequentFirst() {
        assertEquals(635, vocabulary.size)
        assertEquals("ὁ", vocabulary.first().lemma)
        assertTrue(vocabulary.zipWithNext().all { (a, b) -> a.count >= b.count })
        assertTrue(vocabulary.all { it.count >= 20 && it.gloss.isNotBlank() })
        assertEquals(vocabulary.size, vocabulary.map { it.lemma }.distinct().size)
        assertEquals(13, vocabParadigms.size)
        assertTrue(vocabParadigms.dropLast(1).all { it.forms.size == VOCAB_DECK_SIZE })
    }

    @Test
    fun theExamVocabularyIsCovered() {
        // The vocabulary section of an introductory Greek final.
        val exam = listOf(
            "ἄγω", "ἀκούω", "καρπός", "ἄγγελος", "φέρω", "γράφω", "πέμπω", "λαμβάνω", "διδάσκω", "ἄνθρωπος",
            "καί", "κύριος", "νόμος", "οἶκος", "ἀγάπη", "ἐντολή", "μαθητής", "ἐκκλησία", "παραβολή", "πιστός",
            "νεκρός", "καλός", "μικρός", "μόνος", "θεός", "ζωή", "λαός", "Χριστός", "συνάγω", "τέκνον",
            "ἐσθίω", "Παῦλος", "ἴδιος",
        )
        exam.forEach { assertNotNull("$it missing", vocabByFormId[vocabFormId(it)]) }
        assertEquals("I hear, listen", vocabByFormId.getValue(vocabFormId("ἀκούω")).gloss)
    }

    @Test
    fun vocabularyWordsWorkAsCards() {
        val logos = formById.getValue(vocabFormId("λόγος"))
        assertTrue(logos.isVocab)
        assertEquals(GreekText.Verdict.CORRECT, GreekText.check("λόγος", logos.answers, true))
        assertEquals(GreekText.Verdict.CORRECT, GreekText.check("ουτως", formById.getValue(vocabFormId("οὕτω(ς)")).answers, false).let {
            if (it == GreekText.Verdict.CORRECT_IGNORING_ACCENTS) GreekText.Verdict.CORRECT else it
        })
        assertEquals(logos.parse, Translation.meaning(logos))
        assertEquals("λόγος", logos.source())
    }

    @Test
    fun wordsSharingAGlossAreNeverBothOffered() {
        // εἰ and ἐάν both mean "if".
        val ei = formById.getValue(vocabFormId("εἰ"))
        val ean = formById.getValue(vocabFormId("ἐάν"))
        assertEquals(ei.parse, ean.parse)
        repeat(50) { seed ->
            val r = Random(seed)
            assertEquals(1, Choices.parses(ei, r).count { it.parse == ei.parse })
            assertFalse(Choices.forms(ei, r).contains(ean.display))
            assertEquals(1, Choices.contextParses(ei, r).count { it.parse == ei.parse })
        }
    }

    @Test
    fun theAlphabetAndChartsAreThere() {
        val alphabet = paradigmById.getValue("alphabet")
        assertEquals(24, alphabet.forms.size)
        assertEquals("sigma", alphabet.forms[17].parse)
        assertEquals(GreekText.Verdict.CORRECT, GreekText.check("σ", alphabet.forms[17].answers, true))
        val second = paradigmById.getValue("end2")
        assertEquals("ος ου ῳ ον οι ων οις ους", second.forms.filter { it.col == 0 }.joinToString(" ") { it.display })
        assertEquals("ω εις ει ομεν ετε ουσι(ν)", paradigmById.getValue("end_prim_act").forms.sortedBy { it.col * 3 + it.row }.joinToString(" ") { it.display })
        assertEquals("ου", paradigmById.getValue("contract").forms.first { it.parse == "ε + ο" }.display)
        assertEquals("ξ", paradigmById.getValue("stops").forms.first { it.parse == "velar + σ" }.display)
        assertNull(paradigmById.getValue("end3").cell(0, 1)) // neuter nominative singular: no ending
    }

    @Test
    fun verbsHaveEnglishMeanings() {
        fun m(pid: String, parse: String) = Translation.meaning(paradigmById.getValue(pid).forms.first { it.parse == parse })
        assertEquals("I loose / I am loosing", m("pres_act", "1st person singular"))
        assertEquals("he/she/it looses / he/she/it is loosing", m("pres_act", "3rd person singular"))
        assertEquals("they were loosing", m("impf_act", "3rd person plural"))
        assertEquals("we will loose", m("fut_act", "1st person plural"))
        assertEquals("they were loosed", m("aor_pass", "3rd person plural"))
        assertEquals("you (pl.) have been loosed", m("perf_mp", "2nd person plural"))
        assertEquals("I took", m("aor2_act", "1st person singular"))
        assertEquals("he/she/it is", m("eimi_pres", "3rd person singular"))
        assertEquals("let them loose!", m("aor_impv", "3rd person plural"))
        assertEquals("to be loosed", m("inf", "aorist passive infinitive"))
        assertEquals("of a word", m("logos", "genitive singular"))
        assertEquals("to/for words", m("logos", "dative plural"))
        assertEquals("of us, our", m("ego", "genitive plural"))
        assertEquals("having been loosed", m("ptc_aor_pass", "masculine nominative singular"))
        assertNull(m("art", "masculine nominative singular"))
    }

    @Test
    fun translateChoicesHaveOneRightAnswer() {
        val random = Random(3)
        paradigms.flatMap { it.forms }.filter { !it.isVocab && Translation.meaning(it) != null }.forEach { f ->
            val options = Translation.choices(f, random) ?: return@forEach
            assertEquals(f.id, 1, options.count { it == Translation.meaning(f) })
            assertEquals(f.id, options.size, options.distinct().size)
            assertTrue(f.id, options.size >= 2)
        }
        // Participles are told apart by tense and voice.
        val ptc = paradigmById.getValue("ptc_aor_act").forms.first()
        assertTrue(Translation.choices(ptc, Random(1))!!.any { it == "loosing" || it == "being loosed" || it == "having been loosed" })
    }

    @Test
    fun chartsRunInOrderWithoutRetriesAndKeepTheRecord() {
        val article = paradigmById.getValue("art")
        var s = Session.start("ὁ", StudyMode.CHART, article.forms, shuffle = true, now = 1_000)
        assertEquals(article.forms.map { it.id }, s.queue) // never shuffled
        assertEquals(StudyMode.TYPE, s.cardMode(null, hasExample = true))
        s = s.answer(false, StudyMode.TYPE, now = 2_000)
        assertEquals(article.forms.size, s.queue.size) // a miss isn't re-asked mid-chart
        var t = 3_000L
        while (!s.finished) s = s.answer(true, StudyMode.TYPE, now = t++)
        assertEquals(article, s.chartOf)
        assertFalse(s.perfect)

        var p = Progress().recordChartTime("art", 24_000)
        p = p.recordChartTime("art", 30_000)
        assertEquals(24_000L, p.chartTimes["art"])
        p = p.recordChartTime("art", 20_000)
        assertEquals(20_000L, p.chartTimes["art"])
        assertEquals(p, Progress.deserialize(p.serialize()))
        assertTrue("article25" in Achievements.unlocked(p))

        val clean = generateSequence(Session.start("ὁ", StudyMode.CHART, article.forms, false, now = 0)) {
            if (it.finished) null else it.answer(true, StudyMode.TYPE, now = 21_500)
        }.last()
        assertTrue(clean.perfect)
        assertEquals(21_500L, clean.elapsedMs)
        assertEquals(clean, Session.deserialize(clean.serialize()))
        // A chart of only some forms isn't a record attempt.
        assertNull(Session.start("ὁ", StudyMode.CHART, article.forms.take(3), false).chartOf)
    }

    @Test
    fun eightCaseNamesFollowTheSetting() {
        assertEquals("genitive singular", Terms.parse("genitive singular", false))
        assertEquals("genitive/ablative singular", Terms.parse("genitive singular", true))
        assertEquals("masculine locative/instrumental/dative plural", Terms.parse("masculine dative plural", true))
        assertEquals("Loc/Ins/Dat sg", Terms.row("Dat sg", true))
        assertEquals("Gen/Abl", Terms.row("Gen", true))
        val p = Progress(settings = Settings(eightCase = true))
        assertTrue(Progress.deserialize(p.serialize()).settings.eightCase)
        // Settings saved before the option existed load with it off.
        assertFalse(Progress.deserialize("v2\nsettings false true 50 10\n").settings.eightCase)
    }
}
