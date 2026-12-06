package com.ipvio.stream

// T-109c: choose languages and categories before a playlist is loaded (Settings > Playlists, and the question when a playlist is added).
// Format: key¦English¦Turkish¦Bosnian¦Croatian¦Serbian¦Spanish¦French¦Italian (Croatian and Serbian empty = same as Bosnian).
// Dutch, Arabic, Polish, Chinese and Portuguese: own columns below.
// Drafted by the assistant, not reviewed by native speakers.
val DictT109 = """
Welche Sprachen schaust du?¦Which languages do you watch?¦Hangi dillerde izliyorsun?¦Koje jezike gledaš?¦¦¦¿En qué idiomas ves contenido?¦Dans quelles langues regardes-tu ?¦In quali lingue guardi i contenuti?
Die App hat {#0} Kategorien in {#1} Sprachen gefunden. Nur die gewählten Sprachen werden geladen. Das geht schneller und braucht weniger Speicher.¦The app found {#0} categories in {#1} languages. Only the chosen languages are loaded. This is faster and needs less memory.¦Uygulama {#1} dilde {#0} kategori buldu. Yalnızca seçilen diller yüklenir. Bu daha hızlıdır ve daha az bellek kullanır.¦Aplikacija je pronašla {#0} kategorija na {#1} jezika. Učitavaju se samo odabrani jezici. Tako je brže i treba manje memorije.¦¦¦La app encontró {#0} categorías en {#1} idiomas. Solo se cargan los idiomas elegidos. Es más rápido y necesita menos memoria.¦L'appli a trouvé {#0} catégories dans {#1} langues. Seules les langues choisies sont chargées. C'est plus rapide et demande moins de mémoire.¦L'app ha trovato {#0} categorie in {#1} lingue. Vengono caricate solo le lingue scelte. È più veloce e richiede meno memoria.
Weiter¦Next¦İleri¦Dalje¦¦¦Siguiente¦Suivant¦Avanti
Alle auswählen¦Select all¦Tümünü seç¦Odaberi sve¦¦¦Seleccionar todo¦Tout sélectionner¦Seleziona tutto
Keine auswählen¦Select none¦Hiçbirini seçme¦Ne odaberi ništa¦¦¦No seleccionar nada¦Tout désélectionner¦Deseleziona tutto
{#0} Kategorien¦{#0} categories¦{#0} kategori¦{#0} kategorija¦¦¦{#0} categorías¦{#0} catégories¦{#0} categorie
{#0} Einträge¦{#0} entries¦{#0} öğe¦{#0} stavki¦¦¦{#0} entradas¦{#0} entrées¦{#0} voci
Bitte mindestens eine Kategorie wählen.¦Please choose at least one category.¦Lütfen en az bir kategori seç.¦Odaberi najmanje jednu kategoriju.¦¦¦Elige al menos una categoría.¦Choisis au moins une catégorie.¦Scegli almeno una categoria.
Kategorien ohne Sprache¦Categories without a language¦Dili olmayan kategoriler¦Kategorije bez jezika¦¦¦Categorías sin idioma¦Catégories sans langue¦Categorie senza lingua
Diese Kategorien konnte die App keiner Sprache zuordnen. Alles bleibt gewählt, bis du es abwählst. Mit OK wählst du ab, mit Rechts öffnest du einen Ordner.¦The app could not assign these categories to a language. Everything stays selected until you uncheck it. OK unchecks, Right opens a folder.¦Uygulama bu kategorileri bir dile atayamadı. Sen kaldırana kadar her şey seçili kalır. Tamam seçimi kaldırır, Sağ bir klasörü açar.¦Aplikacija nije mogla dodijeliti ove kategorije nijednom jeziku. Sve ostaje odabrano dok ne poništiš. OK poništava odabir, Desno otvara mapu.¦¦¦La app no pudo asignar estas categorías a ningún idioma. Todo queda seleccionado hasta que lo desmarques. OK desmarca, Derecha abre una carpeta.¦L'appli n'a pu attribuer ces catégories à aucune langue. Tout reste sélectionné jusqu'à ce que tu le décoches. OK décoche, Droite ouvre un dossier.¦L'app non ha potuto assegnare queste categorie a una lingua. Tutto resta selezionato finché non lo deselezioni. OK deseleziona, Destra apre una cartella.
{#0} von {#1} Kategorien gewählt¦{#0} of {#1} categories selected¦{#1} kategoriden {#0} tanesi seçili¦Odabrano {#0} od {#1} kategorija¦¦¦{#0} de {#1} categorías seleccionadas¦{#0} catégories sur {#1} sélectionnées¦{#0} categorie su {#1} selezionate
Keine Kategorie gefunden¦No category found¦Kategori bulunamadı¦Nije pronađena nijedna kategorija¦¦¦No se encontró ninguna categoría¦Aucune catégorie trouvée¦Nessuna categoria trovata
Inhalte vor dem Laden wählen¦Choose content before loading¦İçeriği yüklemeden önce seç¦Odaberi sadržaj prije učitavanja¦¦¦Elegir contenido antes de cargar¦Choisir le contenu avant le chargement¦Scegli i contenuti prima del caricamento
Ein: Beim Hinzufügen einer Playlist fragt die App, welche Sprachen und Kategorien geladen werden. Große Playlists laden so deutlich schneller und brauchen weniger Speicher. Aus: die Playlist wird komplett geladen.¦On: when you add a playlist, the app asks which languages and categories to load. Large playlists load much faster and need less memory this way. Off: the whole playlist is loaded.¦Açık: Bir oynatma listesi eklerken uygulama hangi dillerin ve kategorilerin yükleneceğini sorar. Büyük listeler böylece çok daha hızlı yüklenir ve daha az bellek kullanır. Kapalı: liste tamamen yüklenir.¦Uključeno: pri dodavanju playliste aplikacija pita koji se jezici i kategorije učitavaju. Velike playliste se tako učitavaju znatno brže i trebaju manje memorije. Isključeno: playlista se učitava u cijelosti.¦¦¦Activado: al añadir una lista, la app pregunta qué idiomas y categorías cargar. Así las listas grandes cargan mucho más rápido y necesitan menos memoria. Desactivado: la lista se carga completa.¦Activé : à l'ajout d'une liste, l'appli demande quelles langues et catégories charger. Les grandes listes se chargent ainsi bien plus vite et demandent moins de mémoire. Désactivé : la liste est chargée en entier.¦Attivo: quando aggiungi una playlist, l'app chiede quali lingue e categorie caricare. Le playlist grandi si caricano molto più in fretta e richiedono meno memoria. Disattivo: la playlist viene caricata per intero.
Kategorien werden gelesen …¦Reading categories …¦Kategoriler okunuyor …¦Čitanje kategorija …¦¦¦Leyendo categorías …¦Lecture des catégories …¦Lettura delle categorie …
Inhalte auswählen¦Choose content¦İçerik seç¦Odaberi sadržaj¦¦¦Elegir contenido¦Choisir le contenu¦Scegli i contenuti
"""

