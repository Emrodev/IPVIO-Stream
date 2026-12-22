package com.ipvio.stream

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** T-388: content of the rail of each Appearance page. Which setting is where and why: `docs/redesign/APPEARANCE.md`. */
internal object StudioPages {
    fun title(page: Int): String = when (page) {
        StudioLogic.VIEW -> "Ansicht"
        StudioLogic.DESIGN -> "Design und Farbe"
        StudioLogic.MENU -> "Menü"
        StudioLogic.BOOMER -> "Einfacher Modus"
        StudioLogic.SPORT_HUB -> "Sports Hub anpassen"
        else -> "Startseite anpassen"
    }

    /** Id of the first row: it gets the focus when the studio opens. */
    fun first(page: Int): String = when (page) {
        StudioLogic.VIEW -> "Standard-Ansicht"
        StudioLogic.DESIGN -> StudioSub.STYLE.title
        StudioLogic.MENU -> "Position"
        StudioLogic.BOOMER -> BoomerLogic.TV
        StudioLogic.SPORT_HUB -> SPORT_FIRST_ROW
        else -> "Startseite"
    }

    @Composable
    fun Content(page: Int, st: StudioState) {
        when (st.sub) {
            StudioSub.STYLE -> StylePicks(st)
            StudioSub.DESIGNS -> DesignPicks(st)
            StudioSub.ACCENT -> AccentPicks(st)
            StudioSub.CUSTOM -> CustomColours(st)
            StudioSub.BACKGROUND -> BackgroundPicks(st)
            null -> when (page) {
                StudioLogic.VIEW -> ViewRail(st)
                StudioLogic.DESIGN -> DesignRail(st)
                StudioLogic.MENU -> MenuRail(st)
                StudioLogic.BOOMER -> BoomerRail(st)
                StudioLogic.SPORT_HUB -> SportHubRail(st)
                else -> HomeRail(st)
            }
        }
    }
}

private const val WEAK_OFF = "Auf diesem Gerät aus, damit die App flüssig läuft. Ändern: Einstellungen > Allgemein > Geräteleistung."
internal const val EMPTY_NOW = "Eingeschaltet, aber gerade leer: Erscheint, sobald es etwas zu zeigen gibt."

private fun rgb(v: Int) = Look.color(v)

// ───────── Customize home ─────────

