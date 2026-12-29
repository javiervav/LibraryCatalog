package com.javiervav.librarycatalog.presentation.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel

/** Design state 1. */
@Composable
internal fun InitialMessage(modifier: Modifier = Modifier) {
    CenteredMessage(
        icon = ImageVector.vectorResource(R.drawable.ic_search),
        iconTint = MaterialTheme.colorScheme.primary,
        title = stringResource(R.string.search_initial_title),
        text = stringResource(R.string.search_initial_text),
        modifier = modifier,
    )
}

/** Design state 8. */
@Composable
internal fun EmptyMessage(query: String, modifier: Modifier = Modifier) {
    CenteredMessage(
        icon = ImageVector.vectorResource(R.drawable.ic_search),
        iconTint = MaterialTheme.colorScheme.primary,
        title = stringResource(R.string.search_empty_title),
        text = stringResource(R.string.search_empty_text, query),
        modifier = modifier,
    )
}

/** Design states 9 and 10. Announced with high priority (design, "Accesibilidad"). */
@Composable
internal fun ErrorMessage(
    error: ErrorUIModel,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (title, text) = when (error) {
        ErrorUIModel.NoConnection ->
            R.string.search_error_no_connection_title to R.string.search_error_no_connection_text
        ErrorUIModel.ServiceUnavailable ->
            R.string.search_error_service_title to R.string.search_error_service_text
    }
    CenteredMessage(
        icon = ImageVector.vectorResource(R.drawable.ic_error),
        iconTint = MaterialTheme.colorScheme.error,
        title = stringResource(title),
        text = stringResource(text),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Assertive },
    ) {
        Button(
            onClick = onRetryClick,
            modifier = Modifier.heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.search_action_retry))
        }
    }
}

/** With a null [text], [title] is the only text and takes a body style. */
@Composable
internal fun CenteredMessage(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    text: String?,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, end = 32.dp, bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(48.dp),
            tint = iconTint,
        )
        Text(
            text = title,
            style = if (text != null) {
                MaterialTheme.typography.titleLarge
            } else {
                MaterialTheme.typography.bodyLarge
            },
            color = if (text != null) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            textAlign = TextAlign.Center,
        )
        if (text != null) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        action?.invoke()
    }
}
