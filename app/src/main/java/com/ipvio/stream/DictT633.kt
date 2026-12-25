package com.ipvio.stream

// T-633: the start page without channels.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

/** Registers the rows of DictT633. Called once at app start (see Lang.kt). */
fun loadT633Texts() {
    I18nCore.load(DictT633)
}

val DictT633 = """
Profil wechseln¦Switch profile¦Profil değiştir¦Promijeni profil¦Promijeni profil¦Promeni profil¦Cambiar de perfil¦Changer de profil¦Cambia profilo¦Ander profiel kiezen¦تبديل الملف الشخصي¦Zmień profil¦切换个人资料¦Trocar de perfil¦החלפת פרופיל¦Змінити профіль
"""
