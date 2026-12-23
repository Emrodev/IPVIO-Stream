package org.xmlpull.v1

import java.io.InputStream

class XmlPullParserException(message: String?, cause: Throwable? = null) : Exception(message, cause)

/** The calls of Android's pull parser that the TV guide reader uses. */
interface XmlPullParser {
    val eventType: Int
    val name: String?
    val text: String?
    fun setInput(input: InputStream, encoding: String?)
    fun next(): Int
    fun nextText(): String
    fun getAttributeValue(namespace: String?, name: String): String?

    companion object {
        const val START_DOCUMENT = 0
        const val END_DOCUMENT = 1
        const val START_TAG = 2
        const val END_TAG = 3
        const val TEXT = 4
    }
}
