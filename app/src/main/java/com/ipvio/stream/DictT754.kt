package com.ipvio.stream

// T-754: saved filters of the Sports Hub.
// Format: de ¦ en ¦ tr ¦ bs ¦ hr ¦ sr ¦ es ¦ fr ¦ it ¦ nl ¦ ar ¦ pl ¦ zh ¦ pt ¦ he ¦ uk.
// Written by the assistant; not yet checked by native speakers.

internal const val SAVE_THIS = "Diesen Filter speichern"
internal const val SAVE_EMPTY = "Wähle zuerst unten etwas aus"
internal const val SAVE_FULL = "Höchstens {0} Filter"
internal const val REPLACE_FILTER = "Durch jetzige Auswahl ersetzen"
internal const val RENAME_FILTER = "Filter umbenennen"
internal const val DELETE_FILTER = "Filter löschen?"
internal const val OPENS_TAB = "Öffnet den Tab „{0}“"
internal const val SAVED_HINT = "OK halten: Filter ändern"
internal const val SAVED_HINT_TOUCH = "Lange berühren: Filter ändern"

/** Registers the rows of DictT754. Called once at app start (see Lang.kt). */
fun loadT754Texts() {
    I18nCore.load(DictT754)
}

val DictT754 = """
Diesen Filter speichern¦Save this filter¦Bu filtreyi kaydet¦Sačuvaj ovaj filter¦Spremi ovaj filtar¦Сачувај овај филтер¦Guardar este filtro¦Enregistrer ce filtre¦Salva questo filtro¦Dit filter opslaan¦حفظ هذه التصفية¦Zapisz ten filtr¦保存此筛选¦Guardar este filtro¦שמירת המסנן הזה¦Зберегти цей фільтр
Wähle zuerst unten etwas aus¦Choose something below first¦Önce aşağıdan bir şey seç¦Prvo izaberi nešto ispod¦Prvo odaberi nešto ispod¦Прво изабери нешто испод¦Primero elige algo abajo¦Choisis d’abord quelque chose ci-dessous¦Scegli prima qualcosa qui sotto¦Kies eerst hieronder iets¦اختر شيئًا من الأسفل أولًا¦Najpierw wybierz coś poniżej¦请先在下方选择¦Escolhe primeiro algo em baixo¦קודם בחר משהו למטה¦Спершу вибери щось нижче
Höchstens {0} Filter¦At most {0} filters¦En fazla {0} filtre¦Najviše {0} filtera¦Najviše {0} filtara¦Највише {0} филтера¦Máximo {0} filtros¦{0} filtres au maximum¦Al massimo {0} filtri¦Maximaal {0} filters¦{0} تصفيات كحد أقصى¦Maksymalnie {0} filtrów¦最多 {0} 个筛选¦No máximo {0} filtros¦עד {0} מסננים¦Не більше {0} фільтрів
Durch jetzige Auswahl ersetzen¦Replace with the current choice¦Şimdiki seçimle değiştir¦Zamijeni trenutnim izborom¦Zamijeni trenutačnim odabirom¦Замени тренутним избором¦Reemplazar por la selección actual¦Remplacer par le choix actuel¦Sostituisci con la scelta attuale¦Vervangen door huidige keuze¦استبدال بالاختيار الحالي¦Zastąp obecnym wyborem¦替换为当前选择¦Substituir pela escolha atual¦החלפה בבחירה הנוכחית¦Замінити поточним вибором
Filter umbenennen¦Rename filter¦Filtreyi yeniden adlandır¦Preimenuj filter¦Preimenuj filtar¦Преименуј филтер¦Renombrar filtro¦Renommer le filtre¦Rinomina filtro¦Filter hernoemen¦إعادة تسمية التصفية¦Zmień nazwę filtra¦重命名筛选¦Mudar o nome do filtro¦שינוי שם המסנן¦Перейменувати фільтр
Filter löschen?¦Delete filter?¦Filtre silinsin mi?¦Obrisati filter?¦Izbrisati filtar?¦Обрисати филтер?¦¿Eliminar el filtro?¦Supprimer le filtre ?¦Eliminare il filtro?¦Filter verwijderen?¦حذف التصفية؟¦Usunąć filtr?¦删除此筛选？¦Eliminar o filtro?¦למחוק את המסנן?¦Видалити фільтр?
Öffnet den Tab „{0}“¦Opens the tab “{0}”¦“{0}” sekmesini açar¦Otvara karticu „{0}“¦Otvara karticu „{0}“¦Отвара картицу „{0}“¦Abre la pestaña «{0}»¦Ouvre l’onglet « {0} »¦Apre la scheda “{0}”¦Opent het tabblad ‘{0}’¦تفتح علامة التبويب «{0}»¦Otwiera kartę „{0}”¦打开标签页“{0}”¦Abre o separador “{0}”¦פותח את הכרטיסייה „{0}”¦Відкриває вкладку «{0}»
OK halten: Filter ändern¦Hold OK: change a filter¦OK'i basılı tut: filtreyi değiştir¦Drži OK: izmijeni filter¦Drži OK: promijeni filtar¦Држи OK: измени филтер¦Mantén OK: cambiar un filtro¦Maintenir OK : modifier un filtre¦Tieni premuto OK: modifica un filtro¦OK ingedrukt houden: filter wijzigen¦اضغط مطولًا على OK: تعديل تصفية¦Przytrzymaj OK: zmień filtr¦长按 OK：更改筛选¦Mantém OK premido: alterar um filtro¦החזק OK: שינוי מסנן¦Утримуй OK: змінити фільтр
Lange berühren: Filter ändern¦Touch and hold: change a filter¦Uzun dokun: filtreyi değiştir¦Dodirni i drži: izmijeni filter¦Dodirni i drži: promijeni filtar¦Додирни и држи: измени филтер¦Mantén pulsado: cambiar un filtro¦Appui long : modifier un filtre¦Tocca e tieni premuto: modifica un filtro¦Lang indrukken: filter wijzigen¦اضغط مطولًا: تعديل تصفية¦Dotknij i przytrzymaj: zmień filtr¦长按：更改筛选¦Toca sem soltar: alterar um filtro¦לחיצה ארוכה: שינוי מסנן¦Натисни й утримуй: змінити фільтр
"""
