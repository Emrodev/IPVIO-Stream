package com.ipvio.stream

// T-376: texts of the simpler backup and restore flow (Settings > Backup, first start). Later subtasks add their rows here.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Registers the rows of DictT376. Called once at app start (see Lang.kt). */
fun loadT376Texts() {
    I18nCore.load(DictT376)
}

val DictT376 = """
Google Drive, Handy, Datei¦Google Drive, phone, file¦Google Drive, telefon, dosya¦Google Drive, telefon, datoteka¦Google Drive, telefon, datoteka¦Google Drive, telefon, datoteka¦Google Drive, móvil, archivo¦Google Drive, téléphone, fichier¦Google Drive, telefono, file¦Google Drive, telefoon, bestand¦Google Drive، الهاتف، ملف¦Google Drive, telefon, plik¦Google Drive、手机、文件¦Google Drive, celular, arquivo¦Google Drive, טלפון, קובץ¦Google Drive, телефон, файл
"""
