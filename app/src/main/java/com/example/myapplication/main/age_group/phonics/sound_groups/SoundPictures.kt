package com.example.myapplication.main.age_group.phonics.sound_groups

import android.content.res.Resources
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Pictures for the Sound Groups pages, decoded off the main thread at the file's own size and kept.
// The word pictures live in res/drawable, so painterResource would blow each one up to the screen's
// density (860 px becomes 2365 px) on the main thread, which froze every page as it opened.

private val pictureCache = object : LruCache<Int, ImageBitmap>(40 * 1024 * 1024) {
    override fun sizeOf(key: Int, value: ImageBitmap) = value.width * value.height * 4
}

private suspend fun loadPicture(resources: Resources, res: Int): ImageBitmap? = pictureCache.get(res) ?: withContext(Dispatchers.IO) {
    BitmapFactory.decodeResource(resources, res, BitmapFactory.Options().apply { inScaled = false })
        ?.also { it.prepareToDraw() }
        ?.asImageBitmap()
        ?.also { pictureCache.put(res, it) }
}

/** The picture, or null for the split second before it is ready. */
@Composable
internal fun rememberPicture(res: Int): ImageBitmap? {
    val resources = LocalContext.current.resources
    var picture by remember(res) { mutableStateOf(pictureCache.get(res)) }
    LaunchedEffect(res) { if (picture == null) picture = loadPicture(resources, res) }
    return picture
}

/** Gets pictures ready before the page that shows them is opened. */
internal suspend fun preloadPictures(resources: Resources, ids: List<Int>) {
    ids.forEach { loadPicture(resources, it) }
}
