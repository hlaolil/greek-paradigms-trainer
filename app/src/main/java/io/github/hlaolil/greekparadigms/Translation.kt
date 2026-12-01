package io.github.hlaolil.greekparadigms

/**
 * English meanings for the forms of the grammar paradigms, e.g. λύομεν
 * "we loose / we are loosing", ἐλύθησαν "they were loosed", λόγου "of a word".
 * Vocabulary words carry their gloss in [Form.parse] instead.
 */
object Translation {

    /** The principal parts of an English verb. */
    private class Verb(val base: String, val s3: String, val ing: String, val past: String, val pp: String)

    private val LOOSE = Verb("loose", "looses", "loosing", "loosed", "loosed")
    private val TAKE = Verb("take", "takes", "taking", "took", "taken")
    private val LOVE = Verb("love", "loves", "loving", "loved", "loved")
    private val DO = Verb("do", "does", "doing", "did", "done")
    private val FILL = Verb("fill", "fills", "filling", "filled", "filled")
    private val GIVE = Verb("give", "gives", "giving", "gave", "given")
    private val REMAIN = Verb("remain", "remains", "remaining", "remained", "remained")

    private val SUBJECTS = listOf("I", "you", "he/she/it", "we", "you (pl.)", "they")
    private val SELVES = listOf("myself", "yourself", "himself/herself/itself", "ourselves", "yourselves", "themselves")
    private val BE_PRESENT = listOf("am", "are", "is", "are", "are", "are")
    private val BE_PAST = listOf("was", "were", "was", "were", "were", "were")
    private val HAVE = listOf("have", "have", "has", "have", "have", "have")

    private enum class Kind {
        PRES_ACT, PRES_MP, IMPF_ACT, IMPF_MP, FUT_ACT, FUT_MID, FUT_PASS, AOR_ACT, AOR_MID, AOR_PASS,
        PERF_ACT, PERF_MP, SUBJ, SUBJ_PASS, IMPV, BE_PRES, BE_IMPF, BE_FUT, BE_SUBJ,
    }

    private val finite: Map<String, Pair<Verb, Kind>> = mapOf(
        "pres_act" to (LOOSE to Kind.PRES_ACT), "pres_mp" to (LOOSE to Kind.PRES_MP),
        "impf_act" to (LOOSE to Kind.IMPF_ACT), "impf_mp" to (LOOSE to Kind.IMPF_MP),
        "fut_act" to (LOOSE to Kind.FUT_ACT), "fut_mid" to (LOOSE to Kind.FUT_MID), "fut_pass" to (LOOSE to Kind.FUT_PASS),
        "aor_act" to (LOOSE to Kind.AOR_ACT), "aor_mid" to (LOOSE to Kind.AOR_MID), "aor_pass" to (LOOSE to Kind.AOR_PASS),
        "aor2_act" to (TAKE to Kind.AOR_ACT),
        "liq_fut" to (REMAIN to Kind.FUT_ACT), "liq_aor" to (REMAIN to Kind.AOR_ACT),
        "perf_act" to (LOOSE to Kind.PERF_ACT), "perf_mp" to (LOOSE to Kind.PERF_MP),
        "agapao" to (LOVE to Kind.PRES_ACT), "poieo" to (DO to Kind.PRES_ACT),
        "plerooo" to (FILL to Kind.PRES_ACT), "didomi" to (GIVE to Kind.PRES_ACT),
        "pres_subj" to (LOOSE to Kind.SUBJ), "aor_subj" to (LOOSE to Kind.SUBJ), "aor_pass_subj" to (LOOSE to Kind.SUBJ_PASS),
        "pres_impv" to (LOOSE to Kind.IMPV), "aor_impv" to (LOOSE to Kind.IMPV),
        "eimi_pres" to (LOOSE to Kind.BE_PRES), "eimi_impf" to (LOOSE to Kind.BE_IMPF),
        "eimi_fut" to (LOOSE to Kind.BE_FUT), "eimi_subj" to (LOOSE to Kind.BE_SUBJ),
    )

    /** Person-and-number index 0–5 (1s … 3p) from a parse like "3rd person plural". */
    private fun personIndex(parse: String): Int {
        val person = parse.first().digitToInt()
        return (person - 1) + if ("plural" in parse) 3 else 0
    }

