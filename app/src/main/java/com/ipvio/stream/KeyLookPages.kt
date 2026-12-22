package com.ipvio.stream

/** Redesign: which areas of the home screen have moved to the key look. */
object KeyLookPages {
    fun home(tab: Int): Boolean = tab in 0..3 || tab == MenuLogic.FAVS || tab == MenuLogic.MYLIST || tab == MenuLogic.VERLAUF || tab == MenuLogic.SETTINGS || tab == MenuLogic.SPORT || tab == MenuLogic.ARCHIVE
}
