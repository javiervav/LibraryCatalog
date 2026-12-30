package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.domain.repository.FakeCatalogRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class GetComicsByThemeUseCaseTest {
    private val repository = FakeCatalogRepository()
    private val useCase = GetComicsByThemeUseCase(repository)

    @Test
    fun `returns the page from the repository and forwards the arguments`() = runTest {
        val page = SearchPageModel(listOf(aBookSummaryModel()), hasMore = true, totalCount = 160)
        repository.comicsByThemeResult = Outcome.Success(page)

        val result = useCase(ComicThemeModel.HORROR, BookOrderModel.MOST_POPULAR, 2)

        assertEquals(Outcome.Success(page), result)
        val call = FakeCatalogRepository.ComicsByThemeCall(
            theme = ComicThemeModel.HORROR,
            order = BookOrderModel.MOST_POPULAR,
            page = 2,
        )
        assertEquals(listOf(call), repository.comicsByThemeCalls)
    }

    @Test
    fun `propagates repository failures`() = runTest {
        repository.comicsByThemeResult = Outcome.Failure(CatalogError.Source)

        val result = useCase(ComicThemeModel.MANGA, BookOrderModel.NEWEST_FIRST, 0)

        assertEquals(Outcome.Failure(CatalogError.Source), result)
    }
}
