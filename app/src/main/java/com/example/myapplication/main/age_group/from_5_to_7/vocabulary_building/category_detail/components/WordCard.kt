package com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.category_detail.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.darker
import com.example.myapplication.main.age_group.from_5_to_7.vocabulary_building.vocabCard
import com.example.myapplication.main.common.buttons.KidsIconButton
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens40
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.AppDimens.KidIconSmall
import com.example.myapplication.ui.theme.AppDimens.VocabularyImageHeight
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.utils.extensions.scaled


@Composable
fun WordCard(
    buttonType: ButtonType,
    word: String,
    img: String,
    bgColor: Color,
    isColorCategory : Boolean,
    onSpeakClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp)
            // Candy card: white (or the colour itself for the colour words), lip in the category colour
            .vocabCard(
                face = if (isColorCategory) bgColor else Color.White,
                lip = darker(bgColor, if (isColorCategory) 0.3f else 0.1f)
            )
            .clickable {
                onSpeakClick()
            }
            .padding(vertical = Dimens8)
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens8),
            modifier = Modifier.fillMaxWidth()
        ) {

            if (!isColorCategory) {
                val res = getImageResFromWord(img)
                res?.let{
                    Image(
                        painter = painterResource(
                            id = res
                        ),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .height(VocabularyImageHeight)
                    )
                }
            }

            Text(
                text = word,
                style = if (isColorCategory) MaterialTheme.typography.headlineLarge.scaled() else MaterialTheme.typography.titleSmall.scaled(),
                fontWeight = FontWeight.Bold,
                color = when {
                    isColorCategory && word.lowercase() in listOf("white", "beige") -> Color.Black
                    isColorCategory -> Color.White
                    else -> Color.Black
                },
                modifier = Modifier.padding(
                    vertical = if (isColorCategory) Dimens40 else 0.dp
                )
            )
        }

        // 🔊 Speaker icon (top-right)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = Dimens8)
                .background(Color.White.copy(alpha = 0.6f), CircleShape)
        ) {
            KidsIconButton(
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                onClick = { onSpeakClick() },
                type = buttonType,
                size = KidIconSmall
            )
        }
    }
}