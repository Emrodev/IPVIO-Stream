=== install | start | indir,apk,fire tv,firestick,google tv,android tv,downloader,4200542,vega
# Uygulamayı Fire TV ya da Android TV'ye kur
Ücretsiz Downloader uygulamasıyla iki dakika. Hesap gerekmez.
## Hangi cihazın var?
? Nasıl kuracağını görmek için cihazını seç
= Fire TV
Bazı yeni Fire TV modelleri Android yerine Vega OS kullanır. Bu gibi Android uygulamaları bunlara kurulamaz.
1. Televizyonunun uygulama mağazasını aç ve **Downloader** (AFTVnews) uygulamasını kur.
2. Downloader'ı aç ve **4200542** kodunu gir. Uygulama dosyası iner.
3. Televizyon izin ister. Downloader için [[Install unknown apps]] iznini ver.
4. **Install**, sonra **Open** seç.
**İzin nerede?** [[Settings > My Fire TV > Developer options > Install unknown apps]] yolunu aç ve Downloader'ı etkinleştir. *Developer options* görünmüyorsa [[My Fire TV > About]] yolunu aç ve cihaz adının üstüne yedi kez OK bas.
= Google TV, Android TV ya da Android kutusu
1. Televizyonunun uygulama mağazasını aç ve **Downloader** (AFTVnews) uygulamasını kur.
2. Downloader'ı aç ve **4200542** kodunu gir. Uygulama dosyası iner.
3. Televizyon izin ister. Downloader için [[Install unknown apps]] iznini ver.
4. **Install**, sonra **Open** seç.
**İzin nerede?** Televizyon ayarlarını aç ve [[Apps > Security & restrictions > Unknown sources]] bölümünü bul. Downloader'ı etkinleştir. Adlar markaya göre biraz değişir.
= Android telefon ya da tablet
Tarayıcıda [sürüm sayfasından](https://github.com/Emrodev/IPVIO-Stream/releases/latest) dosyayı indir, aç ve kuruluma izin ver.
= Vega OS'li Fire TV
**IPVIO burada çalışmaz.** Vega OS Android değildir. Bu gibi Android uygulamaları buraya kurulamaz.
= Samsung TV (Tizen) ya da LG TV (webOS)
**IPVIO burada çalışmaz.** Samsung Tizen ya da LG webOS için sürüm yok.
= Apple TV
**IPVIO burada çalışmaz.** Apple TV için sürüm yok.
! Android 7.0 ya da daha yeni bir sürüm gerekir.
Dosyadan emin olmak ister misin? [APK'yı doğrula](verify-apk).
Sonraki adım: [listeni ekle](add-playlist).

=== add-playlist | start | m3u,xtream,stalker,mac,giriş,bağlantı,url,portal,demo,liste ekle,hangi bağlantı,user agent,kimlik,seri numarası,device id,ülkeler,toparlama,drm,clearkey,widevine,eksik
# Listeni ekle
IPVIO yalnızca bir oynatıcıdır. Kanallar senin kendi listenden gelir.
! Uygulama kanal, film ya da dizi içermez ve sana bir bağlantı veremeyiz. Giriş bilgilerini IPTV sağlayıcından alırsın.
## Sağlayıcın sana ne verdi?
? Sahip olduklarını seç
= Bir web adresi (M3U)
1. [[Buraya gir]] seç, sonra [[M3U bağlantısı]].
2. Tam adresi yaz, *http://* ya da *https://* ile birlikte.
3. [[Ekle]] seç.
= Sunucu, kullanıcı adı ve parola (Xtream)
1. [[Buraya gir]] seç, sonra [[Xtream-Login]].
2. Sunucuyu, kullanıcı adını ve parolayı gir. Büyük harfler önemlidir.
3. [[Ekle]] seç.
= Portal adresi ve MAC adresi (Stalker)
1. [[Buraya gir]] seç, sonra [[Stalker portalı]].
2. Portal adresini ve MAC adresini gir, örneğin *00:1A:79:12:34:56*.
3. [[Ekle]] seç.
Portal girişi reddediyor mu? [[Gelişmiş]] bölümünü aç ve *Boş alanlar: Otomatik* ayarını *Boş alanlar: Boş gönder* yap. Bunu yalnızca sağlayıcın istiyorsa ya da giriş başka türlü olmuyorsa yap.
= Bir dosya
Önce [[Buraya gir]], sonra [[Cihazdan dosya]] seç. Televizyonunda dosya seçici yoksa [dosyayı telefonundan gönder](phone-setup).
= Henüz yok
[[Oynatma listesi olmadan devam et]] seç. Örnek kanallarla bir demo açılır, böylece önce bir bakabilirsin. Hiçbir şey kaydedilmez.
{img:add-playlist|Liste ekle ekranı}
## Yazmak çok uzun sürüyor mu?
Formun yanındaki QR kodu okut ve [telefondan yaz](phone-setup). En kolay yol budur.
## Yalnızca ihtiyacın olanı seç
Uygulama hangi ülkeleri ve kategorileri yükleyeceğini sorar. Başta her şey seçilidir: istemediklerini çıkar. Uygulama böylece daha hızlı açılır ve daha az bellek kullanır. Bunu sonra [[Ayarlar > Playlistler > İçerik seç]] altında değiştirebilirsin.
## Özel durumlar
- **Sağlayıcın yalnızca belirli bir uygulamayı kabul ediyor:** [[Gelişmiş]] bölümünü aç ve kimliği *Kimlik: özel* yap. Sonra onu [[Ayarlar > Playlistler > Düzenle]] altında bulursun.
- **Korumalı kanallar:** ClearKey kullanan kanallar oynar. Widevine ve PlayReady oynamaz. Bu yayınlar indirilemez.
- **Listede çok şey var:** [[Ayarlar > Playlistler > Oynatma listesini düzenle]] toparlamana yardım eder. [Nasıl çalışır](categories-languages)
- **Evdeki kendi sunucun:** [Jellyfin ve Tvheadend](own-servers)
Yüklenmiyor mu? [Liste yüklenmiyor](playlist-not-loading) sayfasına git.
[IPVIO'dan en iyi şekilde yararlan](best-setup)

=== best-setup | start | en iyi ayarlar,ipuçları,püf noktaları,önerilen,ilk adımlar,kurulum,özelleştirme,kişiselleştirme,blog,nasıl kullanılır,çocuk profili,adım listesi
# IPVIO'dan en iyi şekilde yararlan
Uygulamayı bir kez doğru sırayla ayarla, sanki senin için yapılmış gibi olsun.
! IPVIO Stream hiçbir içerik sağlamaz. IPTV sağlayıcısı olmadan kanal, film veya dizi yoktur. Uygulama yalnızca bir oynatıcıdır.
Hepsini yapman gerekmez. Hoşuna gideni al, gerisini atla. Zamanın mı az? En büyük farkı 1. ile 3. arasındaki adımlar yaratır.
## 1. Listeni ekle ve yalnızca izlediklerini tut
Liste olmadan görülecek bir şey yoktur, bu yüzden [önce onu ekle](add-playlist). Sonra hemen düzenle. Hangi dilleri konuşuyorsun? Hangi kategorileri hiç açmayacaksın? Dışarıda bıraktığın her şey uygulamayı daha hızlı ve düzenli yapar.
- Fikrini mi değiştirdin? Ayarlarda [[Playlistler > İçerik seç]] ile yeniden seç.
- Tek tek kategorileri [[Ayarlar > Türler ve kategoriler > Kategorileri göster ve gizle]] altında gizle ya da [[Ayarlar > Playlistler > Oynatma listesini düzenle]] sana yardım etsin.
- Listenin ne sıklıkla yenileneceğini [[Ayarlar > Playlistler > Otomatik güncelle]] altında ayarla. Günde bir kez iyi bir başlangıçtır.
## 2. Kumanda yerine telefonunu kullan
Sıralamak, yazmak ve favori seçmek telefonda çok daha hızlıdır. Menünün altındaki [[Telefonla ara]] seçeneğini aç ve QR kodu okut. Uygulama gerekmez. [Telefonunu nasıl bağlarsın](phone-setup)
{img:shots/29-phone-setup-s|Telefonda kurulum: listeler, kategoriler, favori takımlar ve API anahtarları}
## 3. Film ve dizi mi seviyorsun? API anahtarlarını gir
Anahtarlar ücretsizdir; afiş, açıklama, puan ve altyazı getirir. Aşağıdaki birçok ek özellik TMDB anahtarı ister. Telefonda [[Kurulum > API anahtarları]] altında ya da televizyonda [[Ayarlar > API anahtarları]] altında gir.
| Anahtar | Ne kazanırsın |
| TMDB | Afişler, açıklamalar, oyuncular, fragmanlar, Discover ve akıllı kategoriler |
| OMDb | IMDb ve Rotten Tomatoes puanları |
| OpenSubtitles, SubDL | [İndirilebilir altyazılar](find-subtitles) |
| MDBList | Daha fazla puan, örneğin Metacritic ve Letterboxd |
Sonra uygulamayı bir kez yeniden başlat. [Anahtarları nereden alırsın](posters-ratings)
## 4. Filmleri ve dizileri kendine göre ayarla
- **Discover:** ruh halini ve ne kadar vaktin olduğunu söyle, sana kendi listenden öneriler sunsun. Listende olduğunu bilmediğin filmleri bulmak için harika. [[Ayarlar > Discover]] altında aç.
- **Akıllı kategoriler:** soygun, hapishane, zaman yolculuğu, slasher ve normal türlerde olmayan daha birçoğu. [[Ayarlar > Türler ve kategoriler > Akıllı kategoriler]] altında bulunur.
- **Temiz başlıklar:** [[Ayarlar > Türler ve kategoriler > Başlıkları temizle]] adların önündeki *DE |* gibi ekleri gizler.
- **Anime mi seviyorsun?** [[Anime bölümü]] seçeneğini aç. Menüde kendi yeri olur. Anahtar, akıllı kategoriler sayfasındadır.
- **Evde çocuk mu var?** Aynı sayfadaki [[Çocuk bölümü]], yalnızca seçtiğin yaşa kadar olan çocuk ve aile içeriklerini gösterir.
- **Listelerin:** Letterboxd izleme listeni ya da MyAnimeList listeni al veya Trakt'i bağla: [[Ayarlar > İçe aktar ve Trakt]].
- **Doğrudan kategorilere:** Filmler ve Diziler bölümlerinin başlangıç sayfalarına ihtiyacın yok mu? [[Ayarlar > Genel > Açılışta]] altında [[Filmler ve diziler doğrudan kategorilere]] seçeneğini aç.
{img:shots/13-discover-suggestion-s|Discover listenden bir başlık öneriyor}
! Çocuk bölümü bir kilit değildir. Uygulamanın geri kalanı açık kalır. Kapalı bir alan için bir [çocuk profili](profiles-parental) ekle.
**Yayın sürekli duruyor mu?** Bir filmin ya da bölümün sayfasındaki indirme düğmesini kullan ve sonra yükleme molası olmadan izle. Yalnızca indirmene izin verilenleri indir ve sağlayıcının koşullarına bak.
## 5. Canlı TV'yi düzenle
1. Telefonda [[Kurulum > Live TV kategorileri]] bölümünü aç. Kendi kategorilerini en üste taşı, diğerlerini gizle.
2. Kanallarını telefonda ara ve yıldıza dokun. Artık [favorilerinde](favorites). Televizyonda ise kanalın üzerinde **OK** tuşunu basılı tut.
3. Uygulamanın spor, film, belgesel, çocuk, haber ve müzik için kendi kategorilerine ihtiyacın yok mu? [[Ayarlar > Canlı TV ve rehber > Kanallar]] altında [[Live TV’de tür kategorileri]] seçeneğini kapat.
4. Aynı sayfada [[Kanal kalitelerini birleştir]], bir kanalın HD, FHD ve 4K sürümlerinin tek satırda olup olmayacağını belirler.
5. Kendi XMLTV adresin mi var? [[Ayarlar > Canlı TV ve rehber > TV rehberi]] altında gir. TV rehberindeki boşlukları doldurur.
6. Hangi oynatıcı düğmelerinin hangi sırayla görüneceğini [[Ayarlar > Canlı TV ve rehber > Kumanda]] altında seç.
{img:shots/03-live-list-s|Canlı TV'de kanal listesi}
## 6. Kendi Sports Hub'ını oluştur
Canlı maçlar, fikstür, ligler ve puan durumu tek yerde. Yalnızca senin sporunu gösterdiğinde gerçekten güzel olur.
1. [[Ayarlar > Sports Hub > Spor dalları]] altında izlemediğin tüm sporları kapat. [[Turnuvalar]] aynısını tek tek ligler ve kupalar için yapar.
2. Sports Hub'ı aç, takımına git ve [[Favorilere ekle]] seç. Telefonda [[Kurulum > Favori takımlar]] altındadır.
3. Sevdiğin ligler için de aynısını yap.
4. [[Sports Hub’ı özelleştir]] ile sekmeleri sıralar ya da gizlersin. [Spor bölümü hakkında her şey](sports-hub)
{img:shots/34-sports-favorites-s|Sports Hub'da takımların ve liglerin}
Hiç spor izlemiyor musun? Sports Hub'ı menüde gizle, 8. adıma bak.
## 7. Sesi ve altyazıyı bir kez ayarla
Bunların hepsi [[Ayarlar > Ses ve altyazı]] altındadır.
- Dilini [[Ses parçası]] altında seç. Uygulama sonra onu kendisi seçer.
- Orijinalini mi tercih ediyorsun? [[Önce orijinal dil]] seçeneğini aç.
- Her zaman altyazı mı istiyorsun? [[Altyazı]] ayarını [[Her zaman açık]] yap ve dili seç.
- Boyutu, rengi ve arka planı [[Altyazı stili]] altında seç. Sonucu hemen görürsün.
## 8. Güzel görünsün
Uygulamayı her gün görüyorsun, o yüzden hoşuna giden bir şey seç.
- **Renkler ve stil:** [[Ayarlar > Tasarım ve renk]]. [[Hazır temalar]] tüm görünümü tek adımda değiştirir.
- **Menü:** hiç kullanmadıklarını gizle ve gerisini [[Ayarlar > Menü]] altında sırala.
- **Ana sayfa:** istediğin satırları [[Ayarlar > Ana sayfayı özelleştir]] altında seç.
{img:shots/24-design-colour-s|Canlı önizlemeyle tasarım ve renk}
## 9. Bakmaya değer birkaç ayar
- **Fragmanlar:** yeni kurulumlarda kapalıdır. Ana ekran için ya da bir film veya dizinin sayfası için [[Ayarlar > Genel > Fragman]] altında aç.
- **Ekran koruyucu yok:** [[Ayarlar > Genel > Kumanda]] altındaki [[Gezinirken ekranı açık tut]], uygulama açıkken televizyonu uyanık tutar. Odadan kısa süreliğine çıktığında kullanışlıdır. Normalde zaten açıktır.
- **DNS ve VPN:** kendi DNS sunucunu ayarlayabilir ya da [VPN kullanabilirsin](vpn): [[Ayarlar > Genel > DNS & VPN]]. Çoğu kişinin buna ihtiyacı yoktur.
## 10. Birden çok televizyon mu var? Hepsini eşit tut
Google Drive'ı [[Ayarlar > Yedekleme > Google Drive]] altında bağla ve her cihazda *Live sync* ayarını aç. Favoriler ve geçmiş her yerde aynı olur. [Google Drive nasıl kurulur](google-drive)
Hepsi bu. İyi seyirler!

=== phone-setup | start | telefon,qr kodu,uzaktan kumanda,klavye,yazmak,okutmak,4 haneli kod,akıllı telefon,arama,6 haneli kod,telefonla yazmak,yapıştırmak,dikte,renkli tuşlar
# Yazmak, aramak ve kontrol etmek için telefonunu kullan
Bir QR kodu okut, telefonun klavye ve uzaktan kumanda olsun. Telefona uygulama kurmana gerek yok.
## Bağlan
1. Telefonun ve televizyonun **aynı Wi-Fi'de** olduğundan emin ol.
2. Televizyonda menünün altındaki [[Telefonla ara]] seçeneğini aç. Yeni bir televizyonda *Liste ekle* ekranındaki QR kodunu kullan.
3. QR kodu telefonunun kamerasıyla okut.
4. Televizyonda görünen **6 haneli kodu** gir. Telefon, televizyondaki uygulama yeniden başlayana kadar kodu hatırlar.
{img:phone-remote|Telefonda uzaktan kumanda}
## Orada neler yapabilirsin
- **Uzaktan kumanda:** ok tuşları, OK, ses, kanallar, duraklatma ve atlama. Bir şey oynarken sesi ve altyazıyı değiştirebilir ya da çevrimiçi altyazı arayabilirsin.
- **Arama:** bir film, dizi ya da kanal bul ve televizyonda başlat.
- **Kurulum:** liste ekle, düzenle ve sil, kategorileri sırala ve gizle, API anahtarlarını gir, renkli tuşlara işlev ver, dili değiştir.
## Telefon klavyesiyle televizyona yaz
1. Telefonu yukarıdaki gibi bir kez bağla.
2. Televizyonda bir yazı alanına git, örneğin aramaya.
3. Telefon *Telefonla yaz* gösterir. Yaz, yapıştır ya da dikte et, sonra *Bitti* seç.
Televizyonda zaten duran parolalar, anahtarlar ve adresler telefonda hiç gösterilmez. Yazdığın şey onların yerine geçer. PIN yalnızca televizyon kumandasıyla girilir.
## Telefondan liste gönder
Listeyi gönderdikten sonra telefon sayfasını açık tut. Televizyon içeriği sorduğunda hemen orada seçersin.
! Bağlantı ev ağında kalır ve şifreli değildir. Herkese açık bir Wi-Fi'de kullanma.
Sayfa açılmıyor mu? [Telefon sayfası açılmıyor](phone-page) sayfasına git.

=== remote-keys | start | uzaktan kumanda,tuşlar,düğmeler,uzun basma,ok basılı tut,menü,kanal değiştirme,kısayol,numaralar,renkli tuşlar,kırmızı tuş,yeşil,sarı,mavi,atama,tuşları özelleştir,tuşları sıfırla
# Uzaktan kumandanın tuşları ne yapar?
En işe yarar numara: OK'yi basılı tut. Neredeyse her yerde bir menü açar.
{remote}
## Numara: OK'yi basılı tut
Bir kanalın, filmin, kategorinin ya da listenin üzerinde **OK**'yi yarım saniye basılı tut. *Favorilere ekle*, *Yukarı taşı* ve daha fazlasını içeren bir menü açılır. Uzaktan kumandanda **menü tuşu** varsa o da çalışır.
## Canlı TV izlenirken
| Tuş | Ne olur |
| Yukarı / Aşağı | Önceki ya da sonraki kanal |
| Sol | Kanal listesi |
| Sağ | TV rehberi |
| OK | Kontrolleri göster |
| OK'yi basılı tut ya da 0'a bas | Son kanala dön |
| Numaralar | O kanal numarasına git |
| Kırmızı, yeşil, sarı, mavi | Başta hiçbir şey. İşlevi sen seçersin |
## Film oynatılırken
| Tuş | Ne olur |
| Sol / Sağ | Geri ya da ileri atla |
| OK | Duraklat ve devam et |
| Yukarı / Aşağı | Kontrolleri göster |
| 0 - 9 | %0 ile %90 arasına atla |
Yukarı ve Aşağı sana ters mi geliyor? [[Ayarlar > Canlı TV ve rehber > Kumanda]] altında değiştir.
## Tuşlara kendi işlevini ver
Renkli tuşlar, basılı tutulan OK, canlı TV oynatıcısında basılı tutulan oklar ve Bilgi, Rehber, Menü gibi tuşlar istediğini yapabilir.
1. [[Ayarlar > Genel > Kumanda]] bölümünü aç.
2. Bir tuş seç, sonra [[Bas]] ya da [[Basılı tut]], sonra işlevi. Örneğin *Son kanal*, *Gizli mod açık/kapalı* ya da *Teknik bilgiler (açık kalır)*.
3. Tuşun yok mu? [[Tuş ekle]] seç ve tuşa bas. Hiçbir şey olmazsa cihaz o tuşu kendine saklıyordur.
Renkli tuşları [telefonunda](phone-setup) da *Kurulum*, *Renkli tuşlar* altında atayabilirsin. Belirli bir kanalı ya da kategoriyi yalnızca orada seçebilirsin.
Kumandanda basılı tutmak işe yaramıyor mu? Tuşa hızlıca iki kez bas. Bu, basılı tutmak sayılır.
! Bir şey artık çalışmıyor mu? Oynatıcıda **Geri** tuşunu 5 saniye basılı tut. Renkli tuşlar dışındaki tüm tuşlar normale döner.
Hiçbir tuş kayıt yapmaz. Kaydetmek için [oynatıcıdaki kayıt düğmesini](rewind-record) kullan.

=== favorites | watch | favori,favoriler,kalp,kanal listesi,kendi listem,sırala,sıra,taşı
# Favorilerini kaydet ve kendi kanal listelerini oluştur
Bir kanalda OK'yi basılı tut. Her şey orada başlar.
## Bir kanalı favorilere ekle
1. **Canlı TV**'de kanala git.
2. **OK**'yi basılı tut.
3. [[Favorilere ekle]] seç.
Bir film ya da dizi için, onu aç ve sayfasında [[Favorilere ekle]] seç.
{img:hold-ok-menu|Bir kanalda OK basılı tutulduktan sonra menü}
## Favorilerini sırala
Bir favorinin üzerinde **OK**'yi basılı tut ve [[Yukarı taşı]] ya da [[Aşağı taşı]] seç. Uzaktan kumandanın yukarı ve aşağı tuşları bu sırayı izler.
## Kendi listeni oluştur
1. Bir kanalda **OK**'yi basılı tut ve [[Yeni kanal listesi …]] seç.
2. Listeye bir ad ver, örneğin *Çocuklar* ya da *Haberler*.
3. Diğer kanallarda **OK**'yi yeniden basılı tut ve onları listeye ekle.
## Favoriler mi, Listem mi?
**Favoriler** (kalp), kanallar dahil beğendiklerindir. **Listem** (yer imi), sonra izlemek istediğin filmler ve diziler içindir.

=== tv-guide | watch | epg,rehber,program,çizelge,ne var,hatırlatma,yakalama,arşiv,otomatik hatırlatma,bana hatırlat,sonra kaydet,etkinlik,öde ve izle,ppv
# TV rehberini aç ve kullan
Şimdi ve sonra ne yayınlandığına bak, hatırlatma kur ve geçmiş programları izle.
## Rehberi aç
Bir kanal oynarken **Sağ**'a bas.
Menüde görünmüyor mu? Başta gizlidir. [[Ayarlar > Menü]] altında göster.
{img:tv-guide|TV rehberi}
## Rehberde
- **Sol / Sağ:** önceki ve sonraki programlar
- **Yukarı / Aşağı:** kanallar
- **Yayınlanan bir programda OK:** izle
- **Gelecek bir programda OK:** hatırlatma kur
- **Sonraki bir programda OK'u basılı tut:** [kaydet](rewind-record) ya da her seferinde hatırlat
- **Geçmiş bir programda OK:** kanalda varsa arşivden izle
## Otomatik hatırlatmalar
Uygulama sana bir programı, takımı ya da ligi kendiliğinden hatırlatabilir.
1. TV rehberinde bir programda **OK** tuşunu basılı tut ve [[Otomatik hatırlat …]] seç.
2. Ya da [[Ayarlar > Canlı TV ve rehber > Hatırlatmalar]] altına isimler gir.
Uygulama yalnızca açıkken ve yalnızca yüklü TV rehberinde arar.
## Rehberi olmayan etkinlik kanalları
Bazı kanalların adında maç ve saat yazar. [[Ayarlar > Canlı TV ve rehber > Kanallar]] altında [[Kanal adlarından etkinlik saatleri]] ayarını aç. Etkinlik bir program gibi görünür ve canlı TV'ye *Saate göre etkinlikler* kategorisi gelir.
! Hangi kanalların arşivi olduğunu ve kaç gün geriye gittiğini sağlayıcın belirler.
Rehber boş ya da yanlış mı? [Rehber boş ya da yanlış](guide-empty) sayfasına git.

=== rewind-record | watch | kayıt,kaydetme,duraklatma,geri sarma,timeshift,arabellek,usb,kırmızı tuş,kayıt planla,zamanlayıcı,geri sarma süresi,saat,fat32,4 gb,nas,webdav,kayıt kesildi
# Canlı TV'yi duraklat, geri sar ve kaydet
Canlı TV'yi durdur, geri dön ya da bir programı sonra izlemek için sakla.
## Duraklat ve geri sar
1. [[Ayarlar > Canlı TV ve rehber > Geri sarma ve kayıt]] bölümünü aç.
2. [[Canlı TV'yi geri sar]] ayarını aç. [[Geri sarma süresi]] altında 30 dakika ile 4 saat arası seç ya da *Arabellek boyutuna göre* kalsın ve bir [[Arabellek boyutu]] seç. 512 MB, HD'de yaklaşık 10 ila 20 dakikaya yeter.
3. Artık canlı bir kanalı duraklatabilir ve geri sarma tuşlarıyla geri dönebilirsin.
4. [[Canlıya dön]] seni şimdiye geri getirir.
5. Uzağa atlamak için kontrolleri göster ve **Yukarı** ile çubuğa çık. Sol ya da Sağ tuşunu basılı tut ve OK'a bas. Telefonda çubuğa dokun ya da sürükle.
Bir saat yaklaşık 2 ila 7 GB ister. Yer azalırsa daha az geri gidebilirsin. USB bellek ya da SD kart varsa [[Arabelleğin konumu]] altında seç.
! Bu, normal canlı yayınlarda çalışır, HLS yayınlarında çalışmaz. Kanal değiştirince, oynatıcıyı kapatınca ya da uygulamadan 5 dakika ayrılınca arabellek silinir. Kayıtlar devam eder.
## Kaydet
1. Bir kanal oynarken **OK** tuşuna bas ve yuvarlak [[Kaydet]] düğmesini seç. Kumandanın kırmızı tuşu kayıt yapmaz.
2. Program, TV rehberindeki bitişine kadar kaydedilir.
3. [[Canlı TV > Kayıtlar]] altında bul.
Aynı ayarlarda [[Kayıtların konumu]] altından bir USB bellek seç.
! Bir kanalı kaydederken başka bir kanal izlemek için sağlayıcında ikinci bir bağlantı gerekir. Uygulama klasöründeki kayıtlar, uygulamayı kaldırınca silinir.
## Kayıt planla
1. TV rehberinde sonraki bir programda **OK** tuşunu basılı tut ve [[Kaydet]] seç.
2. İstersen programdan önce ve sonra dakika ekle.
3. Planlanan tüm kayıtlar [[Ayarlar > Canlı TV ve rehber > Geri sarma ve kayıt]] altındadır.
Cihazı açık ve uygulamayı açık bırak. Bir cihazın beklemede ya da uygulama kapalıyken de kayıt yapıp yapmadığını test etmedik. Henüz bütün bir diziyi planlayamazsın.
## Kayıtları kopyala
Aynı sayfada biten kayıtları Google Drive'a ya da [evdeki bir ağ klasörüne](own-servers) kopyalayabilirsin. Cihazdaki kayıt kalır. Google Drive'a kopyalarken bir bildirim görünür. Android 15 bir kopyanın ne kadar sürebileceğini sınırlar.
## Kayıt duruyor ya da başlamıyor
| Mesaj | Ne yapmalı |
| Depolama neredeyse dolu | Yer aç ya da başka bir yer seç |
| Dosya 4 GB sınırına ulaştı (FAT32) | Bellek ya da kart FAT32 ile biçimlendirilmiş. Dahili depolamayı ya da başka biçimli bir bellek kullan |
| Kayıt yapılamıyor: kayıt konumunda 300 MB’tan az boş alan var | Eski kayıtları sil ya da başka bir bellek kullan |
| tam kaydedilmedi (uygulama veya cihaz kapandı mı?) | Kayıt sırasında cihazı açık bırak |

=== audio-subtitles | watch | dil,ses kanalı,dublaj,orijinal,altyazı,cc,yazı boyutu,stil,birkaç dil,orijinal dil,gecikme,senkron değil
# Dili ve altyazıları değiştir
Yalnızca bu film için ya da her şey için varsayılan olarak.
## İzlerken
1. Kontrolleri göster: filmde **Yukarı** ya da **Aşağı**'ya, canlı TV'de **OK**'ye bas.
2. [[Ses ve altyazı]] seçeneğini aç.
3. Ses kanalını ve altyazıları seç. Uygulama bu başlık için seçimini hatırlar.
{img:audio-subtitles|Oynatıcıda ses ve altyazı}
## Varsayılanını belirle
[[Ayarlar > Ses ve altyazı]] bölümünü aç. Tercih ettiğin ses parçasını, ikinci seçeneği ve altyazı dilini seç. Altyazıların boyutu, rengi ve arka planı da oradadır.
Orijinalini mi seversin? [[Önce orijinal dil]] ayarını aç. Sağlayıcında varsa filmler orijinal dilinde başlar.
## Birkaç dilde bir başlık
Sayfasında [[Oynat]] sana en uygun dili başlatır. [[Dil]] ile başka bir dil seçersin. Bir dizide bu listede **OK** tuşunu basılı tutarak oynatmadan dil seç. *Otomatik* seçimi geri alır.
## Ses ya da altyazı erken veya geç geliyor
Oynatıcıda [[Ayarlar]] bölümünü aç ve [[Ses gecikmesi]] ya da [[Altyazı gecikmesi]] ayarını değiştir. Canlı kanallarda uygulama, saati yanlış altyazıları kendiliğinden düzeltir.
## Dilin yok mu?
Yayın yalnızca sağlayıcının eklediklerini sunar. Altyazı yoksa [internette altyazı ara](find-subtitles).

=== find-subtitles | watch | subdl,opensubtitles,altyazı arama,anahtarsız,altyazı indir,günlük sınır,arama sözcüğünü değiştir,yanlış bölüm,anahtarı sil
# İnternetten altyazı bul
Oynatıcı internette altyazı arayabilir. Bir kez ücretsiz bir anahtar gerekir.
## Bir kez ayarla
1. **subdl.com** adresinde ücretsiz bir hesap aç ve hesap sayfandaki **API anahtarını** kopyala.
2. Televizyonda [[Ayarlar > API anahtarları > Altyazı]] bölümünü aç ve anahtarı *SubDL* altına gir. Anahtar uzundur, bu yüzden [telefonunu kullan](phone-setup).
3. [[Kaydet ve kontrol et]] tuşuna bas. Yeşil bir *Anahtar geçerli* yazısı çalıştığını gösterir.
## Ara
1. Film oynarken [[Ses ve altyazı]] bölümünü aç.
2. [[Altyazıları çevrimiçi ara]] seç.
3. Bir sonuç seç. Uygulama bir dahaki sefere onu kendiliğinden yükler.
Yanlış sonuçlar mı? Listenin üstündeki arama sözcüğünü değiştir, örneğin başka bir ad ya da *S02E05* yaz. [Telefondaki kumandada](phone-setup) da arayabilirsin.
## Çalışmıyorsa
| Mesaj | Ne yapmalı |
| Altyazı araması için anahtar yok | Yukarıda anlatıldığı gibi bir anahtar gir |
| Günlük sınıra ulaşıldı | Yarını bekle ya da SubDL'i kullan |
| Sonuç yok | Servisin bu başlık ya da dil için altyazısı yok |
OpenSubtitles de çalışır, ama ücretsiz erişimi çok sınırlıdır.

=== sports-hub | watch | spor,futbol,maçlar,skor,sonuçlar,canlı,puan durumu,lig,takım,gol bildirimi,başlama,eleme turu,konferans,filtre,sonuçları gizle,spoiler
# Sports Hub: maçlar, skorlar ve kanalların
Şu anda hangi maçın hangi kanalında olduğunu gör ve tek tuşla aç.
! Skorlar ve fikstürler herkese açık verilerden, çoğunlukla ESPN'den gelir. Gecikebilir ya da eksik olabilir. Hangi maçları izleyebileceğin listene bağlıdır.
## Kur
1. [[Ayarlar > Sports Hub > Spor dalları]] altında izlemediğin her sporu kapat. [[Turnuvalar]] ligler ve kupalar için aynısını yapar. Küçüklerin çoğu başta kapalıdır, örneğin boks, dart, ragbi ve MotoGP.
2. Sports Hub'ı aç ve takımlarını ve liglerini favorilere ekle.
3. [[Sports Hub’ı özelleştir]] seç. [[Hazır düzenler]] altında her şeyi tek adımda ayarlarsın, örneğin [[Önce canlı]] ya da [[Takımlarım]].
Önceki görünümü daha mı çok seviyordun? [[Ayarlar > Sports Hub > Sports Hub görünümü]] altında [[Klasik]] seç.
## Maç izle
- **Maçta OK:** olaylar, istatistikler ve puan durumuyla sayfasını açar. [[Canlı izle]] kanalı başlatır.
- **Birkaç kanal:** kendi dillerindeki kanallar önce gelir. Uygulama ses dillerini ve uygulama dilini kullanır.
- **Yanlış kanal mı, hiç kanal yok mu?** Maçı aç ve [[Kanal ata]] seç.
- **Aynı anda birkaç maç:** *Canlı* sekmesinde [[Konferans]] seç. Her maç sağlayıcında kendi bağlantısını ister.
- **İzlerken diğer maçlar:** canlı TV oynatıcısının menüsünde *Devam eden maçlar* bölümünü aç. OK o maça geçer.
## Yalnızca izleyebildiklerini göster
Bölümün üstündeki filtre düğmesini aç.
- [[Kanallarımda]] yalnızca kanallarından birinin gösterdiği maçları gösterir.
- [[Dillerimde]] yalnızca kendi dillerindeki bir kanalda olan maçları gösterir.
- [[Bu filtreyi kaydet]] seçimini bir adla saklar. Tek basışla geri gelir. Yeniden adlandırmak ya da silmek için üzerinde **OK** tuşunu basılı tut.
Liste boş mu? [[Filtreleri sıfırla]] seç. Uygulama dili sağlayıcının adlarından okur, bu yüzden eksik ya da yanlış olabilir.
## Takım bul ya da ileriye bak
- **Arama:** üstteki büyüteç takımları, turnuvaları, maçları ve spor programlarını bulur.
- **Tüm hafta:** *Fikstür* sekmesinde [[Gün]] ayarını [[Hafta]] yap.
- **Kupa maçları:** bir kupanın ya da turnuvanın sayfasında, o tur başlar başlamaz [[Eleme turları]] sekmesi olur.
- **Çekişmeli maçlar:** genel bakıştaki [[Şimdi heyecanlı]] bitmesine az kalan çekişmeli maçları gösterir, şimdilik yalnızca NBA, NHL ve üniversite Amerikan futbolu.
## Hatırlatmalar ve gol bildirimleri
1. [[Ayarlar > Sports Hub]] altında [[Canlı sonuçlar]] ayarını aç. Bu olmadan bildirim gelmez.
2. [[Uyarılar]] altında neyi bilmek istediğini seç. [[Hatırlat]] ne kadar önce olacağını belirler: başlamadan 5, 10, 15 ya da 30 dakika önce.
3. Turnuva açık olmalı. Favori takımın kendi ligi her zaman sayılır.
İşaretlediğin maçlar ve programlar uygulama kapalıyken de hatırlatılır. Cihaz açık olmalı ve uygulamanın bildirim iznine ihtiyacı var.
Bildirim ekranındaki golden önce mi geliyor? Aynı sayfada [[Gecikme]] değerini artır.
## Sonucu önceden görme
[[Ayarlar > Sports Hub > Sports Hub sekmeleri]] altında [[Sonuçları gizle]] ayarını aç. Biten maçın sayfası ve telefondaki kumanda için de geçerlidir. [[Sonucu göster]] tek bir maçı gösterir. Haber başlıkları yine de sonuçları verebilir.
## Bir şey eksikse
? Sorun ne?
= Maç ya da skor yok
1. [[Ayarlar > Sports Hub]] altında [[Canlı sonuçlar]] açık mı?
2. Turnuva [[Turnuvalar]] altında açık mı?
3. Bazı küçük turnuvalarda canlı dakika yoktur ve yavaş yüklenirler.
= Maç için kanal yok
Uygulama maçı TV rehberinle ve kanal adlarıyla karşılaştırır. [TV rehberin boş mu](guide-empty)? O zaman daha az bulur. [[Kanal ata]] her zaman kullanılabilir.
= “Şimdi heyecanlı” yok
Yalnızca çekişmeli bir maç sürerken görünür, [[Sonuçları gizle]] açıkken hiç görünmez.

=== live-tv | watch | canlı tv,kanal listesi,kanal ara,yeni kanallar,kalite,hd,4k,logo,resim içinde resim,çoklu görünüm,son izlenenler,oynatıcı düğmeleri,gizli mod,siyah ekran
# Canlı TV'den daha fazlasını al
Kanalları daha hızlı bul ve oynatıcıyı istediğin gibi düzenle.
## Kanal bul
- **Listede ara:** kanal listesinin üstünde [[Kanal ara]] seç. Birkaç sözcük de olur, örneğin *4K UK*. [[Kapat]] tüm listeyi yeniden gösterir.
- **Yalnızca kategoriler ya da yalnızca arşivliler:** yazı alanının üstündeki [[Yalnızca kategoriler]] ve [[Yalnızca arşivli]] seçeneklerini kullan.
- **Yeni kanallar:** [[Yeni]] kategorisi sağlayıcının son 7 günde eklediklerini gösterir. Yalnızca yeni bir şey varsa görünür.
## Bir kanalın kaliteleri
[[Kanal kalitelerini birleştir]] bir kanalın HD, FHD ve 4K sürümlerini tek satırda toplar. Başka kalite seçmek için kanalda **OK** tuşunu basılı tut. [[Tüm kategorilerdeki kaliteler]] ile menü diğer kategorilerdekileri de gösterir. İkisi de [[Ayarlar > Canlı TV ve rehber > Kanallar]] altındadır.
## Logolar ve türler
Aynı sayfada:
- [[Kanal logoları ekle]] eksik logoları tamamlar. Tek bir kanal için üzerinde **OK** tuşunu basılı tut ve [[Kendi logo]] seç.
- [[Açık kanal verilerini kullan]] daha çok kanalı türlere ayırır ve daha çok yetişkin kanalını tanır.
İkisi de başta kapalıdır ve özgür iptv-org projesinden listeler yükler.
## Oynatıcıyı düzenle
- **Düğmeler:** oynatıcıda [[Ayarlar]] bölümünü aç ve [[Düğmeleri düzenle]] seç. OK bir düğmeyi alır, Sol ve Sağ onu taşır, Yukarı gizler.
- **Konum:** [[Ayarlar > Canlı TV ve rehber > Kumanda]] altındaki [[Düğmelerin konumu]] düğmeleri sola, ortaya ya da sağa alır.
- **Son izlenenler:** satırı aynı sayfada [[“Son izlenenler” göster]] ile gizle.
- **Kanallar arasında siyah ekran mı?** [[Ayarlar > Oynatıcı > Kaynak ve kalite]] altında [[Kanal değiştirirken son görüntü kalsın]] açık kalsın.
## Aynı anda başka bir şey izle
- **Diğer uygulamaların üstünde küçük pencere:** oynatıcıda [[Ayarlar]] bölümünü aç ve [[Android resim içinde resim]] seç. Ya da [[Ayarlar > Oynatıcı > Kaynak ve kalite]] altında [[Home tuşuna basınca resim içinde resim]] ayarını aç. Her cihazda yoktur.
- **Birkaç kanal:** canlı TV'de [[Çoklu görünüm]] seç. Her kanal kendi bağlantısını ister.
## İz bırakma
[[Gizli mod]] oynatıcının menüsünde ve [[Ayarlar > Depolama > Geçmiş]] altındadır. Açıkken uygulama izlediğin ya da aradığın hiçbir şeyi hatırlamaz. Uygulamayı kapatınca sona erer.

=== movies-series | watch | filmler,diziler,bölümler,fragman,indirme,sonraki bölüm,izlemeye devam et,sezonlar,discover,çevrimdışı,spoiler
# Filmler ve diziler: bölümler, fragmanlar ve indirmeler
Uzun bir akşam için küçük ayarlar.
## Diziler
- **Sonraki bölüm:** kendiliğinden başlar. Tuşa basılmadan geçen üç bölümden sonra uygulama [[Hâlâ izliyor musun?]] diye sorar. Bunu [[Ayarlar > Oynatıcı > Giriş ve sonraki bölüm]] altında [[Üç bölümden sonra sor]] ile kapat.
- **Bölümler arasında bekleme yok:** aynı sayfadaki [[Sonraki bölümü önceden yükle]] başta açıktır. Stalker portallarında çalışmaz.
- **Düzen:** [[Ayarlar > Görünüm > Dizi sayfası]] altında [[İki sütun]], [[Klasik]] ya da *TIVIM8* seç.
- **Sonucu önceden görme:** dizinin sayfasındaki [[Bölüm resimlerini gizle]] resimleri örter.
## İzlemeye devam et
Bir başlığı satırdan çıkarmak için üzerinde **OK** tuşunu basılı tut. [[Geri al]] onu birkaç saniye içinde geri getirir.
## Fragmanlar
Yeni kurulumlarda hiçbir fragman kendiliğinden başlamaz. Bunu [[Ayarlar > Genel > Fragman]] altında aç. Ana ekranda bir başlıkta **OK** tuşunu basılı tutup [[Fragman]] da seçebilirsin. TMDB anahtarı olmadan fragmanlar yalnızca Xtream sağlayıcın gönderirse vardır.
## İndirmeler
1. Filmi ya da diziyi aç ve [[İndir]] seç.
2. Onu menüde [[İndirmeler]] altında bulursun. İnternetsiz oynar.
3. [[Ayarlar > İndirmeler]] altında yeri, yalnızca Wi-Fi'yi ve 14, 30 ya da 90 gün sonra [[Otomatik sil]] seçersin.
Her profilin kendi indirmeleri vardır. Korumalı yayınlar indirilemez. Yalnızca iznin olanı indir.
## Yeni bir şey bul
- **Discover** listenden başlıklar önerir. [[Beğen]] ve [[Beğenme]] ile zevkini öğrenir. Bir [TMDB anahtarına](posters-ratings) ihtiyacın var.
- **Gezinirken ayrıntılar:** televizyonda ızgara, afişlerin üstünde seçili başlığın yılını, türünü, puanını ve açıklamasını gösterir.

=== posters-ratings | setup | tmdb,omdb,mdblist,api anahtarı,afiş yok,kapak,imdb,puan,fragman,açıklama,anahtarı sil,anahtarı kaldır,trakt,letterboxd
# Afiş, açıklama ve puan al
Resimler eksik mi? İki ücretsiz anahtar bunu düzeltir.
## Buna ihtiyacın var mı?
Xtream girişiyle uygulama çoğu zaman resim ve açıklamaları sağlayıcından alır. Düz bir M3U adresiyle genellikle hiçbiri olmaz. O zaman bir TMDB anahtarı yardımcı olur.
## TMDB: afişler, oyuncular, fragmanlar
1. [themoviedb.org](https://www.themoviedb.org/signup) adresinde ücretsiz bir hesap aç ve giriş yap.
2. Profil resmini aç, sonra **Settings > API** yolunu seç ve kişisel kullanım için bir anahtar iste.
3. 32 karakterli **API Key**'i kopyala. Uzun olan *Read Access Token* değil.
4. Televizyonda [[Ayarlar > API anahtarları]] bölümünü aç, *TMDB* altına gir ve [[Kaydet ve kontrol et]] tuşuna bas.
5. Uygulamayı bir kez yeniden başlat.
## OMDb: IMDb ve Rotten Tomatoes puanları
1. [omdbapi.com](https://www.omdbapi.com/apikey.aspx) adresinde **ÜCRETSİZ** bir anahtar iste.
2. E-postadaki **etkinleştirme bağlantısına** tıkla. Bu olmadan anahtar çalışmaz.
3. *OMDb* altına [[Ayarlar > API anahtarları]] bölümünden gir.
## Anahtarı değiştir ya da sil
Anahtarlar düz yazı olarak görünür, böylece kontrol edebilirsin. Anahtarın arkasındaki kırmızı **X** onu siler.
! Kumandayla anahtar yazmak keyifli değildir. [Sayfayı telefonunda aç](phone-setup) ve yapıştır. Anahtarlar cihazında kalır.

=== categories-languages | setup | gizle,kategoriler,dil,filtre,gruplar,çok fazla kanal,yabancı,türler,toparlama,temizleme,önek,sıralama,en yeniler önce,çocuk,anime,akıllı kategoriler,urduca,bengalce,portekizce
# İhtiyacın olmayan kategorileri ve dilleri gizle
Binlerce yabancı kanal mı var? Yalnızca kendininkileri tut.
## Yalnızca dillerini yükle
1. [[Ayarlar > Türler ve kategoriler > İçerik dilleri]] bölümünü aç.
2. İhtiyacın olmayan dilleri kapat ya da [[Yalnızca benim dilim]] seç.
3. Liste yeniden yüklenir. Artık daha küçük ve daha hızlıdır.
Uygulama dili kategori adlarından okur, örneğin *TR |*. Tanımadığı adlar görünür kalır.
## Hepsini bir seferde toparla
1. [[Ayarlar > Playlistler]] bölümünü aç ve [[Oynatma listesini düzenle]] seç.
2. Soruları geç: canlı TV için ülkeler, yalnızca ayırıcı satırlardan oluşan kategoriler, okunur adlar, tekrarlanan kanallar, logolar.
3. [[Uygula]] seçmeden hiçbir şey değişmez. [[Düzenlemeyi geri al]] her şeyi geri getirir.
## Tek tek kategorileri gizle
[[Ayarlar > Türler ve kategoriler > Kategorileri göster ve gizle]] bölümünü aç. *Spor* gibi bir ad ara ve tüm sonuçları birlikte kapat ya da aç. Hemen çalışır.
Çok kategori varsa [telefonunda](phone-setup) *Kurulum* altında daha hızlıdır.
{img:hide-categories|Kategorileri göster ve gizle}
## Türe göre sırala
[[Otomatik türler]] filmleri ve dizileri Drama, Komedi, Anime gibi türlere ayırır. Bir [TMDB anahtarı](posters-ratings) ister ve ilk seferde birkaç dakika sürer.
## Akıllı kategoriler, anime ve çocuk
[[Ayarlar > Türler ve kategoriler > Akıllı kategoriler]] altında soygunlar ya da zaman yolculuğu gibi koleksiyonlar bulursun. [[Anime bölümü]] ve [[Çocuk bölümü]] menüye kendi girişini ekler. Hepsi bir TMDB anahtarı ister ve uygulama bir şey yüklemeden önce sorar.
## Daha kısa adlar
[[Ayarlar > Türler ve kategoriler > Başlıkları temizle]], adların önündeki *DE |* ya da *NF -* gibi etiketleri gizler. Kendi etiketlerini ekleyebilirsin.
## Başlıkları sırala
- **Tek kategori:** afişlerin üstündeki [[Bu kategori]] düğmesini kullan. [[Her yerdeki gibi]] bunu geri alır.
- **Tüm kategoriler:** üst kısımdaki hızlı ayarları aç ve [[Başlık sıralaması]] kullan. [[Kategori sırası]] kategori adlarını sıralar.

=== design-menu | setup | renk,tema,yazı boyutu,yazı tipi,daha büyük,kenar çubuğu,menü,sıra,ana ekran,kesik,taşma,uygulama simgesi,logo,hazır tasarımlar,kart stili,dizi sayfası,ayarları sıfırla
# Görünümü, yazı boyutunu ve menüyü değiştir
Daha büyük, daha sakin ya da tamamen kendine göre yap.
| Yapmak istediğin | Git |
| Her şeyi büyütmek ya da küçültmek | [[Ayarlar > Tasarım ve renk > Ekran boyutu]] |
| Renkleri değiştirmek | [[Ayarlar > Tasarım ve renk > Renk teması]] |
| Daha sakin bir stil seçmek | [[Ayarlar > Tasarım ve renk > Stil]] |
| Tüm görünümü tek adımda değiştir | [[Ayarlar > Tasarım ve renk > Hazır temalar]] |
| Başka bir uygulama simgesi seç | [[Ayarlar > Tasarım ve renk > Uygulama simgesi]] |
| Dizi sayfasının düzenini değiştir | [[Ayarlar > Görünüm > Dizi sayfası]] |
| Renkli kanal kartları | [[Ayarlar > Canlı TV ve rehber > Kanallar > Kart stili]] |
| Kenarda kesilen bir resmi düzeltmek | [[Ayarlar > Tasarım ve renk > Ekran kenarını ayarla]] |
| Menü öğelerini sıralamak ya da gizlemek | [[Ayarlar > Menü]] |
| Ana ekrandaki satırları seçmek | [[Ayarlar > Ana sayfayı özelleştir]] |
| Menüyü sağa ya da üste taşımak | [[Ayarlar > Menü > Konum]] |
{img:design|Tasarım ve renk}
Hazır tasarımlar: 8 tam tasarım renkleri, yazı tipini ve stili değiştirir, 15 tanesi yalnızca renkleri. Bazı cihazlar yeni simgeyi ancak yeniden başlatınca gösterir.
## Bir şey mi ters gitti?
Her ayar sayfasının altında [[Bu sayfayı sıfırla]] vardır. O sayfanın tüm ayarlarını sıfırlar, başka hiçbir şeyi değil. [[Ayarlar > Hepsini sıfırla]] bunu tüm sayfalar için yapar. Listelerin, favorilerin ve geçmişin kalır.

=== profiles-parental | setup | çocuklar,pin,yetişkin,18,profil,kim izliyor,kilit,çocuk profili,ebeveyn denetimi,profil resmi,pin unutuldu,yaş sınırı,ana profil
# Profiller ve ebeveyn denetimi
Herkes için ayrı favoriler ve yetişkin içerikleri için bir PIN.
## Profil ekle
1. [[Ayarlar > Profiller]] bölümünü aç ve [[Profil ekle]] seç.
2. Uygulama her seferinde sorsun istiyorsan [[Başlangıçta sor: Kim izliyor?]] ayarını aç.
3. [[Resim seç]] ile profile bir resim verirsin.
Her profilin kendi geçmişi, favorileri, indirmeleri ve ebeveyn denetimi vardır. Trakt da her profil için ayrı bağlanır. Liste herkes için aynıdır. Bir profili silmek tüm verilerini siler.
## Çocuk profili ekle
Çocuk profili yalnızca seçtiğin yaşa kadar olan filmleri ve dizileri ve senin seçtiğin kanalları gösterir. Menü ve ayar yoktur.
1. Bir [TMDB anahtarı](posters-ratings) gir. Anahtar olmadan uygulama yaş sınırlarını bilmez.
2. [[Ayarlar > Profiller]] bölümünü aç ve [[Çocuk profili ekle]] seç. En yüksek yaşı seç.
3. Ana profilin PIN'i yoksa bir PIN belirle. **Bir yere yaz.**
4. [[Yaş sınırlarına izin ver]], sonra [[Çocuklar için kanal seç]] seç.
Çıkmak için [[Çocuk profilinden çık]] seç ve ana profilin PIN'ini gir. Bu, yeniden başlatmadan sonra da geçerlidir.
! PIN'i mi unuttun? Tek çıkış yolu, cihaz ayarlarında uygulama verilerini silmek ve sonra bir [yedeği](backup-transfer) geri yüklemektir. Bu yüzden önce bir yedek al. Çocuk profili yalnızca bu uygulamayı kilitler, televizyonu değil.
## Yetişkin içeriklerini gizle
1. [[Ayarlar > Ebeveyn kontrolü]] bölümünü aç.
2. [[Yetişkin içeriklerini gizle]] seçeneğini aç.
3. Kimsenin bunu tekrar kapatamaması için [[PIN belirle]] seç.
! Filtre, adlarda *XXX*, *Adult* ya da *18+* gibi kelimeleri arar. Her şeyi yakalayamaz. Çocuklar uygulamayı kullanmadan önce kendin kontrol et.
## Diğer profilleri kilitle
Kendi profiline [[PIN ekle]] ile bir PIN ver. Artık yalnızca o PIN ile açılır. Uygulama her açılışta sorsun mu? [[Başlangıçta her zaman PIN sor]] ayarını aç.

=== boomer-mode | setup | basit,kolay,ebeveynler,büyükanne,yaşlılar,büyük kutucuklar,çıkmak,takılmak,basit mod,boomer mode,yaşlılar için,pin unutuldu
# Basit mod: anne babalar ve büyükler için çok kolay
Büyük kutular, menü yok, arama yok. Sen kurarsın, onlar yalnızca seçer. Önceki sürümlerde adı *Boomer Mode* idi.
## Kurmak
1. [[Ayarlar > Basit mod]] bölümünü aç.
2. Kanalları seçmek için [[Kanal seç]] ile kanalları seç. Seçim yoksa favorilerin gösterilir.
3. Film ve dizileri ve kutucukların boyutunu seç.
4. [[Basit modu başlat]] ile başlat.
{img:boomer-mode|Basit mod}
## Nasıl çıkılır
En alttaki [[Basit moddan çık]] seçeneğini seç ya da **Geri tuşunu 10 saniye** basılı tut. [[Çıkarken PIN]] açıksa PIN'ini gir. Telefonda üstteki başlığa uzun dokun.

=== autostart | setup | televizyonla başlat,açılış,otomatik aç,izin,son kanal,başlangıç kanalı,diğer uygulamaların üzerinde göster,adb,ayar sayfası açılmıyor
# Televizyon açıldığında uygulamayı aç
İstersen doğrudan kanalına git.
## Televizyonla başlat
1. [[Ayarlar > Genel > Açılışta]] bölümünü aç ve [[Cihaz açıldığında başlat]] ayarını etkinleştir.
2. Bir izin eksikse [[Ayarı aç]] seç ve IPVIO Stream için *Diğer uygulamaların üzerinde göster* iznini ver.
3. Hiçbir şey açılmıyor mu? [[Yönergeler]] seç. Uygulama yolu elle gösterir, bilgisayar için bir komutla (adb) birlikte.
4. Uygulamaya geri dön. İzni kendiliğinden denetler.
! Bazı cihazlar, örneğin bazı Fire TV modelleri, bunu hâlâ engeller. Uygulama bunu değiştiremez.
## Bir kanalla başlat
- **Son kanal:** [[Ayarlar > Genel]] altında *Başlangıçta son kanalı oynat* seçeneğini aç.
- **Hep aynı kanal:** kanalda **OK**'yi basılı tut ve [[Başlangıç kanalı olarak ayarla]] seç.

=== vpn | setup | vpn,wireguard,kill switch,conf,ip adresi,dns,yeniden bağlan,vpn bağlantısı kesildi,tünel
# Uygulamada VPN kullan
Trafiği kendi WireGuard dosyanla VPN sağlayıcın üzerinden gönder.
## Kur
1. VPN sağlayıcından bir **WireGuard dosyası** (.conf) indir. OpenVPN dosyaları çalışmaz.
2. [[Ayarlar > Genel > DNS & VPN]] bölümünü aç.
3. [[WireGuard dosyası seç]] seç ya da dosyayı telefonundan göndermek için [[Wi-Fi içe aktarmayı başlat]] seç.
4. [[VPN’e bağlan]] seç ve Android'in sorusunu onayla.
! Uygulama bir VPN hizmeti içermez. Her cihazda test etmedik.
## İki yararlı ayar
- [[Uygulama açılınca bağlan]]: uygulama her açılışta kendiliğinden bağlanır.
- [[Kill switch]]: VPN olmadan bu uygulama internet kullanmaz. Yalnızca bu uygulamayı kapsar, harici oynatıcıları, diğer uygulamaları ya da cihazı değil.
İkisi de başta kapalıdır. Birlikte en iyi sonucu verirler.
## Bir şey çalışmazsa
? Televizyon ne gösteriyor?
= “VPN bağlantısı kesildi”
Trafiğin artık VPN üzerinden gitmiyor. Çoğu zaman başka bir VPN uygulaması devralmıştır, çünkü Android aynı anda yalnızca birine izin verir. Onu kapat ve [[Yeniden bağlan]] seç.
= “VPN sunucusu yanıt vermiyor”
Uygulamanın şu anda interneti yok.
1. [[Yeniden bağlan]] seç.
2. Hâlâ olmuyor mu? Sunucu kapalı ya da dosya eski. VPN sağlayıcından başka bir sunucu için dosya indir.
= “VPN sunucusunun adı bulunamadı”
Televizyonun internetini kontrol et. Diğer uygulamalar çalışıyorsa VPN sağlayıcından yeni bir dosya indir.
= “VPN bağlı değil”
Kill switch uygulamanın internetini engelliyor. [[Yeniden bağlan]] seç ya da şu an gerekmiyorsa [[VPN olmadan devam et]] seç.
= “VPN bağlanamadı. Bkz. Ayarlar > Genel > DNS & VPN.”
Uygulama açılışta bağlanamadı. Sayfayı aç ve [[VPN’e bağlan]] seç. Android izni yeniden sorabilir.
= Uygulama, dosyanın tüm trafiği VPN üzerinden göndermediği konusunda uyarıyor
Dosya trafiğin yalnızca bir kısmını kapsıyor. Kill switch o zaman tam koruma sağlamaz. VPN sağlayıcından tüm trafik için bir dosya al.
= Kill switch açıkken video, liste ya da resim yok
VPN bağlı değil. Evdeki bir sunucudan gelen videolar da o zaman oynamaz. Uygulama kapalıyken yapılan kayıtlar ve güncellemeler de durur.

=== own-servers | setup | jellyfin,tvheadend,nas,webdav,ağ klasörü,smb,ev sunucusu,medya sunucusu,kendi sunucum
# Kendi sunucun: Jellyfin, Tvheadend, ağ klasörü
Yalnızca evde sunucu çalıştıranlar için, örneğin bir bilgisayarda ya da NAS'ta.
Her şeyi [[Ayarlar > Playlistler > Kendi sunucularım]] altında bulursun.
! Bu işlevler her sunucuyla test edilmedi. Bir şey çalışmazsa [bize haber ver](report-problem).
## Jellyfin: kendi filmlerin ve dizilerin
1. [[Jellyfin’i aç]] seç.
2. Adresi, örneğin *192.168.1.10:8096*, adını ve parolanı gir.
3. Bir film ya da bölüm seç. Sunucuda kaldığın yerden başlar.
Uygulama yalnızca okur: ilerlemen Jellyfin'e geri gönderilmez.
## Tvheadend: anten, kablo ya da uydudan TV
Tvheadend'in kanal listesini M3U listesi olarak ekle, örneğin *http://192.168.1.10:9981/playlist/channels*. TV rehberi kendiliğinden gelir. Ad ve parolayla giriş desteklenmez.
## Kayıtlar için ağ klasörü
1. [[Klasör ayarla]] seç.
2. WebDAV adresini, örneğin *http://192.168.1.10/webdav/recordings*, ve giriş bilgisini gir.
3. [[Kayıtları otomatik kopyala]] ile biten her kayıt kopyalanır, yalnızca Wi-Fi ya da LAN'da.
Windows paylaşımları (SMB) çalışmaz. *https* yerine *http* kullanırsan giriş bilgisi ve kayıt ağından şifresiz geçer.

=== backup-transfer | setup | yedek,geri yükleme,yeni televizyon,taşıma,ikinci cihaz,aktarma,dışa aktarma,yedek parolası,şifreli,listeleri geri yükle,parola unutuldu,usb bellek
# Her şeyi yeni bir televizyona taşı
Listelerini, favorilerini ve geçmişini yanında götür. Hesap gerekmez.
## Eski televizyonda
1. [[Ayarlar > Yedekleme > Telefon (Wi-Fi)]] bölümünü aç.
2. [[Wi-Fi ile aktarımı başlat]] seç ve QR kodunu telefonunla okut.
3. Listeleri de götürmek ister misin? Televizyonda [[Oynatma listelerini parolayla aç]] seç ve en az 8 karakterlik bir parola yaz.
4. Yedeği telefonuna indir.
## Yeni televizyonda
1. Uygulamayı kur. *Playlist ekle* ekranında [[Yedeği geri yükle]], sonra [[Telefondan veya bilgisayardan (Wi-Fi)]] seç.
2. Dosyayı telefonundan yükle. İçinde liste varsa parolayı televizyonda yaz. Uygulama yeniden başlar ve her şey oradadır.
Boş bir ana ekran da [[Yedeği geri yükle]] sunar, sonra onu [[Ayarlar > Yedekleme]] altında bulursun. USB bellek için oradaki [[Dosya]] sekmesini kullan.
{img:backup|Yedekleme sayfası}
! Parola olmadan kimse yedekteki listeleri açamaz. 1.7'den önceki sürümler onları böyle bir dosyadan geri yüklemez. Eski yedekler şifreli değildir ve parolalarını içerir. Kimseye gönderme.
## Yedekte olmayanlar
Ebeveyn denetiminin PIN'i, MDBList anahtarı, kayıtlar, indirmeler ve uygulama simgesi. Kendi TV rehberinin adresi yalnızca Google Drive'daki şifreli yedektedir.
Birkaç televizyonun her zaman senkron kalmasını mı istiyorsun? [Google Drive](google-drive) kullan.

=== google-drive | setup | senkronizasyon,bulut,google,birkaç televizyon,canlı senkron,parola,cihazlar,günlük yedek,otomatik yedek,listeleri senkronla,ayarları senkronla,senkronu geri al
# Google Drive ile birden çok televizyonu senkron tut
Favoriler ve geçmiş seninle odadan odaya gider.
## Bağlan
1. [[Ayarlar > Yedekleme > Google Drive]] bölümünü aç.
2. [[Google ile bağlan]] seç. Televizyon bir kod gösterir.
3. Telefonunda **google.com/device** adresini aç, kodu gir ve onayla.
4. *Live sync* ayarını etkinleştir.
5. Her televizyonda aynısını yap.
*Live sync* ve [[Her gün otomatik yedekle]] iki ayrı ayardır. Bir güncellemeden sonra günlük yedek durdu mu? Yeniden aç.
## Favoriler ve geçmişten fazlasını senkronla
[[Daha fazla alanı eşitle]] altında listeleri ve giriş bilgilerini, kendi listelerini, gizli kategorileri, sıralamayı, TV rehberini, profilleri ve ayarları da açabilirsin. Bunu her televizyonda yap.
- Diğer cihazlardaki değişiklikler sonraki açılışta geçerli olur. [[Şimdi yeniden başlat]] bunu hemen yapar.
- Bir şey ters mi gitti? [[Son uygulanan değişiklikleri geri al]] seç.
- Senkronizasyon listeleri ya da profilleri asla silmez.
## Listeler de mi?
Listeler ve API anahtarları yalnızca istersen kaydedilir. En az 8 karakterlik bir **senkronizasyon parolası** ile şifrelenirler. Tüm cihazlarda aynı parolayı kullan.
! Senkronizasyon parolasını unutursan Drive'daki listeler artık okunamaz. Biz bile okuyamayız.
Uygulama Drive'ında yalnızca kendi *IPVIO Stream Sync* klasörünü görür.

=== playlist-not-loading | fix | yükleniyor,başarısız,401,403,404,512,884,zaman aşımı,sunucu bulunamadı,xtream,stalker,kesildi,eksik,yüklemeden sonra başlıklar yok,429,458
# Liste yüklenmiyor
Televizyondaki mesaj zaten çok şey anlatıyor.
## Televizyon ne gösteriyor?
? Mesajını seç
= Erişim reddedildi (401 ya da 403) {401 403}
Sunucu girişini kabul etmiyor.
1. Kullanıcı adını ve parolayı harf harf kontrol et. Büyük harfler önemlidir.
2. Aboneliğinin hâlâ aktif olup olmadığını kontrol et.
3. Giriş başka bir uygulamada çalışıyor mu? O zaman [bize bildir](report-problem). Bazı sağlayıcılar belirli uygulamaları engeller.
Hâlâ reddediliyor mu? Bazı sağlayıcılar yalnızca belirli bir [kimliği](add-playlist) kabul eder. Stalker portalında *Boş alanlar: Boş gönder* dene.
= Bulunamadı (404) ya da sunucu bulunamadı {404 dns}
Adres yanlış ya da eski.
1. Yazım hataları, boşluklar ve *:8080* gibi eksik bir bağlantı noktası ara.
2. Sağlayıcından güncel adresi iste.
= 512 ya da bağlantı reddedildi {512 refused}
Sunucu seni reddediyor. Genellikle adres eski ya da engellenmiş. Sağlayıcından güncel adresi iste.
= Zaman aşımı, bağlantı yok ya da 5xx {timeout 5xx}
1. İnternetini kontrol etmek için başka bir uygulama aç, örneğin YouTube.
2. Modemi ve televizyonu yeniden başlat.
3. İnternet çalışıyorsa sorun sağlayıcıda. Bir saat sonra tekrar dene.
= Sağlayıcı bağlantıları sınırlıyor (429, 458, 509) {429 458 509}
1. Tüm cihazlarında IPVIO'yu ve diğer oynatıcıları durdur.
2. Bir dakika bekle ve listeyi yeniden yükle.
= Sertifika eşleşmiyor ya da güvenli bağlantı başarısız oldu {tls}
Sağlayıcından güncel adresi iste. Televizyondaki tarih ve saatin doğru olduğunu da kontrol et.
= Bu cihazın belleği için çok büyük {memory}
Daha az dil yükle. Uygulama bunu doğrudan *Dilleri seç* ile önerir. Daha fazlası için [Kategorileri ve dilleri gizle](categories-languages).
= Boş depolama alanı yetersiz {storage}
Televizyonda kullanmadığın uygulamaları sil ve tekrar dene.
= Portal kanal döndürmedi {portal empty}
MAC adresini sağlayıcınla kontrol et. Genellikle *00:1A:79* ile başlar.
= Liste eksik geldi
Sağlayıcı listenin yalnızca bir kısmını gönderdi.
1. Aynı girişi kullanan diğer cihazlarda uygulamayı kapat.
2. Birkaç dakika bekle ve listeyi yeniden yükle.
3. Hâlâ eksik mi? Listeyi sil ve yeniden ekle. Uygulama o zaman baştan başlar.
= Sonsuza kadar yükleniyor
Büyük listeler ilk seferde birkaç dakika sürebilir. Uzun süre bir şey olmuyorsa iptal et ve yalnızca kendi dillerini ve kategorilerini seç.
## Hâlâ bir şey yok mu?
Girişi başka bir cihazda dene. Orada da başarısız olursa yalnızca sağlayıcın yardımcı olabilir.

=== channel-not-playing | fix | kanal,siyah ekran,başlamıyor,bağlantı kesildi,yeniden deneniyor,maksimum bağlantı,401,403,458,çevrimdışı,görüntü donuyor,başka cihaz,drm,widevine,yeniden dene,başka kaynak,bozuk,kill switch
# Bir kanal ya da film oynamıyor
Önce tek bir kanal mı yoksa hepsi mi olduğunu anla.
## Ne oluyor?
? Tek kanal mı yoksa hepsi mi?
= Yalnızca bu kanal ya da film
Muhtemelen sağlayıcıda kesinti var.
1. Birkaç dakika bekle ve tekrar dene.
2. Kanalda **OK**'yi basılı tut ve varsa başka bir [[Kalite]] seç.
3. [[Ayarlar > Playlistler]] altında [[Yeniden yükle]] seç. Sağlayıcı adresi değiştirmiş olabilir.
= Tüm kanallar
1. İnterneti başka bir uygulamayla kontrol et.
2. Başka bir cihazda mı izliyorsun? Birçok abonelik yalnızca **bir bağlantıya** izin verir. Orada durdur ve bir dakika bekle.
3. Aboneliğinin süresinin dolup dolmadığını kontrol et: sağlayıcın gönderiyorsa [[Ayarlar > Playlistler]] tarihi gösterir.
4. VPN açık mı? Denemek için kapat ya da sağlayıcın istiyorsa aç. [Kill switch](vpn) açıkken VPN bağlanana kadar hiçbir şey oynamaz.
5. Her kanalda 403 hatası var ama liste yükleniyor mu? [En yeni sürümü kur](update-fails). Devam ederse sağlayıcının kabul ettiği bir [kimlik](add-playlist) gir.
= Filmler çalışıyor, canlı TV çalışmıyor
Çoğu zaman tüm bağlantılar kullanımdadır. [[Ayarlar > Oynatıcı > Ağ ve kare hızı]] altında [[Ana ekranda canlı önizleme]] seçeneğini kapat. Bu ikinci bir bağlantı kullanır.
= Ses var ama ekran siyah
Cihazın bu video biçimini desteklemiyor olabilir. Daha düşük bir [[Kalite]] dene. *Tunneled playback*'i açtıysan tekrar kapat.
= Sürekli "Connection lost, retrying" yazıyor
Akış kopuyor. [Görüntü takılıyor ya da duruyor](buffering) sayfasına git.
= “Bağlantıyı başka bir cihaz kullanıyor olabilir – yeniden deneniyor …” yazıyor
1. Aynı girişi kullanan diğer cihazları durdur.
2. Bekle. Uygulama daha uzun aralarla kendiliğinden yeniden dener.
= Görüntü donuyor, ses devam ediyor
Uygulama görüntüyü kendiliğinden yeniden başlatır. Sık oluyorsa daha düşük bir [[Kalite]] seç.
= Kanal korumalı (DRM)
ClearKey kullanan kanallar oynar. Widevine ve PlayReady oynamaz ve uygulama bunu değiştiremez.
= Kanalda uyarı işareti var ya da kanal kayboldu
Birkaç kez oynamadı. [[Ayarlar > Oynatıcı > Kaynak ve kalite > Bozuk kanalları yeniden dene]] ile uygulama bu kanalları haftada bir dener. Girişin tek bağlantıya izin veriyorsa ve birkaç cihaz kullanıyorsan kapalı bırak.
= İnternet hızlı ama görüntü yok ya da çok takılıyor
[[Ayarlar > Oynatıcı > Kaynak ve kalite > H.264 video için FFmpeg çözücü]] ayarını aç. Yalnızca bu çözücüye sahip cihazlarda çalışır.
## Televizyon hangi mesajı gösteriyor?
? Mesajını seç
= Erişim reddedildi (401 ya da 403) {401 403}
1. Aboneliğini kontrol et. Süresi dolmuş olabilir: sağlayıcın gönderiyorsa [[Ayarlar > Playlistler]] tarihi gösterir.
2. Kullanıcı adını ve parolayı kontrol et. Sağlayıcın yenilerini verdi mi? O zaman listede değiştir.
3. Test etmek için VPN'i kapat ya da sağlayıcın istiyorsa aç.
= Bu kanal ya da başlık erişimi reddediyor (403) {geo}
Girişin doğru. Bu genellikle yalnızca bazı ülkelerde ya da yalnızca yayıncının web sitesinde kullanılabilir. Başka bir kanal dene. Bu da başarısız olursa *Erişim reddedildi* bölümüne bak.
= Artık yok (404 ya da 410) {404 410}
Sağlayıcın kaldırdı ya da taşıdı. [[Ayarlar > Playlistler]] altında [[Yeniden yükle]] seç ve tekrar dene.
= Maksimum bağlantıya ulaşıldı (429, 458, 509) {429 458 509}
1. Tüm cihazlarında IPVIO'yu ve diğer oynatıcıları durdur.
2. Bir dakika bekle ve tekrar dene.
3. Sık oluyor mu? [[Ayarlar > Oynatıcı > Ağ ve kare hızı]] altında [[Ana ekranda canlı önizleme]] seçeneğini kapat. Bu ikinci bir bağlantı kullanır.
= Sunucu bağlantıyı reddediyor (512) {512}
Sunucu adresi genellikle eski ya da engellenmiştir. Sağlayıcından güncel adresi iste.
= Sağlayıcının bir sorunu var (500 ile 599 arası) {5xx}
Burada yalnızca beklemek kalır. Daha sonra tekrar dene ya da başka bir kanal seç.
= Sağlayıcıya bağlantı yok {timeout}
1. İnternetini kontrol etmek için başka bir uygulama aç, örneğin YouTube.
2. Modemi ve televizyonu yeniden başlat.
3. İnternet çalışıyor mu? O zaman sağlayıcının sunucusu kapalı. Daha sonra tekrar dene.
= Sertifika eşleşmiyor {tls}
Sağlayıcından güncel adresi iste. Televizyondaki tarih ve saatin doğru olduğunu da kontrol et.
= Bu cihaz biçimi oynatamıyor ya da akış hatalı {format}
1. Kanalda ya da başlıkta **OK**'yi basılı tut ve daha düşük bir [[Kalite]] seç, örneğin 4K yerine HD.
2. *Tunneled playback*'i açtıysan tekrar kapat.
3. Başka bir kanal dene. Yalnızca bu başarısız oluyorsa akış sağlayıcıda bozuktur.
= Portal bir oynatma adresi döndürmedi {portal}
Birkaç dakika bekle ve tekrar dene. Devam ederse MAC adresinin hâlâ aktif olup olmadığını sağlayıcına sor.
! Mesajın burada yok mu? [Hata mesajları ne anlama geliyor](error-messages) sayfasına bak.
## Mesajın altındaki düğmeler
| Düğme | Ne yapar |
| Tekrar dene | Kanalı ya da başlığı yeniden başlatır |
| Başka kaynak | Varsa aynı başlığın başka bir kaynağını kullanır |
| Önceki kanal | Daha önce izlediğin kanala döner |
| Geri | Oynatıcıyı kapatır |
Bir kanal başlamazsa bu düğmeler yaklaşık 30 ila 50 saniye sonra görünür. Uygulama arka planda denemeye devam eder.

=== error-messages | fix | hata,kod,401,403,404,410,429,458,509,512,500,503,sertifika,biçim,hatalı,vpn bağlantısı kesildi,vpn bağlı değil,kayıt kesildi,eksik,başka cihaz,boş gönder
# Hata mesajları ne anlama gelir?
Numaranı ya da metnini bul. Hataların çoğu uygulamadan değil, sağlayıcıdan kaynaklanır.
| Mesaj | Anlamı | Ne yapmalı |
| 401 / 403 Erişim reddedildi | Giriş yanlış ya da abonelik süresi dolmuş | Girişi kontrol et, sağlayıcıya sor |
| 404 / 410 Artık yok | Kanal ya da başlık kaldırıldı | Listeyi [yeniden yükle](playlist-not-loading) |
| 429 / 458 / 509 Maksimum bağlantı | Aynı anda çok fazla cihaz | Diğer cihazları durdur, bir dakika bekle |
| Bağlantıyı başka bir cihaz kullanıyor olabilir – yeniden deneniyor … | Girişin başka bir cihazda kullanılıyor | Orada durdur. Uygulama denemeye devam eder |
| 512 Bağlantı reddedildi | Sunucu adresi eski ya da engelli | Güncel adresi iste |
| 500 ile 599 arası | Sağlayıcının bir sorunu var | Daha sonra tekrar dene |
| Sağlayıcıya bağlantı yok | İnternet ya da sunucu kapalı | İnterneti, modemi ve VPN'i kontrol et |
| Sertifika eşleşmiyor | Adres sunucuya uymuyor | Güncel adresi iste |
| Bu video biçimi oynatılamıyor | Bu cihaz için fazla | Daha düşük kalite seç, 4K yerine HD |
| Akış hatalı ya da desteklenmiyor | Bozuk akış | Başka kalite ya da kanal dene |
| Boş depolama alanı yetersiz | Televizyon dolu | Kullanmadığın uygulamaları sil |
| İçerik bellek için çok büyük | Liste çok büyük | [Daha az dil yükle](categories-languages) |
| Oynatma listesi eksik geldi. Lütfen daha sonra tekrar deneyin. | Sağlayıcı yalnızca bir kısmını gönderdi | [Daha sonra yeniden yükle](playlist-not-loading) |
| Portal girişi reddetti. Adresi ve MAC adresini kontrol edin. | Portal adresi ya da MAC adresi yanlış | İkisini de kontrol et, sonra [*Boş gönder*](add-playlist) dene |
| Kayıt yarıda kesildi | Depolama dolu, 4 GB sınırı ya da bağlantı yok | [Kayıtlara bak](rewind-record) |
| VPN bağlı değil | Kill switch uygulamanın internetini engelliyor | [VPN'i yeniden bağla](vpn) |
| VPN bağlantısı kesildi | VPN sona erdi | [VPN'i yeniden bağla](vpn) |
| VPN sunucusu yanıt vermiyor | VPN sunucusu kapalı ya da yanlış | [Başka bir sunucu dene](vpn) |
## Kim çözebilir?
Uygulama yalnızca sağlayıcının gönderdiğini gösterir. 401, 403, 458, 512 ve 5xx için yalnızca sağlayıcı yardımcı olabilir.

=== buffering | fix | takılma,gecikme,arabellek,donma,yavaş internet,yükleniyor dönen simge,4k,titreme,wifi,yedek kanal,ikinci kanal,önden yükleme,kalite değiştir,filmler duruyor
# Görüntü takılıyor ya da duruyor
Genellikle bağlantıdır. Bunu şu sırayla dene.
## Hızlı test
1. **Başka bir kanal** dene. O sorunsuz çalışıyorsa ilk kanal sorunludur.
2. Daha düşük bir **kalite** seç. 4K çok hız ister.
3. Televizyonu modemin yakınına getir ya da bir **ağ kablosu** kullan.
4. Modemi ve televizyonu yeniden başlat.
## Yardımcı olan ayarlar
| Ayar | Nerede |
| Daha büyük arabellek | [[Ayarlar > Oynatıcı > Ağ ve kare hızı > Arabellek (yavaş internet için)]] |
| Mola sonrası daha uzun bekleme | [[Ayarlar > Oynatıcı > Ağ ve kare hızı > Otomatik yeniden denemeler]], *Daha fazla* seç |
| Kaliteyi sınırla | [[Ayarlar > Oynatıcı > Kaynak ve kalite]] |
| Kendiliğinden başka kaliteye geç | [[Ayarlar > Oynatıcı > Kaynak ve kalite > Canlı TV: takılmada başka kalite]] |
| Filmleri daha önceden yükle | [[Ayarlar > Oynatıcı > Ağ ve kare hızı > Filmler için daha fazla ön yükleme (beta)]] |
| Zayıf bir çubuğu rahatlat | [[Ayarlar > Genel > Cihaz performansı > Zayıf cihaz]] |
Önden yükleme yalnızca Android 8.1 veya üstü ve 3 GB'den fazla bellekle çalışır. Kısa kesintileri kapatır. Bağlantın her zaman çok yavaşsa yardımcı olmaz.
## Kendi yedek kanalını seç
Bir kanal takılırsa, donarsa ya da başlamazsa uygulama senin seçtiğin bir kanala geçebilir.
1. Kanalda **OK** tuşunu basılı tut ve [[Yedek kanal seç]] seç.
2. Diğer kanalda **OK** tuşunu basılı tut ve *„…“ için yedek olarak kullan* seç.
3. [[Canlı TV: takılmada başka kalite]] ayarını aç, yukarıdaki tabloya bak.
En fazla üç kanal seçebilirsin. Uygulama ancak sen kanal değiştirince geri döner.
## Yalnızca akşamları mı?
O zaman sağlayıcı ya da internet hattın aşırı yüklüdür. Daha büyük bir arabellek biraz yardımcı olur. Gerisi sağlayıcıya bağlıdır.
## Filmlerde görüntü yükleme olmadan titriyor mu?
Aynı oynatıcı sayfasında [[Kare hızını eşle]] seçeneğini aç.

=== no-sound | fix | ses,ses kanalı,sessiz,kısık,sessizlik,ses seviyesi,ac3,dts,dolby,soundbar,yüksek,senkron değil,ses gecikmesi,ses erken,ses geç,ses duruyor
# Ses yok ya da ses çok kısık
Çoğu zaman yanlış bir ses kanalı seçilmiştir.
## Hiç ses yok
? Ses nerede yok?
= Yalnızca ana ekranda
Bu beklenen bir durumdur. Ana ekrandaki küçük önizleme her zaman sessizdir.
= Bir kanalda ya da filmde
Oynatıcıda [[Ses ve altyazı]] bölümünü aç ve **başka bir ses kanalı** seç.
= Uygulamanın her yerinde
1. Televizyonda **ve** soundbar'da sesi ve sessiz modunu kontrol et.
2. Telefon kumandasında sessize mi aldın? Tekrar bas.
3. Test için [[Ayarlar > Ses ve altyazı > Ses dengeleme]] seçeneğini *Kapalı* yap.
4. Televizyonu yeniden başlat.
= Diğer uygulamalarda da
O zaman sorun televizyonda ya da kabloda. Televizyonun ayarlarından ses çıkışını kontrol et.
## Çok kısık ya da sesler anlaşılmıyor
[[Ayarlar > Ses ve altyazı > Ses dengeleme]] bölümünü aç ve *Clear speech* seç. *Night mode* gürültülü sahneleri yumuşatır.
## Ses ve görüntü uyuşmuyor
Oynatıcıda [[Ayarlar]] bölümünü aç ve [[Ses gecikmesi]] ayarını değiştir. Bu cihazdaki tüm başlıklar için geçerlidir.
## Oynatıcı kendiliğinden duruyor
Başka bir uygulama ya da sesli asistan sesi aldı. Devam etmek için oynat tuşuna bas.

=== guide-empty | fix | epg yok,boş rehber,yanlış program,yanlış saat,xmltv,bilgi yok,saat dilimi,herkese açık rehberler,xz,gz,saat farkı,bir saat yanlış,saatler kaymış,rehberi kur
# TV rehberi boş ya da yanlış
Üç farklı neden, üç hızlı çözüm.
? Ne yanlış?
= Rehber tüm kanallarda boş
1. Listeyi yükledikten sonra birkaç dakika bekle.
2. Boş rehberde [[TV rehberini kur]] seç ya da [[Ayarlar > Canlı TV ve rehber > TV rehberi]] bölümünü aç ve [[Yeniden yükle]] seç.
3. Hâlâ boş mu? Sağlayıcın belki rehber göndermiyordur. Bir **XMLTV adresi** varsa oraya gir ve [[Kaydet ve yükle]] seç. .xml, .gz ve .xz ile biten dosyalar çalışır.
4. Adres yok mu? Aynı sayfada [[Ücretsiz TV rehberleri]] altında en fazla üç ülke seç. Bu ücretsiz koleksiyon rehberi olmayan kanalları doldurur. Her an kaybolabilir.
= Yalnızca bazı kanallar boş ya da yanlış program gösteriyor
1. Kanalda **OK**'yi basılı tut.
2. [[TV rehberi seç …]] seçeneğini seç.
3. Adı biraz farklı olsa bile eşleşen kanalı seç.
= Tüm saatler saatlerce kaymış
1. [[Ayarlar > Dil ve bölge]] altındaki [[Saat dilimi]] ayarını kontrol et.
2. [[Ayarlar > Canlı TV ve rehber > TV rehberi]] altında [[TV rehberinin saat dilimini otomatik düzelt]] açık mı? Uygulama rehberi sağlayıcının kısa rehberiyle karşılaştırır ve bulduğu düzeltmeyi gösterir. Kendi TV rehberini değiştirmez.
= Saatler yalnızca bir kanalda yanlış
1. Kanalda **OK** tuşunu basılı tut ve *TV rehberinde zaman farkı …* seç.
2. Şu anda gerçekten yayında olan programın satırını seç.
= Etkinlik kanallarının rehberi yok
Uygulama maçı ve saati kanal adından okuyabilir. [Nasıl açılır](tv-guide)

=== titles-missing | fix | eksik,bulunamadı,arama,kanallar gitti,diziler,bölümler,kategoriler eksik,kayboldu,seçimin nedeniyle gizli,hepsini yükle,eksik,portal filtresi,aramaya devam et
# Kanallar, filmler ya da diziler eksik
Çoğu zaman yalnızca filtrelenmişlerdir.
## Şu sırayla kontrol et
1. **Diller:** [[Ayarlar > Türler ve kategoriler > İçerik dilleri]] bölümünü aç. Dil açık mı?
2. **Kategoriler:** kategori [[Kategorileri göster ve gizle]] altında gizli mi?
3. **Ebeveyn denetimi:** [[Yetişkin içeriklerini gizle]] başlıkları yanlışlıkla da gizleyebilir.
4. **Eklerken yapılan seçim:** [[Ayarlar > Playlistler]] altında listene bak. Seçimin nedeniyle girdilerin gizlendiği yazıyor mu? [[İçerik seç]] bölümünü aç ve [[Hepsini yükle]] seç.
5. **Bozuk başlıklar:** [[Ayarlar > Oynatıcı > Kaynak ve kalite]] altında [[Bozuk içerikleri gizle]] açık mı?
6. **Yenile:** [[Ayarlar > Playlistler]] altında [[Yeniden yükle]] seç.
## Hâlâ eksik mi?
[[Ayarlar > Playlistler]] altında [[Oynatma listesini sıfırdan yükle]] seç. Favorilerin ve giriş bilgilerin kalır.
Uygulama listenin eksik geldiğini mi söyledi? [O zaman ne yapmalı](playlist-not-loading)
## Bir Stalker portalı kullanıyorsun
Uygulama başta her kategorinin yalnızca bir kısmını yükler. **Aramayı** kullan: portaldaki başlıkları da bulur. Arama sayfası, başlık dizininin ne kadar ilerlediğini gösterir. Bitmeden önce de her şeyde arayabilirsin.
Bir kategorideki filtre kendiliğinden aramaya devam eder. Sorarsa [[Aramaya devam et]] seç.
## Yeniden başlattıktan sonra listen kayboldu
En son sürüme güncelle ve listeyi tekrar yükle. Tekrar olursa lütfen [bize bildir](report-problem).

=== app-slow | fix | yavaş,gecikme,ağır,çökme,bellek,fire tv stick,donma,depolama,önbellek
# Uygulama yavaş ya da çöküyor
Küçük çubuklarda bellek azdır. Bu adımlar en çok yardımcı olur.
1. [[Ayarlar > Genel > Cihaz performansı]] bölümünü aç ve [[Zayıf cihaz]] seç. Bu, animasyonları ve önizlemeleri kapatır.
2. [daha az dil ve kategori yükle](categories-languages). Büyük listelerde bu her şeyden çok yardımcı olur.
3. Televizyonu yeniden başlat: on saniye fişini çek.
4. Yer aç. Kullanmadığın uygulamaları sil ve [[Ayarlar > Depolama > Önbellek]] altında önbelleği boşalt.
5. [En son sürümü kur](update-fails).
! Bir güncellemeden sonra uygulama listeni arka planda bir kez sıralar. Birkaç dakika açık bırak.
Hâlâ çöküyor mu? [Raporu bize gönder](report-problem). Neyin olduğunu gösterir.

=== phone-page | fix | qr,sayfa açılmıyor,yanlış kod,kilitli,bağlı değil,wifi,misafir ağı,6 haneli kod,kodu yeniden soruyor
# Telefon sayfası açılmıyor
Çoğu durumda telefon ve televizyon aynı ağda değildir.
## Bunları kontrol et
1. Telefon ve televizyon **aynı Wi-Fi**'de. Misafir ağı ya da mobil veri değil.
2. Telefonda **VPN kapalı**.
3. Uygulama televizyonda **açık**.
4. QR kodunun altındaki adresi gösterildiği gibi ve *http://* ile birlikte elle yaz.
| Mesaj | Ne yapmalı |
| Yanlış kod | Televizyondaki 6 haneli kodu yeniden oku. Uygulama yeniden başlayınca değişir |
| Kilitli | Çok fazla yanlış kod girildi. Bir dakika bekle |
| Cihaz bir Wi-Fi'ye bağlı değil | Önce televizyonu ev ağına bağla |
## Hâlâ bir şey yok mu?
Bazı modemler cihazları birbirinden ayırır. Modemde *AP isolation* ya da *client isolation* ara ve kapat.

=== update-fails | fix | güncelleme,kurulum,imza,play protect,engellendi,zararlı,bilinmeyen kaynaklar,kurulamadı
# Güncellemeyi kur ya da başarısız olanı düzelt
Eski sürümün üzerine kurduğunda listelerin ve favorilerin kalır.
## Güncelleme
1. [[Ayarlar > Güncellemeler]] bölümünü aç.
2. [[Şimdi güncelleme ara]], sonra [[İndir ve yükle]] seç.
## Başarısız olursa
? Televizyon ne diyor?
= İzin verilmiyor / bilinmeyen uygulamalar
Televizyonun ayarlarında **IPVIO Stream** için [[Install unknown apps]] iznini ver. [Nerede olduğunu gör](install).
= İmza eşleşmiyor
Kurulu sürümün başka bir kaynaktan geliyor. Önce [yedek al](backup-transfer), sonra kaldır ve [resmi sürümü](install) kur.
= Play Protect uygulamayı engelliyor
Resmi dosyayı indirdiğini kontrol et. Ona güveniyorsan *Ayrıntılar*'ın altında [[Install anyway]] seç. Bazı kutularda bu seçenek yok. Onlar için henüz bir çözümümüz yok.
= İndirme tamamlanmadı ya da sağlama toplamı yanlış
Boş depolama alanını kontrol et ve tekrar dene. Yine başarısız olursa Downloader kodu **4200542**'yi kullan.
! Yedek almadan uygulamayı kaldırma. Kaldırmak listeleri, favorileri ve kayıtları siler.

=== report-problem | fix | hata,iletişim,yardım,destek,reddit,github,bildir,tanılama,günlük
# Bir sorunu bildir
Hiçbir şey yardımcı olmadı mı? O zaman televizyonunun neyi gördüğünü bilmemiz gerekiyor.
## Raporu al
1. [[Ayarlar > Tanılama]] bölümünü aç.
2. [[Telefonda aç]] seç ve QR kodunu okut.
3. Metni telefonuna kopyala.
Rapor adres, kullanıcı adı ya da parola içermez.
## Gönder
{report}
Ne yaptığını, ne olduğunu ve hangi cihazı kullandığını yaz. **Oynatma listesi adresini ya da girişini asla paylaşma.**

=== privacy | about | gizlilik,veri,izleme,çerez,güvenlik,şifreleme,trakt,depolama,parola,vpn,kill switch,gizli mod,iptv-org,epgshare01,jellyfin,webdav,live sync
# Gizlilik ve güvenlik
Uygulamanın ve bu web sitesinin verilerinle ne yaptığı.
## Uygulama
IPVIO Stream ücretsiz ve açık kaynaklıdır (GPL-3.0). Kendi hesapları ve kendi sunucusu yoktur. Geliştirici verilerini almaz; uygulamada analiz ya da reklam yoktur.
## Cihazında kalanlar
- Oynatma listeleri ve giriş bilgileri, favoriler, izleme geçmişi, ayarlar ve API anahtarları yalnızca cihazında saklanır.
- Oynatma listesi adresleri ve giriş bilgileri, cihazda Android keystore varsa onunla şifrelenir. Keystore yoksa şifresiz saklanır.
- Yedek dosyası yalnızca sen istediğinde oluşturulur. Nereye gideceğini sen seçersin: bir dosya, telefonun ya da açarsan kendi Google Drive'ın. Yedekteki listeler parolanla şifrelenir. 1.7 sürümünden önce alınan yedekler şifreli değildir.
- “İzlemeye devam et” yayın adresleri olmadan yedeklenir ve senkronlanır. 1.5.8 veya daha eski sürümle alınan yedekler bunları ve böylece giriş bilgilerini hâlâ içerir. Bu dosyaları sil.
- **Gizli mod:** açıkken uygulama geçmiş, devam noktası, izlendi işareti ve arama kaydetmez. Sağlayıcın ne oynattığını yine görür.
## Uygulamanın bağlandığı yerler
- **Oynatma listesi sağlayıcın** içeriği oynatmak ve listelemek için gereken istekleri alır.
- **GitHub**: uygulama güncellemeleri orada kontrol eder.
- **TMDB, OMDb ve altyazı servisleri** yalnızca senin girdiğin anahtarlarla kullanılır. Aradığın başlıkları alırlar. TheIntroDB anahtar gerektirmez.
- **MDBList** (isteğe bağlı): bir anahtarla uygulama, puanlar ve liste öğeleri almak için başlık kimliklerini ve liste adreslerini api.mdblist.com'a gönderir. Anahtar yoksa hiçbir şey gönderilmez. Anahtar cihazda şifrelenir ve yedeklere dahil edilmez.
- **Xtream yedek sunucuları** kendi listelerinin giriş bilgisini alır. Yalnızca güvendiğin adresleri ekle.
- **TMDB, akıllı kategoriler ve çocuk** (isteğe bağlı): onayından sonra uygulama TMDB'den genel başlık listeleri ister. Çocuk bölümü ve çocuk profili için çocuk ve aile başlıklarının yaş sınırını da TMDB numarasıyla sorar.
- **iptv-org** (isteğe bağlı, başta kapalı): kanal logoları ve açık kanal verileri. Bu sunucu ve logoların sunucuları IP adresini görür.
- **epgshare01.online** (isteğe bağlı, başta kapalı): seçtiğin ülkeler için herkese açık TV rehberleri. Bu sunucu IP adresini görür.
- **Kendi sunucuların** (isteğe bağlı): Jellyfin adını ve parolanı bir kez, ayrıca cihaz modelini ve uygulama sürümünü alır. Ağ klasörü kayıtlarını ve girdiğin giriş bilgisini alır. Parolalar ve erişim anahtarları hiçbir yedekte yoktur.
- **Google Drive** (isteğe bağlı): yedekler ve Live sync kendi Drive'ındaki bir uygulama klasörüne gider. Listeler, giriş bilgileri ve API anahtarları oraya yalnızca senkronizasyon parolanla şifrelenmiş olarak gider. Gizli kategorilerin, listelerin ve profillerin adları ile ayarlar orada şifreli değildir.
- **Yardım QR kodları:** televizyon hiçbir şey göndermez. Bağlantıda konu, hata kodu, dil, uygulama sürümü ve cihaz modeli bulunur.
## Trakt (isteğe bağlı)
IPVIO Stream Trakt kullanır ama Trakt tarafından onaylanmamış ya da sertifikalandırılmamıştır. [[Ayarlar > İçe aktar ve Trakt]] altında bağlayana kadar kapalıdır.
- Uygulama izlediğin filmleri ve bölümleri ve izleme listeni okur. **Yalnızca okur** ve Trakt hesabını asla değiştirmez. Her profilin kendi bağlantısı vardır.
- Başlıklar cihazındaki listenle eşleştirilir. Trakt dışında hiçbir yere bir şey gönderilmez.
- trakt.tv'ye telefonundan giriş yaparsın. Trakt sonra telefonu bu sitenin [bir sayfasına](https://emrodev.github.io/IPVIO-Stream/trakt-callback/) yönlendirir; bu sayfa yalnızca tek kullanımlık bir kod gösterir ve hiçbir şey saklamaz ya da göndermez.
- Erişim ve yenileme belirteçleri Android keystore ile şifrelenir. Keystore yoksa hiçbir şey saklanmaz ve giriş reddedilir. Belirteçler yedek dosyasına dahil edilmez.
- Aynı sayfadaki [[Trakt bağlantısını kes]] belirteci Trakt'ta iptal eder ve cihazdan siler.
## Bilmen gerekenler
- **Telefondaki kumanda** sayfaları yerel ağında düz HTTP kullanır ve yalnızca 6 haneli bir kodla korunur. Onları yalnızca güvendiğin kendi Wi-Fi ağında kullan. Kodu bilen kişi örneğin parola içerebilen liste adreslerini görebilir ve değiştirebilir. Telefonda yazdıklarını aynı ağdaki başkaları okuyabilir.
- **Şifresiz bağlantılara** uygulamada izin verilir, çünkü birçok IPTV sağlayıcısı akışlarını düz HTTP ile sunar.
- **Sertifika sorunları:** bir sertifika sunucu adıyla eşleşmezse uygulama uyarı vermeden HTTPS'ten HTTP'ye geçebilir. Bu, Stalker girişi için kullanılır; bu yüzden giriş bilgileri şifresiz gönderilebilir.
- **VPN:** kill switch başta kapalıdır. O olmadan tünel koparsa trafik VPN'siz devam eder. Yalnızca bu uygulamayı kapsar, harici oynatıcıları ya da diğer uygulamaları değil. [VPN hakkında daha fazlası](vpn)
- **Kendi DNS sunucun:** düz DNS, ziyaret edilen sunucuların adlarını şifresiz gönderir. Şifreli sorgular için bir https adresi kullan. Bu ayar video akışını kapsamaz.
Bilinen tüm noktalar [güvenlik notlarında](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/SECURITY.md) listelenir. Bu sayfa onların ve [gizlilik metninin](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/PRIVACY.md) bir özetidir.
## Bu web sitesi
- Çerez yok, analiz yok, reklam yok. Sayfalar, yazı tipleri ve resimlerin tümü bu siteden gelir.
- Tarayıcının **yerel depolaması** yalnızca bir şeyi tutar: dil seçimini, dil menüsüne tıklarsan.
- **Oturum depolaması** bir uygulama QR kodundaki uygulama sürümünü, cihazı ve hata kodunu, bir sorun bildirimini doldurmak için tutar. Sekmeyi kapattığında tarayıcı siler.
- **Arama** tarayıcında çalışır.
- **Sorun bildirimi** kendi başına hiçbir şey göndermez. Reddit ya da GitHub seçersen metnin, orada açılan bağlantının parçası olur.
- Site **GitHub Pages** üzerinde barındırılır. GitHub, her web sunucusunun aldığı şeyi alır: IP adresin ve sayfanın adresi; bir uygulama QR kodunun eklediklerini de dahil. Bkz. [GitHub'ın gizlilik beyanı](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
## Sorular
[GitHub](https://github.com/Emrodev/IPVIO-Stream/issues) üzerinden sor. Oynatma listesi adresini ya da girişini asla paylaşma.

=== verify-apk | about | doğrula,apk,imza,sertifika,sha-256,sağlama toplamı,onay,özgün,resmi
# APK'yı doğrula
IPVIO-Stream.apk dosyanın projeye ait bir imzayla imzalandığını kontrol et.
Bir bilgisayara ve indirilen dosyaya ihtiyacın var. Resmi dosya [sürüm sayfasında](https://github.com/Emrodev/IPVIO-Stream/releases/latest).
## Sertifikayı kontrol et
Her sürüm APK'sı proje sertifikasıyla imzalanır. Bu sertifikanın SHA-256 özeti şudur:
```
e447a64b67fa17ad8caf0372e93e8b52fc9809b9e4c17c75e8477538ebe8b560
```
İndirilen bir dosyayı kontrol etmek için:
```
apksigner verify --print-certs IPVIO-Stream.apk
```
*certificate SHA-256 digest* satırı yukarıdaki özeti göstermelidir. *apksigner*, Android SDK build-tools'un parçasıdır.
! Özet farklıysa dosyayı kurma.
## Derlemeyi kontrol et (isteğe bağlı)
GitHub Actions ile derlenen sürümler ayrıca bir köken onayı taşır; bu da dosyanın bu depodan, sürüm iş akışıyla derlendiğini gösterir. [GitHub CLI](https://cli.github.com/) ile kontrol et:
```
gh attestation verify IPVIO-Stream.apk --repo Emrodev/IPVIO-Stream
```
Onay adımı eklenmeden önce yayımlanan sürümlerin onayı yoktur.
Sonraki adım: [uygulamayı kur](install).

=== quick-start-tv | start | tv,televizyon,ilk açılış,uzaktan kumanda,başlangıç,kurulum,test listesi,fire tv,google tv,android tv
# Televizyonda hızlı başlangıç
Kurulumdan ilk kanala kadar adım adım. Yalnızca televizyonunuz ve kumandanız yeterli.
! IPVIO Stream hiçbir içerik sağlamaz. IPTV sağlayıcısı olmadan kanal, film veya dizi yoktur. Uygulama yalnızca bir oynatıcıdır.
Telefonla daha hızlıdır: televizyondaki QR kodu telefonunuzla okutun ve adresi orada yazın. Diğer adımlar aynıdır.
## 1. Liste adresinizi alın
Sağlayıcınız bir web adresi (M3U) ya da sunucu, kullanıcı adı ve şifre (Xtream) verir. Bunlardan biri olmadan uygulama kanal göstermez.
Sadece denemek mi istiyorsunuz? Herkese açık test listesini kullanın: https://iptv-org.github.io/iptv/index.m3u
Bu, bir topluluk projesinden ücretsiz ve herkese açık bir listedir. İnternetten yaklaşık 11.000 kanal içerir, yalnızca örnekler değil. Listeyi biz işletmiyoruz; birçok kanal çalışmayı durdurur veya değişir. Yalnızca uygulamayı denemek için kullanın.
## 2. Uygulamayı televizyona kurun
IPVIO Stream; Fire TV, Google TV ve Android TV'de çalışır. Nasıl kurulacağı burada: [Uygulamayı kurma](install).
## 3. Add playlist'i açın
Televizyonda IPVIO Stream'i açın ve [[Playlist ekle]] seçin.
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 4. Listeyi girin
[[Buraya gir]], sonra [[M3U bağlantısı]] (veya [[Xtream-Login]]) seçin. Adresi veya giriş bilgilerini kumandayla yazın. [[Ekle]] seçin. Ardından televizyon, QR kodlu "Choose on the phone" penceresini gösterir. Telefonsuz da devam edebilirsiniz: pencereyi kapatıp ilerlemek için [[TV'de seç]] seçin.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 5. Ülkeleri seçin ve kanalları yükleyin
Televizyon “Hangi ülkelerden içerik izlemek istiyorsun?” ekranını gösterir. Başta her şey seçilidir. İhtiyacın olmayan ülkeleri çıkar, sonra [[Yükle]] seç. [[Kategorileri tek tek seç]] ile daha ayrıntılı seçersin, [[Telefonda seç]] ile bunu telefonda yaparsın, [[Hepsini yükle]] ise soruyu atlar. Daha az ülke daha hızlı yüklenir. Sonra kanal listesi görünene kadar bekle.
{img:quick-countries|The country screen}
## 6. Bir şey olmazsa
- **"Not found (404) or server not found"**: Adres yanlış olabilir ya da televizyon sunucuya ulaşamıyordur. Adresi harf harf kontrol edin. Ayrıntılar: [Liste yüklenmiyor](playlist-not-loading).