@Composable
private fun HomeRail(st: StudioState) {
    val ctx = st.ctx
    StudioChoice(
        "Startseite", listOf("Große Vorschau", "Klassisch"), if (General.homeClassic) 1 else 0, StudioLogic.BIG,
        listOf("Große Vorschau: oben das große Bild des markierten Titels oder Senders, auch bei Live TV mit stummer Sender-Vorschau und Standbildern auf den Live-Karten. Klassisch: die Startseite wie bisher, mit größeren Titeln und ohne Live-Vorschau.")
    ) { General.setHomeClassic(ctx, it == 1) }
    val secs = listOf(0, 6, 9, 15)
    val banner = HomeLayout.shown("hero")
    StudioChoice(
        "Banner wechselt", secs.map { if (it == 0) "nie" else "alle $it s" }, QuickPanelLogic.index(secs, General.heroSec), StudioLogic.TOP,
        listOf(if (banner) "Wie oft das große Bild oben zum nächsten Titel wechselt." else "Wirkt nur, solange „Große Slideshow“ gezeigt wird."), active = banner
    ) { General.setHeroSec(ctx, secs[it]) }

    StudioHeading("Karten")
    StudioChoice(
        "Kartengröße", listOf("Klein", "Normal", "Groß"), General.cardSize, StudioLogic.CARDS,
        listOfNotNull("Gilt für alle Reihen und Listen.", if (!General.homeClassic) "Bei „Große Vorschau“ sind die Cover der Startseite in „Normal“ und „Groß“ gleich breit; der Unterschied zeigt sich in den Listen." else null)
    ) { General.setCardView(ctx, it, General.cardArt) }
    StudioChoice("Bilder bei Filmen und Serien", listOf("Cover", "Szenenbild"), General.cardArt, StudioLogic.CARDS, listOf("Gilt für alle Reihen und Listen.", "„Top 10 heute“ zeigt immer Cover.")) {
        General.setCardView(ctx, General.cardSize, it)
    }

    StudioHeading("Reihen und Widgets")
    val classic = General.homeClassic; val tiles = General.homeTiles
    val order = StudioLogic.shownOrder(HomeLayout.order, classic, tiles)
    order.forEachIndexed { i, id ->
        val b = HomeLayout.block(id) ?: return@forEachIndexed
        // key(id): the row and the focus on it move together with the block
        key(id) {
            val on = HomeLayout.shown(id)
            // The switched-off tile row has no place of its own on the big-preview home, so there is nothing to move
            val grab = !b.fixed && (id != "tiles" || on || classic)
            StudioBlock(
                id, b.title, on, canGrab = grab, canHide = true, position = i, note = if (b.fixed) "Immer oben" else null,
                info = StudioInfo(b.title, StudioLogic.block(id), if (grab) blockKeys(st) else null) { listOfNotNull(b.sub, if (on && ViewLive.missing) EMPTY_NOW else null) },
                onMove = { d ->
                    val now = StudioLogic.shownOrder(HomeLayout.order, General.homeClassic, General.homeTiles)
                    val next = StudioLogic.moveShown(now, id, d, fixedFirst = true) { it == "tiles" && !General.homeClassic && !General.homeTiles }
                    if (next != now) HomeLayout.set(ctx, StudioLogic.storedOrder(next, General.homeClassic, General.homeTiles))
                },
                onToggle = { HomeLayout.setShown(ctx, id, !HomeLayout.shown(id)) }
            )
        }
    }
    if (st.touch) Hint(TOUCH_BLOCKS)
}

internal const val TOUCH_BLOCKS = "Tippen nimmt eine Zeile auf, die Pfeile verschieben sie. Das Auge zeigt oder versteckt sie."
internal fun blockKeys(st: StudioState): String =
    if (st.grabbed != null) "Hoch und Runter verschieben die Zeile, OK oder Zurück legt sie ab." else "OK nimmt die Zeile auf, dann verschieben Hoch und Runter sie. Rechts liegt das Auge zum Zeigen und Verstecken."

// ───────── View: lists and categories ─────────

