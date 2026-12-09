package com.javiervav.librarycatalog.presentation.search

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.VectorPath
import kotlin.test.Test
import kotlin.test.assertEquals

class SearchIconsTest {

    private fun arcs(icon: ImageVector): List<PathNode> {
        val path = icon.root.first() as VectorPath
        return path.pathData.filter { it is PathNode.ArcTo || it is PathNode.RelativeArcTo }
    }

    @Test
    fun `Search arcs keep the flags of the original Material icon`() {
        assertEquals(
            listOf(
                PathNode.ArcTo(6.471f, 6.471f, 0f, false, false, 16f, 9.5f),
                PathNode.ArcTo(6.5f, 6.5f, 0f, true, false, 9.5f, 16f),
            ),
            arcs(SearchIcons.Search),
        )
    }

    @Test
    fun `Block arcs keep the flags of the original Material icon`() {
        assertEquals(
            listOf(
                PathNode.ArcTo(7.902f, 7.902f, 0f, false, true, 4f, 12f),
                PathNode.ArcTo(7.902f, 7.902f, 0f, false, true, 20f, 12f),
            ),
            arcs(SearchIcons.Block),
        )
    }
}