val DictT109Nl = """
Welche Sprachen schaust du?¦Welke talen kijk je?
Die App hat {#0} Kategorien in {#1} Sprachen gefunden. Nur die gewählten Sprachen werden geladen. Das geht schneller und braucht weniger Speicher.¦De app vond {#0} categorieën in {#1} talen. Alleen de gekozen talen worden geladen. Dat gaat sneller en kost minder geheugen.
Weiter¦Volgende
Alle auswählen¦Alles selecteren
Keine auswählen¦Niets selecteren
{#0} Kategorien¦{#0} categorieën
{#0} Einträge¦{#0} items
Bitte mindestens eine Kategorie wählen.¦Kies minstens één categorie.
Kategorien ohne Sprache¦Categorieën zonder taal
Diese Kategorien konnte die App keiner Sprache zuordnen. Alles bleibt gewählt, bis du es abwählst. Mit OK wählst du ab, mit Rechts öffnest du einen Ordner.¦De app kon deze categorieën aan geen enkele taal toewijzen. Alles blijft gekozen totdat je het uitvinkt. OK vinkt uit, Rechts opent een map.
{#0} von {#1} Kategorien gewählt¦{#0} van {#1} categorieën gekozen
Keine Kategorie gefunden¦Geen categorie gevonden
Inhalte vor dem Laden wählen¦Inhoud kiezen vóór het laden
Ein: Beim Hinzufügen einer Playlist fragt die App, welche Sprachen und Kategorien geladen werden. Große Playlists laden so deutlich schneller und brauchen weniger Speicher. Aus: die Playlist wird komplett geladen.¦Aan: bij het toevoegen van een afspeellijst vraagt de app welke talen en categorieën worden geladen. Grote lijsten laden zo veel sneller en gebruiken minder geheugen. Uit: de hele lijst wordt geladen.
Kategorien werden gelesen …¦Categorieën worden gelezen …
Inhalte auswählen¦Inhoud kiezen
"""

