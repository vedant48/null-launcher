package com.vedant.nulllauncher.shell.card

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.vedant.nulllauncher.core.designsystem.component.NullCard
import com.vedant.nulllauncher.core.designsystem.component.NullGhostButton
import com.vedant.nulllauncher.core.designsystem.component.NullPill
import com.vedant.nulllauncher.core.designsystem.component.NullPrimaryButton
import com.vedant.nulllauncher.core.designsystem.theme.NullPalette
import com.vedant.nulllauncher.core.designsystem.theme.NullSpacing
import com.vedant.nulllauncher.core.model.ActionConfirmCard
import com.vedant.nulllauncher.core.model.ComparisonCard
import com.vedant.nulllauncher.core.model.GenUiCard
import com.vedant.nulllauncher.core.model.RiskLevel
import com.vedant.nulllauncher.core.model.SummaryCard

@Composable
fun CardHost(
    card: GenUiCard,
    interactive: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (card) {
        is SummaryCard -> SummaryCardView(card, modifier)
        is ComparisonCard -> ComparisonCardView(card, modifier)
        is ActionConfirmCard -> ActionConfirmCardView(card, interactive, onConfirm, onDismiss, modifier)
    }
}

@Composable
fun SummaryCardView(card: SummaryCard, modifier: Modifier = Modifier) {
    NullCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = card.headline,
            style = MaterialTheme.typography.headlineMedium,
            color = NullPalette.Ink,
        )
        Text(
            text = card.body,
            style = MaterialTheme.typography.bodyLarge,
            color = NullPalette.InkMuted,
            modifier = Modifier.padding(top = NullSpacing.xs),
        )
        card.bullets.forEach { bullet ->
            Row(
                modifier = Modifier.padding(top = NullSpacing.xs),
                verticalAlignment = Alignment.Top,
            ) {
                Text(
                    text = "\u2014",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NullPalette.InkFaint,
                    modifier = Modifier.width(NullSpacing.md),
                )
                Text(
                    text = bullet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NullPalette.Ink,
                )
            }
        }
        card.source?.let { source ->
            Text(
                text = source.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = NullPalette.InkFaint,
                modifier = Modifier.padding(top = NullSpacing.md),
            )
        }
    }
}

@Composable
fun ComparisonCardView(card: ComparisonCard, modifier: Modifier = Modifier) {
    NullCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = card.headline,
            style = MaterialTheme.typography.headlineMedium,
            color = NullPalette.Ink,
        )
        if (card.options.isNotEmpty()) {
            Row(modifier = Modifier.padding(top = NullSpacing.md)) {
                Text(
                    text = "",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.weight(0.9f),
                )
                card.options.forEach { option ->
                    Text(
                        text = option,
                        style = MaterialTheme.typography.labelSmall,
                        color = NullPalette.InkMuted,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = NullSpacing.xs),
                color = NullPalette.Hairline,
            )
        }
        card.rows.forEach { row ->
            Row(modifier = Modifier.padding(vertical = NullSpacing.xxs)) {
                Text(
                    text = row.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NullPalette.InkMuted,
                    modifier = Modifier.weight(0.9f),
                )
                row.values.forEach { value ->
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyMedium,
                        color = NullPalette.Ink,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        card.recommendation?.let { recommendation ->
            Text(
                text = recommendation,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = NullPalette.Success,
                modifier = Modifier.padding(top = NullSpacing.md),
            )
        }
    }
}

@Composable
fun ActionConfirmCardView(
    card: ActionConfirmCard,
    interactive: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NullCard(modifier = modifier.fillMaxWidth()) {
        NullPill(
            text = if (card.action.risk == RiskLevel.HIGH) "needs your approval" else "ready",
            tint = if (card.action.risk == RiskLevel.HIGH) NullPalette.Warn else NullPalette.InkMuted,
        )
        Text(
            text = card.headline,
            style = MaterialTheme.typography.headlineMedium,
            color = NullPalette.Ink,
            modifier = Modifier.padding(top = NullSpacing.sm),
        )
        Text(
            text = card.detail,
            style = MaterialTheme.typography.bodyLarge,
            color = NullPalette.InkMuted,
            modifier = Modifier.padding(top = NullSpacing.xs),
        )
        Text(
            text = card.action.target,
            style = MaterialTheme.typography.bodyMedium,
            color = NullPalette.InkFaint,
            modifier = Modifier.padding(top = NullSpacing.sm),
        )
        if (interactive) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = NullSpacing.lg),
                horizontalArrangement = Arrangement.spacedBy(NullSpacing.sm),
            ) {
                NullPrimaryButton(text = "Do it", onClick = onConfirm, modifier = Modifier.weight(1f))
                NullGhostButton(text = "Not now", onClick = onDismiss, modifier = Modifier.weight(1f))
            }
        }
    }
}
