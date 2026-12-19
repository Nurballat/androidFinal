package com.masterfixx.shebercrm.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.masterfixx.shebercrm.R
import com.masterfixx.shebercrm.domain.model.LeadStatus
import com.masterfixx.shebercrm.presentation.theme.SheberTheme
import com.masterfixx.shebercrm.presentation.theme.Spacing

@get:StringRes
val LeadStatus.labelRes: Int
    get() = when (this) {
        LeadStatus.NEW -> R.string.status_new
        LeadStatus.IN_PROGRESS -> R.string.status_in_progress
        LeadStatus.INSTALLED -> R.string.status_installed
    }

val LeadStatus.color: Color
    @Composable @ReadOnlyComposable get() = when (this) {
        LeadStatus.NEW -> SheberTheme.statusColors.new
        LeadStatus.IN_PROGRESS -> SheberTheme.statusColors.inProgress
        LeadStatus.INSTALLED -> SheberTheme.statusColors.installed
    }

/** Quiet status marker: a colored dot plus text (color is never the only signal). */
@Composable
fun StatusBadge(status: LeadStatus, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.xs + Spacing.xxs)
    ) {
        StatusDot(status.color)
        Text(
            text = stringResource(status.labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** 8 dp dot centered in its slot; wrapped so parents that stretch their child (icon slots) keep it round. */
@Composable
fun StatusDot(color: Color, modifier: Modifier = Modifier) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .requiredSize(8.dp)
                .background(color, CircleShape)
        )
    }
}
