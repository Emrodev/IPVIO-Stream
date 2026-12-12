package com.ipvio.stream

import org.junit.Assert.assertEquals
import org.junit.Test

/** T-240 (issue #220): titles per provider category, the same title in another category is not dropped (pure, no Android). */
class CategoryTitlesLogicTest {
    private data class E(val group: String, val title: String, val lang: String = "en")

    private val byTitle: (E) -> String = { it.title + "|" + it.lang }
    private val byGroup: (E) -> String = { it.group }

    @Test fun sameTitleInTwoCategories_isKeptInBoth() {
        val list = listOf(E("FR Movies", "Dune"), E("4K", "Dune"))
        assertEquals(list, CategoryTitlesLogic.firstPerKeyInGroup(list, byGroup, byTitle))
    }

    @Test fun duplicateInsideOneCategory_keepsTheFirst() {
        val first = E("4K", "Dune")
        val list = listOf(first, E("4K", "Dune"), E("4K", "Heat"))
        assertEquals(listOf(first, E("4K", "Heat")), CategoryTitlesLogic.firstPerKeyInGroup(list, byGroup, byTitle))
    }

    @Test fun sameTitleInOtherLanguage_isKept() {
        val list = listOf(E("4K", "Dune", "en"), E("4K", "Dune", "de"))
        assertEquals(2, CategoryTitlesLogic.firstPerKeyInGroup(list, byGroup, byTitle).size)
    }

    /**
     * Issue #220 case: "FR Movies" has three titles, the 4K category has five titles, three of them also in "FR Movies".
     * The old rule over the whole playlist keeps only the two new titles in the 4K category; the per-category rule keeps all five.
     */
    @Test fun issueCase_oldRuleLosesTitlesOfTheLaterCategory_perCategoryRuleKeepsThem() {
        val fr = listOf("A", "B", "C").map { E("FR Movies", it) }
        val fourK = listOf("A", "B", "C", "D", "E").map { E("4K", it) }
        val all = fr + fourK

        val oldRule = PlaylistLogic.firstPerKey(all) { it.title + "|" + it.lang }
        assertEquals(2, oldRule.count { it.group == "4K" })

        val perCategory = CategoryTitlesLogic.firstPerKeyInGroup(all, byGroup, byTitle)
        assertEquals(5, perCategory.count { it.group == "4K" })
        assertEquals(3, perCategory.count { it.group == "FR Movies" })
    }

    @Test fun orderOfTheRemainingEntriesIsKept() {
        val list = listOf(E("B", "x"), E("A", "y"), E("B", "x"), E("A", "z"))
        assertEquals(
            listOf(E("B", "x"), E("A", "y"), E("A", "z")),
            CategoryTitlesLogic.firstPerKeyInGroup(list, byGroup, byTitle)
        )
    }

    @Test fun emptyList_staysEmpty() {
        assertEquals(emptyList<E>(), CategoryTitlesLogic.firstPerKeyInGroup(emptyList<E>(), byGroup, byTitle))
    }
}
