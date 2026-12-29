package com.javiervav.librarycatalog.presentation.comicnews

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.ErrorUIModel

/**
 * Design states 7 and 8. Announced with high priority (visual-criteria.md, sections 6 and 7;
 * busqueda-y-resultados.md, "Accesibilidad").
 */
@Composable
internal fun ComicNewsError(error: ErrorUIModel, onRetryClick: () -> Unit, modifier: Modifier = Modifier) {
    val (title, text) = when (error) {
        ErrorUIModel.NoConnection ->
            R.string.comicnews_error_no_connection_title to R.string.comicnews_error_no_connection_text
        ErrorUIModel.ServiceUnavailable ->
            R.string.comicnews_error_service_title to R.string.comicnews_error_service_text
    }
    ComicNewsMessage(
        title = stringResource(title),
        text = stringResource(text),
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Assertive },
    ) {
        FilledTonalButton(onClick = onRetryClick, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.comicnews_action_retry))
        }
    }
}

/** Centred title and text, without icon (mockup). Also design states 9 and 10. */
@Composable
internal fun ComicNewsMessage(
    title: String,
    text: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        action?.invoke()
    }
}
