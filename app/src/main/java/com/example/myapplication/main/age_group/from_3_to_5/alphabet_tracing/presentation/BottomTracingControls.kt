package com.example.myapplication.main.age_group.from_3_to_5.alphabet_tracing.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.myapplication.R
import com.example.myapplication.data.model.DeviceInfo
import com.example.myapplication.main.common.buttons.KidsActionButton
import com.example.myapplication.main.common.isPortraitNow
import com.example.myapplication.ui.theme.ButtonType
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens12
import com.example.myapplication.ui.theme.AppDimens.Dimens8


@Composable
fun BottomTracingControls(
    onClear: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPractice: (() -> Unit)? = null
) {
    if (isPortraitNow()) {
        // Upright there is no room for four buttons in one line: Clear / Practice (full size) on top, Previous / Next below
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = Dimens16).padding(bottom = Dimens16, top = Dimens8),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens12)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens16, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KidsActionButton(
                    text = stringResource(R.string.clear),
                    icon = Icons.Rounded.Refresh,
                    type = ButtonType.PINK,
                    onClick = onClear
                )
                if (onPractice != null) {
                    KidsActionButton(
                        text = stringResource(R.string.practice),
                        icon = Icons.Rounded.Edit,
                        type = ButtonType.GREEN,
                        onClick = onPractice
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                KidsActionButton(
                    text = stringResource(R.string.previous),
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    type = ButtonType.ORANGE,
                    onClick = onPrevious
                )
                Spacer(modifier = Modifier.weight(1f))
                KidsActionButton(
                    text = stringResource(R.string.next),
                    icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    type = ButtonType.ORANGE,
                    onClick = onNext,
                    isIconStart = false
                )
            }
        }
        return
    }
    Row(
        modifier = Modifier.padding(start = DeviceInfo.screenHorizontalPadding(), end = Dimens16).padding(bottom = Dimens16,top = Dimens8),
        verticalAlignment = Alignment.Bottom
    ) {
        KidsActionButton(
            text = stringResource(R.string.previous),
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
            type = ButtonType.ORANGE,
            onClick = onPrevious
        )

        Spacer(modifier = Modifier.weight(1f))

        KidsActionButton(
            text = stringResource(R.string.clear),
            icon = Icons.Rounded.Refresh,
            type = ButtonType.PINK,
            onClick = onClear,
            isSmall = true
        )

        if (onPractice != null) {
            Spacer(modifier = Modifier.width(Dimens16))

            KidsActionButton(
                text = stringResource(R.string.practice),
                icon = Icons.Rounded.Edit,
                type = ButtonType.GREEN,
                onClick = onPractice,
                isSmall = true
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        KidsActionButton(
            text = stringResource(R.string.next),
            icon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            type = ButtonType.ORANGE,
            onClick = onNext,
            isIconStart = false
        )
    }
}