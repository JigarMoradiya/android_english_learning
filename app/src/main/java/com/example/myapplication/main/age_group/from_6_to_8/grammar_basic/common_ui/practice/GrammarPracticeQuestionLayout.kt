package com.example.myapplication.main.age_group.from_6_to_8.grammar_basic.common_ui.practice
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionState
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryOptionTile
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryPhotoFrame
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import androidx.core.text.toSpanned
import com.example.myapplication.main.common.FeedbackText
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.GrammarPortraitBody
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.GrammarPortraitPhoto
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.grammarPhotoFit
import com.example.myapplication.main.common.buttons.KidsOptionButton
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.grammarBasicOptionsHeight
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled

@Composable
fun GrammarPracticeQuestionLayout(
    imageRes: Int,
    question: String,
    instructionText: String,
    options: List<String>,
    feedbackTitle: String?,
    feedbackSubTitle: String?,
    isAnswerCorrect: Boolean,
    isFeedbackVisible: Boolean,
    optionTypeProvider: (String) -> ButtonType,
    onOptionTap: (String) -> Unit,
    isOptionDisabled: Boolean,
    modifier: Modifier = Modifier,
    footer: (@Composable () -> Unit)? = null // upright only: sits under the options (the Next button)
) {
    if (isPortraitNow()) {
        PortraitQuestion(
            imageRes = imageRes,
            question = question,
            instructionText = instructionText,
            options = options,
            feedbackTitle = feedbackTitle,
            feedbackSubTitle = feedbackSubTitle,
            isAnswerCorrect = isAnswerCorrect,
            isFeedbackVisible = isFeedbackVisible,
            optionTypeProvider = optionTypeProvider,
            onOptionTap = onOptionTap,
            isOptionDisabled = isOptionDisabled,
            footer = footer,
            modifier = modifier
        )
        return
    }
    Row(
        modifier = Modifier.fillMaxSize()
    ) {

        LeftSection(
            imageRes = imageRes,
            question = question,
            modifier = Modifier.weight(1f)
        )

        RightSection(
            instructionText = instructionText,
            options = options,
            feedbackTitle = feedbackTitle,
            feedbackSubTitle = feedbackSubTitle,
            isAnswerCorrect = isAnswerCorrect,
            isFeedbackVisible = isFeedbackVisible,
            optionTypeProvider = optionTypeProvider,
            onOptionTap = onOptionTap,
            isOptionDisabled = isOptionDisabled,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun LeftSection(
    imageRes: Int,
    question: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        // The picture in a taped photo frame
        StoryPhotoFrame(modifier = Modifier.fillMaxHeight(0.64f).aspectRatio(1f)) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // The word / sentence in a card
        Text(
            text = question,
            style = MaterialTheme.typography.titleMedium.scaled().baloo(),
            color = PlayPalette.Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(bottom = 4.dp)
                .flashCard(Color(0xFFFF8A3D), corner = 16.dp, lipSize = 4.dp)
                .padding(horizontal = 18.dp, vertical = 6.dp)
        )

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RightSection(
    instructionText: String,
    options: List<String>,
    feedbackTitle: String?,
    feedbackSubTitle: String?,
    isAnswerCorrect: Boolean,
    isFeedbackVisible: Boolean,
    optionTypeProvider: (String) -> ButtonType,
    onOptionTap: (String) -> Unit,
    isOptionDisabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxHeight(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = AnnotatedString.fromHtml(instructionText),
            style = MaterialTheme.typography.bodyLarge.scaled(),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            color = Color.Black.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(Dimens8))

        val answered = options.any { optionTypeProvider(it).let { t -> t == ButtonType.GREEN || t == ButtonType.RED } }
        options.forEachIndexed { i, option ->
            val type = optionTypeProvider(option)
            val state = when {
                type == ButtonType.GREEN -> StoryOptionState.Right
                type == ButtonType.RED -> StoryOptionState.Wrong
                answered -> StoryOptionState.Dim
                else -> StoryOptionState.Idle
            }
            StoryOptionTile(
                text = option.replaceFirstChar { it.uppercase() },
                state = state,
                index = i,
                enabled = !isOptionDisabled,
                onClick = { onOptionTap(option) },
                modifier = Modifier.fillMaxWidth(0.7f)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        FeedbackText(
            title = feedbackTitle?:"",
            subtitle = feedbackSubTitle?:"",
            isSuccess = isAnswerCorrect,
            isVisible = isFeedbackVisible
        )
    }
}

/**
 * Upright arrangement: the picture on top, the word card, the instruction, the options in a two-column grid
 * (one column when a word is long), the feedback and the Next button, spread over the whole height.
 */
@Composable
private fun PortraitQuestion(
    imageRes: Int,
    question: String,
    instructionText: String,
    options: List<String>,
    feedbackTitle: String?,
    feedbackSubTitle: String?,
    isAnswerCorrect: Boolean,
    isFeedbackVisible: Boolean,
    optionTypeProvider: (String) -> ButtonType,
    onOptionTap: (String) -> Unit,
    isOptionDisabled: Boolean,
    footer: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier
) {
    // an odd count (three) never leaves a lone orphan tile: those stack full width instead
    val twoColumns = options.size % 2 == 0 && options.all { it.length <= 11 }
    GrammarPortraitBody(modifier) { w, h ->
        GrammarPortraitPhoto(imageRes, grammarPhotoFit(w, h, if (twoColumns) 420.dp else 560.dp))

        Text(
            text = question,
            style = MaterialTheme.typography.titleLarge.scaled().baloo(),
            color = PlayPalette.Ink,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(bottom = 4.dp)
                .flashCard(Color(0xFFFF8A3D), corner = 16.dp, lipSize = 4.dp)
                .padding(horizontal = 22.dp, vertical = 8.dp)
        )

        Text(
            text = AnnotatedString.fromHtml(instructionText),
            style = MaterialTheme.typography.bodyLarge.scaled(),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium,
            color = Color.Black.copy(alpha = 0.8f)
        )

        val answered = options.any { optionTypeProvider(it).let { t -> t == ButtonType.GREEN || t == ButtonType.RED } }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(Dimens8),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            options.withIndex().chunked(if (twoColumns) 2 else 1).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens12)
                ) {
                    rowItems.forEach { (i, option) ->
                        val type = optionTypeProvider(option)
                        val state = when {
                            type == ButtonType.GREEN -> StoryOptionState.Right
                            type == ButtonType.RED -> StoryOptionState.Wrong
                            answered -> StoryOptionState.Dim
                            else -> StoryOptionState.Idle
                        }
                        StoryOptionTile(
                            text = option.replaceFirstChar { it.uppercase() },
                            state = state,
                            index = i,
                            enabled = !isOptionDisabled,
                            onClick = { onOptionTap(option) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1 && twoColumns) Spacer(Modifier.weight(1f))
                }
            }
        }

        FeedbackText(
            title = feedbackTitle ?: "",
            subtitle = feedbackSubTitle ?: "",
            isSuccess = isAnswerCorrect,
            isVisible = isFeedbackVisible
        )

        footer?.invoke()
    }
}