@Composable
private fun ViewRail(st: StudioState) {
    val ctx = st.ctx
    val cinema = BrowsePrefs.detail
    StudioHeading("Listen")
    StudioChoice(
        "Standard-Ansicht", listOf("Raster", "Kino"), if (cinema) 1 else 0, StudioLogic.BROWSE,
        listOf("Raster zeigt viele Titel auf einmal. Kino zeigt oben die Details zum markierten Titel und unten eine Reihe zum Durchblättern.")
    ) { BrowsePrefs.set(ctx, it == 1) }
    // Grid and cinema each keep their own value; the row shows the one that acts now
    val per = if (cinema) listOf(0, 5, 6, 7, 8, 10, 12) else listOf(0, 4, 5, 6, 8, 10, 12)
    StudioChoice(
        if (cinema) "Titel pro Zeile (Kino)" else "Titel pro Zeile", per.map { if (it == 0) "Auto" else "$it" },
        QuickPanelLogic.index(per, if (cinema) General.kinoPerRow else General.perRow), StudioLogic.BROWSE,
        listOf("Raster und Kino merken sich je einen eigenen Wert.")
    ) { if (cinema) General.setKinoPerRow(ctx, per[it]) else General.setPerRow(ctx, per[it]) }
    val sorts = listOf("Wie bisher (je Tab)") + SORTS
    StudioChoice(
        "Standardsortierung", sorts, AppSettings.browseSort + 1, StudioLogic.BROWSE,
        listOf("Gilt für alle Listen (Filme, Serien, Kategorien, Suche). „Jahr: neueste zuerst“ zeigt neue Titel oben; Titel ohne Jahr stehen am Ende. „Wie bisher“ lässt jede Liste ihre eigene Sortierung behalten.")
    ) { AppSettings.setBrowseSort(ctx, it - 1) }

    // Home rows and cinema never open a card (their info is at the top), so the setting is here with the lists
    StudioChoice(
        "Vorschau beim Markieren", listOf("Infos auf dem Poster", "Breites Szenenbild"), General.previewStyle, StudioLogic.cardFocus(cinema),
        listOf("Das zeigt eine Karte, wenn sie kurz markiert bleibt.", "Gilt für das Raster und die Kategorien. Startseite und Kino zeigen die Infos oben.") + (if (DevicePerf.reduceVisuals) listOf(WEAK_OFF) else emptyList()), active = !DevicePerf.reduceVisuals
    ) { General.setPreviewStyle(ctx, it) }

    StudioHeading("Kategorien")
    StudioChoice(
        "Ansicht der Kategorien", listOf("Liste mit Vorschau", "Kacheln"), if (CatPrefs.listView) 0 else 1, StudioLogic.CATEGORIES,
        listOf("Die Sortierung der Titel in den Kategorien stellst du in den Schnelleinstellungen der Kategorien ein.")
    ) { CatPrefs.set(ctx, it == 0) }

    // These two only draw the grey placeholders since the grid follows "Titles per row"; kept and named for what they do
    StudioHeading("Beim Laden")
    val note = listOf("Nur für die grauen Platzhalter, die kurz zu sehen sind, während eine Liste lädt.")
    StudioChoice("Spalten der Platzhalter", (3..10).map { "$it" }, AppSettings.gridCols - 3, StudioLogic.BROWSE, note, raw = true) { AppSettings.setGrid(ctx, it + 3, AppSettings.gridRows) }
    StudioChoice("Zeilen der Platzhalter", (2..8).map { "$it" }, AppSettings.gridRows - 2, StudioLogic.BROWSE, note, raw = true) { AppSettings.setGrid(ctx, AppSettings.gridCols, it + 2) }
}

// ───────── Menu ─────────

@Composable
private fun MenuRail(st: StudioState) {
    val ctx = st.ctx
    StudioChoice("Position", SidebarPrefs.POS_NAMES, SidebarPrefs.pos, StudioLogic.menu(), listOf("Zurück bringt dich jederzeit in die Seitenleiste – auch wenn sie rechts oder oben steht.")) { SidebarPrefs.set(ctx, pos = it) }
    // The preview shows the closed menu here, so the difference is visible
    StudioSwitch(
        "Immer mit Text", SidebarPrefs.labels, StudioLogic.TOP,
        listOf("Aus: nur Symbole, die Texte erscheinen beim Hineingehen. An: Symbole und Texte sind immer zu sehen (braucht mehr Platz).")
    ) { SidebarPrefs.set(ctx, labels = it) }
    StudioHeading("Reihenfolge und Einträge")
    AppSettings.menuOrder.toList().forEachIndexed { i, id ->
        key(id) {
            val canHide = id != MenuLogic.HOME && id != MenuLogic.SETTINGS
            val on = id !in AppSettings.menuHidden
            StudioBlock(
                "m$id", MENU_LABELS[id], on, canGrab = true, canHide = canHide, position = i, note = if (canHide) null else "Immer sichtbar",
                info = StudioInfo(MENU_LABELS[id], StudioLogic.menu(id), blockKeys(st)) {
                    listOf(if (!on) "Versteckt" else if (id == MenuLogic.DOWNLOADS && !DownloadStore.hasAny(ctx)) EMPTY_NOW else if (canHide) "Gezeigt" else "Immer sichtbar")
                },
                onMove = { AppSettings.moveMenu(ctx, id, it) }, onToggle = { AppSettings.toggleMenu(ctx, id) }
            )
        }
    }
    if (st.touch) Hint(TOUCH_BLOCKS)
}

