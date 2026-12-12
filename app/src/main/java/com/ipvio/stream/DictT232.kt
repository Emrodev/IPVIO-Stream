package com.ipvio.stream

// T-232 (issue #284): English rows for UI texts that had no dictionary row and showed German in the English UI. Found by
// .claude/scripts/untranslated-check.py. Format: de ¦ en. The other languages are left empty on purpose: I18nCore then
// shows the English text until real translations are added (docs/tasks/T-232-untranslated-texts.md, open item).
// The German text is the translation key (CLAUDE.md section 5) and is copied unchanged from the code.

/** Registers the rows of T-232. Called once at app start (see Lang.kt). */
fun loadT232Texts() {
    I18nCore.load(DictT232)
}

val DictT232 = """
Sendungen nachträglich ansehen¦Watch shows after they aired
Sender mit Archiv¦channels with archive
Kein Sender mit Archiv¦No channel with archive
Ob es ein Archiv gibt und wie weit es zurückreicht, bestimmt dein Anbieter. Wird für einen Sender ein Archiv gemeldet, erscheint er hier.¦Whether there is an archive, and how far back it goes, is decided by your provider. A channel appears here once an archive is reported for it.
Tage¦days
Schalte Reihen ein oder aus und lege ihre Reihenfolge fest. Reihen ohne Inhalt bleiben automatisch versteckt.¦Turn rows on or off and set their order. Rows without content stay hidden automatically.
Kategorie¦Category
OK: Reihe greifen und ablegen. Hoch und Runter verschieben sie. Rechts wählt „Gezeigt“ oder „Versteckt“.¦OK: pick up or drop a row. Up and Down move it. Right selects "Shown" or "Hidden".
Schalte Reihen und Widgets der Startseite ein oder aus und lege ihre Reihenfolge fest. Die Änderung gilt sofort.¦Turn rows and widgets of the home page on or off and set their order. The change applies at once.
OK: Eintrag greifen und ablegen. Hoch und Runter verschieben ihn. Rechts wählt „Gezeigt“ oder „Versteckt“.¦OK: pick up or drop an entry. Up and Down move it. Right selects "Shown" or "Hidden".
Melde dich mit demselben Code auf dem Handy bei deinem Trakt-Konto an:¦Sign in to your Trakt account on your phone with the same code:
Gilt nur, wenn die Steuerleiste zu ist. Eigene Einstellungen, unabhängig von der Uhr.¦Applies only while the control bar is closed. Own settings, independent of the clock.
Konto¦Account
Zeigt, um wie viel Uhr der Film endet, beim Abspielen in einer Ecke (nicht, solange die Steuerleiste offen ist). Eigene Einstellungen, unabhängig von der Uhr.¦Shows the time at which the movie ends, in a corner during playback (not while the control bar is open). Own settings, independent of the clock.
Dunkler Kasten hinter der Endzeit. Aus = nur die Zahlen.¦Dark box behind the end time. Off = numbers only.
1. Was überhaupt geladen wird: Sprachen, die du ausschaltest, werden nicht aus der Playlist gelesen. Das spart Arbeitsspeicher und macht große Playlists schneller. Eine Änderung lädt die Playlist neu.¦1. What is loaded at all: languages you turn off are not read from the playlist. This saves memory and makes large playlists faster. A change reloads the playlist.
2. Ganze Bündel auf einmal ausblenden, nach der Kennung deines Anbieters (zum Beispiel jede Kategorie, die mit „TR |“ beginnt). Wirkt sofort, ohne Neuladen.¦2. Hide whole bundles at once, by your provider's prefix (for example every category that starts with "TR |"). Takes effect at once, without reloading.
3. Einzelne Kategorien ausblenden oder nach einem Namen suchen und alle Treffer auf einmal umschalten. Wirkt sofort, ohne Neuladen. Gruppen und Kategorien nutzen dieselbe Ausblendliste, was du in einem der beiden Tabs ausblendest, summiert sich.¦3. Hide single categories, or search for a name and switch all matches at once. Takes effect at once, without reloading. Groups and categories share the same hidden list, so what you hide in either tab adds up.
Verwirft alles, was für die aktive Playlist gespeichert ist, und lädt sie neu vom Anbieter. Hilft, wenn Kategorien oder Sender fehlen. Name, Backup-Server und Sprachauswahl bleiben erhalten.¦Discards everything stored for the active playlist and loads it again from the provider. Helps when categories or channels are missing. Name, backup server and language choice are kept.
Welche Sprachen geladen werden und welche Gruppen und Kategorien ausgeblendet sind, stellst du auf der Seite Genres & Kategorien ein.¦You set which languages are loaded and which groups and categories are hidden on the Genres & categories page.
Wie bisher (je Tab)¦As before (per tab)
"""
