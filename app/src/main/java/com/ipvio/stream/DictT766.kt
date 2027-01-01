package com.ipvio.stream

// T-766: move a favorite to any place in one step.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Registers the rows of DictT766. Called once at app start (see Lang.kt). */
fun loadT766Texts() {
    I18nCore.load(DictT766)
}

val DictT766 = """
An eine Stelle verschieben …¦Move to position …¦Bir konuma taşı …¦Pomjeri na mjesto …¦Premjesti na mjesto …¦Помери на место …¦Mover a una posición …¦Déplacer à une position …¦Sposta in una posizione …¦Naar positie verplaatsen …¦نقل إلى موضع …¦Przenieś na pozycję …¦移到指定位置 …¦Mover para uma posição …¦העברה למיקום …¦Перемістити на позицію …
Neue Stelle wählen¦Choose the new position¦Yeni konumu seç¦Izaberi novo mjesto¦Odaberi novo mjesto¦Изабери ново место¦Elige la nueva posición¦Choisissez la nouvelle position¦Scegli la nuova posizione¦Kies de nieuwe positie¦اختر الموضع الجديد¦Wybierz nową pozycję¦选择新位置¦Escolha a nova posição¦בחירת המיקום החדש¦Виберіть нову позицію
"""