val DictT109Ar = """
Welche Sprachen schaust du?¦ما اللغات التي تشاهدها؟
Die App hat {#0} Kategorien in {#1} Sprachen gefunden. Nur die gewählten Sprachen werden geladen. Das geht schneller und braucht weniger Speicher.¦وجد التطبيق {#0} فئة بـ{#1} لغة. يتم تحميل اللغات المختارة فقط. هذا أسرع ويحتاج إلى ذاكرة أقل.
Weiter¦التالي
Alle auswählen¦تحديد الكل
Keine auswählen¦إلغاء تحديد الكل
{#0} Kategorien¦{#0} فئة
{#0} Einträge¦{#0} عنصرًا
Bitte mindestens eine Kategorie wählen.¦يرجى اختيار فئة واحدة على الأقل.
Kategorien ohne Sprache¦فئات بلا لغة
Diese Kategorien konnte die App keiner Sprache zuordnen. Alles bleibt gewählt, bis du es abwählst. Mit OK wählst du ab, mit Rechts öffnest du einen Ordner.¦تعذّر على التطبيق ربط هذه الفئات بأي لغة. يبقى كل شيء محددًا حتى تلغي تحديده. زر OK يلغي التحديد، والسهم الأيمن يفتح مجلدًا.
{#0} von {#1} Kategorien gewählt¦تم تحديد {#0} من {#1} فئة
Keine Kategorie gefunden¦لم يتم العثور على أي فئة
Inhalte vor dem Laden wählen¦اختيار المحتوى قبل التحميل
Ein: Beim Hinzufügen einer Playlist fragt die App, welche Sprachen und Kategorien geladen werden. Große Playlists laden so deutlich schneller und brauchen weniger Speicher. Aus: die Playlist wird komplett geladen.¦تشغيل: عند إضافة قائمة تشغيل يسأل التطبيق عن اللغات والفئات المراد تحميلها. بهذا تُحمَّل القوائم الكبيرة أسرع بكثير وتحتاج إلى ذاكرة أقل. إيقاف: تُحمَّل القائمة كاملة.
Kategorien werden gelesen …¦جارٍ قراءة الفئات …
Inhalte auswählen¦اختيار المحتوى
"""

val DictT109Pl = """
Welche Sprachen schaust du?¦Jakie języki oglądasz?
Die App hat {#0} Kategorien in {#1} Sprachen gefunden. Nur die gewählten Sprachen werden geladen. Das geht schneller und braucht weniger Speicher.¦Aplikacja znalazła {#0} kategorii w {#1} językach. Wczytywane są tylko wybrane języki. Jest to szybsze i zajmuje mniej pamięci.
Weiter¦Dalej
Alle auswählen¦Zaznacz wszystko
Keine auswählen¦Odznacz wszystko
{#0} Kategorien¦{#0} kategorii
{#0} Einträge¦{#0} pozycji
Bitte mindestens eine Kategorie wählen.¦Wybierz co najmniej jedną kategorię.
Kategorien ohne Sprache¦Kategorie bez języka
Diese Kategorien konnte die App keiner Sprache zuordnen. Alles bleibt gewählt, bis du es abwählst. Mit OK wählst du ab, mit Rechts öffnest du einen Ordner.¦Aplikacja nie mogła przypisać tych kategorii do żadnego języka. Wszystko pozostaje zaznaczone, dopóki tego nie odznaczysz. OK odznacza, strzałka w prawo otwiera folder.
{#0} von {#1} Kategorien gewählt¦Wybrano {#0} z {#1} kategorii
Keine Kategorie gefunden¦Nie znaleziono kategorii
Inhalte vor dem Laden wählen¦Wybierz zawartość przed wczytaniem
Ein: Beim Hinzufügen einer Playlist fragt die App, welche Sprachen und Kategorien geladen werden. Große Playlists laden so deutlich schneller und brauchen weniger Speicher. Aus: die Playlist wird komplett geladen.¦Wł.: po dodaniu playlisty aplikacja pyta, które języki i kategorie wczytać. Duże playlisty wczytują się dzięki temu znacznie szybciej i zajmują mniej pamięci. Wył.: playlista jest wczytywana w całości.
Kategorien werden gelesen …¦Odczytywanie kategorii …
Inhalte auswählen¦Wybierz zawartość
"""

