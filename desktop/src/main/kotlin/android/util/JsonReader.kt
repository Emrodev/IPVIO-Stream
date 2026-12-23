package android.util

import java.io.Closeable
import java.io.EOFException
import java.io.IOException
import java.io.Reader

enum class JsonToken { BEGIN_ARRAY, END_ARRAY, BEGIN_OBJECT, END_OBJECT, NAME, STRING, NUMBER, BOOLEAN, NULL, END_DOCUMENT }

class MalformedJsonException(message: String) : IOException(message)

/**
 * Reads JSON piece by piece, so a list with 100,000 entries never lies in memory as a whole. Same calls and the same
 * exceptions as Android's class: [IOException] for bad text, [IllegalStateException] when another token comes.
 * With [isLenient] unquoted words and texts in single quotes are accepted too; some provider panels send them.
 */
class JsonReader(private val input: Reader) : Closeable {
    var isLenient = false

    private val buf = CharArray(8192)
    private var pos = 0
    private var end = 0

    private enum class Scope { DOC_EMPTY, DOC_FULL, ARRAY_EMPTY, ARRAY_FULL, OBJ_EMPTY, OBJ_NAME, OBJ_FULL }
    private val stack = ArrayList<Scope>().apply { add(Scope.DOC_EMPTY) }

    private var token: JsonToken? = null
    private var value: String? = null

    fun beginArray() { expect(JsonToken.BEGIN_ARRAY); stack.add(Scope.ARRAY_EMPTY) }
    fun beginObject() { expect(JsonToken.BEGIN_OBJECT); stack.add(Scope.OBJ_EMPTY) }
    fun endArray() { expect(JsonToken.END_ARRAY); stack.removeLast() }
    fun endObject() { expect(JsonToken.END_OBJECT); stack.removeLast() }
    fun hasNext(): Boolean = peek().let { it != JsonToken.END_ARRAY && it != JsonToken.END_OBJECT && it != JsonToken.END_DOCUMENT }

    fun nextName(): String { expect(JsonToken.NAME); return value!! }

    /** Texts and numbers, like Android; every other token is an error. */
    fun nextString(): String {
        val t = peek()
        if (t != JsonToken.STRING && t != JsonToken.NUMBER) throw IllegalStateException("Expected a string but was $t")
        token = null
        return value!!
    }

    fun nextBoolean(): Boolean { expect(JsonToken.BOOLEAN); return value == "true" }
    fun nextNull() { expect(JsonToken.NULL) }
    fun nextInt(): Int = nextString().let { it.toIntOrNull() ?: it.toDouble().toInt() }
    fun nextLong(): Long = nextString().let { it.toLongOrNull() ?: it.toDouble().toLong() }
    fun nextDouble(): Double = nextString().toDouble()

    /** Skips the next value with everything in it; after a name only its value. */
    fun skipValue() {
        var depth = 0
        do {
            when (peek()) {
                JsonToken.BEGIN_ARRAY -> { beginArray(); depth++ }
                JsonToken.BEGIN_OBJECT -> { beginObject(); depth++ }
                JsonToken.END_ARRAY -> { endArray(); depth-- }
                JsonToken.END_OBJECT -> { endObject(); depth-- }
                JsonToken.END_DOCUMENT -> return
                else -> token = null
            }
        } while (depth > 0)
    }

    override fun close() { stack.clear(); input.close() }

    private fun expect(want: JsonToken) {
        val t = peek()
        if (t != want) throw IllegalStateException("Expected $want but was $t")
        token = null
    }

    fun peek(): JsonToken {
        token?.let { return it }
        val t = read()
        token = t
        return t
    }

