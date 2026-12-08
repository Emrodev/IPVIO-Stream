package com.ipvio.stream

// T-153: own TV guide (several XMLTV addresses, guide first or as fallback, guide logos, own guide channel per channel).
// Format: German key¦English. Other languages fall back to English (as DictPhone). Drafted by the assistant.
val DictT153 = """
TV-Guide wählen …¦Choose TV guide …
TV-Guide wählen (eigene Wahl) …¦Choose TV guide (own choice) …
TV-Guide wählen¦Choose TV guide
TV-Guide gespeichert, wird neu geladen …¦TV guide saved, loading again …
Wähle den Sender aus deinem TV-Guide, dessen Programm und Logo dieser Sender zeigen soll. Der Name darf anders sein.¦Choose the channel of your TV guide whose program and logo this channel should show. The name may be different.
Sender im TV-Guide suchen¦Search channels in the TV guide
Automatisch¦Automatic
tvg-id oder Name, wie bisher¦tvg-id or name, as before
Kein TV-Guide¦No TV guide
Nur das Programm des Anbieters¦Only the provider's program
Noch keine Senderliste: lade den TV-Guide unter Einstellungen > Live TV einmal neu.¦No channel list yet: reload the TV guide once under Settings > Live TV.
Mehrere eigene XMLTV-Adressen: mit Leerzeichen trennen.¦Several own XMLTV addresses: separate them with spaces.
Eigenen TV-Guide zuerst verwenden¦Use my own TV guide first
Aus: das Programm des Anbieters zuerst, dein TV-Guide füllt nur die Lücken. An: dein TV-Guide zuerst.¦Off: the provider's program first, your TV guide only fills the gaps. On: your TV guide first.
Logos aus dem TV-Guide bevorzugen¦Prefer logos from the TV guide
Aus: Logos aus dem TV-Guide nur für Sender ohne eigenes Logo. An: immer das Logo aus dem TV-Guide, wenn es eines gibt.¦Off: logos from the TV guide only for channels without their own logo. On: always the logo from the TV guide when there is one.
Falsches oder fehlendes Programm? Auf dem Sender OK gedrückt halten > „TV-Guide wählen …“ und den passenden Sender aus dem TV-Guide auswählen, auch wenn der Name anders ist.¦Wrong or missing program? Hold OK on the channel > "Choose TV guide …" and pick the matching channel of the TV guide, even if its name is different.
"""
