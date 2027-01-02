package com.javiervav.librarycatalog.presentation.booklist

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.common.LoadingMoreIndicator
import com.javiervav.librarycatalog.presentation.common.NextPageError
import com.javiervav.librarycatalog.presentation.search.CenteredMessage

/**
 * In place of the cards when "only available" hides every loaded book (filtro-tematicas.md,
 * section 7). [total] is the number of books of the list, used once all of them have been loaded.
 */
@Composable
internal fun NoVisibleBooksContent(
    content: NoVisibleBooks,
    total: Int,
    reviewed: ReviewedUIModel?,
    onRetryClick: () -> Unit,
    onShowAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (content) {
        NoVisibleBooks.SEARCHING -> SearchingAvailableBooks(reviewed, modifier)
        NoVisibleBooks.FAILED -> Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (reviewed != null) ReviewedBooks(reviewed)
            NextPageError(onRetryClick = onRetryClick)
        }
        NoVisibleBooks.NONE_AVAILABLE -> FilterResultMessage(
            iconRes = R.drawable.ic_block,
            text = pluralStringResource(R.plurals.filter_none_available, total, total),
            actionRes = R.string.filter_show_all,
            onActionClick = onShowAllClick,
            modifier = modifier,
        )
    }
}

/** The catalog filters leave no book. */
@Composable
internal fun NoFilteredBooksMessage(
    @StringRes textRes: Int,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FilterResultMessage(
        iconRes = R.drawable.ic_tune,
        text = stringResource(textRes),
        actionRes = R.string.filter_clear,
        onActionClick = onClearClick,
        modifier = modifier,
    )
}

/**
 * Footer while "only available" has more books to look at. It stays from one page to the next, so
 * screen readers hear it once and not with every page.
 */
@Composable
internal fun SearchingMoreIndicator(modifier: Modifier = Modifier) {
    val announcement = stringResource(R.string.filter_searching_announcement)
    Box(
        modifier = modifier.semantics {
            liveRegion = LiveRegionMode.Polite
            contentDescription = announcement
        },
    ) {
        LoadingMoreIndicator()
    }
}

/** No available book found yet: never "0 disponibles". */
@Composable
private fun SearchingAvailableBooks(reviewed: ReviewedUIModel?, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 32.dp, end = 32.dp, bottom = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
        // The text does not change from page to page, so it is announced once.
        Text(
            text = stringResource(R.string.filter_searching_available),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (reviewed != null) ReviewedBooks(reviewed)
    }
}

@Composable
private fun FilterResultMessage(
    @DrawableRes iconRes: Int,
    text: String,
    @StringRes actionRes: Int,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CenteredMessage(
        icon = ImageVector.vectorResource(iconRes),
        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
        title = text,
        text = null,
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
    ) {
        FilledTonalButton(onClick = onActionClick, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(actionRes))
        }
    }
}
