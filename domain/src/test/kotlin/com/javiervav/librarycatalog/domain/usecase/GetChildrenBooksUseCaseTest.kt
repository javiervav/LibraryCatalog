package com.javiervav.librarycatalog.domain.usecase

import com.javiervav.librarycatalog.domain.common.Outcome
import com.javiervav.librarycatalog.domain.error.CatalogError
import com.javiervav.librarycatalog.domain.model.BookOrderModel
import com.javiervav.librarycatalog.domain.model.ChildrenAgeModel
import com.javiervav.librarycatalog.domain.model.ChildrenFilterModel
import com.javiervav.librarycatalog.domain.model.ChildrenListModel
import com.javiervav.librarycatalog.domain.model.ChildrenThemeModel
import com.javiervav.librarycatalog.domain.model.ComicThemeModel
import com.javiervav.librarycatalog.domain.model.SearchPageModel
import com.javiervav.librarycatalog.domain.model.YearRangeModel
import com.javiervav.librarycatalog.domain.model.aBookSummaryModel
import com.javiervav.librarycatalog.domain.repository.FakeCatalogRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.runTest

class GetChildrenBooksUseCaseTest {
    private val repository = FakeCatalogRepository()
    private val useCase = GetChildrenBooksUseCase(repository)

    @Test
    fun `returns the page from the repository and forwards the arguments`() = runTest {
        val page = SearchPageModel(listOf(aBookSummaryModel()), hasMore = true, totalCount = 930)
        repository.childrenBooksResult = Outcome.Success(page)

        val list = ChildrenListModel.Theme(ChildrenThemeModel.ANIMALS)
        val filter = ChildrenFilterModel(
            age = ChildrenAgeModel.UP_TO_5,
            years = YearRangeModel(from = 2022, to = null),
        )

        val result = useCase(list, filter, BookOrderModel.OLDEST_FIRST, 2)

        assertEquals(Outcome.Success(page), result)
        val call = FakeCatalogRepository.ChildrenBooksCall(
            list = list,
            filter = filter,
            order = BookOrderModel.OLDEST_FIRST,
            page = 2,
        )
        assertEquals(listOf(call), repository.childrenBooksCalls)
    }

    @Test
    fun `propagates repository failures`() = runTest {
        repository.childrenBooksResult = Outcome.Failure(CatalogError.Network)

        val result = useCase(
            ChildrenListModel.Comics(ComicThemeModel.MANGA),
            ChildrenFilterModel(),
            BookOrderModel.MOST_POPULAR,
            0,
        )

        assertEquals(Outcome.Failure(CatalogError.Network), result)
    }
}
