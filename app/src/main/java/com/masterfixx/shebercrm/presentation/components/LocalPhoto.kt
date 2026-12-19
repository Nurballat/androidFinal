package com.masterfixx.shebercrm.presentation.components

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Decodes a photo file off the main thread; null while loading, or when there is no readable file. */
@Composable
fun rememberLocalPhoto(path: String?): ImageBitmap? {
    val photo: State<ImageBitmap?> = produceState<ImageBitmap?>(initialValue = null, path) {
        value = path?.let { file ->
            withContext(Dispatchers.IO) { BitmapFactory.decodeFile(file)?.asImageBitmap() }
        }
    }
    val value by photo
    return value
}
