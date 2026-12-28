package com.javiervav.librarycatalog.presentation.favorites

import com.javiervav.librarycatalog.presentation.common.ErrorUIModel
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteAvailabilityTest {

    private val group = ShelfMarkGroupUIModel(callNumber = "N MAR", location = "Adultos", copies = 1)

    private fun slot(check: AvailabilityCheckUIModel, group: ShelfMarkGroupUIModel? = this.group) =
        FavoriteCopiesUIModel.SingleBlock(group, check).availabilitySlot()

    @Test
    fun `not checked shows the check button`() {
        assertEquals(AvailabilitySlot.CHECK, slot(AvailabilityCheckUIModel.NotChecked))
    }

    @Test
    fun `checking shows the progress indicator`() {
        assertEquals(AvailabilitySlot.CHECKING, slot(AvailabilityCheckUIModel.Checking))
    }

    @Test
    fun `available`() {
        assertEquals(AvailabilitySlot.AVAILABLE, slot(AvailabilityCheckUIModel.Available))
    }

    @Test
    fun `unavailable`() {
        assertEquals(AvailabilitySlot.UNAVAILABLE, slot(AvailabilityCheckUIModel.Unavailable))
    }

    @Test
    fun `failed without connection shows the error`() {
        val check = AvailabilityCheckUIModel.Failed(ErrorUIModel.NoConnection)

        assertEquals(AvailabilitySlot.ERROR, slot(check))
    }

    @Test
    fun `failed because of the service shows the error`() {
        val check = AvailabilityCheckUIModel.Failed(ErrorUIModel.ServiceUnavailable)

        assertEquals(AvailabilitySlot.ERROR, slot(check))
    }

    @Test
    fun `not in catalog`() {
        assertEquals(AvailabilitySlot.NOT_IN_CATALOG, slot(AvailabilityCheckUIModel.NotInCatalog))
    }

    @Test
    fun `a favorite without copies follows its check`() {
        assertEquals(AvailabilitySlot.CHECK, slot(AvailabilityCheckUIModel.NotChecked, group = null))
    }

    @Test
    fun `multiple blocks send to the detail`() {
        val copies = FavoriteCopiesUIModel.MultipleBlocks(first = group, moreCopies = 2)

        assertEquals(AvailabilitySlot.SEE_DETAIL, copies.availabilitySlot())
    }
}
