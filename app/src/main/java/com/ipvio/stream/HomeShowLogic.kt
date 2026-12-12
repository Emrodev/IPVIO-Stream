package com.ipvio.stream

/**
 * which home data the screen shows while the home data is being built. Pure logic, no Android, testable.
 *
 * At the start the home data is first built for the empty list (before the stored list is read). produceState keeps
 * that result while the real one is built, so the screen showed "0 channels" and "This playlist contains no movies or
 * series" for the whole build (about 25 s with 290,000 entries on an onn 4K Pro) instead of the loading skeleton.
 */
object HomeShowLogic {
    /**
     * [listEmpty] = the current list is empty. [latestForList] = newest finished build for exactly the current list (it
     * may be from older secondary inputs, e.g. before the trending titles arrived). [current] = the value of the running
     * request (may belong to an older list or to the empty list). [last] = newest finished build of any list.
     * [isEmpty] = the result was built for an empty list. null = nothing fits yet: show the loading skeleton.
     */
    fun <T : Any> pick(listEmpty: Boolean, latestForList: T?, current: T?, last: T?, isEmpty: (T) -> Boolean): T? =
        latestForList
            ?: current?.takeIf { listEmpty || !isEmpty(it) }
            ?: last?.takeIf { !listEmpty && !isEmpty(it) }
}
