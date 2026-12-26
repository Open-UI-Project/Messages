package org.openui.sms.ui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import org.openui.sms.data.AppSettings

/** Global "blur / liquid glass" switch from the theme settings. */
@Composable
fun rememberGlassEnabled(): Boolean {
    val context = LocalContext.current
    val settings = remember(context) { AppSettings.getInstance(context) }
    val enabled by settings.blurEnabled.collectAsState()
    return enabled
}

/**
 * Floating translucent surface.
 *
 * * [blurEnabled] = true  → "liquid glass": translucent tint + blurred wallpaper + light edge.
 * * [blurEnabled] = false → the classic plain translucency (no blur, no edge highlight).
 */
@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    blurEnabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = AppTheme.colors
    val context = LocalContext.current
    val settings = remember(context) { AppSettings.getInstance(context) }
    val wallpaperUri by settings.wallpaperUri.collectAsState()
    val canBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(modifier = modifier.clip(shape), contentAlignment = contentAlignment) {
        if (blurEnabled && canBlur && wallpaperUri != null) {
            AsyncImage(
                model = wallpaperUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .blur(radius = 26.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(colors.cardElevated.copy(alpha = 0.60f))
        )
        if (blurEnabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.White.copy(alpha = 0.03f)
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.30f),
                                Color.White.copy(alpha = 0.06f)
                            )
                        ),
                        shape = shape
                    )
            )
        }
        Box(
            modifier = Modifier.padding(contentPadding),
            contentAlignment = contentAlignment,
            content = content
        )
    }
}