    private fun read(): JsonToken {
        val top = stack.lastOrNull() ?: throw IllegalStateException("JsonReader is closed")
        when (top) {
            Scope.DOC_EMPTY -> { swap(Scope.DOC_FULL); if (peekChar() == '\uFEFF') pos++ }
            Scope.DOC_FULL -> {
                if (skipSpace() < 0) return JsonToken.END_DOCUMENT
                if (!isLenient) throw MalformedJsonException("text after the end")
            }
            Scope.ARRAY_EMPTY -> { if (need() == ']') { pos++; return JsonToken.END_ARRAY }; swap(Scope.ARRAY_FULL) }
            Scope.ARRAY_FULL -> when (need()) {
                ']' -> { pos++; return JsonToken.END_ARRAY }
                ',' -> pos++
                else -> bad("array not closed")
            }
            Scope.OBJ_EMPTY, Scope.OBJ_FULL -> {
                var c = need()
                if (c == '}') { pos++; return JsonToken.END_OBJECT }
                if (top == Scope.OBJ_FULL) { if (c != ',') bad("object not closed"); pos++; c = need() }
                value = when {
                    c == '"' || (c == '\'' && isLenient) -> { pos++; quoted(c) }
                    isLenient -> word().ifEmpty { bad("name expected") }
                    else -> bad("name expected")
                }
                swap(Scope.OBJ_NAME)
                return JsonToken.NAME
            }
            Scope.OBJ_NAME -> { if (need() != ':') bad("':' expected"); pos++; swap(Scope.OBJ_FULL) }
        }
        return readValue()
    }

    private fun readValue(): JsonToken {
        when (val c = need()) {
            '[' -> { pos++; return JsonToken.BEGIN_ARRAY }
            '{' -> { pos++; return JsonToken.BEGIN_OBJECT }
            '"' -> { pos++; value = quoted('"'); return JsonToken.STRING }
            '\'' -> { if (!isLenient) bad("value expected"); pos++; value = quoted('\''); return JsonToken.STRING }
            ']', ',' -> if (isLenient) return JsonToken.NULL else bad("value expected near $c")
        }
        val w = word()
        value = w
        return when {
            w.equals("null", true) -> JsonToken.NULL
            w.equals("true", true) || w.equals("false", true) -> { value = w.lowercase(); JsonToken.BOOLEAN }
            NUMBER.matches(w) -> JsonToken.NUMBER
            isLenient && w.isNotEmpty() -> JsonToken.STRING
            else -> bad("value expected")
        }
    }

    private fun swap(s: Scope) { stack[stack.lastIndex] = s }
    private fun bad(m: String): Nothing = throw MalformedJsonException(m)

    private fun fill(): Boolean {
        if (pos < end) return true
        do { end = input.read(buf, 0, buf.size) } while (end == 0)
        pos = 0
        if (end < 0) { end = 0; return false }
        return true
    }

    private fun peekChar(): Char? = if (fill()) buf[pos] else null

    /** Next character that is no white space, not consumed; -1 at the end. */
    private fun skipSpace(): Int {
        while (fill()) { val c = buf[pos]; if (c == ' ' || c == '\n' || c == '\r' || c == '\t') pos++ else return c.code }
        return -1
    }

    private fun need(): Char { val c = skipSpace(); if (c < 0) throw EOFException("End of input"); return c.toChar() }

    private fun word(): String {
        val sb = StringBuilder()
        while (fill()) {
            val c = buf[pos]
            if (c in "{}[],:\"' \n\r\t;=#/\\") break
            sb.append(c); pos++
        }
        return sb.toString()
    }

    private fun quoted(q: Char): String {
        val sb = StringBuilder()
        while (true) {
            if (!fill()) throw EOFException("Unterminated string")
            // The run up to the next quote or escape in one piece: this is the hot path of a large list
            val from = pos
            while (pos < end && buf[pos] != q && buf[pos] != '\\') pos++
            sb.append(buf, from, pos - from)
            if (pos == end) continue
            if (buf[pos++] == q) return sb.toString()
            if (!fill()) throw EOFException("Unterminated escape")
            when (val e = buf[pos++]) {
                'n' -> sb.append('\n'); 't' -> sb.append('\t'); 'r' -> sb.append('\r'); 'b' -> sb.append('\b'); 'f' -> sb.append('\u000C')
                'u' -> {
                    var x = 0
                    repeat(4) {
                        if (!fill()) throw EOFException("Unterminated escape")
                        val d = Character.digit(buf[pos++], 16)
                        if (d < 0) bad("bad \\u escape")
                        x = x * 16 + d
                    }
                    sb.append(x.toChar())
                }
                else -> sb.append(e)
            }
        }
    }

    private companion object { val NUMBER = Regex("-?\\d+(\\.\\d+)?([eE][+-]?\\d+)?") }
}
