package com.ipvio.stream

import android.content.Context
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * T-760d: what the tab "Ask Vio" of Settings > API keys holds while the page is open: typed keys and models, results of the test.
 * The keys are stored by [AskAi] only, never in "ipvio_keys".
 */
internal class AskAiKeys {
    val keys = mutableStateMapOf<AskAiLogic.Service, String>()
    val models = mutableStateMapOf<AskAiLogic.Service, String>()
    val status = mutableStateMapOf<AskAiLogic.Service, String>()

    /** The field is empty while the default model is used; its hint names the default. */
    fun readModel(ctx: Context, s: AskAiLogic.Service) { models[s] = AskAi.model(ctx, s).takeIf { it != s.defaultModel }.orEmpty() }

    fun hasKey(id: String): Boolean = AskAiLogic.Service.of(id) in AskAi.withKey

    fun delete(ctx: Context, id: String) {
        val s = AskAiLogic.Service.of(id) ?: return
        AskAi.clearKey(ctx, s)
        keys[s] = ""; status.remove(s)
    }

    fun deleteAll(ctx: Context) {
        AskAi.clearKeys(ctx)
        AskAiLogic.Service.entries.forEach { keys[it] = ""; status.remove(it) }
    }

    /** Keys from the phone that are stored elsewhere: only shown. */
    fun show(got: Map<String, String>) = AskAiLogic.phoneKeys(got).forEach { (s, k) -> keys[s] = k; status.remove(s) }

    /** Keys from the phone page of this settings page: stored at once. */
    fun receive(ctx: Context, got: Map<String, String>) {
        val new = AskAiLogic.phoneKeys(got)
        if (new.isEmpty()) return
        show(got)
        AskAi.saveKeys(ctx, new)
    }

    /** Stores what was changed. Returns the services to test: the changed ones, with [checkAll] every one with a key. */
    fun save(ctx: Context, checkAll: Boolean): List<AskAiLogic.Service> {
        val services = AskAiLogic.offered()
        val newKeys = services.associateWith { AskAiLogic.cleanKey(keys[it].orEmpty()) }
            .filter { (s, k) -> k.isNotEmpty() && ApiKeyLogic.isNewKey(k, AskAi.currentKey(ctx, s)) }
        val newModels = services.filter { it in models && AskAiLogic.model(it, models[it]) != AskAi.model(ctx, it) }
        newModels.forEach { AskAi.saveModel(ctx, it, models[it].orEmpty()) }
        services.forEach { readModel(ctx, it); status.remove(it) }
        val failed = AskAi.saveKeys(ctx, newKeys)
        return AskAiLogic.toTest(services, AskAi.withKey, newKeys.keys + newModels, failed, checkAll)
    }

    /** One short question to each of [services]. */
    suspend fun check(ctx: Context, services: List<AskAiLogic.Service>) = services.forEach { s ->
        val error = AskAi.check(ctx, s, "", AskAi.model(ctx, s))
        status[s] = error?.let { AskAiTexts.error(it, s) } ?: KEY_VALID
    }
}

@Composable
internal fun rememberAskAiKeys(ctx: Context): AskAiKeys {
    AskAi.init(ctx)
    val ai = remember { AskAiKeys().apply { AskAiLogic.offered().forEach { readModel(ctx, it) } } }
    LaunchedEffect(Unit) {
        AskAiLogic.offered().filter { it in AskAi.withKey }.forEach { s ->
            val k = withContext(Dispatchers.IO) { AskAi.currentKey(ctx, s) }
            if (s !in ai.keys) ai.keys[s] = k   // typed or sent by the phone meanwhile: stays
        }
    }
    return ai
}

/** Settings > API keys > "Ask Vio": which service answers, then one box per service with key, model and what its terms say. */
@Composable
internal fun AskAiKeysTab(ctx: Context, ai: AskAiKeys, onDelete: (String) -> (() -> Unit)?, focus: Map<String, FocusRequester>) {
    val services = AskAiLogic.offered()
    val active = AskAi.service
    val help = listOfNotNull(AskAiTexts.paths(AI_SERVICE_HELP), active?.takeIf { it !in AskAi.withKey }?.let { AskAiTexts.named(AI_NO_KEY, it) })
    SelectRow(AI_SERVICE, active?.label ?: AI_NO_SERVICE, services.map { it.label }, services.indexOf(active), help = help) { AskAi.choose(ctx, services[it]) }
    SettingBox { Hint(AI_TERMS); Hint(AI_TEST) }
    services.forEach { s ->
        KeyEntry(
            s.label, s.label, onDelete(s.id),
            {
                Field(
                    ai.keys[s].orEmpty(), { ai.keys[s] = it; ai.status.remove(s) }, AskAiTexts.named(AI_KEY, s),
                    height = keyFieldHeight(), inner = Modifier.focusRequester(focus.getValue(s.id))
                )
            },
            AskAiTexts.help(s), notice = AskAiTexts.notice(s),
        ) {
            Field(
                ai.models[s].orEmpty(), { ai.models[s] = it; ai.status.remove(s) }, Lang.tr(AI_MODEL).replace("{0}", s.defaultModel),
                Modifier.padding(top = 4.dp), height = keyFieldHeight(), textSize = DS.TextHint
            )
            val status = ai.status[s].orEmpty()
            when {
                s in AskAi.unsaved -> KeyStatus(KEY_NOT_STORED)
                status.isNotBlank() -> KeyStatus(status)
                s in AskAi.withKey -> Text(AskAiTexts.named(AI_STORED, s), color = Accent2, fontSize = 15.sp)
            }
        }
    }
}
