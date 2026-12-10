package ru.aeroshield.app.eco

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext

/** Original approved mockup artwork; controls and data are rendered independently. */
@Composable
internal fun ReferenceArt(name: String, modifier: Modifier, description: String? = null) {
    val context = LocalContext.current
    val bitmap = remember(context, name) {
        context.assets.open("reference/$name.webp").use { BitmapFactory.decodeStream(it).asImageBitmap() }
    }
    Image(bitmap, contentDescription = description, modifier = modifier, contentScale = ContentScale.Crop)
}