// ───────── Design and colour ─────────

private fun designName(): String = Look.DESIGNS.firstOrNull { it.accent == Look.accentIdx && it.bg == Look.bgIdx }?.name.orEmpty()
private fun accentName(i: Int): String = Look.ACCENTS.getOrNull(i)?.name ?: "Eigene Farben"

@Composable
private fun DesignRail(st: StudioState) {
    val ctx = st.ctx
    fun save(motion: Int = Look.motionChoice, scale: Int = Look.uiScale) = AppSettings.setLook(ctx, Look.accentIdx, Look.custom, Look.bgIdx, motion, scale, Look.custom2)
    val top = StudioLogic.TOP
    val now = Look.palette()
    StudioLink(
        StudioSub.STYLE, Lang.tr(STYLE_NAMES[StyleLogic.sanitize(Look.styleIdx)]), emptyList(), top,
        "Ein Stil stellt Anordnung, Menü, Startseite und Hintergrund ein. Dein Farbthema bleibt. Danach kannst du alles einzeln ändern.", STYLE_NAMES[StyleLogic.sanitize(Look.styleIdx)]
    )
    StudioHeading("Farben")
    StudioLink(StudioSub.DESIGNS, designName().ifEmpty { null }?.let { Lang.tr(it) }, emptyList(), top, "Stellt Farbthema und Hintergrund passend zueinander ein.", designName().ifEmpty { Look.DESIGNS[0].name })
    StudioLink(StudioSub.ACCENT, Lang.tr(accentName(Look.accentIdx)), listOf(now.fill, now.high), top, "Die Farbe für Knöpfe, Balken und Hervorhebungen.", accentName(Look.accentIdx).takeIf { Look.accentIdx in Look.ACCENTS.indices } ?: Look.ACCENTS[0].name)
    StudioLink(
        StudioSub.CUSTOM, Lang.tr(if (Look.accentIdx == Look.CUSTOM) "An" else "Aus"), listOf(rgb(Look.custom), rgb(if (Look.custom2 >= 0) Look.custom2 else Look.autoHighRgb())), top,
        CUSTOM_HELP,
        CUSTOM_SLOT
    )
    StudioLink(StudioSub.BACKGROUND, Lang.tr(Look.BGS[Look.bgIdx].name), listOf(now.bg, now.surf2), top, "Die Farbe der Seite und der Flächen darauf.", Look.BGS[Look.bgIdx].name)

    StudioChoice(
        "Fokus", FOCUS_NAMES, Look.focusStyle, top,
        listOf("So sieht das ausgewählte Element aus: weiß mit dunkler Schrift, in der Akzentfarbe mit heller Schrift oder nur mit weißem Rahmen.")
    ) { AppSettings.setFocusStyle(ctx, it) }

    StudioHeading("Schrift und Größe")
    StudioChoice(
        "Anzeigegröße", Look.SCALES, Look.uiScale, top,
        listOf("Standard ist 85 %: mehr Inhalt, Elemente bleiben gut lesbar. „Automatisch“ vergrößert die App auf sehr breiten Bildschirmen.")
    ) { save(scale = it) }
    StudioChoice("Schriftgröße", General.TEXT_SCALES, General.textScaleIdx, top, listOf("Wirkt zusätzlich zur Anzeigegröße.")) { General.setTextScale(ctx, it) }
    StudioChoice("Schriftart", General.FONTS, General.fontIdx, top, listOf("Outfit (Standard) und Inter sind in die App eingebaut, die übrigen Schriften stammen von deinem Gerät.")) { General.setFont(ctx, it) }

    StudioHeading("Bildschirm")
    StudioChoice(
        "Animationen", Look.MOTION, Look.motionChoice, top,
        if (DevicePerf.reduceVisuals) listOf(WEAK_OFF) else listOf("Animationen „Aus“ schaltet die Vergrößerung beim Fokus ab, „Dezent“ macht sie schwächer. Das schont schwache Geräte."), active = !DevicePerf.reduceVisuals
    ) { save(motion = it) }
    StudioSwitch("Uhr anzeigen", General.showClock, top, listOf("Uhrzeit und Datum oben neben der Glocke.")) { General.setShowClock(ctx, it) }
    // T-224j (P1): an overscan tool for TVs, keys only; hidden on a phone or tablet (the saved margin is kept)
    if (SettingsTouchLogic.showEdgeCalibration(isTouch())) {
        var calibrate by remember { mutableStateOf(false) }
        StudioCommand(
            "Bildschirmrand einstellen", top,
            listOf("Zeigt einen Rahmen mit vier Ecken am Fernseher: Stelle den Rand ein, bis alle vier Ecken sichtbar sind. Hilft, wenn dein Fernseher Menü oder Texte am Rand abschneidet.")
        ) { st.change("fit") { calibrate = true } }
        if (calibrate) FitCalibration { calibrate = false }
    }
}

