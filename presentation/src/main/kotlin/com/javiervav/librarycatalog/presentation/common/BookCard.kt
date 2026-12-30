package com.javiervav.librarycatalog.presentation.common

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R
import com.javiervav.librarycatalog.presentation.search.availableColor

/** What goes under the title, both on screen and spoken. */
enum class BookCardInfo {
    /** Search: one line, "Author · year". */
    AUTHOR_AND_YEAR,

    /** Books of an author: the year alone. */
    YEAR,

    /**
     * Comic theme: the author on one line, with ellipsis, and the year below. A missing part
     * leaves no line. Spoken as in the search.
     */
    AUTHOR_ABOVE_YEAR,
}

@Composable
internal fun BookCard(
    book: BookSummaryUIModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardInfo: BookCardInfo = BookCardInfo.AUTHOR_AND_YEAR,
) {
    val showAuthor = when (cardInfo) {
        BookCardInfo.AUTHOR_AND_YEAR, BookCardInfo.AUTHOR_ABOVE_YEAR -> true
        BookCardInfo.YEAR -> false
    }
    val author = authorText(book).takeIf { showAuthor }
    val spokenAuthorLine = authorYearLine(author, book.year, R.string.search_author_year_spoken)
    val availability = stringResource(
        if (book.isAvailable) R.string.search_available else R.string.search_unavailable,
    )
    // The card reads as one unit: "Title. Author, year. Availability." (design, "Accesibilidad").
    val description = if (spokenAuthorLine != null) {
        stringResource(R.string.search_result_description, book.title, spokenAuthorLine, availability)
    } else {
        stringResource(R.string.search_result_description_no_meta, book.title, availability)
    }
    val shape = RoundedCornerShape(16.dp)
    val openDetailLabel = stringResource(R.string.search_action_open_detail)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClickLabel = openDetailLabel, onClick = onClick)
            .semantics { contentDescription = description },
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .clearAndSetSemantics { },
        ) {
            CoverImage(coverIsbn = book.coverIsbn, localCoverId = book.localCoverId, size = CoverSize.LIST)
            Spacer(Modifier.width(CoverDefaults.ListGap))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                when (cardInfo) {
                    BookCardInfo.AUTHOR_AND_YEAR, BookCardInfo.YEAR ->
                        authorYearLine(author, book.year, R.string.search_author_year)
                            ?.let { MetaLine(it) }
                    BookCardInfo.AUTHOR_ABOVE_YEAR -> {
                        author?.let { MetaLine(it, maxLines = 1) }
                        book.year?.let { MetaLine(it) }
                    }
                }
                Availability(isAvailable = book.isAvailable, text = availability, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

/** "Author" or "Author y otros", or null without an author. */
@Composable
private fun authorText(book: BookSummaryUIModel): String? = book.firstAuthor?.let {
    if (book.hasMoreAuthors) stringResource(R.string.search_author_and_others, it) else it
}

/**
 * "Author · year" when [joinRes] is the visual line; the spoken line uses "Author, year". A
 * missing part leaves no separator or gap.
 */
@Composable
private fun authorYearLine(author: String?, year: String?, @StringRes joinRes: Int): String? =
    when {
        author != null && year != null -> stringResource(joinRes, author, year)
        author != null -> author
        else -> year
    }

/** One line of data under the title; longer than [maxLines], it ends in an ellipsis. */
@Composable
private fun MetaLine(text: String, modifier: Modifier = Modifier, maxLines: Int = Int.MAX_VALUE) {
    Text(
        text = text,
        modifier = modifier.padding(top = 4.dp),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}

/** Icon + text + colour; never colour alone (design, "Disponibilidad"). */
@Composable
private fun Availability(isAvailable: Boolean, text: String, modifier: Modifier = Modifier) {
    val color = if (isAvailable) availableColor() else MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(
                if (isAvailable) R.drawable.ic_check_circle else R.drawable.ic_block,
            ),
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = color,
        )
        Text(text = text, style = MaterialTheme.typography.labelLarge, color = color)
    }
}
