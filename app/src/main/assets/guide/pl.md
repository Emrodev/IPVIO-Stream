=== install | start | pobierz,apk,fire tv,firestick,google tv,android tv,downloader,4200542,vega
# Zainstaluj aplikację na Fire TV lub Android TV
Dwie minuty z darmową aplikacją Downloader. Konto nie jest potrzebne.
## Jakie masz urządzenie?
? Wybierz swoje urządzenie, żeby zobaczyć, jak zainstalować
= Fire TV
Niektóre nowe modele Fire TV działają na Vega OS zamiast na Androidzie. Aplikacji Androida, takich jak ta, nie da się na nich zainstalować.
1. Otwórz sklep z aplikacjami w telewizorze i zainstaluj **Downloader** (od AFTVnews).
2. Otwórz Downloader i wpisz kod **4200542**. Plik aplikacji się pobierze.
3. Telewizor poprosi o zgodę. Zezwól na [[Install unknown apps]] dla Downloadera.
4. Wybierz **Install**, a potem **Open**.
**Gdzie jest zgoda?** Otwórz [[Settings > My Fire TV > Developer options > Install unknown apps]] i włącz Downloader. Jeśli nie widzisz *Developer options*, otwórz [[My Fire TV > About]] i naciśnij siedem razy OK na nazwie urządzenia.
= Google TV, Android TV albo box z Androidem
1. Otwórz sklep z aplikacjami w telewizorze i zainstaluj **Downloader** (od AFTVnews).
2. Otwórz Downloader i wpisz kod **4200542**. Plik aplikacji się pobierze.
3. Telewizor poprosi o zgodę. Zezwól na [[Install unknown apps]] dla Downloadera.
4. Wybierz **Install**, a potem **Open**.
**Gdzie jest zgoda?** Otwórz ustawienia telewizora i poszukaj [[Apps > Security & restrictions > Unknown sources]]. Włącz Downloader. Nazwy trochę różnią się między markami.
= Telefon albo tablet z Androidem
Pobierz plik ze [strony wydań](https://github.com/Emrodev/IPVIO-Stream/releases/latest) w przeglądarce, otwórz go i zezwól na instalację.
= Fire TV z Vega OS
**IPVIO tu nie działa.** Vega OS to nie Android. Aplikacji Androida, takich jak ta, nie da się na nim zainstalować.
= Telewizor Samsung (Tizen) albo LG (webOS)
**IPVIO tu nie działa.** Nie ma wersji na Samsung Tizen ani LG webOS.
= Apple TV
**IPVIO tu nie działa.** Nie ma wersji na Apple TV.
! Potrzebujesz Androida 7.0 lub nowszego.
Chcesz być pewny pliku? [Sprawdź APK](verify-apk).
Następny krok: [dodaj swoją playlistę](add-playlist).

=== add-playlist | start | m3u,xtream,stalker,mac,logowanie,link,url,portal,demo,dodaj playlistę,jaki link,user agent,identyfikator,numer seryjny,device id,kraje,porządki,drm,clearkey,widevine,niekompletna
# Dodaj swoją playlistę
IPVIO to tylko odtwarzacz. Kanały pochodzą z twojej własnej playlisty.
! Aplikacja nie zawiera kanałów, filmów ani seriali, i nie możemy podać ci linku. Dane logowania dostajesz od swojego dostawcy IPTV.
## Co dał ci dostawca?
? Wybierz, co masz
= Adres internetowy (M3U)
1. Wybierz [[Wpisz tutaj]], a potem [[Link M3U]].
2. Wpisz pełny adres, z *http://* albo *https://*.
3. Wybierz [[Dodaj]].
= Serwer, nazwa użytkownika i hasło (Xtream)
1. Wybierz [[Wpisz tutaj]], a potem [[Xtream-Login]].
2. Wpisz serwer, nazwę użytkownika i hasło. Wielkie litery mają znaczenie.
3. Wybierz [[Dodaj]].
= Adres portalu i adres MAC (Stalker)
1. Wybierz [[Wpisz tutaj]], a potem [[Portal Stalker]].
2. Wpisz adres portalu i adres MAC, na przykład *00:1A:79:12:34:56*.
3. Wybierz [[Dodaj]].
Portal odrzuca logowanie? Otwórz [[Zaawansowane]] i zmień *Puste pola: Automatycznie* na *Puste pola: Wysyłaj puste*. Zrób to tylko wtedy, gdy wymaga tego dostawca albo gdy logowanie inaczej się nie udaje.
= Plik
Wybierz [[Wpisz tutaj]], potem [[Plik z urządzenia]]. Jeśli telewizor nie ma wyboru plików, [wyślij plik z telefonu](phone-setup).
= Na razie nic
Wybierz [[Kontynuuj bez playlisty]]. Otworzy się demo z przykładowymi kanałami, żebyś mógł najpierw się rozejrzeć. Nic nie jest zapisywane.
{img:add-playlist|Ekran Dodaj playlistę}
## Wpisywanie trwa za długo?
Zeskanuj kod QR obok formularza i [wpisz na telefonie](phone-setup). To najprostszy sposób.
## Wybierz tylko to, czego potrzebujesz
Aplikacja pyta, które kraje i kategorie wczytać. Na początku wszystko jest zaznaczone: odznacz to, czego nie chcesz. Aplikacja uruchamia się wtedy szybciej i potrzebuje mniej pamięci. Później zmienisz to w [[Ustawienia > Playlisty > Wybierz zawartość]].
## Szczególne przypadki
- **Dostawca przyjmuje tylko określoną aplikację:** otwórz [[Zaawansowane]] i zmień identyfikator na *Identyfikator: własny*. Później znajdziesz go w [[Ustawienia > Playlisty > Edytuj]].
- **Chronione kanały:** kanały z ClearKey działają. Widevine i PlayReady nie. Takich strumieni nie można pobrać.
- **Za dużo na liście:** [[Ustawienia > Playlisty > Uporządkuj playlistę]] pomaga w porządkach. [Jak to działa](categories-languages)
- **Własny serwer w domu:** [Jellyfin i Tvheadend](own-servers)
Nie wczytuje się? Przejdź do [Playlista się nie wczytuje](playlist-not-loading).
[Wyciśnij z IPVIO wszystko](best-setup)

=== best-setup | start | najlepsze ustawienia,porady,triki,polecane,pierwsze kroki,konfiguracja,optymalizacja,personalizacja,blog,jak używać,profil dziecięcy,lista kroków
# Wyciśnij z IPVIO wszystko
Ustaw aplikację raz, w dobrej kolejności, a będzie jak zrobiona dla ciebie.
! IPVIO Stream nie dostarcza żadnych treści. Bez dostawcy IPTV nie ma kanałów, filmów ani seriali. Aplikacja jest tylko odtwarzaczem.
Nie musisz robić wszystkiego. Wybierz to, co ci się podoba, a resztę pomiń. Mało czasu? Najwięcej dają kroki od 1 do 3.
## 1. Dodaj playlistę i zostaw tylko to, co oglądasz
Bez playlisty nie ma czego oglądać, więc [dodaj ją najpierw](add-playlist). Potem od razu zrób porządek. Jakie znasz języki? Których kategorii nigdy nie otworzysz? Wszystko, co pominiesz, sprawia, że aplikacja jest szybsza i bardziej przejrzysta.
- Zmiana zdania? Wybierz ponownie przez [[Playlisty > Wybierz zawartość]] w ustawieniach.
- Ukryj pojedyncze kategorie w [[Ustawienia > Gatunki i kategorie > Pokaż i ukryj kategorie]] albo skorzystaj z pomocy [[Ustawienia > Playlisty > Uporządkuj playlistę]].
- Jak często playlista się odświeża, ustawisz w [[Ustawienia > Playlisty > Aktualizuj automatycznie]]. Raz dziennie to dobry początek.
## 2. Weź telefon zamiast pilota
Sortowanie, pisanie i wybieranie ulubionych idzie na telefonie znacznie szybciej. Otwórz [[Wyszukiwanie telefonem]] na dole menu i zeskanuj kod QR. Nie trzeba żadnej aplikacji. [Jak połączyć telefon](phone-setup)
{img:shots/29-phone-setup-s|Konfiguracja na telefonie: playlisty, kategorie, ulubione drużyny i klucze API}
## 3. Lubisz filmy i seriale? Wpisz klucze API
Klucze są bezpłatne i dają plakaty, opisy, oceny i napisy. Wiele dodatków poniżej wymaga klucza TMDB. Wpisz je na telefonie w [[Konfiguracja > Klucze API]] albo na telewizorze w [[Ustawienia > Klucze API]].
| Klucz | Co dostajesz |
| TMDB | Plakaty, opisy, obsada, zwiastuny, Discover i inteligentne kategorie |
| OMDb | Oceny z IMDb i Rotten Tomatoes |
| OpenSubtitles, SubDL | [Napisy do pobrania](find-subtitles) |
| MDBList | Więcej ocen, na przykład z Metacritic i Letterboxd |
Potem raz uruchom aplikację ponownie. [Skąd wziąć klucze](posters-ratings)
## 4. Filmy i seriale po twojemu
- **Discover:** podaj nastrój i ilość czasu, a dostaniesz propozycje z własnej playlisty. Świetne do znajdowania filmów, o których nie wiesz, że je masz. Włączysz to w [[Ustawienia > Discover]].
- **Inteligentne kategorie:** napady, więzienie, podróże w czasie, slashery i wiele innych, których nie ma wśród zwykłych gatunków. Są w [[Ustawienia > Gatunki i kategorie > Inteligentne kategorie]].
- **Czyste tytuły:** [[Ustawienia > Gatunki i kategorie > Porządkowanie tytułów]] ukrywa przedrostki takie jak *DE |* przed nazwami.
- **Lubisz anime?** Włącz opcję [[Strefa anime]]. Dostanie własną pozycję w menu. Przełącznik jest na stronie inteligentnych kategorii.
- **Dzieci w domu?** [[Strefa dziecięca]] na tej samej stronie pokazuje tylko tytuły dla dzieci i rodziny do wybranego wieku.
- **Twoje listy:** przenieś watchlistę z Letterboxd albo swoją MyAnimeList, albo połącz Trakt, w [[Ustawienia > Import i Trakt]].
- **Prosto do kategorii:** nie potrzebujesz stron startowych Filmów i Seriali? Włącz [[Filmy i seriale od razu do kategorii]] w [[Ustawienia > Ogólne > Przy uruchomieniu]].
{img:shots/13-discover-suggestion-s|Discover proponuje tytuł z twojej playlisty}
! Strefa dla dzieci nie jest blokadą. Reszta aplikacji pozostaje otwarta. Jeśli chcesz zamkniętego miejsca, dodaj [profil dziecięcy](profiles-parental).
**Odtwarzanie ciągle się zatrzymuje?** Użyj przycisku pobierania na stronie filmu albo odcinka i obejrzyj później bez przerw na ładowanie. Pobieraj tylko to, co wolno ci pobierać, i sprawdź warunki swojego dostawcy.
## 5. Uporządkuj TV na żywo
1. Na telefonie otwórz [[Konfiguracja > Kategorie TV na żywo]]. Przesuń swoje kategorie na górę, a pozostałe ukryj.
2. Wyszukaj swoje kanały na telefonie i dotknij gwiazdki. Są teraz w [ulubionych](favorites). Na telewizorze przytrzymaj **OK** na kanale.
3. Nie potrzebujesz własnych kategorii aplikacji: sport, filmy, dokumenty, dzieci, wiadomości i muzyka? Wyłącz [[Kategorie gatunków w TV na żywo]] w [[Ustawienia > TV na żywo i program TV > Kanały]].
4. Na tej samej stronie [[Grupuj jakości kanału]] decyduje, czy HD, FHD i 4K jednego kanału są w jednym wierszu.
5. Masz własny adres XMLTV? Wpisz go w [[Ustawienia > TV na żywo i program TV > Program TV]]. Uzupełni luki w programie TV.
6. Które przyciski odtwarzacza widać i w jakiej kolejności, wybierzesz w [[Ustawienia > TV na żywo i program TV > Sterowanie]].
{img:shots/03-live-list-s|Lista kanałów w TV na żywo}
## 6. Zbuduj swój Sports Hub
Mecze na żywo, terminarz, ligi i tabele w jednym miejscu. Najlepszy jest wtedy, gdy pokazuje tylko twój sport.
1. W [[Ustawienia > Sports Hub > Sport]] wyłącz wszystkie sporty, których nie oglądasz. [[Rozgrywki]] robi to samo z pojedynczymi ligami i pucharami.
2. Otwórz Sports Hub, przejdź do swojej drużyny i wybierz [[Dodaj do ulubionych]]. Na telefonie jest to w [[Konfiguracja > Ulubione drużyny]].
3. Zrób to samo z ulubionymi ligami.
4. W [[Dostosuj Sports Hub]] ustawiasz kolejność kart albo je ukrywasz. [Wszystko o Sports Hub](sports-hub)
{img:shots/34-sports-favorites-s|Twoje drużyny i ligi w Sports Hub}
W ogóle nie oglądasz sportu? Ukryj Sports Hub w menu, zobacz krok 8.
## 7. Ustaw dźwięk i napisy raz na zawsze
Wszystko to jest w [[Ustawienia > Audio i napisy]].
- Wybierz swój język w [[Ścieżka audio]]. Aplikacja będzie go potem wybierać sama.
- Wolisz oryginał? Włącz [[Najpierw język oryginalny]].
- Chcesz zawsze napisy? Ustaw [[Napisy]] na [[Zawsze włączone]] i wybierz język.
- Rozmiar, kolor i tło wybierzesz w [[Styl napisów]]. Wynik widać od razu.
## 8. Niech ładnie wygląda
Widzisz tę aplikację codziennie, więc wybierz coś, co ci się podoba.
- **Kolory i styl:** [[Ustawienia > Wygląd i kolor]]. [[Gotowe motywy]] zmieniają cały wygląd za jednym razem.
- **Menu:** ukryj to, czego nigdy nie używasz, i posortuj resztę w [[Ustawienia > Menu]].
- **Ekran główny:** wybierz swoje rzędy w [[Ustawienia > Dostosuj ekran główny]].
{img:shots/24-design-colour-s|Wygląd i kolor z podglądem na żywo}
## 9. Kilka ustawień, na które warto spojrzeć
- **Zwiastuny:** w nowych instalacjach są wyłączone. Włącz je dla ekranu głównego albo dla strony filmu lub serialu w [[Ustawienia > Ogólne > Zwiastun]].
- **Bez wygaszacza:** [[Utrzymuj ekran włączony podczas przeglądania]] w [[Ustawienia > Ogólne > Sterowanie]] nie pozwala telewizorowi zasnąć, gdy aplikacja jest otwarta. Przydatne, gdy na chwilę wychodzisz z pokoju. Zwykle jest już włączone.
- **DNS i VPN:** możesz ustawić własny serwer DNS albo [użyć VPN](vpn) w [[Ustawienia > Ogólne > DNS & VPN]]. Większość osób tego nie potrzebuje.
## 10. Kilka telewizorów? Synchronizuj je
Połącz Google Drive w [[Ustawienia > Kopia zapasowa > Google Drive]] i włącz *Live sync* na każdym urządzeniu. Ulubione i historia będą wszędzie takie same. [Jak skonfigurować Google Drive](google-drive)
To wszystko. Miłego oglądania!

=== phone-setup | start | telefon,kod qr,pilot,klawiatura,pisanie,skanowanie,kod 4-cyfrowy,smartfon,wyszukiwanie,kod 6-cyfrowy,pisanie telefonem,wklejanie,dyktowanie,kolorowe przyciski
# Użyj telefonu do pisania, szukania i sterowania
Zeskanuj kod QR, a telefon stanie się klawiaturą i pilotem. Na telefonie nie trzeba żadnej aplikacji.
## Połączenie
1. Upewnij się, że telefon i telewizor są w **tej samej sieci Wi-Fi**.
2. Na telewizorze otwórz [[Wyszukiwanie telefonem]] na dole menu. Na nowym telewizorze użyj kodu QR z ekranu *Dodaj playlistę*.
3. Zeskanuj kod QR aparatem telefonu.
4. Wpisz **kod 6-cyfrowy** pokazany na telewizorze. Telefon pamięta go, dopóki aplikacja na telewizorze nie uruchomi się ponownie.
{img:phone-remote|Pilot na telefonie}
## Co możesz tam zrobić
- **Pilot:** strzałki, OK, głośność, kanały, pauza i przeskoki. Podczas odtwarzania możesz też zmienić dźwięk i napisy albo szukać napisów w internecie.
- **Wyszukiwanie:** znajdź film, serial albo kanał i uruchom go na telewizorze.
- **Konfiguracja:** dodawaj, zmieniaj i usuwaj playlisty, sortuj i ukrywaj kategorie, wpisuj klucze API, przypisuj kolorowe przyciski, zmieniaj język.
## Pisanie na telewizorze klawiaturą telefonu
1. Połącz telefon raz, tak jak wyżej.
2. Na telewizorze przejdź do pola tekstowego, na przykład do wyszukiwania.
3. Telefon pokazuje *Pisz na telefonie*. Pisz, wklejaj albo dyktuj, potem wybierz *Gotowe*.
Hasła, klucze i adresy, które są już na telewizorze, nigdy nie pojawiają się na telefonie. To, co wpiszesz, je zastępuje. PIN wpiszesz tylko pilotem telewizora.
## Wysyłanie playlisty z telefonu
Po wysłaniu playlisty zostaw stronę telefonu otwartą. Gdy telewizor zapyta o zawartość, wybierzesz ją od razu tam.
! Połączenie zostaje w twojej sieci domowej i nie jest szyfrowane. Nie używaj go w publicznym Wi-Fi.
Strona się nie otwiera? Przejdź do [Strona telefonu się nie otwiera](phone-page).

=== remote-keys | start | pilot,przyciski,klawisze,długie naciśnięcie,przytrzymaj ok,menu,przełączanie kanałów,skrót,numery,kolorowe przyciski,czerwony przycisk,zielony,żółty,niebieski,przypisywanie,własne przyciski,resetowanie przycisków
# Co robią przyciski pilota
Najbardziej przydatna sztuczka: przytrzymaj OK. Otwiera menu prawie wszędzie.
{remote}
## Sztuczka: przytrzymaj OK
Przytrzymaj **OK** przez pół sekundy na kanale, filmie, kategorii lub liście. Otworzy się menu z *Dodaj do ulubionych*, *Przesuń w górę* i innymi. Jeśli twój pilot ma **przycisk menu**, też zadziała.
## Podczas oglądania TV na żywo
| Przycisk | Co się dzieje |
| W górę / W dół | Poprzedni albo następny kanał |
| W lewo | Lista kanałów |
| W prawo | Program TV |
| OK | Pokaż sterowanie |
| Przytrzymaj OK albo naciśnij 0 | Wróć do ostatniego kanału |
| Cyfry | Przejdź do tego numeru kanału |
| Czerwony, zielony, żółty, niebieski | Na początku nic. Funkcję wybierasz ty |
## Podczas odtwarzania filmu
| Przycisk | Co się dzieje |
| W lewo / W prawo | Cofnięcie albo przewinięcie |
| OK | Pauza i wznowienie |
| W górę / W dół | Pokaż sterowanie |
| 0 do 9 | Przeskocz do 0 % do 90 % |
Góra i Dół działają dla ciebie odwrotnie? Zmień to w [[Ustawienia > TV na żywo i program TV > Sterowanie]].
## Nadaj przyciskom własną funkcję
Kolorowe przyciski, przytrzymane OK, przytrzymane strzałki w odtwarzaczu TV na żywo oraz przyciski takie jak Info, Przewodnik i Menu mogą robić to, co chcesz.
1. Otwórz [[Ustawienia > Ogólne > Pilot]].
2. Wybierz przycisk, potem [[Naciśnij]] albo [[Przytrzymaj]], a następnie funkcję. Na przykład *Ostatni kanał*, *Tryb incognito wł./wył.* albo *Informacje techniczne (na stałe)*.
3. Brakuje twojego przycisku? Wybierz [[Dodaj przycisk]] i naciśnij go. Jeśli nic się nie dzieje, urządzenie zatrzymuje ten przycisk dla siebie.
Kolorowe przyciski przypiszesz też [na telefonie](phone-setup) w *Konfiguracja*, *Kolorowe przyciski*. Tylko tam wybierzesz konkretny kanał albo kategorię.
Przytrzymanie nie działa na twoim pilocie? Naciśnij przycisk szybko dwa razy. To liczy się jako przytrzymanie.
! Coś przestało działać? Przytrzymaj **Wstecz** przez 5 sekund w odtwarzaczu. Wszystkie przyciski oprócz kolorowych wrócą do normy.
Żaden przycisk nie nagrywa. Do nagrywania służy [przycisk nagrywania w odtwarzaczu](rewind-record).

=== favorites | watch | ulubione,serce,lista kanałów,własna lista,sortuj,kolejność,przesuń
# Zapisuj ulubione i twórz własne listy kanałów
Przytrzymaj OK na kanale. Wszystko zaczyna się tutaj.
## Dodaj kanał do ulubionych
1. Przejdź do kanału w **TV na żywo**.
2. Przytrzymaj **OK**.
3. Wybierz [[Dodaj do ulubionych]].
Przy filmie albo serialu otwórz go i wybierz [[Dodaj do ulubionych]] na jego stronie.
{img:hold-ok-menu|Menu po przytrzymaniu OK na kanale}
## Sortuj ulubione
Przytrzymaj **OK** na ulubionym i wybierz [[Przesuń w górę]] albo [[Przesuń w dół]]. Przyciski góra i dół na pilocie idą według tej kolejności.
## Stwórz własną listę
1. Przytrzymaj **OK** na kanale i wybierz [[Nowa lista kanałów …]].
2. Nadaj liście nazwę, na przykład *Dzieci* albo *Wiadomości*.
3. Na innych kanałach znów przytrzymaj **OK** i dodaj je do listy.
## Ulubione czy Moja lista?
**Ulubione** (serce) to to, co lubisz, także kanały. **Moja lista** (zakładka) jest na filmy i seriale, które chcesz obejrzeć później.

=== tv-guide | watch | epg,przewodnik,program,ramówka,co jest,przypomnienie,nadrabianie,archiwum,automatyczne przypomnienie,przypomnij mi,nagraj później,wydarzenie,pay-per-view,ppv
# Otwórz i używaj programu TV
Zobacz, co jest teraz i później, ustaw przypomnienia i oglądaj programy z przeszłości.
## Otwórz przewodnik
Gdy kanał jest odtwarzany, naciśnij **W prawo**.
Nie widzisz go w menu? Na początku jest ukryty. Pokaż go w [[Ustawienia > Menu]].
{img:tv-guide|Program TV}
## W przewodniku
- **W lewo / W prawo:** wcześniejsze i późniejsze programy
- **W górę / W dół:** kanały
- **OK na trwającym programie:** oglądaj go
- **OK na przyszłym programie:** ustaw przypomnienie
- **Przytrzymanie OK na późniejszym programie:** [nagraj go](rewind-record) albo przypominaj za każdym razem
- **OK na przeszłym programie:** oglądaj z archiwum, jeśli kanał je ma
## Automatyczne przypomnienia
Aplikacja może sama przypominać o programie, drużynie albo lidze.
1. W przewodniku TV przytrzymaj **OK** na programie i wybierz [[Przypominaj automatycznie …]].
2. Albo wpisz nazwy w [[Ustawienia > TV na żywo i program TV > Przypomnienia]].
Aplikacja szuka tylko wtedy, gdy jest otwarta, i tylko we wczytanym przewodniku TV.
## Kanały z wydarzeniami bez przewodnika
Niektóre kanały mają mecz i godzinę w nazwie. Włącz [[Godziny wydarzeń z nazw kanałów]] w [[Ustawienia > TV na żywo i program TV > Kanały]]. Wydarzenie pojawi się wtedy jak program, a TV na żywo dostanie kategorię *Wydarzenia według godziny*.
! Twój dostawca decyduje, które kanały mają archiwum i ile dni wstecz sięga.
Przewodnik jest pusty albo błędny? Przejdź do [Program TV jest pusty lub błędny](guide-empty).

=== rewind-record | watch | nagrywanie,nagraj,pauza,cofanie,timeshift,bufor,usb,czerwony przycisk,planowanie nagrania,timer,czas przewijania,godziny,fat32,4 gb,nas,webdav,nagranie przerwane
# Wstrzymaj, cofnij i nagraj TV na żywo
Zatrzymaj TV na żywo, cofnij się albo zachowaj program na później.
## Pauza i cofanie
1. Otwórz [[Ustawienia > TV na żywo i program TV > Cofanie i nagrywanie]].
2. Włącz [[Cofanie TV na żywo]]. W [[Czas przewijania wstecz]] wybierz od 30 minut do 4 godzin albo zostaw *Według rozmiaru bufora* i wybierz [[Rozmiar bufora]]. 512 MB wystarcza na około 10 do 20 minut w HD.
3. Teraz możesz zatrzymać kanał na żywo i cofnąć się klawiszami cofania.
4. [[Wróć na żywo]] przenosi cię z powrotem do teraźniejszości.
5. Aby przeskoczyć daleko, pokaż sterowanie i wejdź na pasek przyciskiem **Góra**. Przytrzymaj Lewo albo Prawo i naciśnij OK. Na telefonie dotknij paska albo go przeciągnij.
Godzina zajmuje około 2 do 7 GB. Gdy brakuje miejsca, cofniesz się mniej. Jeśli masz pendrive albo kartę SD, wybierz je w [[Miejsce na bufor]].
! Działa to ze zwykłymi strumieniami na żywo, nie z HLS. Bufor jest usuwany, gdy zmienisz kanał, zamkniesz odtwarzacz albo wyjdziesz z aplikacji na 5 minut. Nagrania trwają dalej.
## Nagrywanie
1. Gdy kanał gra, naciśnij **OK** i wybierz okrągły przycisk [[Nagrywaj]]. Czerwony przycisk pilota nie nagrywa.
2. Program jest nagrywany do swojego końca według przewodnika TV.
3. Znajdziesz go w [[TV na żywo > Nagrania]].
Wybierz pendrive USB w [[Miejsce na nagrania]], w tych samych ustawieniach.
! Nagrywanie jednego kanału podczas oglądania innego wymaga drugiego połączenia u dostawcy. Nagrania w folderze aplikacji znikają po jej odinstalowaniu.
## Zaplanuj nagranie
1. W przewodniku TV przytrzymaj **OK** na późniejszym programie i wybierz [[Nagrywaj]].
2. Jeśli chcesz, dodaj minuty przed programem i po nim.
3. Wszystkie zaplanowane nagrania są w [[Ustawienia > TV na żywo i program TV > Cofanie i nagrywanie]].
Zostaw urządzenie włączone, a aplikację otwartą. Nie sprawdziliśmy, czy urządzenie nagrywa także w trybie czuwania albo przy zamkniętej aplikacji. Całego serialu nie da się jeszcze zaplanować.
## Kopiowanie nagrań
Na tej samej stronie skopiujesz gotowe nagrania na Google Drive albo do [folderu sieciowego w domu](own-servers). Nagranie na urządzeniu zostaje. Podczas kopiowania na Google Drive widać powiadomienie. Android 15 ogranicza czas jednego kopiowania.
## Nagranie się urywa albo nie startuje
| Komunikat | Co zrobić |
| Pamięć prawie pełna | Zwolnij miejsce albo wybierz inne |
| Plik osiągnął limit 4 GB (FAT32) | Pendrive lub karta ma format FAT32. Użyj pamięci wewnętrznej albo pendrive'a z innym formatem |
| Nie można nagrywać: mniej niż 300 MB wolnego w miejscu zapisu | Usuń stare nagrania albo użyj innego pendrive'a |
| niezapisane do końca (zamknięto aplikację lub urządzenie?) | Zostaw urządzenie włączone podczas nagrywania |

=== audio-subtitles | watch | język,ścieżka dźwiękowa,dubbing,oryginał,napisy,cc,rozmiar czcionki,styl,kilka języków,język oryginalny,opóźnienie,brak synchronizacji
# Zmień język i napisy
Tylko dla tego filmu albo jako domyślne dla wszystkiego.
## Podczas oglądania
1. Pokaż sterowanie: naciśnij **W górę** albo **W dół** w filmie, **OK** w TV na żywo.
2. Otwórz [[Audio i napisy]].
3. Wybierz ścieżkę dźwiękową i napisy. Aplikacja zapamiętuje wybór dla tego tytułu.
{img:audio-subtitles|Audio i napisy w odtwarzaczu}
## Ustaw domyślne
Otwórz [[Ustawienia > Audio i napisy]]. Wybierz ulubioną ścieżkę dźwiękową, drugi wybór i język napisów. Tam znajdziesz też rozmiar, kolor i tło napisów.
Wolisz oryginał? Włącz [[Najpierw język oryginalny]]. Filmy zaczną się wtedy w języku oryginalnym, jeśli dostawca go ma.
## Jeden tytuł w kilku językach
Na jego stronie [[Odtwórz]] uruchamia język najlepiej dopasowany do ciebie. Przez [[Język]] wybierzesz inny. Przy serialu przytrzymaj na tej liście **OK**, aby wybrać język bez odtwarzania. *Automatycznie* cofa wybór.
## Dźwięk albo napisy pojawiają się za wcześnie lub za późno
Otwórz w odtwarzaczu [[Ustawienia]] i zmień [[Opóźnienie dźwięku]] albo [[Opóźnienie napisów]]. Na kanałach na żywo aplikacja sama poprawia napisy ze złą godziną.
## Brakuje twojego języka?
Strumień oferuje tylko to, co dostawca w nim umieścił. Jeśli nie ma napisów, możesz [poszukać ich w internecie](find-subtitles).

=== find-subtitles | watch | subdl,opensubtitles,wyszukiwanie napisów,bez klucza,pobierz napisy,dzienny limit,zmiana wyszukiwanego słowa,zły odcinek,usuń klucz
# Znajdź napisy w internecie
Odtwarzacz może szukać napisów w internecie. Potrzebujesz darmowego klucza, tylko raz.
## Skonfiguruj raz
1. Załóż darmowe konto na **subdl.com** i skopiuj swój **klucz API** ze strony konta.
2. Na telewizorze otwórz [[Ustawienia > Klucze API > Napisy]] i wpisz klucz w *SubDL*. Klucz jest długi, więc [użyj telefonu](phone-setup).
3. Naciśnij [[Zapisz i sprawdź]]. Zielone *Klucz poprawny* znaczy, że działa.
## Szukanie
1. Gdy film jest odtwarzany, otwórz [[Audio i napisy]].
2. Wybierz [[Szukaj napisów online]].
3. Wybierz wynik. Następnym razem aplikacja wczyta go sama.
Złe wyniki? Zmień wyszukiwane słowo nad listą, na przykład na inną nazwę albo *S02E05*. Możesz też szukać na [pilocie w telefonie](phone-setup).
## Jeśli nie działa
| Komunikat | Co zrobić |
| Brak klucza do wyszukiwania napisów | Wpisz klucz, jak opisano wyżej |
| Osiągnięto dzienny limit | Poczekaj do jutra albo użyj SubDL |
| Brak wyników | Serwis nie ma napisów do tego tytułu albo języka |
OpenSubtitles też działa, ale jego darmowy dostęp jest bardzo ograniczony.

=== sports-hub | watch | sport,piłka nożna,mecze,wyniki,na żywo,tabela,liga,drużyna,powiadomienie o golu,początek meczu,faza pucharowa,multiliga,filtr,ukryj wyniki,spoiler
# Sports Hub: mecze, wyniki i twoje kanały
Zobacz, który mecz trwa teraz i na którym z twoich kanałów, i otwórz go jednym naciśnięciem.
! Wyniki i terminarze pochodzą z publicznych danych, głównie z ESPN. Mogą się spóźniać albo ich brakować. To, które mecze obejrzysz, zależy od twojej playlisty.
## Konfiguracja
1. W [[Ustawienia > Sports Hub > Sport]] wyłącz każdy sport, którego nie oglądasz. [[Rozgrywki]] robi to samo dla lig i pucharów. Wiele mniejszych jest na początku wyłączonych, na przykład boks, dart, rugby i MotoGP.
2. Otwórz Sports Hub i dodaj swoje drużyny i ligi do ulubionych.
3. Wybierz [[Dostosuj Sports Hub]]. W [[Szablony]] ustawisz wszystko w jednym kroku, na przykład [[Najpierw na żywo]] albo [[Moje drużyny]].
Wolisz poprzedni wygląd? Wybierz [[Klasyczny]] w [[Ustawienia > Sports Hub > Widok Sports Hub]].
## Oglądanie meczu
- **OK na meczu:** otwiera jego stronę z wydarzeniami, statystykami i tabelą. [[Oglądaj na żywo]] uruchamia kanał.
- **Kilka kanałów:** kanały w twoich językach są pierwsze. Aplikacja bierze języki dźwięku i język aplikacji.
- **Zły kanał albo żaden?** Otwórz mecz i wybierz [[Przypisz kanał]].
- **Kilka meczów naraz:** na karcie *Na żywo* wybierz [[Multiliga]]. Każdy mecz wymaga własnego połączenia u dostawcy.
- **Inne mecze podczas oglądania:** otwórz *Trwające mecze* w menu odtwarzacza TV na żywo. OK przełącza na ten mecz.
## Pokaż tylko to, co możesz obejrzeć
Otwórz przycisk filtra u góry.
- [[Na moich kanałach]] pokazuje tylko mecze, które nadaje jeden z twoich kanałów.
- [[W moich językach]] pokazuje tylko mecze na kanale w twoich językach.
- [[Zapisz ten filtr]] zapisuje twój wybór pod nazwą. Jedno naciśnięcie go przywraca. Przytrzymaj na nim **OK**, aby zmienić nazwę albo usunąć.
Lista jest pusta? Wybierz [[Resetuj filtry]]. Aplikacja czyta język z nazw dostawcy, więc może go brakować albo może być zły.
## Znajdź drużynę albo spójrz naprzód
- **Wyszukiwanie:** lupa u góry znajduje drużyny, rozgrywki, mecze i programy sportowe.
- **Cały tydzień:** na karcie *Terminarz* zmień [[Dzień]] na [[Tydzień]].
- **Mecze pucharowe:** strona pucharu albo turnieju ma kartę [[Faza pucharowa]], gdy tylko zacznie się ta faza.
- **Zacięte mecze:** [[Teraz emocje]] w przeglądzie pokazuje zacięte mecze tuż przed końcem, na razie tylko NBA, NHL i futbol akademicki.
## Przypomnienia i powiadomienia o golach
1. Włącz [[Wyniki na żywo]] w [[Ustawienia > Sports Hub]]. Bez tego nie ma powiadomień.
2. W [[Powiadomienia]] wybierz, o czym chcesz wiedzieć. [[Przypomnij mi]] ustala, jak wcześnie: 5, 10, 15 albo 30 minut przed startem.
3. Rozgrywki muszą być włączone. Własna liga ulubionej drużyny liczy się zawsze.
O zaznaczonych meczach i programach aplikacja przypomina także wtedy, gdy jest zamknięta. Urządzenie musi być włączone, a aplikacja potrzebuje zgody na powiadomienia.
Powiadomienie przychodzi przed golem na ekranie? Zwiększ [[Opóźnienie]] na tej samej stronie.
## Bez spoilerów
Włącz [[Ukryj wyniki]] w [[Ustawienia > Sports Hub > Karty Sports Hub]]. Działa to też na stronie zakończonego meczu i na pilocie w telefonie. [[Pokaż wynik]] pokazuje jeden mecz. Nagłówki wiadomości nadal mogą zdradzać wyniki.
## Gdy czegoś brakuje
? Co jest nie tak?
= Brak meczów albo wyników
1. Czy [[Wyniki na żywo]] jest włączone w [[Ustawienia > Sports Hub]]?
2. Czy rozgrywki są włączone w [[Rozgrywki]]?
3. Niektóre mniejsze rozgrywki nie mają minuty na żywo i wczytują się powoli.
= Brak kanału dla meczu
Aplikacja porównuje mecz z przewodnikiem TV i nazwami kanałów. Twój [przewodnik TV jest pusty](guide-empty)? Wtedy znajduje mniej. Zawsze możesz użyć [[Przypisz kanał]].
= Brakuje „Teraz emocje”
Pojawia się tylko podczas zaciętego meczu i nigdy przy włączonym [[Ukryj wyniki]].

=== live-tv | watch | tv na żywo,lista kanałów,szukaj kanału,nowe kanały,jakość,hd,4k,logo,obraz w obrazie,wiele kanałów,ostatnio oglądane,przyciski odtwarzacza,incognito,czarny ekran
# Więcej z TV na żywo
Szybciej znajduj kanały i ustaw odtwarzacz po swojemu.
## Znajdź kanał
- **Szukaj na liście:** wybierz [[Szukaj kanałów]] nad listą kanałów. Działa też kilka słów, na przykład *4K UK*. [[Zamknij]] pokazuje znów całą listę.
- **Tylko kategorie albo tylko z archiwum:** użyj [[Tylko kategorie]] i [[Tylko catch-up]] nad polem tekstowym.
- **Nowe kanały:** kategoria [[Nowe]] pokazuje, co dostawca dodał w ostatnich 7 dniach. Pojawia się tylko, gdy jest coś nowego.
## Jakości kanału
[[Grupuj jakości kanału]] łączy HD, FHD i 4K kanału w jednym wierszu. Przytrzymaj **OK** na kanale, aby wybrać inną jakość. Z [[Jakości ze wszystkich kategorii]] menu pokazuje też te z innych kategorii. Oba ustawienia są w [[Ustawienia > TV na żywo i program TV > Kanały]].
## Loga i gatunki
Na tej samej stronie:
- [[Uzupełniaj logo kanałów]] uzupełnia brakujące loga. Dla jednego kanału przytrzymaj na nim **OK** i wybierz [[Własne logo]].
- [[Używaj otwartych danych o kanałach]] przydziela więcej kanałów do gatunków i rozpoznaje więcej kanałów dla dorosłych.
Oba są na początku wyłączone i wczytują listy z wolnego projektu iptv-org.
## Ustaw odtwarzacz
- **Przyciski:** otwórz w odtwarzaczu [[Ustawienia]] i wybierz [[Ułóż przyciski]]. OK podnosi przycisk, Lewo i Prawo go przesuwają, Góra go ukrywa.
- **Położenie:** [[Położenie przycisków]] w [[Ustawienia > TV na żywo i program TV > Sterowanie]] ustawia przyciski z lewej, na środku albo z prawej.
- **Ostatnio oglądane:** ukryj ten rząd przez [[Pokaż „Ostatnio oglądane”]] na tej samej stronie.
- **Czarny ekran między kanałami?** Zostaw włączone [[Ostatni obraz przy zmianie kanału]] w [[Ustawienia > Odtwarzacz > Źródło i jakość]].
## Oglądaj coś innego w tym samym czasie
- **Małe okno nad innymi aplikacjami:** otwórz w odtwarzaczu [[Ustawienia]] i wybierz [[Obraz w obrazie Androida]]. Albo włącz [[Obraz w obrazie po naciśnięciu Home]] w [[Ustawienia > Odtwarzacz > Źródło i jakość]]. Nie każde urządzenie to ma.
- **Kilka kanałów:** wybierz [[Multiwidok]] w TV na żywo. Każdy kanał wymaga własnego połączenia.
## Nie zostawiaj śladów
[[Tryb incognito]] jest w menu odtwarzacza i w [[Ustawienia > Pamięć > Historia]]. Gdy jest włączony, aplikacja nie zapamiętuje niczego, co oglądasz albo wyszukujesz. Kończy się po zamknięciu aplikacji.

=== movies-series | watch | filmy,seriale,odcinki,zwiastun,pobieranie,następny odcinek,oglądaj dalej,sezony,discover,offline,spoiler
# Filmy i seriale: odcinki, zwiastuny i pobieranie
Małe ustawienia na długi wieczór.
## Seriale
- **Następny odcinek:** uruchamia się sam. Po trzech odcinkach bez naciśnięcia przycisku aplikacja pyta [[Nadal oglądasz?]]. Wyłączysz to przez [[Pytaj po trzech odcinkach]] w [[Ustawienia > Odtwarzacz > Czołówka i następny odcinek]].
- **Bez czekania między odcinkami:** [[Wczytuj następny odcinek z wyprzedzeniem]] na tej samej stronie jest na początku włączone. Nie działa z portalami Stalker.
- **Układ:** wybierz [[Dwie kolumny]], [[Klasyczny]] albo *TIVIM8* w [[Ustawienia > Widok > Strona serialu]].
- **Bez spoilerów:** [[Ukryj obrazy odcinków]] na stronie serialu zasłania obrazki.
## Oglądaj dalej
Przytrzymaj **OK** na tytule, aby usunąć go z rzędu. [[Cofnij]] przywraca go przez kilka sekund.
## Zwiastuny
W nowych instalacjach żaden zwiastun nie startuje sam. Włącz to w [[Ustawienia > Ogólne > Zwiastun]]. Na ekranie głównym możesz też przytrzymać **OK** na tytule i wybrać [[Zwiastun]]. Bez klucza TMDB zwiastuny są tylko wtedy, gdy wysyła je dostawca Xtream.
## Pobieranie
1. Otwórz film albo serial i wybierz [[Pobierz]].
2. Znajdziesz go w menu w [[Pobrane]]. Działa bez internetu.
3. W [[Ustawienia > Pobrane]] wybierasz miejsce, tylko Wi-Fi oraz [[Usuwaj automatycznie]] po 14, 30 albo 90 dniach.
Każdy profil ma własne pobrane pliki. Chronionych strumieni nie można pobrać. Pobieraj tylko to, na co masz pozwolenie.
## Znajdź coś nowego
- **Discover** proponuje tytuły z twojej playlisty. Dzięki [[Lubię to]] i [[Nie lubię]] poznaje twój gust. Potrzebujesz [klucza TMDB](posters-ratings).
- **Szczegóły podczas przeglądania:** na telewizorze siatka pokazuje nad plakatami rok, gatunek, ocenę i opis zaznaczonego tytułu.

=== posters-ratings | setup | tmdb,omdb,mdblist,klucz api,brak plakatów,okładki,imdb,ocena,zwiastun,opis,usuń klucz,skasuj klucz,trakt,letterboxd
# Pobierz plakaty, opisy i oceny
Brakuje obrazków? Dwa darmowe klucze to naprawiają.
## Czy tego potrzebujesz?
Z logowaniem Xtream aplikacja często dostaje obrazki i opisy od dostawcy. Przy zwykłym adresie M3U zwykle nic takiego nie ma. Wtedy pomaga klucz TMDB.
## TMDB: plakaty, obsada, zwiastuny
1. Załóż darmowe konto na [themoviedb.org](https://www.themoviedb.org/signup) i zaloguj się.
2. Otwórz zdjęcie profilowe, potem **Settings > API** i poproś o klucz do użytku osobistego.
3. Skopiuj **API Key** o 32 znakach. Nie *Read Access Token*, który jest długi.
4. Na telewizorze otwórz [[Ustawienia > Klucze API]], wpisz go pod *TMDB* i naciśnij [[Zapisz i sprawdź]].
5. Uruchom aplikację ponownie.
## OMDb: oceny IMDb i Rotten Tomatoes
1. Poproś o **DARMOWY** klucz na [omdbapi.com](https://www.omdbapi.com/apikey.aspx).
2. Kliknij **link aktywacyjny** w wiadomości e-mail. Bez niego klucz nie działa.
3. Wpisz go pod *OMDb* w [[Ustawienia > Klucze API]].
## Zmiana albo usunięcie klucza
Klucze są widoczne jako tekst, więc możesz je sprawdzić. Czerwony **X** za kluczem go usuwa.
! Wpisywanie kluczy pilotem nie jest przyjemne. [Otwórz stronę na telefonie](phone-setup) i wklej je. Klucze zostają na twoim urządzeniu.

=== categories-languages | setup | ukryj,kategorie,język,filtr,grupy,za dużo kanałów,obcy,gatunki,porządki,czyszczenie,przedrostek,sortowanie,najnowsze najpierw,dzieci,anime,inteligentne kategorie,urdu,bengalski,portugalski
# Ukryj kategorie i języki, których nie potrzebujesz
Tysiące zagranicznych kanałów? Zostaw tylko swoje.
## Wczytaj tylko swoje języki
1. Otwórz [[Ustawienia > Gatunki i kategorie > Języki treści]].
2. Wyłącz języki, których nie potrzebujesz, albo wybierz [[Tylko mój język]].
3. Playlista wczyta się ponownie. Jest teraz mniejsza i szybsza.
Aplikacja czyta język z nazw kategorii, na przykład *TR |*. Nazwy, których nie zna, pozostają widoczne.
## Porządki za jednym razem
1. Otwórz [[Ustawienia > Playlisty]] i wybierz [[Uporządkuj playlistę]].
2. Przejdź przez pytania: kraje dla TV na żywo, kategorie złożone tylko z linii oddzielających, czytelne nazwy, powtórzone kanały, loga.
3. Nic się nie zmieni, dopóki nie wybierzesz [[Zastosuj]]. [[Cofnij porządkowanie]] przywraca wszystko.
## Ukryj pojedyncze kategorie
Otwórz [[Ustawienia > Gatunki i kategorie > Pokaż i ukryj kategorie]]. Wyszukaj nazwę, na przykład *Sport*, i wyłącz albo włącz wszystkie wyniki naraz. Działa od razu.
Przy wielu kategoriach szybciej jest [w telefonie](phone-setup), w *Konfiguracja*.
{img:hide-categories|Pokaż i ukryj kategorie}
## Sortuj według gatunku
[[Automatyczne gatunki]] układa filmy i seriale w Dramat, Komedia, Anime i tak dalej. Potrzebuje [klucza TMDB](posters-ratings) i za pierwszym razem trwa kilka minut.
## Inteligentne kategorie, anime i dzieci
W [[Ustawienia > Gatunki i kategorie > Inteligentne kategorie]] znajdziesz kolekcje takie jak napady albo podróże w czasie. [[Strefa anime]] i [[Strefa dziecięca]] dodają własną pozycję w menu. Wszystkie wymagają klucza TMDB, a aplikacja pyta, zanim cokolwiek wczyta.
## Krótsze nazwy
[[Ustawienia > Gatunki i kategorie > Porządkowanie tytułów]] ukrywa oznaczenia takie jak *DE |* albo *NF -* przed nazwami. Możesz dodać własne.
## Sortowanie tytułów
- **Jedna kategoria:** użyj przycisku [[Ta kategoria]] nad plakatami. [[Jak wszędzie]] to cofa.
- **Wszystkie kategorie:** otwórz szybkie ustawienia w nagłówku i użyj [[Sortowanie tytułów]]. [[Kolejność kategorii]] sortuje nazwy kategorii.

=== design-menu | setup | kolor,motyw,rozmiar tekstu,czcionka,większy,pasek boczny,menu,kolejność,ekran startowy,ucięty,overscan,ikona aplikacji,logo,gotowe wyglądy,styl kart,strona serialu,resetowanie ustawień
# Zmień wygląd, rozmiar tekstu i menu
Zrób większe, spokojniejsze albo po prostu po swojemu.
| Chcesz | Przejdź do |
| Powiększyć albo zmniejszyć wszystko | [[Ustawienia > Wygląd i kolor > Rozmiar wyświetlania]] |
| Zmienić kolory | [[Ustawienia > Wygląd i kolor > Motyw kolorystyczny]] |
| Wybrać spokojniejszy styl | [[Ustawienia > Wygląd i kolor > Styl]] |
| Zmienić cały wygląd za jednym razem | [[Ustawienia > Wygląd i kolor > Gotowe motywy]] |
| Wybrać inną ikonę aplikacji | [[Ustawienia > Wygląd i kolor > Ikona aplikacji]] |
| Zmienić układ strony serialu | [[Ustawienia > Widok > Strona serialu]] |
| Mieć kolorowe karty kanałów | [[Ustawienia > TV na żywo i program TV > Kanały > Styl kart]] |
| Naprawić obraz ucięty na brzegu | [[Ustawienia > Wygląd i kolor > Dopasuj krawędź ekranu]] |
| Sortować albo ukryć pozycje menu | [[Ustawienia > Menu]] |
| Wybrać rzędy na ekranie startowym | [[Ustawienia > Dostosuj ekran główny]] |
| Przenieść menu w prawo albo na górę | [[Ustawienia > Menu > Pozycja]] |
{img:design|Wygląd i kolor}
Gotowe wyglądy: 8 kompletnych zmienia kolory, czcionkę i styl, 15 zmienia tylko kolory. Niektóre urządzenia pokazują nową ikonę dopiero po ponownym uruchomieniu.
## Coś poszło nie tak?
Każda strona ustawień ma na dole [[Resetuj tę stronę]]. Resetuje wszystkie ustawienia tej strony i żadnych innych. [[Ustawienia > Resetuj wszystko]] robi to dla wszystkich stron. Playlisty, ulubione i historia zostają.

=== profiles-parental | setup | dzieci,pin,dorośli,18,profil,kto ogląda,blokada,profil dziecięcy,kontrola rodzicielska,zdjęcie profilu,zapomniany pin,ograniczenie wiekowe,profil główny
# Profile i kontrola rodzicielska
Osobne ulubione dla każdego i PIN dla treści dla dorosłych.
## Dodaj profil
1. Otwórz [[Ustawienia > Profile]] i wybierz [[Dodaj profil]].
2. Włącz [[Pytaj na starcie: kto ogląda?]], jeśli aplikacja ma pytać za każdym razem.
3. Przez [[Wybierz obrazek]] nadasz profilowi obrazek.
Każdy profil ma własną historię, ulubione, pobrane i kontrolę rodzicielską. Trakt też łączysz osobno dla każdego profilu. Playlista jest wspólna dla wszystkich. Usunięcie profilu usuwa wszystkie jego dane.
## Dodaj profil dziecięcy
Profil dziecięcy pokazuje tylko filmy i seriale do wybranego wieku oraz kanały, które wskażesz. Nie ma w nim menu ani ustawień.
1. Wpisz [klucz TMDB](posters-ratings). Bez niego aplikacja nie zna ograniczeń wiekowych.
2. Otwórz [[Ustawienia > Profile]] i wybierz [[Dodaj profil dziecięcy]]. Wybierz najwyższy wiek.
3. Ustaw PIN profilu głównego, jeśli go nie ma. **Zapisz go.**
4. Wybierz [[Zezwól na kategorie wiekowe]], potem [[Wybierz kanały dla dzieci]].
Aby wyjść, wybierz [[Opuść profil dziecięcy]] i wpisz PIN profilu głównego. Dotyczy to także ponownego uruchomienia.
! Zapomniany PIN? Jedyne wyjście to usunąć dane aplikacji w ustawieniach urządzenia, a potem przywrócić [kopię zapasową](backup-transfer). Zrób ją więc wcześniej. Profil dziecięcy blokuje tylko tę aplikację, nie telewizor.
## Ukryj treści dla dorosłych
1. Otwórz [[Ustawienia > Kontrola rodzicielska]].
2. Włącz [[Ukryj treści dla dorosłych]].
3. Wybierz [[Ustaw PIN]], żeby nikt nie mógł tego ponownie wyłączyć.
! Filtr szuka w nazwach słów takich jak *XXX*, *Adult* albo *18+*. Nie wyłapie wszystkiego. Sprawdź sam, zanim dzieci zaczną korzystać z aplikacji.
## Zablokuj inne profile
Nadaj własnemu profilowi PIN przez [[Dodaj PIN]]. Otworzysz go wtedy tylko tym kodem. Aplikacja ma pytać o niego przy każdym starcie? Włącz [[Zawsze pytaj o PIN przy starcie]].

=== boomer-mode | setup | prosty,łatwy,rodzice,dziadkowie,seniorzy,duże kafelki,wyjść,utknąć,tryb prosty,boomer mode,tryb dla seniora,zapomniany pin
# Tryb prosty: bardzo łatwy dla rodziców i dziadków
Duże kafelki, bez menu, bez wyszukiwania. Ty ustawiasz, oni tylko wybierają. We wcześniejszych wersjach nazywał się *Boomer Mode*.
## Ustawienie
1. Otwórz [[Ustawienia > Tryb prosty]].
2. Użyj [[Wybierz kanały]], żeby wybrać kanały. Bez wyboru pokażą się twoje ulubione.
3. Wybierz filmy i seriale oraz rozmiar kafelków.
4. Zacznij od [[Uruchom tryb prosty]].
{img:boomer-mode|Tryb prosty}
## Jak z tego wyjść
Wybierz na samym dole [[Zakończ tryb prosty]] albo przytrzymaj **Wstecz przez 10 sekund**. Jeśli [[PIN przy wyjściu]] jest włączony, wpisz PIN. Na telefonie przytrzymaj nagłówek u góry.

=== autostart | setup | start z telewizorem,włączenie,otwórz automatycznie,zgoda,ostatni kanał,kanał startowy,wyświetlanie nad innymi aplikacjami,adb,brak strony ustawień
# Otwórz aplikację po włączeniu telewizora
A jeśli chcesz, przejdź od razu do swojego kanału.
## Start z telewizorem
1. Otwórz [[Ustawienia > Ogólne > Przy uruchomieniu]] i włącz [[Otwieraj przy starcie urządzenia]].
2. Jeśli brakuje zgody, wybierz [[Otwórz ustawienie]] i zezwól na *Wyświetlanie nad innymi aplikacjami* dla IPVIO Stream.
3. Nic się nie otwiera? Wybierz [[Instrukcja]]. Aplikacja pokaże drogę ręczną, z poleceniem dla komputera (adb).
4. Wróć do aplikacji. Sama sprawdzi uprawnienie.
! Niektóre urządzenia, na przykład niektóre modele Fire TV, nadal to blokują. Aplikacja nie może tego zmienić.
## Start z kanałem
- **Ostatni kanał:** włącz *Odtwarzaj ostatni kanał przy starcie* w [[Ustawienia > Ogólne]].
- **Zawsze ten sam kanał:** przytrzymaj **OK** na kanale i wybierz [[Ustaw jako kanał startowy]].

=== vpn | setup | vpn,wireguard,kill switch,conf,adres ip,dns,połącz ponownie,vpn rozłączony,tunel
# Używanie VPN w aplikacji
Kieruj ruch przez swojego dostawcę VPN, z własnym plikiem WireGuard.
## Konfiguracja
1. Pobierz od dostawcy VPN **plik WireGuard** (.conf). Pliki OpenVPN nie działają.
2. Otwórz [[Ustawienia > Ogólne > DNS & VPN]].
3. Wybierz [[Wybierz plik WireGuard]] albo [[Rozpocznij import przez Wi-Fi]], aby wysłać plik z telefonu.
4. Wybierz [[Połącz VPN]] i zgódź się na pytanie Androida.
! Aplikacja nie zawiera usługi VPN. Nie sprawdziliśmy jej na każdym urządzeniu.
## Dwa przydatne przełączniki
- [[Połącz przy starcie aplikacji]]: aplikacja łączy się sama przy każdym starcie.
- [[Kill switch]]: bez VPN ta aplikacja nie korzysta z internetu. Obejmuje tylko tę aplikację, nie zewnętrzne odtwarzacze, inne aplikacje ani urządzenie.
Oba są na początku wyłączone. Najlepiej działają razem.
## Gdy coś nie działa
? Co pokazuje telewizor?
= „VPN rozłączony”
Twój ruch nie idzie już przez VPN. Często przejmuje go inna aplikacja VPN, bo Android pozwala tylko na jedną naraz. Zamknij ją i wybierz [[Połącz ponownie]].
= „Serwer VPN nie odpowiada”
Aplikacja nie ma teraz internetu.
1. Wybierz [[Połącz ponownie]].
2. Nadal nic? Serwer nie działa albo plik jest nieaktualny. Pobierz od dostawcy VPN plik dla innego serwera.
= „Nie znaleziono nazwy serwera VPN”
Sprawdź internet na telewizorze. Jeśli inne aplikacje działają, pobierz nowy plik od dostawcy VPN.
= „VPN niepołączony”
Kill switch blokuje internet aplikacji. Wybierz [[Połącz ponownie]] albo [[Dalej bez VPN]], jeśli teraz go nie potrzebujesz.
= „Nie udało się połączyć z VPN. Zobacz Ustawienia > Ogólne > DNS & VPN.”
Aplikacja nie mogła się połączyć przy starcie. Otwórz stronę i wybierz [[Połącz VPN]]. Android może ponownie zapytać o zgodę.
= Aplikacja ostrzega, że plik nie wysyła całego ruchu przez VPN
Plik obejmuje tylko część ruchu. Kill switch nie chroni wtedy w pełni. Pobierz od dostawcy VPN plik dla całego ruchu.
= Brak filmów, list albo obrazków przy włączonym kill switchu
VPN nie jest połączony. Nie działają wtedy także filmy z domowego serwera. Nagrania i aktualizacje przy zamkniętej aplikacji też są wstrzymane.

=== own-servers | setup | jellyfin,tvheadend,nas,webdav,folder sieciowy,smb,serwer domowy,serwer multimediów,własny serwer
# Własny serwer: Jellyfin, Tvheadend, folder sieciowy
Tylko dla osób, które mają w domu serwer, na przykład na komputerze albo NAS.
Wszystko znajdziesz w [[Ustawienia > Playlisty > Własne serwery]].
! Tych funkcji nie sprawdzono z każdym serwerem. [Daj nam znać](report-problem), jeśli coś nie działa.
## Jellyfin: twoje własne filmy i seriale
1. Wybierz [[Otwórz Jellyfin]].
2. Wpisz adres, na przykład *192.168.1.10:8096*, oraz nazwę i hasło.
3. Wybierz film albo odcinek. Zacznie się od miejsca zapisanego na serwerze.
Aplikacja tylko czyta: twój postęp nie wraca do Jellyfin.
## Tvheadend: telewizja z anteny, kabla albo satelity
Dodaj listę kanałów Tvheadend jako playlistę M3U, na przykład *http://192.168.1.10:9981/playlist/channels*. Przewodnik TV pojawi się sam. Logowanie nazwą i hasłem nie jest obsługiwane.
## Folder sieciowy na nagrania
1. Wybierz [[Ustaw folder]].
2. Wpisz adres WebDAV, na przykład *http://192.168.1.10/webdav/recordings*, oraz login.
3. Z [[Kopiuj nagrania automatycznie]] każde gotowe nagranie jest kopiowane, tylko przez Wi-Fi albo LAN.
Udziały Windows (SMB) nie działają. Przy *http* zamiast *https* login i nagranie przechodzą przez sieć bez szyfrowania.

=== backup-transfer | setup | kopia zapasowa,przywracanie,nowy telewizor,przenieść,drugie urządzenie,transfer,eksport,hasło kopii,zaszyfrowana,przywracanie playlist,zapomniane hasło,pendrive
# Przenieś wszystko na nowy telewizor
Zabierz ze sobą playlisty, ulubione i historię. Konto nie jest potrzebne.
## Na starym telewizorze
1. Otwórz [[Ustawienia > Kopia zapasowa > Telefon (Wi-Fi)]].
2. Wybierz [[Rozpocznij przenoszenie przez Wi-Fi]] i zeskanuj kod QR telefonem.
3. Chcesz zabrać playlisty? Na telewizorze wybierz [[Udostępnij playlisty z hasłem]] i wpisz hasło o długości co najmniej 8 znaków.
4. Pobierz kopię na telefon.
## Na nowym telewizorze
1. Zainstaluj aplikację. Na ekranie *Dodaj playlistę* wybierz [[Przywróć kopię zapasową]], potem [[Z telefonu lub komputera (Wi-Fi)]].
2. Prześlij plik z telefonu. Jeśli są w nim playlisty, wpisz hasło na telewizorze. Aplikacja uruchomi się ponownie i wszystko będzie na miejscu.
Pusty ekran główny też oferuje [[Przywróć kopię zapasową]], a później znajdziesz to w [[Ustawienia > Kopia zapasowa]]. Dla pendrive'a użyj tam karty [[Plik]].
{img:backup|Strona kopii zapasowej}
! Bez hasła nikt nie otworzy playlist z kopii. Wersje starsze niż 1.7 nie przywracają ich z takiego pliku. Starsze kopie nie są zaszyfrowane i zawierają twoje hasła. Nikomu ich nie wysyłaj.
## Czego nie ma w kopii
PIN-u kontroli rodzicielskiej, klucza MDBList, nagrań, pobranych plików i ikony aplikacji. Adres własnego przewodnika TV jest tylko w zaszyfrowanej kopii na Google Drive.
Chcesz, żeby kilka telewizorów było cały czas zsynchronizowanych? Użyj [Dysku Google](google-drive).

=== google-drive | setup | synchronizacja,chmura,google,kilka telewizorów,synchronizacja na żywo,hasło,urządzenia,codzienna kopia,automatyczna kopia,synchronizacja playlist,synchronizacja ustawień,cofnij synchronizację
# Synchronizuj kilka telewizorów przez Dysk Google
Ulubione i historia podążają za tobą z pokoju do pokoju.
## Połączenie
1. Otwórz [[Ustawienia > Kopia zapasowa > Google Drive]].
2. Wybierz [[Połącz z Google]]. Telewizor pokazuje kod.
3. Na telefonie otwórz **google.com/device**, wpisz kod i potwierdź.
4. Włącz *Live sync*.
5. Zrób to samo na każdym telewizorze.
*Live sync* i [[Codzienna automatyczna kopia zapasowa]] to dwa osobne przełączniki. Codzienna kopia przestała działać po aktualizacji? Włącz ją ponownie.
## Synchronizuj więcej niż ulubione i historię
W [[Synchronizuj więcej obszarów]] możesz też włączyć playlisty i loginy, własne listy, ukryte kategorie, kolejność, przewodnik TV, profile i ustawienia. Zrób to na każdym telewizorze.
- Zmiany z innych urządzeń działają od następnego startu. [[Uruchom ponownie teraz]] robi to od razu.
- Coś poszło nie tak? Wybierz [[Cofnij ostatnio zastosowane zmiany]].
- Synchronizacja nigdy nie usuwa playlist ani profili.
## A playlisty?
Playlisty i klucze API są zapisywane tylko wtedy, gdy tego chcesz. Są szyfrowane **hasłem synchronizacji** o długości co najmniej 8 znaków. Użyj tego samego hasła na wszystkich urządzeniach.
! Jeśli zapomnisz hasła synchronizacji, playlist na Dysku nie da się już odczytać. Nawet nam.
Aplikacja widzi tylko swój folder *IPVIO Stream Sync* na twoim Dysku.

=== playlist-not-loading | fix | ładowanie,błąd,401,403,404,512,884,przekroczony czas,nie znaleziono serwera,xtream,stalker,przerwane,niekompletna,brak tytułów po wczytaniu,429,458
# Playlista się nie wczytuje
Komunikat na telewizorze już wiele mówi.
## Co pokazuje telewizor?
? Wybierz swój komunikat
= Odmowa dostępu (401 lub 403) {401 403}
Serwer nie akceptuje twojego logowania.
1. Sprawdź nazwę użytkownika i hasło literka po literce. Wielkie litery mają znaczenie.
2. Sprawdź, czy twoja subskrypcja jest jeszcze aktywna.
3. Czy logowanie działa w innej aplikacji? Wtedy [zgłoś to nam](report-problem). Niektórzy dostawcy blokują określone aplikacje.
Nadal odmowa? Niektórzy dostawcy przyjmują tylko określony [identyfikator](add-playlist). Przy portalu Stalker spróbuj *Puste pola: Wysyłaj puste*.
= Nie znaleziono (404) albo nie znaleziono serwera {404 dns}
Adres jest błędny albo nieaktualny.
1. Szukaj literówek, spacji i brakującego portu, np. *:8080*.
2. Zapytaj dostawcy o aktualny adres.
= 512 albo odrzucone połączenie {512 refused}
Serwer cię odrzuca. Zwykle adres jest stary albo zablokowany. Zapytaj dostawcy o aktualny adres.
= Przekroczony czas, brak połączenia albo 5xx {timeout 5xx}
1. Otwórz inną aplikację, na przykład YouTube, żeby sprawdzić internet.
2. Zrestartuj router i telewizor.
3. Jeśli internet działa, problem jest u dostawcy. Spróbuj za godzinę.
= Dostawca ogranicza połączenia (429, 458, 509) {429 458 509}
1. Zamknij IPVIO i inne odtwarzacze na wszystkich swoich urządzeniach.
2. Poczekaj minutę i wczytaj playlistę ponownie.
= Certyfikat nie pasuje albo bezpieczne połączenie się nie udało {tls}
Zapytaj dostawcy o aktualny adres. Sprawdź też, czy data i godzina w telewizorze są poprawne.
= Za duża dla pamięci tego urządzenia {memory}
Wczytaj mniej języków. Aplikacja proponuje to od razu przy *Wybierz języki*. Więcej w [Ukryj kategorie i języki](categories-languages).
= Za mało wolnego miejsca {storage}
Usuń nieużywane aplikacje w telewizorze i spróbuj ponownie.
= Portal nie zwrócił żadnych kanałów {portal empty}
Sprawdź adres MAC u dostawcy. Zwykle zaczyna się od *00:1A:79*.
= Playlista dotarła niekompletna
Dostawca wysłał tylko część listy.
1. Zamknij aplikację na innych urządzeniach z tym samym loginem.
2. Poczekaj kilka minut i wczytaj playlistę ponownie.
3. Nadal niekompletna? Usuń playlistę i dodaj ją od nowa. Aplikacja zacznie wtedy od zera.
= Ładuje się bez końca
Duże playlisty mogą potrzebować kilku minut za pierwszym razem. Jeśli długo nic się nie dzieje, anuluj i wybierz tylko swoje języki i kategorie.
## Nadal nic?
Sprawdź logowanie na innym urządzeniu. Jeśli tam też się nie uda, pomoże tylko dostawca.

=== channel-not-playing | fix | kanał,czarny ekran,nie startuje,połączenie zerwane,ponawianie,maksymalna liczba połączeń,401,403,458,offline,zamrożony obraz,inne urządzenie,drm,widevine,spróbuj ponownie,inne źródło,uszkodzony,kill switch
# Kanał albo film się nie odtwarza
Najpierw sprawdź, czy to jeden kanał, czy wszystkie.
## Co się dzieje?
? To jeden kanał czy wszystko?
= Tylko ten kanał albo film
Prawdopodobnie u dostawcy jest awaria.
1. Poczekaj kilka minut i spróbuj ponownie.
2. Przytrzymaj **OK** na kanale i wybierz inną [[Jakość]], jeśli jest.
3. Wybierz [[Wczytaj ponownie]] w [[Ustawienia > Playlisty]]. Dostawca mógł zmienić adres.
= Wszystkie kanały
1. Sprawdź internet w innej aplikacji.
2. Oglądasz na innym urządzeniu? Wiele subskrypcji pozwala tylko na **jedno połączenie**. Zatrzymaj tam odtwarzanie i poczekaj minutę.
3. Sprawdź, czy subskrypcja nie wygasła: [[Ustawienia > Playlisty]] pokazuje datę, jeśli dostawca ją przesyła.
4. Działa VPN? Wyłącz go na próbę albo włącz, jeśli wymaga go dostawca. Gdy [kill switch](vpn) jest włączony, nic nie gra, dopóki VPN się nie połączy.
5. Błąd 403 na każdym kanale, a playlista się wczytuje? [Zainstaluj najnowszą wersję](update-fails). Jeśli to nie pomoże, ustaw [identyfikator](add-playlist), który przyjmuje dostawca.
= Filmy działają, TV na żywo nie
Często wszystkie połączenia są zajęte. Wyłącz [[Podgląd na żywo na ekranie głównym]] w [[Ustawienia > Odtwarzacz > Sieć i liczba klatek]]. Używa drugiego połączenia.
= Jest dźwięk, ale ekran jest czarny
Twoje urządzenie może nie obsługiwać tego formatu wideo. Spróbuj niższej [[Jakość]]. Jeśli włączyłeś *Tunneled playback*, wyłącz go ponownie.
= Ciągle pokazuje „Connection lost, retrying”
Strumień się przerywa. Przejdź do [Obraz się zacina albo zatrzymuje](buffering).
= Widać „Być może z połączenia korzysta inne urządzenie – ponawianie …”
1. Zatrzymaj inne urządzenia z tym samym loginem.
2. Poczekaj. Aplikacja próbuje dalej sama, z dłuższymi przerwami.
= Obraz zamiera, a dźwięk gra dalej
Aplikacja sama uruchamia obraz ponownie. Jeśli zdarza się to często, wybierz niższą [[Jakość]].
= Kanał jest chroniony (DRM)
Kanały z ClearKey działają. Widevine i PlayReady nie, a aplikacja nie może tego zmienić.
= Kanał ma znak ostrzegawczy albo zniknął
Kilka razy się nie uruchomił. Z [[Ustawienia > Odtwarzacz > Źródło i jakość > Sprawdzaj ponownie niedziałające kanały]] aplikacja sprawdza takie kanały raz w tygodniu. Zostaw to wyłączone, jeśli login pozwala tylko na jedno połączenie, a używasz kilku urządzeń.
= Brak obrazu albo silne zacięcia mimo szybkiego internetu
Włącz [[Ustawienia > Odtwarzacz > Źródło i jakość > Dekoder FFmpeg dla wideo H.264]]. Działa tylko na urządzeniach, które mają ten dekoder.
## Jaki komunikat pokazuje telewizor?
? Wybierz swój komunikat
= Odmowa dostępu (401 lub 403) {401 403}
1. Sprawdź swoją subskrypcję. Mogła wygasnąć: [[Ustawienia > Playlisty]] pokazuje datę, jeśli dostawca ją przesyła.
2. Sprawdź nazwę użytkownika i hasło. Czy dostawca dał ci nowe? Zmień je wtedy w playliście.
3. Wyłącz VPN do testu albo włącz go, jeśli dostawca tego wymaga.
= Ten kanał albo tytuł odmawia dostępu (403) {geo}
Twoje logowanie jest w porządku. Ten bywa dostępny tylko w niektórych krajach albo tylko na stronie nadawcy. Spróbuj innego kanału. Jeśli też się nie uda, zobacz *Odmowa dostępu*.
= Już nie istnieje (404 albo 410) {404 410}
Dostawca go usunął albo przeniósł. Wybierz [[Wczytaj ponownie]] w [[Ustawienia > Playlisty]] i spróbuj ponownie.
= Osiągnięto maksymalną liczbę połączeń (429, 458, 509) {429 458 509}
1. Zamknij IPVIO i inne odtwarzacze na wszystkich swoich urządzeniach.
2. Poczekaj minutę i spróbuj ponownie.
3. Zdarza się często? Wyłącz [[Podgląd na żywo na ekranie głównym]] w [[Ustawienia > Odtwarzacz > Sieć i liczba klatek]]. Używa drugiego połączenia.
= Serwer odrzuca połączenie (512) {512}
Adres serwera jest zwykle stary albo zablokowany. Zapytaj dostawcy o aktualny adres.
= Dostawca ma problem (500 do 599) {5xx}
Tu możesz tylko czekać. Spróbuj później albo wybierz inny kanał.
= Brak połączenia z dostawcą {timeout}
1. Otwórz inną aplikację, na przykład YouTube, żeby sprawdzić internet.
2. Zrestartuj router i telewizor.
3. Czy internet działa? Wtedy serwer dostawcy jest wyłączony. Spróbuj później.
= Certyfikat nie pasuje {tls}
Zapytaj dostawcy o aktualny adres. Sprawdź też, czy data i godzina w telewizorze są poprawne.
= To urządzenie nie może odtworzyć formatu albo strumień jest uszkodzony {format}
1. Przytrzymaj **OK** na kanale lub tytule i wybierz niższą [[Jakość]], na przykład HD zamiast 4K.
2. Jeśli włączyłeś *Tunneled playback*, wyłącz go ponownie.
3. Spróbuj innego kanału. Jeśli tylko ten się nie udaje, strumień jest uszkodzony u dostawcy.
= Portal nie zwrócił adresu odtwarzania {portal}
Poczekaj kilka minut i spróbuj ponownie. Jeśli nadal, zapytaj dostawcy, czy twój adres MAC jest jeszcze aktywny.
! Nie ma tu twojego komunikatu? Zobacz [Co oznaczają komunikaty o błędach](error-messages).
## Przyciski pod komunikatem
| Przycisk | Co robi |
| Spróbuj ponownie | Uruchamia kanał albo tytuł jeszcze raz |
| Inne źródło | Bierze inne źródło tego samego tytułu, jeśli jest |
| Poprzedni kanał | Wraca do kanału, oglądanego wcześniej |
| Wstecz | Zamyka odtwarzacz |
Gdy kanał nie startuje, te przyciski pojawiają się po około 30 do 50 sekundach. Aplikacja próbuje dalej w tle.

=== error-messages | fix | błąd,kod,401,403,404,410,429,458,509,512,500,503,certyfikat,format,uszkodzony,vpn rozłączony,vpn niepołączony,nagranie przerwane,niekompletna,inne urządzenie,wyślij puste
# Co oznaczają komunikaty o błędach
Znajdź swój numer albo tekst. Większość błędów pochodzi od dostawcy, nie od aplikacji.
| Komunikat | Znaczenie | Co zrobić |
| 401 / 403 Odmowa dostępu | Złe logowanie albo wygasła subskrypcja | Sprawdź logowanie, zapytaj dostawcy |
| 404 / 410 Nie istnieje | Kanał albo tytuł został usunięty | [Wczytaj ponownie](playlist-not-loading) playlistę |
| 429 / 458 / 509 Maksymalna liczba połączeń | Za dużo urządzeń naraz | Zatrzymaj inne urządzenia, poczekaj minutę |
| Być może z połączenia korzysta inne urządzenie – ponawianie … | Twój login działa na innym urządzeniu | Zatrzymaj je tam. Aplikacja próbuje dalej |
| 512 Połączenie odrzucone | Adres serwera stary albo zablokowany | Zapytaj o aktualny adres |
| 500 do 599 | Dostawca ma problem | Spróbuj później |
| Brak połączenia z dostawcą | Internet albo serwer nie działa | Sprawdź internet, router i VPN |
| Certyfikat nie pasuje | Adres nie pasuje do serwera | Zapytaj o aktualny adres |
| Nie można odtworzyć tego formatu wideo | Za dużo jak na to urządzenie | Wybierz niższą jakość, HD zamiast 4K |
| Strumień jest uszkodzony albo nieobsługiwany | Zepsuty strumień | Spróbuj innej jakości albo kanału |
| Za mało wolnego miejsca | Telewizor jest pełny | Usuń nieużywane aplikacje |
| Treść za duża dla pamięci | Playlista za duża | [Wczytaj mniej języków](categories-languages) |
| Playlista dotarła tylko częściowo. Spróbuj ponownie później. | Dostawca wysłał tylko część | [Wczytaj ją później](playlist-not-loading) |
| Portal odrzucił logowanie. Sprawdź adres i adres MAC. | Zły adres portalu albo adres MAC | Sprawdź oba, potem spróbuj [*Wysyłaj puste*](add-playlist) |
| Nagrywanie przerwane | Pełna pamięć, limit 4 GB albo brak połączenia | [Zobacz nagrania](rewind-record) |
| VPN niepołączony | Kill switch blokuje internet aplikacji | [Połącz VPN ponownie](vpn) |
| VPN rozłączony | VPN się zakończył | [Połącz VPN ponownie](vpn) |
| Serwer VPN nie odpowiada | Serwer VPN nie działa albo jest zły | [Spróbuj innego serwera](vpn) |
## Kto może to naprawić?
Aplikacja pokazuje tylko to, co wysyła dostawca. Przy 401, 403, 458, 512 i 5xx tylko dostawca może pomóc.

=== buffering | fix | przycinanie,opóźnienie,bufor,zamarzanie,wolny internet,kółko ładowania,4k,drgania,wifi,kanał zapasowy,kanał zastępczy,wczytywanie z wyprzedzeniem,zmiana jakości,filmy się zatrzymują
# Obraz się zacina albo zatrzymuje
Zwykle to połączenie. Sprawdź w tej kolejności.
## Szybki test
1. Spróbuj **innego kanału**. Jeśli tamten działa płynnie, problem jest w pierwszym kanale.
2. Wybierz **niższą jakość**. 4K potrzebuje dużo prędkości.
3. Przysuń telewizor bliżej routera albo użyj **kabla sieciowego**.
4. Zrestartuj router i telewizor.
## Ustawienia, które pomagają
| Ustawienie | Gdzie |
| Większy bufor | [[Ustawienia > Odtwarzacz > Sieć i liczba klatek > Bufor (przy wolnym internecie)]] |
| Próbuj dłużej po przerwie | [[Ustawienia > Odtwarzacz > Sieć i liczba klatek > Automatyczne ponowne próby]], wybierz *Więcej* |
| Ogranicz jakość | [[Ustawienia > Odtwarzacz > Źródło i jakość]] |
| Samodzielne przejście na inną jakość | [[Ustawienia > Odtwarzacz > Źródło i jakość > TV na żywo: inna jakość przy zacinaniu]] |
| Wczytywanie filmów z większym wyprzedzeniem | [[Ustawienia > Odtwarzacz > Sieć i liczba klatek > Większe buforowanie filmów z wyprzedzeniem (beta)]] |
| Odciąż słaby stick | [[Ustawienia > Ogólne > Wydajność urządzenia > Słabe urządzenie]] |
Wczytywanie z wyprzedzeniem działa tylko na Androidzie 8.1 lub nowszym i przy ponad 3 GB pamięci. Pomaga przetrwać krótkie przerwy. Nie pomoże, jeśli łącze jest stale za wolne.
## Wybierz własny kanał zapasowy
Jeśli kanał się zacina, zawiesza albo nie startuje, aplikacja może przejść na wskazany przez ciebie kanał.
1. Przytrzymaj **OK** na kanale i wybierz [[Wybierz kanał zapasowy]].
2. Przytrzymaj **OK** na drugim kanale i wybierz *Zapasowy dla „…”*.
3. Włącz [[TV na żywo: inna jakość przy zacinaniu]], zobacz tabelę wyżej.
Możesz wybrać do trzech. Aplikacja wraca dopiero wtedy, gdy zmienisz kanał.
## Tylko wieczorem?
Wtedy dostawca albo twoje łącze internetowe jest przeciążone. Większy bufor trochę pomaga. Reszta zależy od dostawcy.
## Obraz drga w filmach, bez ładowania?
Włącz [[Dopasuj liczbę klatek]] na tej samej stronie odtwarzacza.

=== no-sound | fix | dźwięk,audio,wyciszony,cicho,cisza,głośność,ac3,dts,dolby,soundbar,głośno,brak synchronizacji,opóźnienie dźwięku,dźwięk za wcześnie,dźwięk za późno,dźwięk się urywa
# Brak dźwięku albo dźwięk jest za cichy
Często wystarczy jedna błędna ścieżka dźwiękowa.
## Brak dźwięku w ogóle
? Gdzie brakuje dźwięku?
= Tylko na ekranie startowym
Tak ma być. Mały podgląd na ekranie startowym jest zawsze bez dźwięku.
= Na jednym kanale albo filmie
Otwórz [[Audio i napisy]] w odtwarzaczu i wybierz **inną ścieżkę dźwiękową**.
= W całej aplikacji
1. Sprawdź głośność i wyciszenie w telewizorze **i** w soundbarze.
2. Czy wyciszyłeś pilotem z telefonu? Naciśnij jeszcze raz.
3. Ustaw [[Ustawienia > Audio i napisy > Wyrównywanie dźwięku]] na *Wyłączone*, żeby sprawdzić.
4. Zrestartuj telewizor.
= Także w innych aplikacjach
Wtedy problem jest w telewizorze albo kablu. Sprawdź wyjście dźwięku w ustawieniach telewizora.
## Za cicho albo głosy są trudne do zrozumienia
Otwórz [[Ustawienia > Audio i napisy > Wyrównywanie dźwięku]] i wybierz *Clear speech*. *Night mode* łagodzi głośne sceny.
## Dźwięk i obraz się rozjeżdżają
Otwórz w odtwarzaczu [[Ustawienia]] i zmień [[Opóźnienie dźwięku]]. Dotyczy to wszystkich tytułów na tym urządzeniu.
## Odtwarzacz sam się zatrzymuje
Inna aplikacja albo asystent głosowy przejął dźwięk. Naciśnij odtwarzanie, aby kontynuować.

=== guide-empty | fix | brak epg,pusty przewodnik,zły program,zła godzina,xmltv,brak informacji,strefa czasowa,publiczne przewodniki,xz,gz,przesunięcie czasu,godzina różnicy,przesunięte godziny,ustaw przewodnik
# Przewodnik TV jest pusty albo błędny
Trzy różne przyczyny, trzy szybkie rozwiązania.
? Co jest nie tak?
= Przewodnik jest pusty dla wszystkich kanałów
1. Poczekaj kilka minut po wczytaniu playlisty.
2. Wybierz [[Skonfiguruj program TV]] w pustym przewodniku albo otwórz [[Ustawienia > TV na żywo i program TV > Program TV]] i wybierz [[Wczytaj ponownie]].
3. Nadal pusty? Może dostawca nie wysyła przewodnika. Jeśli ma **adres XMLTV**, wpisz go tam i wybierz [[Zapisz i wczytaj]]. Działają pliki z końcówką .xml, .gz i .xz.
4. Nie masz adresu? Na tej samej stronie w [[Darmowe przewodniki TV]] wybierz do trzech krajów. Ten darmowy zbiór uzupełnia kanały bez przewodnika. Może zniknąć w każdej chwili.
= Tylko niektóre kanały są puste albo pokazują inny program
1. Przytrzymaj **OK** na kanale.
2. Wybierz [[Wybierz program TV …]].
3. Wybierz pasujący kanał, nawet jeśli nazwa jest trochę inna.
= Wszystkie godziny są przesunięte o kilka godzin
1. Sprawdź [[Strefa czasowa]] w [[Ustawienia > Język i region]].
2. Czy [[Automatycznie poprawiaj strefę czasową przewodnika]] jest włączone w [[Ustawienia > TV na żywo i program TV > Program TV]]? Aplikacja porównuje wtedy przewodnik z krótkim przewodnikiem dostawcy i pokazuje wykrytą poprawkę. Twojego własnego przewodnika TV nie zmienia.
= Godziny są złe tylko na jednym kanale
1. Przytrzymaj **OK** na kanale i wybierz *Przesunięcie czasu w przewodniku TV …*.
2. Wybierz wiersz z programem, który naprawdę teraz leci.
= Kanały z wydarzeniami nie mają przewodnika
Aplikacja może odczytać mecz i godzinę z nazwy kanału. [Jak to włączyć](tv-guide)

=== titles-missing | fix | brakuje,nie znaleziono,szukanie,zniknęły kanały,seriale,odcinki,brak kategorii,zniknęło,ukryte przez twój wybór,wczytaj wszystko,niekompletna,filtr portalu,szukaj dalej
# Brakuje kanałów, filmów albo seriali
Często są po prostu odfiltrowane.
## Sprawdź w tej kolejności
1. **Języki:** otwórz [[Ustawienia > Gatunki i kategorie > Języki treści]]. Czy język jest włączony?
2. **Kategorie:** czy kategoria jest ukryta w [[Pokaż i ukryj kategorie]]?
3. **Kontrola rodzicielska:** [[Ukryj treści dla dorosłych]] może też przez pomyłkę ukryć tytuły.
4. **Wybór przy dodawaniu:** spójrz na playlistę w [[Ustawienia > Playlisty]]. Jest tam napisane, że twój wybór ukrywa pozycje? Otwórz [[Wybierz zawartość]] i wybierz [[Wczytaj wszystko]].
5. **Uszkodzone tytuły:** czy [[Ukryj niedziałające tytuły]] jest włączone w [[Ustawienia > Odtwarzacz > Źródło i jakość]]?
6. **Odśwież:** wybierz [[Wczytaj ponownie]] w [[Ustawienia > Playlisty]].
## Nadal brakuje?
Wybierz [[Załaduj playlistę od nowa]] w [[Ustawienia > Playlisty]]. Ulubione i loginy zostają.
Aplikacja zgłosiła, że playlista dotarła niekompletna? [Co wtedy zrobić](playlist-not-loading)
## Używasz portalu Stalker
Na początku aplikacja wczytuje tylko część każdej kategorii. Użyj **wyszukiwania**: znajduje też tytuły w portalu. Strona wyszukiwania pokazuje, jak daleko jest indeks tytułów. Szukać we wszystkim możesz, zanim będzie gotowy.
Filtr w kategorii szuka dalej sam. Jeśli zapyta, wybierz [[Szukaj dalej]].
## Playlista zniknęła po restarcie
Zaktualizuj do najnowszej wersji i wczytaj playlistę ponownie. Jeśli się powtórzy, [zgłoś to](report-problem).

=== app-slow | fix | wolna,lag,ociężała,awaria,pamięć,fire tv stick,zawiesza,pamięć masowa,pamięć podręczna
# Aplikacja jest wolna albo się zawiesza
Małe sticki mają mało pamięci. Te kroki pomagają najbardziej.
1. Otwórz [[Ustawienia > Ogólne > Wydajność urządzenia]] i wybierz [[Słabe urządzenie]]. To wyłącza animacje i podglądy.
2. Wczytaj [mniej języków i kategorii](categories-languages). Przy dużych playlistach to pomaga bardziej niż cokolwiek innego.
3. Zrestartuj telewizor: odłącz go na dziesięć sekund.
4. Zwolnij miejsce. Usuń nieużywane aplikacje i opróżnij pamięć podręczną w [[Ustawienia > Pamięć > Pamięć podręczna]].
5. [Zainstaluj najnowszą wersję](update-fails).
! Po aktualizacji aplikacja raz porządkuje twoją playlistę w tle. Zostaw ją otwartą na kilka minut.
Nadal się zawiesza? [Wyślij nam raport](report-problem). Pokazuje, co się stało.

=== phone-page | fix | qr,strona się nie otwiera,zły kod,zablokowana,niepołączona,wifi,sieć gości,kod 6-cyfrowy,znów pyta o kod
# Strona telefonu się nie otwiera
W większości przypadków telefon i telewizor nie są w tej samej sieci.
## Sprawdź to
1. Telefon i telewizor używają **tego samego Wi-Fi**. Nie sieci gości, nie transmisji komórkowej.
2. **VPN wyłączony** w telefonie.
3. Aplikacja jest **otwarta** w telewizorze.
4. Wpisz ręcznie adres pod kodem QR, dokładnie tak jak pokazano, z *http://*.
| Komunikat | Co zrobić |
| Zły kod | Odczytaj jeszcze raz kod 6-cyfrowy z telewizora. Zmienia się po ponownym uruchomieniu aplikacji |
| Zablokowana | Za dużo złych kodów. Poczekaj minutę |
| Urządzenie nie jest połączone z Wi-Fi | Najpierw połącz telewizor z domową siecią |
## Nadal nic?
Niektóre routery izolują urządzenia od siebie. Poszukaj w routerze *AP isolation* albo *client isolation* i wyłącz to.

=== update-fails | fix | aktualizacja,instalacja,podpis,play protect,zablokowane,szkodliwe,nieznane źródła,nie zainstalowano
# Zainstaluj aktualizację albo napraw nieudaną
Twoje playlisty i ulubione zostają, gdy instalujesz nad starą wersją.
## Aktualizacja
1. Otwórz [[Ustawienia > Aktualizacje]].
2. Wybierz [[Sprawdź aktualizacje teraz]], potem [[Pobierz i zainstaluj]].
## Jeśli się nie uda
? Co mówi telewizor?
= Niedozwolone / nieznane aplikacje
Zezwól na [[Install unknown apps]] dla **IPVIO Stream** w ustawieniach telewizora. [Gdzie to znaleźć](install).
= Podpis się nie zgadza
Zainstalowana wersja pochodzi z innego źródła. Najpierw [zrób kopię zapasową](backup-transfer), potem odinstaluj ją i zainstaluj [oficjalną wersję](install).
= Play Protect blokuje aplikację
Sprawdź, czy pobrałeś oficjalny plik. Jeśli mu ufasz, wybierz [[Install anyway]] w *Więcej szczegółów*. Niektóre boksy tego nie oferują. Dla nich nie mamy jeszcze rozwiązania.
= Pobieranie niekompletne albo suma kontrolna błędna
Sprawdź wolne miejsce i spróbuj ponownie. Jeśli znowu się nie uda, użyj kodu Downloadera **4200542**.
! Nie odinstalowuj aplikacji bez kopii zapasowej. Odinstalowanie usuwa playlisty, ulubione i nagrania.

=== report-problem | fix | błąd,kontakt,pomoc,wsparcie,reddit,github,zgłoś,diagnostyka,dziennik
# Zgłoś problem
Nic nie pomogło? Musimy wiedzieć, co widzi twój telewizor.
## Pobierz raport
1. Otwórz [[Ustawienia > Diagnostyka]].
2. Wybierz [[Otwórz na telefonie]] i zeskanuj kod QR.
3. Skopiuj tekst w telefonie.
Raport nie zawiera adresów, nazw użytkowników ani haseł.
## Wyślij
{report}
Napisz, co zrobiłeś, co się stało i jakiego urządzenia używasz. **Nigdy nie publikuj adresu swojej playlisty ani logowania.**

=== privacy | about | prywatność,dane,śledzenie,cookies,bezpieczeństwo,szyfrowanie,trakt,pamięć,hasło,vpn,kill switch,incognito,iptv-org,epgshare01,jellyfin,webdav,live sync
# Prywatność i bezpieczeństwo
Co aplikacja i ta strona robią z twoimi danymi.
## Aplikacja
IPVIO Stream jest darmowa i ma otwarty kod (GPL-3.0). Nie ma własnych kont ani własnego serwera. Twórca nie otrzymuje twoich danych, a aplikacja nie ma analityki ani reklam.
## Co zostaje na twoim urządzeniu
- Playlisty i ich dane logowania, ulubione, historia oglądania, ustawienia i klucze API są zapisywane tylko na twoim urządzeniu.
- Adresy playlist z danymi logowania są szyfrowane magazynem kluczy Androida, jeśli urządzenie go ma. Bez magazynu kluczy są zapisywane bez szyfrowania.
- Plik kopii zapasowej powstaje tylko wtedy, gdy o to poprosisz. Ty wybierasz, dokąd trafi: do pliku, na telefon albo na własny Google Drive, jeśli to włączysz. Playlisty w kopii są zaszyfrowane twoim hasłem. Kopie z wersji starszych niż 1.7 nie są zaszyfrowane.
- „Oglądaj dalej” jest zapisywane i synchronizowane bez adresów strumieni. Kopie z wersji 1.5.8 lub starszej wciąż je zawierają, a z nimi twój login. Usuń takie pliki.
- **Tryb incognito:** gdy jest włączony, aplikacja nie zapisuje historii, miejsc wznowienia, oznaczeń obejrzanych ani wyszukiwań. Dostawca nadal widzi, co odtwarzasz.
## Z czym łączy się aplikacja
- **Twój dostawca playlisty** dostaje zapytania potrzebne do odtwarzania i wyświetlania treści.
- **GitHub**: aplikacja sprawdza tam aktualizacje.
- **TMDB, OMDb i usługi napisów** są używane tylko z kluczami, które wpisujesz ty. Dostają tytuły, które wyszukujesz. TheIntroDB nie potrzebuje klucza.
- **MDBList** (opcjonalnie): z kluczem aplikacja wysyła identyfikatory tytułów i adresy list do api.mdblist.com, żeby pobrać oceny i pozycje list. Bez klucza nic nie jest wysyłane. Klucz jest szyfrowany na urządzeniu i nie wchodzi do kopii zapasowych.
- **Zapasowe serwery Xtream** dostają login swojej playlisty. Dodawaj tylko adresy, którym ufasz.
- **TMDB, inteligentne kategorie i dzieci** (opcjonalnie): za twoją zgodą aplikacja prosi TMDB o ogólne listy tytułów. Dla strefy i profilu dziecięcego pyta też o ograniczenie wiekowe tytułów dziecięcych i rodzinnych, według ich numeru TMDB.
- **iptv-org** (opcjonalnie, na początku wyłączone): loga kanałów i otwarte dane o kanałach. Ten serwer i serwery z logami widzą twój adres IP.
- **epgshare01.online** (opcjonalnie, na początku wyłączone): publiczne przewodniki TV dla wybranych krajów. Ten serwer widzi twój adres IP.
- **Twoje własne serwery** (opcjonalnie): Jellyfin dostaje raz twoją nazwę i hasło, a także model urządzenia i wersję aplikacji. Folder sieciowy dostaje twoje nagrania i wpisany login. Haseł i kluczy dostępu nie ma w żadnej kopii.
- **Google Drive** (opcjonalnie): kopie i Live sync trafiają do folderu aplikacji na twoim własnym Dysku. Playlisty, loginy i klucze API trafiają tam tylko zaszyfrowane hasłem synchronizacji. Nazwy ukrytych kategorii, list i profili oraz ustawienia nie są tam zaszyfrowane.
- **Kody QR pomocy:** telewizor niczego nie wysyła. Link zawiera temat, kod błędu, język, wersję aplikacji i model urządzenia.
## Trakt (opcjonalnie)
IPVIO Stream korzysta z Trakt, ale nie jest przez Trakt zatwierdzona ani certyfikowana. Jest wyłączona, dopóki jej nie połączysz w [[Ustawienia > Import i Trakt]].
- Aplikacja czyta obejrzane filmy i odcinki oraz listę do obejrzenia. **Tylko czyta** i nigdy nie zmienia twojego konta Trakt. Każdy profil ma własne połączenie.
- Tytuły są dopasowywane do twojej playlisty na urządzeniu. Nic nie jest wysyłane nigdzie poza Trakt.
- Logujesz się na trakt.tv w telefonie. Trakt przekierowuje wtedy telefon na [stronę tego serwisu](https://emrodev.github.io/IPVIO-Stream/trakt-callback/), która pokazuje tylko jednorazowy kod i niczego nie zapisuje ani nie wysyła.
- Tokeny dostępu i odświeżania są szyfrowane magazynem kluczy Androida. Bez magazynu kluczy nic nie jest zapisywane i logowanie jest odrzucane. Tokeny nie wchodzą do pliku kopii zapasowej.
- [[Odłącz Trakt]] na tej samej stronie unieważnia token w Trakt i usuwa go z urządzenia.
## Co warto wiedzieć
- Strony **pilota w telefonie** używają zwykłego HTTP w sieci lokalnej i są chronione tylko kodem 6-cyfrowym. Używaj ich wyłącznie we własnej, zaufanej sieci Wi-Fi. Kto ma kod, może na przykład zobaczyć i zmienić adresy playlist, które mogą zawierać hasła. To, co piszesz na telefonie, mogą odczytać inni w tej samej sieci.
- **Połączenia bez szyfrowania** są dozwolone w aplikacji, bo wielu dostawców IPTV przesyła strumienie przez zwykłe HTTP.
- **Problemy z certyfikatem:** jeśli certyfikat nie pasuje do nazwy serwera, aplikacja może przejść z HTTPS na HTTP bez ostrzeżenia. Jest to używane przy logowaniu Stalker, więc dane logowania mogą być wysłane bez szyfrowania.
- **VPN:** kill switch jest na początku wyłączony. Bez niego ruch idzie dalej bez VPN, gdy tunel się zerwie. Obejmuje tylko tę aplikację, nie zewnętrzne odtwarzacze ani inne aplikacje. [Więcej o VPN](vpn)
- **Własny serwer DNS:** zwykły DNS wysyła nazwy odwiedzanych hostów bez szyfrowania. Do zaszyfrowanych zapytań użyj adresu https. Ustawienie nie obejmuje strumienia wideo.
Wszystkie znane punkty są wymienione w [notatkach o bezpieczeństwie](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/SECURITY.md). Ta strona je podsumowuje oraz [politykę prywatności](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/PRIVACY.md).
## Ta strona
- Bez cookies, bez analityki, bez reklam. Strony, czcionki i obrazki pochodzą wszystkie z tej strony.
- **Pamięć lokalna** przeglądarki przechowuje jedną rzecz: język, jeśli klikniesz przełącznik języka.
- **Pamięć sesji** przechowuje wersję aplikacji, urządzenie i kod błędu z kodu QR aplikacji, żeby wypełnić zgłoszenie problemu. Przeglądarka usuwa ją po zamknięciu karty.
- **Wyszukiwanie** działa w twojej przeglądarce.
- **Zgłoszenie problemu** samo nic nie wysyła. Jeśli wybierzesz Reddit albo GitHub, twój tekst jest częścią linku, który tam się otworzy.
- Strona jest hostowana przez **GitHub Pages**. GitHub dostaje to, co dostaje każdy serwer WWW, na przykład twój adres IP i adres strony, łącznie z tym, co dodaje kod QR aplikacji. Zobacz [oświadczenie o prywatności GitHub](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
## Pytania
Pytaj na [GitHubie](https://github.com/Emrodev/IPVIO-Stream/issues). Nigdy nie publikuj adresu swojej playlisty ani logowania.

=== verify-apk | about | sprawdź,apk,podpis,certyfikat,sha-256,suma kontrolna,atestacja,autentyczny,oficjalny
# Sprawdź APK
Upewnij się, że twój IPVIO-Stream.apk jest podpisany przez projekt.
Potrzebujesz komputera i pobranego pliku. Oficjalny plik jest na [stronie wydań](https://github.com/Emrodev/IPVIO-Stream/releases/latest).
## Sprawdź certyfikat
Każdy APK z wydania jest podpisany certyfikatem projektu. Skrót SHA-256 tego certyfikatu to:
```
e447a64b67fa17ad8caf0372e93e8b52fc9809b9e4c17c75e8477538ebe8b560
```
Żeby sprawdzić pobrany plik:
```
apksigner verify --print-certs IPVIO-Stream.apk
```
Linia *certificate SHA-256 digest* musi pokazać skrót powyżej. *apksigner* jest częścią build-tools Android SDK.
! Jeśli skrót jest inny, nie instaluj pliku.
## Sprawdź kompilację (opcjonalnie)
Wydania zbudowane przez GitHub Actions mają też atestację pochodzenia, która pokazuje, że plik został zbudowany z tego repozytorium przez jego workflow wydania. Sprawdź ją [CLI GitHuba](https://cli.github.com/):
```
gh attestation verify IPVIO-Stream.apk --repo Emrodev/IPVIO-Stream
```
Wydania opublikowane przed dodaniem kroku atestacji nie mają atestacji.
Następny krok: [zainstaluj aplikację](install).

=== quick-start-tv | start | tv,telewizor,pierwsze uruchomienie,pilot,początkujący,konfiguracja,lista testowa,fire tv,google tv,android tv
# Szybki start na telewizorze
Od instalacji do pierwszego kanału, krok po kroku. Potrzebujesz tylko telewizora i pilota.
! IPVIO Stream nie dostarcza żadnych treści. Bez dostawcy IPTV nie ma kanałów, filmów ani seriali. Aplikacja jest tylko odtwarzaczem.
Z telefonem jest szybciej: zeskanuj nim kod QR z telewizora i wpisz tam adres. Pozostałe kroki są takie same.
## 1. Zdobądź adres listy
Dostawca podaje adres internetowy (M3U) albo serwer, nazwę użytkownika i hasło (Xtream). Bez jednego z nich aplikacja nie pokaże kanałów.
Chcesz tylko wypróbować? Użyj publicznej listy testowej: https://iptv-org.github.io/iptv/index.m3u
To publiczna, bezpłatna lista z projektu społecznościowego. Zawiera około 11 000 kanałów z internetu, a nie tylko przykłady. Nie prowadzimy jej, a wiele kanałów przestaje działać lub się zmienia. Używaj jej wyłącznie do testowania aplikacji.
## 2. Zainstaluj aplikację na telewizorze
IPVIO Stream działa na Fire TV, Google TV i Android TV. Tu zobaczysz, jak ją zainstalować: [Instalacja aplikacji](install).
## 3. Otwórz Add playlist
Otwórz IPVIO Stream na telewizorze i wybierz [[Dodaj playlistę]].
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 4. Wpisz playlistę
Wybierz [[Wpisz tutaj]], potem [[Link M3U]] (lub [[Xtream-Login]]). Wpisz adres lub dane logowania pilotem. Wybierz [[Dodaj]]. Telewizor pokaże okno "Choose on the phone" z kodem QR. Można też iść dalej bez telefonu: wybierz [[Wybierz na telewizorze]], aby zamknąć okno i kontynuować.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 5. Wybierz kraje i załaduj kanały
Telewizor pokazuje ekran „Z jakich krajów chcesz oglądać?”. Na początku wszystko jest zaznaczone. Odznacz kraje, których nie potrzebujesz, potem wybierz [[Wczytaj]]. Przez [[Wybierz pojedyncze kategorie]] wybierzesz dokładniej, przez [[Wybierz na telefonie]] zrobisz to na telefonie, a [[Wczytaj wszystko]] pomija pytanie. Mniej krajów wczytuje się szybciej. Potem poczekaj, aż pojawi się lista kanałów.
{img:quick-countries|The country screen}
## 6. Jeśli nic się nie dzieje
- **"Not found (404) or server not found"**: adres jest błędny albo telewizor nie łączy się z serwerem. Sprawdź adres litera po literze. Szczegóły: [Lista się nie ładuje](playlist-not-loading).