    private fun finiteMeaning(verb: Verb, kind: Kind, parse: String): String {
        if (kind == Kind.IMPV) {
            val plural = "plural" in parse
            return if (parse.startsWith("2nd")) "${verb.base}!" + if (plural) " (pl.)" else ""
            else if (plural) "let them ${verb.base}!" else "let him/her/it ${verb.base}!"
        }
        val i = personIndex(parse)
        val s = SUBJECTS[i]
        val simplePresent = if (i == 2) verb.s3 else verb.base
        return when (kind) {
            Kind.PRES_ACT -> "$s $simplePresent / $s ${BE_PRESENT[i]} ${verb.ing}"
            Kind.PRES_MP -> "$s ${BE_PRESENT[i]} being ${verb.pp}"
            Kind.IMPF_ACT -> "$s ${BE_PAST[i]} ${verb.ing}"
            Kind.IMPF_MP -> "$s ${BE_PAST[i]} being ${verb.pp}"
            Kind.FUT_ACT -> "$s will ${verb.base}"
            Kind.FUT_MID -> "$s will ${verb.base} (for ${SELVES[i]})"
            Kind.FUT_PASS -> "$s will be ${verb.pp}"
            Kind.AOR_ACT -> "$s ${verb.past}"
            Kind.AOR_MID -> "$s ${verb.past} (for ${SELVES[i]})"
            Kind.AOR_PASS -> "$s ${BE_PAST[i]} ${verb.pp}"
            Kind.PERF_ACT -> "$s ${HAVE[i]} ${verb.pp}"
            Kind.PERF_MP -> "$s ${HAVE[i]} been ${verb.pp}"
            Kind.SUBJ -> "(that) $s may ${verb.base}"
            Kind.SUBJ_PASS -> "(that) $s may be ${verb.pp}"
            Kind.BE_PRES -> "$s ${BE_PRESENT[i]}"
            Kind.BE_IMPF -> "$s ${BE_PAST[i]}"
            Kind.BE_FUT -> "$s will be"
            Kind.BE_SUBJ -> "(that) $s may be"
            Kind.IMPV -> error("handled above")
        }
    }

    private val infinitives = mapOf(
        "present active infinitive" to "to loose",
        "present middle infinitive" to "to loose (for oneself)",
        "present passive infinitive" to "to be loosed",
        "aorist active infinitive" to "to loose",
        "aorist middle infinitive" to "to loose (for oneself)",
        "aorist passive infinitive" to "to be loosed",
        "perfect active infinitive" to "to have loosed",
        "perfect middle infinitive" to "to have loosed (for oneself)",
        "perfect passive infinitive" to "to have been loosed",
    )

    private val participles = mapOf(
        "ptc_pres_act" to "loosing", "ptc_pres_mp" to "being loosed",
        "ptc_aor_act" to "having loosed", "ptc_aor_pass" to "having been loosed",
    )

    /** Nouns: English singular and plural. */
    private val nouns = mapOf(
        "arche" to ("beginning" to "beginnings"), "hemera" to ("day" to "days"), "doxa" to ("glory" to "glories"),
        "prophetes" to ("prophet" to "prophets"), "logos" to ("word" to "words"), "ergon" to ("work" to "works"),
        "sarx" to ("flesh" to "fleshly bodies"), "pater" to ("father" to "fathers"), "pneuma" to ("spirit" to "spirits"),
        "polis" to ("city" to "cities"), "basileus" to ("king" to "kings"), "genos" to ("race" to "races"),
        "charis" to ("grace" to "graces"), "hydor" to ("water" to "waters"),
    )

    /** What each case contributes in English, the way a first-year course teaches it. */
    private fun nounMeaning(sg: String, pl: String, parse: String): String {
        val word = if ("plural" in parse) pl else sg
        return when (parse.substringBefore(" ")) {
            "nominative" -> "$word (subject)"
            "genitive" -> "of ${if ("plural" in parse) "" else "a "}$word"
            "dative" -> "to/for ${if ("plural" in parse) "" else "a "}$word"
            "accusative" -> "$word (object)"
            "vocative" -> "O $word!"
            else -> word
        }
    }

    private val pronouns = mapOf(
        "ego" to listOf("I", "of me, my", "to/for me", "me", "we", "of us, our", "to/for us", "us"),
        "su" to listOf("you", "of you, your", "to/for you", "you (object)", "you (pl.)", "of you (pl.), your", "to/for you (pl.)", "you (pl., object)"),
    )

    private fun casePlace(parse: String): Int {
        val case = listOf("nominative", "genitive", "dative", "accusative").indexOfFirst { it in parse }
        return case + if ("plural" in parse) 4 else 0
    }

