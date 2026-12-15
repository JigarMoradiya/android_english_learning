package com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.medium.drag_to_bucket

import com.example.myapplication.main.common.PlayReactionLayer
import com.example.myapplication.main.common.isPortraitNow
import androidx.compose.foundation.layout.BoxWithConstraints
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryPhotoFrame
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryProgressPill
import com.example.myapplication.main.age_group.from_6_to_8.common.StoryNextButton
import androidx.compose.foundation.layout.width
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Brush
import com.example.myapplication.ui.theme.baloo
import com.example.myapplication.ui.theme.PlayPalette
import com.example.myapplication.main.common.flashCard
import com.example.myapplication.main.common.PlayWallBackdrop
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.myapplication.R
import com.example.myapplication.data.generation.loader.WordDragItem
import com.example.myapplication.data.generation.loader.WrongCorrection
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.data.model.WordType
import com.example.myapplication.main.age_group.from_6_to_8.mixed_grammar_challenge.medium.drag_to_bucket.view_model.DragToGrammarBucketViewModel
import com.example.myapplication.main.common.ActivityCompletePopup
import com.example.myapplication.main.common.BackButtonWithText
import com.example.myapplication.main.common.FeedbackText
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.buttons.KidsLabel
import com.example.myapplication.main.common.getImageResForSentence
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.MatchWordBoxHeight
import com.example.myapplication.ui.theme.AppDimens.mixGrammarMediumBucketMinHeight
import com.example.myapplication.ui.theme.AppDimens.mixGrammarMediumImageSize
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled
import com.example.myapplication.main.common.KidsFloatingShape
import com.example.myapplication.main.common.KidsGradient
import com.example.myapplication.main.common.KidsGradientBackground

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DragToGrammarBucketPage(
    navController: NavController,
    viewModel: DragToGrammarBucketViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var rootCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onGloballyPositioned { rootCoords = it }
    ) {
        PlayWallBackdrop(top = Color(0xFFE3F3FF), bottom = Color(0xFFBFE3FA))
        PlayReactionLayer(isCorrect = if (uiState.showNext) uiState.isAnswerCorrect else null, token = "${uiState.currentIndex}-${if (uiState.showNext) uiState.isAnswerCorrect else null}")

        val question = uiState.currentQuestion ?: return@Box

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            val portrait = isPortraitNow()
            // ── Header ────────────────────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackButtonWithText(
                    // upright the long title would shrink next to the counter, so it keeps just the level (like the Advanced page)
                    title = stringResource(R.string.grammar_challenge_medium).let { if (portrait) it.substringAfterLast(" - ") else it },
                    modifier = Modifier.weight(1f),
                    onBackClick = { navController.popBackStack() }
                )
                StoryProgressPill(
                    current = uiState.currentIndex,
                    total = uiState.questions.size,
                    modifier = Modifier.padding(end = 12.dp)
                )

                // upright, the Next button appears under the buckets once the question is done
                if (!portrait) {
                    StoryNextButton(
                        text = if (uiState.isLastIndex) stringResource(R.string.check_result) else stringResource(R.string.next),
                        enabled = uiState.showNext,
                        onClick = { viewModel.moveToNext() }
                    )
                    Spacer(Modifier.width(maxOf(DeviceInfo.screenHorizontalPadding(), 16.dp)))
                }
            }

            if (portrait) {
                // Upright: picture + sentence on top, the buckets in a two-column grid, the word pool wrapping
                // underneath (all words visible at once). Every piece of state (pool, buckets, drag) lives in the
                // view model, so turning the phone keeps a half-finished question as it is.
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val bucketRows = (question.bucketTypes.size + 1) / 2
                    val bucketMin = ((maxHeight - 360.dp) / bucketRows).coerceIn(mixGrammarMediumBucketMinHeight, 180.dp)
                    val photo = minOf(maxWidth * 0.3f, maxHeight * 0.18f).coerceAtLeast(84.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = Dimens16),
                        verticalArrangement = Arrangement.spacedBy(Dimens12),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(Modifier.weight(0.4f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens12),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            getImageResForSentence(question.imageName)?.let { resId ->
                                StoryPhotoFrame(modifier = Modifier.size(photo)) {
                                    Image(
                                        painter = painterResource(resId),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(Dimens8),
                                horizontalAlignment = Alignment.Start
                            ) {
                                Text(
                                    text = question.sentence,
                                    style = MaterialTheme.typography.titleMedium.scaled().baloo(),
                                    color = PlayPalette.Ink
                                )
                                InstructionBadge()
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens8, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(Dimens8),
                            maxItemsInEachRow = 2
                        ) {
                            question.bucketTypes.forEach { type ->
                                BucketCard(
                                    type = type,
                                    placedWords = uiState.buckets[type] ?: emptyList(),
                                    isComplete = uiState.isQuestionComplete,
                                    label = viewModel.typeLabel(type),
                                    color = viewModel.typeColor(type),
                                    isCorrectlyPlaced = viewModel::isCorrectlyPlaced,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = bucketMin),
                                    onPositioned = { coords ->
                                        val root = rootCoords ?: return@BucketCard
                                        val pos = root.localPositionOf(coords, Offset.Zero)
                                        val sz = coords.size
                                        viewModel.updateBucketFrame(type, Rect(pos.x, pos.y, pos.x + sz.width, pos.y + sz.height))
                                    }
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Dimens8, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(Dimens4)
                        ) {
                            uiState.wordPool.forEach { item ->
                                WordChip(
                                    word = item.word,
                                    isVisible = uiState.draggingItem?.id != item.id,
                                    onPositioned = { coords ->
                                        val root = rootCoords ?: return@WordChip
                                        val pos = root.localPositionOf(coords, Offset.Zero)
                                        val sz = coords.size
                                        viewModel.updateItemFrame(item.id, Rect(pos.x, pos.y, pos.x + sz.width, pos.y + sz.height))
                                    },
                                    onDragStart = { viewModel.startDrag(item) },
                                    onDrag = { delta -> viewModel.updateDrag(delta) },
                                    onDragEnd = { viewModel.endDrag() }
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = uiState.isQuestionComplete,
                            enter = fadeIn() + slideInVertically { it },
                            exit = fadeOut() + slideOutVertically { it }
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(Dimens4)
                            ) {
                                FeedbackText(
                                    title = uiState.feedbackTextRes?.let { stringResource(it) } ?: "",
                                    subtitle = uiState.feedbackSubTextRes?.let { stringResource(it) },
                                    isSuccess = uiState.isAnswerCorrect,
                                    isVisible = uiState.isQuestionComplete
                                )
                                if (!uiState.isAnswerCorrect && uiState.wrongCorrections.isNotEmpty()) {
                                    CorrectionsRow(
                                        corrections = uiState.wrongCorrections,
                                        typeLabel = viewModel::typeLabel,
                                        typeColor = viewModel::typeColor
                                    )
                                }
                                StoryNextButton(
                                    text = if (uiState.isLastIndex) stringResource(R.string.check_result) else stringResource(R.string.next),
                                    enabled = uiState.showNext,
                                    onClick = { viewModel.moveToNext() }
                                )
                            }
                        }

                        Spacer(Modifier.weight(0.4f))
                    }
                }
            } else
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = Dimens16),
                verticalArrangement = Arrangement.spacedBy(Dimens12),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.weight(0.5f))

                if (DeviceInfo.isTablet){
                    getImageResForSentence(question.imageName)?.let { resId ->
                        StoryPhotoFrame(modifier = Modifier.size(mixGrammarMediumImageSize * 1.6f)) {
                            Image(
                                painter = painterResource(resId),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // ── Image + Sentence + Instruction ────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens12),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(Modifier.weight(1f))
                    if (!DeviceInfo.isTablet){
                        getImageResForSentence(question.imageName)?.let { resId ->
                            StoryPhotoFrame(modifier = Modifier.size(mixGrammarMediumImageSize)) {
                                Image(
                                    painter = painterResource(resId),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(Dimens8),
                        horizontalAlignment = if (DeviceInfo.isTablet) {
                            Alignment.CenterHorizontally
                        } else {
                            Alignment.Start
                        }
                    ) {

                        Text(
                            text = question.sentence,
                            style = MaterialTheme.typography.bodyLarge.scaled().baloo(),
                            color = PlayPalette.Ink
                        )

                        InstructionBadge()
                    }

                    Spacer(Modifier.weight(1f))
                }

                // ── Buckets ───────────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens8, Alignment.CenterHorizontally)
                ) {
                    question.bucketTypes.forEach { type ->
                        BucketCard(
                            type = type,
                            placedWords = uiState.buckets[type] ?: emptyList(),
                            isComplete = uiState.isQuestionComplete,
                            label = viewModel.typeLabel(type),
                            color = viewModel.typeColor(type),
                            isCorrectlyPlaced = viewModel::isCorrectlyPlaced,
                            modifier = Modifier.weight(1f),
                            onPositioned = { coords ->
                                val root = rootCoords ?: return@BucketCard
                                val pos = root.localPositionOf(coords, Offset.Zero)
                                val sz = coords.size
                                viewModel.updateBucketFrame(type, Rect(pos.x, pos.y, pos.x + sz.width, pos.y + sz.height))
                            }
                        )
                    }
                }

                // ── Word pool ─────────────────────────────────────────────────
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(Dimens8, Alignment.CenterHorizontally)
                ) {
                    uiState.wordPool.forEach { item ->
                        WordChip(
                            word = item.word,
                            isVisible = uiState.draggingItem?.id != item.id,
                            onPositioned = { coords ->
                                val root = rootCoords ?: return@WordChip
                                val pos = root.localPositionOf(coords, Offset.Zero)
                                val sz = coords.size
                                viewModel.updateItemFrame(item.id, Rect(pos.x, pos.y, pos.x + sz.width, pos.y + sz.height))
                            },
                            onDragStart = { viewModel.startDrag(item) },
                            onDrag = { delta -> viewModel.updateDrag(delta) },
                            onDragEnd = { viewModel.endDrag() }
                        )
                    }
                }

                // ── Feedback + corrections ────────────────────────────────────
                AnimatedVisibility(
                    visible = uiState.isQuestionComplete,
                    enter = fadeIn() + slideInVertically { it },
                    exit = fadeOut() + slideOutVertically { it }
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(Dimens4)
                    ) {
                        FeedbackText(
                            title = uiState.feedbackTextRes?.let { stringResource(it) }?:"",
                            subtitle = uiState.feedbackSubTextRes?.let { stringResource(it) },
                            isSuccess = uiState.isAnswerCorrect,
                            isVisible = uiState.isQuestionComplete
                        )
                        if (!uiState.isAnswerCorrect && uiState.wrongCorrections.isNotEmpty()) {
                            CorrectionsRow(
                                corrections = uiState.wrongCorrections,
                                typeLabel = viewModel::typeLabel,
                                typeColor = viewModel::typeColor
                            )
                        }
                    }
                }

                Spacer(Modifier.weight(0.5f))
            }
        }

        // ── Floating chip ─────────────────────────────────────────────────────
        val dragging = uiState.draggingItem
        val startCenter = uiState.dragStartCenter
        if (dragging != null && startCenter != null) {
            val density = LocalDensity.current
            val dx = with(density) { (startCenter.x + uiState.dragOffset.x).toDp() }
            val dy = with(density) { (startCenter.y + uiState.dragOffset.y).toDp() }
            FloatingWordChip(
                word = dragging.word,
                modifier = Modifier.offset(dx - 40.dp, dy - 20.dp)
            )
        }
        if (uiState.isCompleted) {
            val accuracy = if (uiState.questions.isNotEmpty())
                uiState.score.toDouble() / uiState.questions.size else 0.0
            ActivityCompletePopup(
                stars = when {
                    accuracy >= 0.8 -> 3
                    accuracy >= 0.5 -> 2
                    else -> 1
                },
                score = uiState.score,
                total = uiState.questions.size,
                scoreLabel = stringResource(R.string.correct_answers),
                feedbackTextRes = when {
                    accuracy >= 0.8 -> R.string.feedbackPhrases_1
                    accuracy >= 0.5 -> R.string.feedbackPhrases_2
                    else -> R.string.feedbackPhrases_3
                },
                onNext = { viewModel.restart() },
                nextLabel = stringResource(R.string.want_to_continue),
                dismissLabel = stringResource(R.string.go_back),
                onClose = { navController.popBackStack() }
            )
        }
    }
}

