package com.vedant.nulllauncher.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.vedant.nulllauncher.core.designsystem.theme.NullPalette
import com.vedant.nulllauncher.core.designsystem.theme.NullRadius
import com.vedant.nulllauncher.core.designsystem.theme.NullSpacing

/** Small status chip: agent state, provider, risk. */
@Composable
fun NullPill(
    text: String,
    modifier: Modifier = Modifier,
    tint: Color = NullPalette.InkMuted,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(NullRadius.pill),
        color = Color.Transparent,
        border = BorderStroke(1.dp, NullPalette.Hairline),
    ) {
        Text(
            text = text.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            modifier = Modifier.padding(horizontal = NullSpacing.sm, vertical = NullSpacing.xxs),
        )
    }
}