/** German keys of the focus looks, by [FocusLogic] value. */
private val FOCUS_NAMES = listOf("Weiß", "Akzentfarbe", "Nur Umrandung")

/** T-212b: German keys of the style names and descriptions, by style id (see [StyleLogic.STYLES]). */
private val STYLE_NAMES = listOf("IPVIO", "Minimal", "Modern dunkel")
private val STYLE_DESCRIPTIONS = listOf(
    "Der Standard: große Vorschau, Menü links, Tiefblau.",
    "Ruhig: klassische Startseite, stehendes Banner, ohne Trailer, Graphit.",
    "Menü oben, Szenenbilder, breite Vorschau, OLED-Schwarz."
)

/** T-212b: German key of the label for one setting in the change list of a style. */
private fun styleSettingLabel(s: StyleLogic.Setting): String = when (s) {
    StyleLogic.Setting.BACKGROUND -> "Hintergrund"
    StyleLogic.Setting.MENU_POSITION -> "Menü"
    StyleLogic.Setting.MENU_LABELS -> "Immer mit Text"
    StyleLogic.Setting.HOME -> "Startseite"
    StyleLogic.Setting.BANNER -> "Banner wechselt"
    StyleLogic.Setting.TRAILER -> "Trailer auf der Startseite"
    StyleLogic.Setting.CARD_PICTURE -> "Kartenbild"
    StyleLogic.Setting.PREVIEW -> "Beim Markieren"
}

/** T-212b (issue #300): a style sets background, menu, home screen and cards through the existing settings; the colour theme stays. */
@Composable
private fun StylePicks(st: StudioState) {
    val current = AppSettings.styleValues()
    StyleLogic.STYLES.forEach { s ->
        val changes = StyleLogic.changes(current, s.id)
        StudioPick(
            STYLE_NAMES[s.id], Look.styleIdx == s.id && changes.isEmpty(), listOf(rgb(Look.BGS[s.values.bg].bg)), Look.palette(bgI = s.values.bg),
            listOfNotNull(
                STYLE_DESCRIPTIONS[s.id],
                if (changes.isEmpty()) "Dieser Stil ist eingestellt." else Lang.tr("Ändert: {0}").replace("{0}", changes.joinToString(" · ") { Lang.tr(styleSettingLabel(it)) }),
                if (Profiles.list.size > 1 && changes.any { it.deviceWide }) "Die Einstellungen der Startseite gelten für alle Profile." else null
            )
        ) { AppSettings.applyStyle(st.ctx, s.id) }
    }
}

@Composable
private fun DesignPicks(st: StudioState) = Look.DESIGNS.forEach { d ->
    val p = Look.palette(accent = d.accent, bgI = d.bg)
    StudioPick(d.name, Look.accentIdx == d.accent && Look.bgIdx == d.bg, listOf(p.bg, p.fill, p.high), p) {
        AppSettings.setLook(st.ctx, d.accent, Look.custom, d.bg, Look.motionChoice, Look.uiScale, Look.custom2)
    }
}

