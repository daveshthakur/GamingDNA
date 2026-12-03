package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.SteamBlueLight
import com.example.ui.theme.SteamDarkBg
import com.example.ui.theme.SteamGreenHighlight

/**
 * Reusable finalized GamingDNA brand logo mark for in-app headers and hero gateways.
 * Renders the flat-vector DNA double-helix + game controller emblem inside a precision-framed
 * dark obsidian container with a subtle cyan-to-lime edge highlight.
 */
@Composable
fun GamingDnaBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 42.dp,
    cornerRadius: Dp = 10.dp,
    borderWidth: Dp = 1.2.dp,
    contentDescription: String = "GamingDNA Logo",
    testTagName: String = "gaming_dna_brand_mark"
) {
    val shape = RoundedCornerShape(cornerRadius)
    val accentBorder = Brush.linearGradient(
        colors = listOf(
            SteamBlueLight.copy(alpha = 0.75f),
            SteamGreenHighlight.copy(alpha = 0.65f)
        )
    )

    Surface(
        shape = shape,
        color = SteamDarkBg,
        border = BorderStroke(borderWidth, accentBorder),
        modifier = modifier
            .size(size)
            .testTag(testTagName)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_gaming_dna_logo),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
