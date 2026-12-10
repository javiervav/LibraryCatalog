package com.javiervav.librarycatalog.presentation.common

import com.javiervav.librarycatalog.domain.error.CatalogError
import kotlin.test.Test
import kotlin.test.assertEquals

class ErrorUIMapperTest {
    @Test
    fun `Network maps to NoConnection`() {
        assertEquals(ErrorUIModel.NoConnection, CatalogError.Network.toUIModel())
    }

    @Test
    fun `Source maps to ServiceUnavailable`() {
        assertEquals(ErrorUIModel.ServiceUnavailable, CatalogError.Source.toUIModel())
    }

    @Test
    fun `NotFound maps to ServiceUnavailable`() {
        assertEquals(ErrorUIModel.ServiceUnavailable, CatalogError.NotFound.toUIModel())
    }
}