@Composable
private fun AccentPicks(st: StudioState) = Look.ACCENTS.indices.forEach { i ->
    val p = Look.palette(accent = i)
    StudioPick(accentName(i), Look.accentIdx == i, listOf(p.fill, p.high), p) {
        AppSettings.setLook(st.ctx, i, Look.custom, Look.bgIdx, Look.motionChoice, Look.uiScale, Look.custom2)
    }
}

@Composable
private fun BackgroundPicks(st: StudioState) = Look.BGS.indices.forEach { i ->
    val p = Look.palette(bgI = i)
    StudioPick(Look.BGS[i].name, Look.bgIdx == i, listOf(p.bg, p.surf2), p) {
        AppSettings.setLook(st.ctx, Look.accentIdx, Look.custom, i, Look.motionChoice, Look.uiScale, Look.custom2)
    }
}

private const val CUSTOM_SLOT = "Farbe wählen"
private const val CUSTOM_HELP = "Farbe 1 färbt Knöpfe, Balken und markierte Flächen – die Schrift darauf wird automatisch hell oder dunkel, damit sie lesbar bleibt. Farbe 2 färbt Hervorhebungen, Rahmen und farbige Schrift. „Automatisch“ berechnet Farbe 2 passend zu Farbe 1."

/** Two freely chosen colours. Choosing one also switches the colour theme to "Custom colours" (before T-388 that was a separate step). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomColours(st: StudioState) {
    var slot by remember { mutableIntStateOf(0) }
    val top = StudioLogic.TOP
    val c2 = if (Look.custom2 >= 0) Look.custom2 else Look.autoHighRgb()
    val current = if (slot == 0) Look.custom else c2
    val on = Look.accentIdx == Look.CUSTOM
    fun pick(rgb: Int) = st.change("custom:$slot:$rgb") {
        AppSettings.setLook(st.ctx, Look.CUSTOM, if (slot == 0) rgb else Look.custom, Look.bgIdx, Look.motionChoice, Look.uiScale, if (slot == 1) rgb else Look.custom2)
    }
    val what = listOf(CUSTOM_HELP)
    // Which of the two colours is edited: no setting, so it is not part of undo
    StudioSlot(CUSTOM_SLOT, listOf("Farbe 1 · Flächen", if (Look.custom2 >= 0) "Farbe 2 · Hervorhebung" else "Farbe 2 · automatisch"), slot, what) { slot = it }
    FlowRow(Modifier.padding(start = 4.dp, top = 6.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Look.SWATCHES.forEach { c ->
            val trial = if (slot == 0) Look.palette(accent = Look.CUSTOM, cust = c) else Look.palette(accent = Look.CUSTOM, cust2 = c)
            StudioSwatch(c, on && c == current, StudioInfo(ThemeMath.hexOf(c), top) { what }, trial) { pick(c) }
        }
    }
    var hex by remember(slot, current) { mutableStateOf(ThemeMath.hexOf(current)) }
    val parsed = ThemeMath.parseHex(hex)
    Field(hex, { hex = it.take(7) }, "#RRGGBB", Modifier.padding(top = 10.dp))
    StudioCommand(if (parsed != null) "Übernehmen" else "Ungültig", top, what) { parsed?.let { pick(it) } }
    if (slot == 1 && Look.custom2 >= 0) StudioCommand("Automatisch", top, what) {
        st.change("custom:auto") { AppSettings.setLook(st.ctx, Look.CUSTOM, Look.custom, Look.bgIdx, Look.motionChoice, Look.uiScale, -1) }
        st.landing = CUSTOM_SLOT; runCatching { st.target.requestFocus() }
    }
    if (Look.custom2 >= 0 && ThemeMath.contrast(Look.custom2, Look.BGS[Look.bgIdx].bg) < 3.0)
        Text("Farbe 2 ist auf diesem Hintergrund schwer lesbar.", color = DS.Warning, fontSize = DS.TextHint)
}