// ── Bucket Card ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BucketCard(
    type: WordType,
    placedWords: List<WordDragItem>,
    isComplete: Boolean,
    label: String,
    color: Color,
    isCorrectlyPlaced: (WordDragItem, WordType) -> Boolean,
    modifier: Modifier = Modifier,
    onPositioned: (LayoutCoordinates) -> Unit
) {
    Column(
        modifier = modifier
            .heightIn(min = mixGrammarMediumBucketMinHeight)
            .padding(bottom = 6.dp)
            .flashCard(color, corner = 20.dp, lipSize = 6.dp)
            .padding(Dimens12)
            .onGloballyPositioned { onPositioned(it) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens8)
    ) {
        // Label pill
        Row(
            modifier = Modifier
                .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.85f), color)), CircleShape)
                .padding(horizontal = Dimens12, vertical = Dimens4),
            horizontalArrangement = Arrangement.spacedBy(Dimens4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = typeIcon(type), contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
            Text(text = label, style = MaterialTheme.typography.bodySmall.scaled(), fontWeight = FontWeight.Bold, color = Color.White)
        }
        // Placed words
        Box(modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = MatchWordBoxHeight), contentAlignment = Alignment.Center) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(Dimens4, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(Dimens4)
            ) {
                placedWords.forEach { item ->
                    val correct = isCorrectlyPlaced(item, type)
                    val chipColor = if (isComplete) (if (correct) Color(0xFF3CCF6E) else Color(0xFFE5484D)) else color
                    Row(
                        modifier = Modifier
                            .padding(bottom = 3.dp)
                            .drawBehind { drawRoundRect(lerp(chipColor, Color.Black, 0.2f), Offset(0f, 3.dp.toPx()), size, CornerRadius(12.dp.toPx())) }
                            .background(chipColor, RoundedCornerShape(12.dp))
                            .padding(horizontal = Dimens8, vertical = Dimens4),
                        horizontalArrangement = Arrangement.spacedBy(Dimens4),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isComplete) {
                            Icon(
                                imageVector = if (correct) {
                                    Icons.Default.CheckCircle
                                } else {
                                    Icons.Default.Cancel
                                },
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(Dimens12)
                            )
                        }
                        Text(item.word.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodySmall.scaled(), fontWeight = FontWeight.SemiBold, color = Color.White)
                    }
                }
            }
        }
    }
}

