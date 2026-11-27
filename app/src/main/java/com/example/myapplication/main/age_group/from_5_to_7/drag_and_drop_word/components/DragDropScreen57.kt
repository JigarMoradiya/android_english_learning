package com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.main.common.flashCard
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.example.myapplication.main.age_group.from_5_to_7.drag_and_drop_word.view_model.DragDropWordViewModel57
import com.example.myapplication.main.common.getImageResFromWord
import com.example.myapplication.ui.theme.AppDimens.Dimens16
import com.example.myapplication.ui.theme.AppDimens.Dimens50
import com.example.myapplication.utils.extensions.scaled

@Composable
fun DragDropScreen57(
    viewModel: DragDropWordViewModel57,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(Modifier.weight(1f))

            getImageResFromWord(viewModel.targetWord)?.let {
                // The picture on a white card
                Box(Modifier.fillMaxHeight(0.2f).padding(bottom = 5.dp).flashCard(Color(0xFFFF5C8A), 16.dp, 5.dp).padding(6.dp)) {
                    Image(
                        painter = painterResource(it),
                        contentDescription = null,
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                Spacer(modifier = Modifier.height(Dimens16.scaled()))
            }

            // -------------------------
            // WORD SLOTS
            // -------------------------
            DragDrop57TopSlots(viewModel)

            Spacer(modifier = Modifier.height(Dimens50))

            // -------------------------
            // LETTER POOL
            // -------------------------
            DragDrop57BottomPool(viewModel)

            Spacer(Modifier.weight(1f))
        }


    }
}