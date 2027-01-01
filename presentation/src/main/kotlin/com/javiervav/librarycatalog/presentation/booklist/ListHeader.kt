package com.javiervav.librarycatalog.presentation.booklist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.javiervav.librarycatalog.presentation.R

/**
 * First thing of a list: number of books, "Filtrar", order and the applied filters, in every state.
 * What the [state] does not have is not shown. A list without filter ([hasFilter] false) has only
 * the number and the order. [announceCount] tells screen readers about a new number.
 */
@Composable
internal fun ListHeader(
    state: BookListUIState,
    hasFilter: Boolean,
    orders: List<BookOrderUIModel>,
    announceCount: Boolean,
    filterFocus: FocusRequester,
    onFilterClick: () -> Unit,
    onOrderChange: (BookOrderUIModel) -> Unit,
    onRemoveFilter: (FilterCriterion) -> Unit,
    modifier: Modifier = Modifier,
) {
    val count = state.headerCount
    // Only next to a number of available books; without one it goes with the message below.
    val reviewed = (state as? BookListUIState.Books)?.reviewed
        .takeIf { count is BookCountUIModel.Available }
    val showsOrder = state.showsOrderButton
    val showsFilter = hasFilter && state.showsFilterButton
    val activeFilters = state.filter.activeFilters
    Column(modifier = modifier.fillMaxWidth()) {
        if (showsOrder || showsFilter) {
            // With a large font the buttons move to a second line.
            FlowRow(
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                horizontalArrangement = if (count != null && !hasFilter) {
                    Arrangement.SpaceBetween
                } else {
                    Arrangement.End
                },
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                if (count != null) {
                    BookCount(count, reviewed, announceCount, Modifier.padding(horizontal = 4.dp))
                    // Takes the rest of its line: the buttons end up at the end, also when they
                    // move to a line of their own.
                    if (hasFilter) Spacer(Modifier.weight(1f))
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    if (showsFilter) {
                        FilterButton(
                            activeCount = activeFilters.size,
                            onClick = onFilterClick,
                            modifier = Modifier.focusRequester(filterFocus),
                        )
                    }
                    if (showsOrder) {
                        OrderButton(
                            order = state.order,
                            orders = orders,
                            onOrderChange = onOrderChange,
                        )
                    }
                }
            }
        } else if (count != null) {
            BookCount(count, reviewed, announceCount, Modifier.padding(horizontal = 4.dp))
        }
        if (activeFilters.isNotEmpty()) {
            ActiveFilterChips(filters = activeFilters, onRemoveFilter = onRemoveFilter)
        }
    }
}

/** Announced politely: after a new order or filter it tells that the new list has arrived. */
@Composable
private fun BookCount(
    count: BookCountUIModel,
    reviewed: ReviewedUIModel?,
    announce: Boolean,
    modifier: Modifier = Modifier,
) {
    val text = when (count) {
        is BookCountUIModel.Total ->
            pluralStringResource(R.plurals.authorbooks_count, count.count, count.count)
        is BookCountUIModel.Available -> pluralStringResource(
            R.plurals.filter_available_count,
            count.available,
            count.available,
            count.total,
        )
        BookCountUIModel.OnlyBookAvailable ->
            stringResource(R.string.filter_only_book_available)
    }
    Column(modifier = modifier) {
        Text(
            text = text,
            modifier = Modifier.semantics { if (announce) liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (reviewed != null) ReviewedBooks(reviewed)
    }
}

@Composable
internal fun ReviewedBooks(reviewed: ReviewedUIModel, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.filter_reviewed_count, reviewed.reviewed, reviewed.total),
        modifier = modifier,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

/** Opens the filter panel. Screen readers also hear how many filters are on. */
@Composable
private fun FilterButton(activeCount: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = stringResource(R.string.filter_title)
    val description = if (activeCount == 0) {
        label
    } else {
        pluralStringResource(R.plurals.filter_button_active_description, activeCount, activeCount)
    }
    TextButton(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 48.dp)
            .semantics { contentDescription = description },
        contentPadding = PaddingValues(horizontal = 12.dp),
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_tune),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(6.dp))
        Text(text = label, modifier = Modifier.clearAndSetSemantics { })
    }
}

/** Button with the active order; opens a single-choice menu. Whether it is open is local state. */
@Composable
private fun OrderButton(
    order: BookOrderUIModel,
    orders: List<BookOrderUIModel>,
    onOrderChange: (BookOrderUIModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val label = stringResource(order.labelRes)
    val description = stringResource(R.string.authorbooks_order_description, label.lowercase())
    Box(modifier = modifier) {
        TextButton(
            onClick = { expanded = true },
            modifier = Modifier
                .heightIn(min = 48.dp)
                .semantics { contentDescription = description },
            contentPadding = PaddingValues(start = 12.dp, end = 4.dp),
        ) {
            Text(text = label, modifier = Modifier.clearAndSetSemantics { })
            Spacer(Modifier.width(6.dp))
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_swap_vert),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            orders.forEach { option ->
                OrderMenuItem(
                    option = option,
                    isSelected = option == order,
                    onClick = {
                        expanded = false
                        onOrderChange(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun OrderMenuItem(option: BookOrderUIModel, isSelected: Boolean, onClick: () -> Unit) {
    DropdownMenuItem(
        text = { Text(stringResource(option.labelRes)) },
        onClick = onClick,
        modifier = Modifier
            .background(
                if (isSelected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
            )
            .semantics {
                role = Role.RadioButton
                selected = isSelected
            },
        leadingIcon = {
            // The space is kept on the other option so that both labels line up.
            if (isSelected) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            } else {
                Spacer(Modifier.size(20.dp))
            }
        },
    )
}

private val BookOrderUIModel.labelRes: Int
    get() = when (this) {
        BookOrderUIModel.NEWEST_FIRST -> R.string.authorbooks_order_newest
        BookOrderUIModel.OLDEST_FIRST -> R.string.authorbooks_order_oldest
        BookOrderUIModel.MOST_POPULAR -> R.string.authorbooks_order_popular
    }

/** One chip for each applied filter; touching it removes the filter. */
@Composable
private fun ActiveFilterChips(
    filters: List<ActiveFilterUIModel>,
    onRemoveFilter: (FilterCriterion) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        filters.forEach { filter ->
            ActiveFilterChip(filter = filter, onClick = { onRemoveFilter(filter.criterion) })
        }
    }
}

@Composable
private fun ActiveFilterChip(filter: ActiveFilterUIModel, onClick: () -> Unit) {
    val years = filter.years.toTypedArray()
    val label = stringResource(filter.labelRes, *years)
    val description = stringResource(
        R.string.filter_chip_remove_description,
        stringResource(filter.spokenRes, *years),
    )
    AssistChip(
        onClick = onClick,
        label = { Text(label, Modifier.clearAndSetSemantics { }) },
        modifier = Modifier.semantics { contentDescription = description },
        trailingIcon = {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_close),
                contentDescription = null,
                modifier = Modifier.size(AssistChipDefaults.IconSize),
            )
        },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
            trailingIconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        ),
        border = null,
    )
}