// ── Word Chip ─────────────────────────────────────────────────────────────────

@Composable
private fun WordChip(
    word: String,
    isVisible: Boolean,
    onPositioned: (LayoutCoordinates) -> Unit,
    onDragStart: () -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    Box(
        modifier = Modifier
            .onGloballyPositioned { onPositioned(it) }
            .padding(bottom = 5.dp)
            .then(if (isVisible) Modifier.drawBehind { drawRoundRect(Color(0xFFCC6A1F), Offset(0f, 5.dp.toPx()), size, CornerRadius(14.dp.toPx())) } else Modifier)
            .background(if (isVisible) Color.White else Color.Transparent, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .pointerInput(word) {
                detectDragGestures(
                    onDragStart = { onDragStart() },
                    onDrag = { change, dragAmount -> change.consume(); onDrag(dragAmount) },
                    onDragEnd = { onDragEnd() },
                    onDragCancel = { onDragEnd() }
                )
            }
    ) {
        if (isVisible) {
            Text(word.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleLarge.scaled().baloo(), color = PlayPalette.Ink)
        }
    }
}

// ── Floating Chip ─────────────────────────────────────────────────────────────

@Composable
private fun FloatingWordChip(word: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .scale(1.1f)
            .shadow(10.dp, RoundedCornerShape(14.dp))
            .drawBehind { drawRoundRect(Color(0xFFCC6A1F), Offset(0f, 5.dp.toPx()), size, CornerRadius(14.dp.toPx())) }
            .background(Color.White, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        Text(word.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.titleLarge.scaled().baloo(), color = PlayPalette.Ink)
    }
}

// ── Instruction Badge ─────────────────────────────────────────────────────────

@Composable
private fun InstructionBadge() {
    Row(
        modifier = Modifier
            .padding(bottom = 4.dp)
            .flashCard(Color(0xFFFF8A3D), corner = 14.dp, lipSize = 4.dp)
            .padding(horizontal = Dimens12, vertical = Dimens4),
        horizontalArrangement = Arrangement.spacedBy(Dimens8),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = Color(0xFF5C6BC0), modifier = Modifier.size(Dimens16))
        Text(AnnotatedString.fromHtml(stringResource(R.string.drag_each_word_to_the_correct_category)), style = MaterialTheme.typography.bodySmall.scaled(), color = Color.Black.copy(alpha = 0.75f))
    }
}

