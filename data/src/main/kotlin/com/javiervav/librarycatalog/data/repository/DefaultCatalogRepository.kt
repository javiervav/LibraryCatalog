package com.javiervav.librarycatalog.data.repository

import com.javiervav.librarycatalog.data.datasource.remote.CatalogRemoteDataSource
import com.javiervav.librarycatalog.data.datasource.remote.NotFoundException
import com.javiervav.librarycatalog.data.datasource.remote.SourceException
import com.javiervav.librarycatalog.data.model.toModel
import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookDetailModel
import com.javiervav.librarycatalog.domain.model.BookId
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.repository.CatalogRepository
import java.io.IOException
import javax.inject.Inject

/** Results per page of the OPAC. */
internal const val PAGE_SIZE = 20

internal class DefaultCatalogRepository @Inject constructor(
    private val remote: CatalogRemoteDataSource,
) : CatalogRepository {

    override suspend fun searchBooks(query: String, page: Int): Outcome<SearchPageModel, CatalogError> =
        outcomeOf { remote.search(query, offset = page * PAGE_SIZE).toModel() }

    override suspend fun getBookDetail(id: BookId): Outcome<BookDetailModel, CatalogError> =
        outcomeOf { remote.getBookDetail(id.value).toModel() }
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
