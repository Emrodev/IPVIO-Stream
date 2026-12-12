package com.ipvio.stream

/**
 * T-240 (issue #220): which entries of one provider category count as titles of that category.
 *
 * Pure logic, no Android imports, covered by JVM tests (`CategoryTitlesLogicTest`).
 *
 * The movie lists drop a second entry of the same title and language (HD and 4K copies). Today the drop runs over the
 * whole playlist ([PlaylistLogic.firstPerKey]), so a title that already appeared in an earlier category is missing from
 * the later category. [firstPerKeyInGroup] applies the same rule inside each category only.
 */
object CategoryTitlesLogic {
    /**
     * Keeps the first element of every ([group], [key]) pair in list order; elements with another group are never dropped
     * because of an element of a different group.
     */
    fun <T> firstPerKeyInGroup(list: List<T>, group: (T) -> String, key: (T) -> String): List<T> {
        val seen = HashSet<Pair<String, String>>(list.size * 2)
        val out = ArrayList<T>(list.size)
        for (x in list) if (seen.add(group(x) to key(x))) out.add(x)
        return out
    }
}
