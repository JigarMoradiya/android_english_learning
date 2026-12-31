package com.example.myapplication.main.common.buttons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens14
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens2
import com.example.myapplication.ui.theme.AppDimens.Dimens4
import com.example.myapplication.ui.theme.AppDimens.Dimens8
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.getButtonColors
import com.example.myapplication.utils.extensions.scaled


@Composable
fun KidsLabel(txt: String,type: ButtonType = ButtonType.PURPLE) {
    val colors = getButtonColors(type)
    Box(
        modifier = Modifier.padding(end = Dimens16)
    ) {

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(100.dp))
                .background(colors.gradient)
                // wide enough for the two circles to sit beside the text, not over its last letter
                .padding(horizontal = Dimens14, vertical = Dimens4)
        ) {

            Box(
                modifier = Modifier
                    .matchParentSize()
            ) {

                // top right
                Box(
                    modifier = Modifier
                        .size(Dimens12)
                        .align(Alignment.TopEnd)
                        .offset(x = Dimens12, y = -Dimens2)
                        .background(
                            Color.White.copy(alpha = 0.2f),
                            CircleShape
                        )
                )


                // small dot
                Box(
                    modifier = Modifier
                        .size(Dimens8)
                        .align(Alignment.CenterEnd)
                        .offset(x = Dimens14)
                        .background(
                            Color.White.copy(alpha = 0.25f),
                            CircleShape
                        )
                )
            }

            Text(
                text = txt,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium.scaled(),
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}