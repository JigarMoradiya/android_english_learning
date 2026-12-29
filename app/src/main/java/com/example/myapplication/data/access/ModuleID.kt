package com.example.myapplication.data.access

object ModuleID {

    // ── Age 3–5: Little Explorers ─────────────────────────────────────
    const val ABCD_WITH_IMAGES          = "abcd_with_images"
    const val LETTER_RECOGNITION        = "letter_recognition"
    const val LETTER_PHONICS            = "letter_phonics"
    const val ALPHABET_TRACING          = "alphabet_tracing"
    const val COLORING_ALPHABETS        = "coloring_alphabets"
    const val MATCH_UPPER_LOWER         = "match_upper_lower"
    const val MATCH_LETTER_WITH_IMAGE   = "match_letter_with_image"
    const val FILL_THE_BLANK_LETTER     = "fill_the_blank_letter"
    const val ARRANGE_LETTER_SEQUENCE   = "arrange_letter_sequence"
    const val MISSING_LETTER            = "missing_letter"
    const val DRAG_DROP_LETTERS         = "drag_drop_letters"
    const val LETTER_CONFUSION          = "letter_confusion"    // b/d, p/q, m/w, n/u mirror-letters activity
    const val LETTER_SPEED_GAME         = "letter_speed_game"   // timed "find the letter fast" game

    // ── Phonics Journey (all ages) ────────────────────────────────────
    const val PHONICS_READING           = "phonics_reading"          // entry + levels 1–3 (free)
    const val PHONICS_READING_PREMIUM   = "phonics_reading_premium"  // levels 4–28, subscription-gated

    /** What the phonics plan unlocks (Phonics Journey, including Sound Groups). */
    val PHONICS_PLAN = setOf(PHONICS_READING, PHONICS_READING_PREMIUM, LETTER_PHONICS) // Letter Sounds is level 1
    // ── Age 5–7: Word Adventure ───────────────────────────────────────
    const val VOCABULARY_ANIMALS        = "vocabulary_animals"
    const val VOCABULARY_FRUITS         = "vocabulary_fruits"
    const val VOCABULARY_BIRDS          = "vocabulary_birds"
    const val VOCABULARY_VEGETABLES     = "vocabulary_vegetables"
    const val VOCABULARY_COLORS         = "vocabulary_colors"
    const val VOCABULARY_SHAPES         = "vocabulary_shapes"
    const val VOCABULARY_VEHICLES       = "vocabulary_vehicles"
    const val ARTICLES_A_AN             = "articles_a_an"
    const val SIGHT_WORDS               = "sight_words"
    const val OPPOSITES_WORD            = "opposites_word"
    const val MATCH_WORD_WITH_PICTURE   = "match_word_with_picture"
    const val ARTICLES_CHOICE           = "articles_choice"
    const val SIGHT_WORD_CHOICE         = "sight_word_choice"
    const val MISSING_LETTER_57         = "missing_letter_5_7"
    const val SINGULAR_PLURAL           = "singular_plural"
    const val COLORING_WORDS            = "coloring_words"
    const val LISTEN_AND_SELECT         = "listen_and_select"
    const val WORD_JIGSAW               = "word_jigsaw"

    // ── Age 6–8: Sentence Builder ─────────────────────────────────────
    const val READ_LISTEN_PREMIUM_UNIT         = "read_listen_premium_unit"
    const val READ_LISTEN           = "read_listen"
    const val GRAMMAR_NOUNS             = "grammar_nouns"
    const val GRAMMAR_VERBS             = "grammar_verbs"
    const val GRAMMAR_ADJECTIVES        = "grammar_adjectives"
    const val GRAMMAR_PRONOUNS          = "grammar_pronouns"
    const val ONE_WORD_ANSWER           = "one_word_answer"
    const val SENTENCE_CHECK            = "sentence_check"
    const val FILL_MISSING_WORD         = "fill_missing_word"
    const val CHOOSE_RIGHT_SENTENCE     = "choose_right_sentence"
    const val MATCH_THE_PICTURE         = "match_the_picture"
    const val WHICH_SENTENCE_RIGHT      = "which_sentence_sounds_right"
    const val FIND_CORRECT_WRITING      = "find_correct_writing"
    const val SENTENCE_BUILDER          = "sentence_builder"
    const val GRAMMAR_DRILL_AGREEMENT   = "grammar_drill_agreement"   // 2.2a He/She/It
    const val GRAMMAR_DRILL_HAS_HAVE    = "grammar_drill_has_have"    // 4.1a has/have
    const val GRAMMAR_CHALLENGE_BEGINNER = "grammar_challenge_beginner"
    const val GRAMMAR_CHALLENGE_MEDIUM  = "grammar_challenge_medium"
    const val GRAMMAR_CHALLENGE_ADVANCED = "grammar_challenge_advanced"
    const val FILL_THE_BLANKS           = "fill_the_blanks"

    /**
     * Age-map tiles that open a page where the child still has to PICK something (a unit, a level, a setup,
     * a sub-activity). With the "free day, then one activity" model these tiles never block by themselves:
     * the "free activity used" popup comes at the pick, inside. GRAMMAR_NOUNS is here because both the
     * Grammar Basics and Grammar Challenge tiles carry it.
     */
    val PICKER_TILES = setOf(
        LETTER_RECOGNITION, FILL_THE_BLANK_LETTER, ARRANGE_LETTER_SEQUENCE,
        OPPOSITES_WORD, SINGULAR_PLURAL,
        READ_LISTEN, ONE_WORD_ANSWER, FILL_MISSING_WORD, SENTENCE_CHECK, SENTENCE_BUILDER,
        GRAMMAR_NOUNS,
    )
}
