package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.local.FavoritesLocalDataSource
import com.javiervav.librarycatalog.data.datasource.local.toShelfMarkEntities
import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.NotFoundException
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.datasource.remote.ThemeSearchRequest
import com.javiervav.librarycatalog.data.datasource.remote.toClosedRange
import com.javiervav.librarycatalog.data.datasource.remote.toSortBy
import com.javiervav.librarycatalog.data.datasource.remote.toTaValue
import com.javiervav.librarycatalog.data.datasource.remote.toTaValues
import com.javiervav.librarycatalog.data.model.genreName
import com.javiervav.librarycatalog.data.model.toModel
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.AuthorId
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ChildrenAgeModel
import com.javiervav.librarycatalog.domain.model.ChildrenFilterModel
import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.domain.model.ComicAudienceModel
import com.javiervav.librarycatalog.domain.model.ComicFilterModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.includesUpTo5
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import java.io.IOException
import java.time.Clock
import javax.inject.Inject

/** Results per page of the OPAC. */
internal const val PAGE_SIZE = 20

internal class DefaultCatalogRepository @Inject constructor(
    private val remote: CatalogRemoteDataSource,
    private val favoritesLocal: FavoritesLocalDataSource,
    private val clock: Clock,
) : CatalogRepository {

    override suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError> =
        outcomeOf { remote.search(query, offset = page * PAGE_SIZE).toModel() }

    override suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError> =
        outcomeOf {
            val detail = remote.getBookDetail(id.value).toModel()
            // Refreshes the stored shelf marks and cover key if the book is a favorite; no extra request
            // (ADR-033, ADR-035, ADR-054).
            favoritesLocal.refreshFromDetailIfFavorite(
                biblionumber = id.value,
                shelfMarks = detail.copies.toShelfMarkEntities(id.value),
                coverIsbn = detail.coverIsbn,
                localCoverId = detail.localCoverId,
            )
            detail
        }

    override suspend fun getBooksByAuthor(authorId: AuthorId, order: BookOrderModel, page: Int): Outcome<SearchPageModel, CatalogError> =
        outcomeOf { remote.searchByAuthor(authorId.value, order.toSortBy(), page * PAGE_SIZE).toModel() }

    override suspend fun getComicsByTheme(
        theme: ComicThemeModel,
        filter: ComicFilterModel,
        order: BookOrderModel,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError> = outcomeOf {
        val request = ThemeSearchRequest(
            genres = listOfNotNull(theme.genreName(), filter.origin?.genreName()),
            audiences = filter.audience?.toTaValues().orEmpty(),
            years = filter.years?.toClosedRange(clock),
            sortBy = order.toSortBy(),
            offset = page * PAGE_SIZE,
            // Only for children: the other audiences have part of their comics there (ADR-081).
            excludesComicRoom = filter.audience == ComicAudienceModel.CHILDREN,
            loanableBooksOnly = false,
        )
        remote.searchByTheme(request).toModel()
    }

    override suspend fun getChildrenBooks(
        list: ChildrenListModel,
        filter: ChildrenFilterModel,
        order: BookOrderModel,
        page: Int,
    ): Outcome<SearchPageModel, CatalogError> {
        require(filter.age != ChildrenAgeModel.UP_TO_5 || list.includesUpTo5) {
            "No books up to 5 in $list"
        }
        val everyAge = ChildrenAgeModel.entries
            .filter { list.includesUpTo5 || it != ChildrenAgeModel.UP_TO_5 }
        val ages = filter.age?.let(::listOf) ?: everyAge
        return outcomeOf {
            val request = ThemeSearchRequest(
                genres = listOf(list.genreName()),
                audiences = ages.map { it.toTaValue() },
                years = filter.years?.toClosedRange(clock),
                sortBy = order.toSortBy(),
                offset = page * PAGE_SIZE,
                // Every children's list leaves them out, comics or not (ADR-076).
                excludesComicRoom = true,
                loanableBooksOnly = true,
            )
            remote.searchByTheme(request).toModel()
        }
    }
}

/**
 * Converts the known failures of the data sources into [Outcome] (ADR-011).
 * [kotlin.coroutines.cancellation.CancellationException] is not caught, so it propagates.
 */
internal inline fun <T> outcomeOf(block: () -> T): Outcome<T, CatalogError> =
    try {
        Outcome.Success(block())
    } catch (_: IOException) {
        Outcome.Failure(CatalogError.Network)
    } catch (_: SourceException) {
        Outcome.Failure(CatalogError.Source)
    } catch (_: NotFoundException) {
        Outcome.Failure(CatalogError.NotFound)
    }