// ── Corrections Row ───────────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CorrectionsRow(
    corrections: List<WrongCorrection>,
    typeLabel: (WordType) -> String,
    typeColor: (WordType) -> Color
) {
    if (isPortraitNow()) {
        // Upright: the corrections wrap onto as many lines as they need, each "wrong -> right" pair kept together
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White.copy(alpha = 0.95f))
                .padding(horizontal = Dimens12, vertical = Dimens8),
            horizontalArrangement = Arrangement.spacedBy(Dimens12, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Dimens8),
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            corrections.forEach { correction ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Dimens4),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CorrectionPair(correction, typeLabel, typeColor)
                }
            }
        }
        return
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = 0.95f))
            .padding(horizontal = Dimens12, vertical = Dimens8),
        horizontalArrangement = Arrangement.spacedBy(Dimens4, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        corrections.forEach { correction ->
            CorrectionPair(correction, typeLabel, typeColor)
        }
    }
}

/** "wrong word -> correct type": three chips side by side (emitted straight into the parent row). */
@Composable
private fun CorrectionPair(
    correction: WrongCorrection,
    typeLabel: (WordType) -> String,
    typeColor: (WordType) -> Color
) {
    Text(
        text = correction.word.replaceFirstChar { it.uppercase() },
        style = MaterialTheme.typography.bodySmall.scaled(),
        fontWeight = FontWeight.SemiBold,
        color = Color.White,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Red.copy(alpha = 0.85f))
            .padding(horizontal = Dimens8, vertical = 2.dp)
    )
    Icon(
        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
        contentDescription = null,
        tint = Color.Black.copy(alpha = 0.4f),
        modifier = Modifier.size(Dimens12)
    )
    val color = typeColor(correction.correctType)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = Dimens8, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(Dimens4),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(imageVector = typeIcon(correction.correctType), contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
        Text(typeLabel(correction.correctType), style = MaterialTheme.typography.bodySmall.scaled(), fontWeight = FontWeight.Bold, color = Color.White)
    }
}

private fun typeIcon(type: WordType): ImageVector = when (type) {
    WordType.NOUN      -> Icons.Default.Image
    WordType.VERB      -> Icons.Default.Edit
    WordType.ADJECTIVE -> Icons.Default.Brush
    WordType.PRONOUN   -> Icons.Default.Person
}
