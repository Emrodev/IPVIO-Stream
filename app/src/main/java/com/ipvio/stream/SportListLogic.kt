package com.ipvio.stream

/**
 * T-490: the lists of the Sports Hub are filled with data from outside (results service, TV guide, playlist), which can deliver the
 * same entry twice. A lazy list throws when two items share a key, so entries are shown once and keys are made unique here.
 * No Android imports (`SportListLogicTest`).
 */
object SportListLogic {
    /** The same headline once (also when two competitions carry it), in the order it arrived. */
    fun <T> onceByHeadline(news: List<T>, headline: (T) -> String): List<T> = news.distinctBy { headline(it).trim().lowercase() }

    /** Keys of the rows of a cell list: the key of the first cell of every row, unique whatever the service sends. */
    fun <T> rowKeys(rows: List<List<T>>, key: (T) -> String): List<String> = LazyKeysLogic.unique(rows.map { "cells-" + key(it.first()) })
}
