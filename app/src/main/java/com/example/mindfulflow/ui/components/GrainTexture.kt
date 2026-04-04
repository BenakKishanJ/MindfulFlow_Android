package com.example.mindfulflow.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.example.mindfulflow.R
import com.example.mindfulflow.ui.theme.Canvas
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

/**
 * A subtle charcoal-grain texture overlay using a noise PNG at ~8% alpha.
 *
 * Apply this as the last child in a Box with fillMaxSize() to add warmth
 * to any surface. Works best on solid-colored backgrounds.
 *
 * @param modifier Modifier applied to the texture image
 * @param alpha Opacity of the texture (default: 0.08)
 */
@Composable
fun GrainTexture(
    modifier: Modifier = Modifier,
    alpha: Float = 0.08f
) {
    Image(
        painter = painterResource(id = R.drawable.grain_texture),
        contentDescription = null,
        modifier = modifier.fillMaxSize(),
        contentScale = ContentScale.Crop,
        alpha = alpha,
        colorFilter = ColorFilter.tint(androidx.compose.ui.graphics.Color.Black.copy(alpha = alpha))
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2, widthDp = 300, heightDp = 300)
@Composable
private fun GrainTexturePreview() {
    MindfulFlowTheme {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier.fillMaxSize(),
            content = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Canvas)
                )
                GrainTexture()
            }
        )
    }
}