val DictT109Zh = """
Welche Sprachen schaust du?¦你看哪些语言的内容？
Die App hat {#0} Kategorien in {#1} Sprachen gefunden. Nur die gewählten Sprachen werden geladen. Das geht schneller und braucht weniger Speicher.¦应用发现了 {#1} 种语言的 {#0} 个分类。只会加载所选语言。这样更快，占用内存更少。
Weiter¦下一步
Alle auswählen¦全选
Keine auswählen¦全不选
{#0} Kategorien¦{#0} 个分类
{#0} Einträge¦{#0} 项
Bitte mindestens eine Kategorie wählen.¦请至少选择一个分类。
Kategorien ohne Sprache¦没有语言的分类
Diese Kategorien konnte die App keiner Sprache zuordnen. Alles bleibt gewählt, bis du es abwählst. Mit OK wählst du ab, mit Rechts öffnest du einen Ordner.¦应用无法将这些分类归入任何语言。在你取消勾选之前，所有分类都保持选中。按确定键取消勾选，按右键打开文件夹。
{#0} von {#1} Kategorien gewählt¦已选择 {#0} / {#1} 个分类
Keine Kategorie gefunden¦未找到分类
Inhalte vor dem Laden wählen¦加载前选择内容
Ein: Beim Hinzufügen einer Playlist fragt die App, welche Sprachen und Kategorien geladen werden. Große Playlists laden so deutlich schneller und brauchen weniger Speicher. Aus: die Playlist wird komplett geladen.¦开：添加播放列表时，应用会询问要加载哪些语言和分类。这样大型播放列表加载快得多，占用内存也更少。关：完整加载播放列表。
Kategorien werden gelesen …¦正在读取分类 …
Inhalte auswählen¦选择内容
"""

val DictT109Pt = """
Welche Sprachen schaust du?¦Quais idiomas você assiste?
Die App hat {#0} Kategorien in {#1} Sprachen gefunden. Nur die gewählten Sprachen werden geladen. Das geht schneller und braucht weniger Speicher.¦O app encontrou {#0} categorias em {#1} idiomas. Somente os idiomas escolhidos são carregados. Isso é mais rápido e usa menos memória.
Weiter¦Avançar
Alle auswählen¦Selecionar tudo
Keine auswählen¦Desmarcar tudo
{#0} Kategorien¦{#0} categorias
{#0} Einträge¦{#0} itens
Bitte mindestens eine Kategorie wählen.¦Escolha pelo menos uma categoria.
Kategorien ohne Sprache¦Categorias sem idioma
Diese Kategorien konnte die App keiner Sprache zuordnen. Alles bleibt gewählt, bis du es abwählst. Mit OK wählst du ab, mit Rechts öffnest du einen Ordner.¦O app não conseguiu associar estas categorias a nenhum idioma. Tudo continua selecionado até você desmarcar. OK desmarca, Direita abre uma pasta.
{#0} von {#1} Kategorien gewählt¦{#0} de {#1} categorias selecionadas
Keine Kategorie gefunden¦Nenhuma categoria encontrada
Inhalte vor dem Laden wählen¦Escolher o conteúdo antes de carregar
Ein: Beim Hinzufügen einer Playlist fragt die App, welche Sprachen und Kategorien geladen werden. Große Playlists laden so deutlich schneller und brauchen weniger Speicher. Aus: die Playlist wird komplett geladen.¦Ativado: ao adicionar uma playlist, o app pergunta quais idiomas e categorias carregar. Assim, playlists grandes carregam bem mais rápido e usam menos memória. Desativado: a playlist é carregada por completo.
Kategorien werden gelesen …¦Lendo as categorias …
Inhalte auswählen¦Escolher conteúdo
"""