    private val genderedPronouns: Map<String, Map<String, List<String>>> = mapOf(
        "autos" to mapOf(
            "masculine" to listOf("he", "of him, his", "to/for him", "him", "they", "of them, their", "to/for them", "them"),
            "feminine" to listOf("she", "of her, her", "to/for her", "her", "they", "of them, their", "to/for them", "them"),
            "neuter" to listOf("it", "of it, its", "to/for it", "it (object)", "they", "of them, their", "to/for them", "them"),
        ),
        "houtos" to listOf("masculine", "feminine", "neuter").associateWith {
            listOf("this (subject)", "of this", "to/for this", "this (object)", "these (subject)", "of these", "to/for these", "these (object)")
        },
        "ekeinos" to listOf("masculine", "feminine", "neuter").associateWith {
            listOf("that (subject)", "of that", "to/for that", "that (object)", "those (subject)", "of those", "to/for those", "those (object)")
        },
        "hos" to mapOf(
            "masculine" to listOf("who", "whose, of whom", "to/for whom", "whom", "who (pl.)", "whose, of whom (pl.)", "to/for whom (pl.)", "whom (pl.)"),
            "feminine" to listOf("who", "whose, of whom", "to/for whom", "whom", "who (pl.)", "whose, of whom (pl.)", "to/for whom (pl.)", "whom (pl.)"),
            "neuter" to listOf("which (subject)", "of which", "to/for which", "which (object)", "which (pl., subject)", "of which (pl.)", "to/for which (pl.)", "which (pl., object)"),
        ),
        "tis" to mapOf(
            "masc./fem." to listOf("who?", "whose? of whom?", "to/for whom?", "whom?", "who? (pl.)", "whose? (pl.)", "to/for whom? (pl.)", "whom? (pl.)"),
            "neuter" to listOf("what? (subject)", "of what?", "to/for what?", "what? (object)", "what things? (subject)", "of what things?", "to/for what things?", "what things? (object)"),
        ),
    )

    /** The English meaning of [form], or null where English doesn't distinguish the forms usefully. */
    fun meaning(form: Form): String? {
        if (form.isVocab) return form.parse
        val pid = form.paradigmId
        val parse = form.parse
        finite[pid]?.let { (verb, kind) -> return finiteMeaning(verb, kind, parse) }
        if (pid == "inf") return infinitives[parse]
        participles[pid]?.let { return it }
        nouns[pid]?.let { (sg, pl) -> return nounMeaning(sg, pl, parse) }
        pronouns[pid]?.let { return it.getOrNull(casePlace(parse)) }
        genderedPronouns[pid]?.let { byGender ->
            val gender = byGender.keys.firstOrNull { parse.startsWith(it) } ?: return null
            return byGender.getValue(gender).getOrNull(casePlace(parse))
        }
        return null
    }

    /**
     * Up to four English meanings for [form], one of them right, for the Translate mode.
     * Distractors come from the same verb in other tenses and voices where there are
     * any, so the learner has to notice augments, σ, θη and reduplication.
     */
    fun choices(form: Form, random: kotlin.random.Random): List<String>? {
        val right = meaning(form) ?: return null
        val own = paradigmById.getValue(form.paradigmId)
        val related = paradigms.filter {
            it.category == own.category && (it.lemma == own.lemma || own.category == Category.PARTICIPLES)
        }
        val pool = (own.forms + related.flatMap { it.forms }.shuffled(random))
            .filter { !GreekText.sameForm(it.answers, form.answers) }
            .mapNotNull { meaning(it) }
            .filter { it != right }
            .distinct()
        val sameTense = own.forms.mapNotNull { meaning(it) }.filter { it != right }.distinct().shuffled(random)
        val distractors = (sameTense.take(1) + pool.shuffled(random)).distinct().take(3)
        if (distractors.isEmpty()) return null
        return (distractors + right).shuffled(random)
    }

    fun hasMeanings(p: Paradigm): Boolean = p.forms.any { meaning(it) != null }
}

/**
 * Case names. Most grammars (Mounce, Wallace) use five cases; others (Summers, Robertson)
 * name eight, folding the ablative into the genitive's forms and the locative and
 * instrumental into the dative's. The forms are the same either way.
 */
object Terms {
    fun parse(text: String, eightCase: Boolean): String = if (!eightCase) text else text
        .replace("genitive", "genitive/ablative")
        .replace("dative", "locative/instrumental/dative")

    fun row(label: String, eightCase: Boolean): String = if (!eightCase) label else label
        .replace(Regex("\\bGen\\b"), "Gen/Abl")
        .replace(Regex("\\bDat\\b"), "Loc/Ins/Dat")
}
