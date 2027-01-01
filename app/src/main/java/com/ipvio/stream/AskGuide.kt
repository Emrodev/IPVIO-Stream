package com.ipvio.stream

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * T-760b: reads the guides of the app (`assets/guide/<lang>.md`) for the page "Ask IPVIO". Only that page calls it, and only it keeps the
 * result, so nothing is read at app start and nothing stays in memory afterwards. No network.
 */
internal object AskGuide {
    /** The guide for the app language [app]; English where no guide exists ([GuideLogic.langFor]). Null = the file cannot be read. */
    suspend fun load(ctx: Context, app: String): GuideLogic.Guide? = withContext(Dispatchers.Default) {
        val lang = GuideLogic.langFor(app)
        runCatching {
            val text = withContext(Dispatchers.IO) { ctx.assets.open("guide/$lang.md").bufferedReader().use { it.readText() } }
            GuideLogic.parse(text, lang).prepare()
        }.getOrNull()
    }

    suspend fun find(guide: GuideLogic.Guide, question: String): List<GuideSection> =
        withContext(Dispatchers.Default) { GuideLogic.find(guide, question) }
}
