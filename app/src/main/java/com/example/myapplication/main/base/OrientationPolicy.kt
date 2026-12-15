package com.example.myapplication.main.base

import android.content.pm.ActivityInfo
import androidx.compose.runtime.mutableStateListOf
import com.example.myapplication.main.base.nav.RouteNavigation

/**
 * Which screens may rotate to portrait.
 *
 * The app was built landscape-only, so a screen is added to [portraitReady] only once it has a
 * portrait layout. Every other screen keeps the landscape lock it always had, so nothing that
 * has not been converted can appear sideways. The activity handles configuration changes itself
 * (see the manifest), so rotating never recreates it and a running activity keeps its state.
 */
object OrientationPolicy {

    private val portraitReady: Set<String> = setOf(
        RouteNavigation.AgeCategories.route,
        // ── App shell ──
        RouteNavigation.Onboarding.route,
        RouteNavigation.Settings.route,
        RouteNavigation.AccessPlan.route,
        RouteNavigation.StickerBook.route,
        RouteNavigation.ParentProgress.route,
        // ── 6-8 sentence screens ──
        RouteNavigation.SentenceProgress.route,
        RouteNavigation.SentenceUnitList.route,
        RouteNavigation.SentenceLessonList.route,
        RouteNavigation.ReadAndListen.route,
        RouteNavigation.OneWordAnswer.route,
        RouteNavigation.FillTheMissingWord.route,
        RouteNavigation.ChooseTheRightSentence.route,
        RouteNavigation.MatchThePicture.route,
        RouteNavigation.WhichSentenceSoundRight.route,
        RouteNavigation.FindTheCorrectWriting.route,
        RouteNavigation.SentenceCheck.route,
        RouteNavigation.SentenceBuilder.route,
        // ── 5-7 screens ──
        RouteNavigation.SightWords.route,
        RouteNavigation.SightWordSpeed.route,
        RouteNavigation.ArticlesAAn.route,
        RouteNavigation.ArticlesAAnExample.route,
        RouteNavigation.VocabularyBuilding.route,
        RouteNavigation.VocabularyDetail.route,
        RouteNavigation.OppositeWords.route,
        RouteNavigation.OppositeWordActivities.route,
        RouteNavigation.MatchOpposites.route,
        RouteNavigation.SingularPlural.route,
        RouteNavigation.SingularPluralActivities.route,
        RouteNavigation.MatchSingularPlural.route,
        RouteNavigation.WordJigsaw.route,
        RouteNavigation.MissingLetterMedium.route,
        RouteNavigation.ColoringWord.route,
        // ── 6-8 grammar screens ──
        RouteNavigation.GrammarBasic.route,
        RouteNavigation.GrammarBasicNoun.route,
        RouteNavigation.GrammarBasicVerb.route,
        RouteNavigation.GrammarBasicAdjectives.route,
        RouteNavigation.GrammarBasicPronouns.route,
        RouteNavigation.GrammarBasicNounPractice.route,
        RouteNavigation.GrammarBasicVerbPractice.route,
        RouteNavigation.GrammarBasicAdjectivesPractice.route,
        RouteNavigation.GrammarBasicPronounsPractice.route,
        RouteNavigation.GrammarDrillAgreement.route,
        RouteNavigation.GrammarDrillHasHave.route,
        RouteNavigation.MixedGrammarChallenge.route,
        RouteNavigation.MixedGrammarBeginner.route,
        RouteNavigation.MixedGrammarAdvanced.route,
        RouteNavigation.TapTheWord.route,
        RouteNavigation.GrammarMultipleChoice.route,
        RouteNavigation.DragToGrammarBucket.route,
        RouteNavigation.FixTheSentence.route,
        RouteNavigation.GrammarSentenceBuilder.route,
        RouteNavigation.GrammarFillTheBlanks.route,
        // ── Age menus (the road runs down the screen upright) ──
        RouteNavigation.AgeGroup3to5.route,
        RouteNavigation.AgeGroup5to7.route,
        RouteNavigation.AgeGroup6to8.route,
        // ── Phonics ──
        RouteNavigation.LetterSoundsIntro.route,
        RouteNavigation.LetterSoundsPractice.route,
        RouteNavigation.ShortVowelsIntro.route,
        RouteNavigation.ShortVowelsLearn.route,
        RouteNavigation.ShortVowelsPractice.route,
        RouteNavigation.BlendingIntro.route,
        RouteNavigation.BlendingLearn.route,
        RouteNavigation.BlendingPractice.route,
        RouteNavigation.CvcWordsIntro.route,
        RouteNavigation.CvcWordsLearn.route,
        RouteNavigation.CvcWordsPractice.route,
        RouteNavigation.FirstSentencesIntro.route,
        RouteNavigation.WordFamiliesIntro.route,
        RouteNavigation.WordFamiliesLearn.route,
        RouteNavigation.WordFamiliesPractice.route,
        RouteNavigation.ShortVowelRulesIntro.route,
        RouteNavigation.ShortVowelRulesLearn.route,
        RouteNavigation.ShortVowelRulesPractice.route,
        RouteNavigation.OpenSyllableIntro.route,
        RouteNavigation.OpenSyllableLearn.route,
        RouteNavigation.OpenSyllablePractice.route,
        RouteNavigation.VowelTeamsIntro.route,
        RouteNavigation.VowelTeamsLearn.route,
        RouteNavigation.VowelTeamsPractice.route,
        RouteNavigation.BeginningBlendsIntro.route,
        RouteNavigation.BeginningBlendsLearn.route,
        RouteNavigation.BeginningBlendsPractice.route,
        RouteNavigation.EndingBlendsIntro.route,
        RouteNavigation.EndingBlendsLearn.route,
        RouteNavigation.EndingBlendsPractice.route,
        RouteNavigation.DigraphsIntro.route,
        RouteNavigation.DigraphsLearn.route,
        RouteNavigation.DigraphsPractice.route,
        RouteNavigation.SpecialEndingsIntro.route,
        RouteNavigation.SpecialEndingsLearn.route,
        RouteNavigation.SpecialEndingsPractice.route,
        RouteNavigation.MagicEIntro.route,
        RouteNavigation.MagicELearn.route,
        RouteNavigation.MagicEPractice.route,
        RouteNavigation.DiphthongsIntro.route,
        RouteNavigation.DiphthongsLearn.route,
        RouteNavigation.DiphthongsPractice.route,
        RouteNavigation.RControlledIntro.route,
        RouteNavigation.RControlledLearn.route,
        RouteNavigation.RControlledPractice.route,
        RouteNavigation.IghGhIntro.route,
        RouteNavigation.IghGhLearn.route,
        RouteNavigation.IghGhPractice.route,
        RouteNavigation.YAsVowelIntro.route,
        RouteNavigation.YAsVowelLearn.route,
        RouteNavigation.YAsVowelPractice.route,
        RouteNavigation.ThreeLetterBlendsIntro.route,
        RouteNavigation.ThreeLetterBlendsLearn.route,
        RouteNavigation.ThreeLetterBlendsPractice.route,
        RouteNavigation.SoftCSoftGIntro.route,
        RouteNavigation.SoftCSoftGLearn.route,
        RouteNavigation.SoftCSoftGPractice.route,
        RouteNavigation.SilentLettersIntro.route,
        RouteNavigation.SilentLettersLearn.route,
        RouteNavigation.SilentLettersPractice.route,
        RouteNavigation.WordEndingsIntro.route,
        RouteNavigation.WordEndingsLearn.route,
        RouteNavigation.WordEndingsPractice.route,
        RouteNavigation.PrefixesIntro.route,
        RouteNavigation.PrefixesLearn.route,
        RouteNavigation.PrefixesPractice.route,
        RouteNavigation.SuffixesIntro.route,
        RouteNavigation.SuffixesLearn.route,
        RouteNavigation.SuffixesPractice.route,
        RouteNavigation.ContractionsIntro.route,
        RouteNavigation.ContractionsLearn.route,
        RouteNavigation.ContractionsPractice.route,
        RouteNavigation.ConsonantLeIntro.route,
        RouteNavigation.ConsonantLeLearn.route,
        RouteNavigation.ConsonantLePractice.route,
        RouteNavigation.CompoundWordsIntro.route,
        RouteNavigation.CompoundWordsLearn.route,
        RouteNavigation.CompoundWordsPractice.route,
        RouteNavigation.SyllableDivisionIntro.route,
        RouteNavigation.SyllableDivisionLearn.route,
        RouteNavigation.SyllableDivisionPractice.route,
        RouteNavigation.StarWordsIntro.route,
        RouteNavigation.StarWordsLearn.route,
        RouteNavigation.StarWordsPractice.route,
        RouteNavigation.PhonicsReadingLevels.route,
        RouteNavigation.PhonicsComparisons.route,
        RouteNavigation.PhonicsComparison.route,
        RouteNavigation.ReadingLadder.route,
        RouteNavigation.WordDetective.route,
        RouteNavigation.SuperQuiz.route,
        RouteNavigation.PhonicsListen.route,
        RouteNavigation.LevelWorksheets.route,
        RouteNavigation.WorksheetViewer.route,
        RouteNavigation.LetterPhonicsSoundRoute.route,
        RouteNavigation.FirstSentencesMenu.route,
        RouteNavigation.FirstSentencesHelpers.route,
        RouteNavigation.FirstSentencesBuild.route,
        RouteNavigation.FirstSentencesRead.route,
        RouteNavigation.FirstSentencesPicture.route,
        RouteNavigation.FirstSentencesMissing.route,
    )

    /**
     * True while a sheet or dialog that is still landscape-only is open on top of a portrait-ready
     * screen (paywall, daily limit, parental gate...). Removed screen by screen as they are converted.
     */
    private val overlayHolders = mutableStateListOf<String>()
    val landscapeOnlyOverlayOpen: Boolean get() = overlayHolders.isNotEmpty()

    fun holdLandscape(tag: String) { if (tag !in overlayHolders) overlayHolders.add(tag) }
    fun releaseLandscape(tag: String) { overlayHolders.remove(tag) }

    fun requestedOrientation(route: String?): Int {
        val canRotate = route != null && route in portraitReady && !landscapeOnlyOverlayOpen
        return if (canRotate) ActivityInfo.SCREEN_ORIENTATION_USER else ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE
    }
}
