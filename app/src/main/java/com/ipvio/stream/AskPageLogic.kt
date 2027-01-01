package com.ipvio.stream

/** T-760d: rules of the AI answer on the page "Ask IPVIO" (no Android imports). What is sent and how: [AskAiLogic]. */
internal object AskPageLogic {
    /** The sections found for a question as the AI gets them, best first. */
    fun sections(hits: List<GuideSection>): List<AskAiLogic.Section> =
        hits.map { AskAiLogic.Section(if (it.title == it.pageTitle) it.title else it.pageTitle + ": " + it.title, it.text) }

    /** How many of [hits], from the front, were sent: what the AI read stays on the page below its answer. */
    fun used(hits: List<GuideSection>): Int {
        val sent = AskAiLogic.usedSections(sections(hits))
        // usedSections leaves out empty texts and what no longer fits, and keeps the order
        var next = 0
        hits.forEachIndexed { i, h -> if (next < sent.size && h.text.isNotBlank() && h.text.trim().startsWith(sent[next].text)) { next++; if (next == sent.size) return i + 1 } }
        return 0
    }

    enum class Step {
        /** No AI: the page shows the guides only. */
        GUIDE_ONLY,
        /** First question to this service: say what is sent and ask. */
        NOTICE,
        /** Send it. */
        SEND,
    }

    /** What happens after the search. Without a section nothing is sent ([AskAiLogic.Error.NO_SECTIONS]). */
    fun step(ready: Boolean, agreed: Boolean, hits: Int): Step = when {
        !ready || hits == 0 -> Step.GUIDE_ONLY
        !agreed -> Step.NOTICE
        else -> Step.SEND
    }

    /** One request per question: the same question is not sent again while its answer is on the way. */
    fun repeats(question: String, shown: String?, waiting: Boolean): Boolean = waiting && question.trim() == shown
}
