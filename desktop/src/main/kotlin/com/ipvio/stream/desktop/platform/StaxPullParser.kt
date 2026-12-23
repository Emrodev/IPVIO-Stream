package com.ipvio.stream.desktop.platform

import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.InputStream
import javax.xml.stream.XMLInputFactory
import javax.xml.stream.XMLStreamConstants
import javax.xml.stream.XMLStreamException
import javax.xml.stream.XMLStreamReader

/**
 * Android's pull parser on Java's own XML reader. A guide comes from the internet: the DTD line of XMLTV files is skipped, and
 * nothing outside the file is ever loaded.
 */
class StaxPullParser : XmlPullParser {
    private var r: XMLStreamReader? = null
    override var eventType: Int = XmlPullParser.START_DOCUMENT
        private set
    override var text: String? = null
        private set
    override val name: String?
        get() = if (eventType == XmlPullParser.START_TAG || eventType == XmlPullParser.END_TAG) r?.localName else null

    override fun setInput(input: InputStream, encoding: String?) {
        r = guarded { if (encoding == null) factory.createXMLStreamReader(input) else factory.createXMLStreamReader(input, encoding) }
        eventType = XmlPullParser.START_DOCUMENT
    }

    override fun next(): Int {
        val x = r ?: throw XmlPullParserException("no input")
        text = null
        while (true) {
            if (!guarded { x.hasNext() }) { eventType = XmlPullParser.END_DOCUMENT; return eventType }
            when (guarded { x.next() }) {
                XMLStreamConstants.START_ELEMENT -> eventType = XmlPullParser.START_TAG
                XMLStreamConstants.END_ELEMENT -> eventType = XmlPullParser.END_TAG
                XMLStreamConstants.CHARACTERS, XMLStreamConstants.CDATA -> { text = x.text; eventType = XmlPullParser.TEXT }
                XMLStreamConstants.END_DOCUMENT -> eventType = XmlPullParser.END_DOCUMENT
                else -> continue   // comments, processing instructions, white space outside the root, the DTD
            }
            return eventType
        }
    }

    override fun nextText(): String {
        if (eventType != XmlPullParser.START_TAG) throw XmlPullParserException("nextText needs a start tag")
        val sb = StringBuilder()
        while (true) when (next()) {
            XmlPullParser.TEXT -> sb.append(text)
            XmlPullParser.END_TAG -> return sb.toString()
            else -> throw XmlPullParserException("only text expected")
        }
    }

    override fun getAttributeValue(namespace: String?, name: String): String? =
        if (eventType == XmlPullParser.START_TAG) r?.getAttributeValue(namespace, name) else null

    private inline fun <T> guarded(b: () -> T): T = try { b() } catch (e: XMLStreamException) {
        (e.nestedException as? java.io.IOException)?.let { throw it }
        throw XmlPullParserException(e.message, e)
    }

    private companion object {
        val factory: XMLInputFactory = XMLInputFactory.newDefaultFactory().apply {
            setProperty(XMLInputFactory.IS_COALESCING, true)
            setProperty(XMLInputFactory.IS_NAMESPACE_AWARE, false)
            setProperty(XMLInputFactory.SUPPORT_DTD, false)
            setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false)
        }
    }
}
