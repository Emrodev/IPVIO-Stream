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

=== add-playlist | start | m3u,xtream,stalker,mac,giriş,bağlantı,url,portal,demo,liste ekle,hangi bağlantı
# Listeni ekle
IPVIO yalnızca bir oynatıcıdır. Kanallar senin kendi listenden gelir.
! Uygulama kanal, film ya da dizi içermez ve sana bir bağlantı veremeyiz. Giriş bilgilerini IPTV sağlayıcından alırsın.
## Sağlayıcın sana ne verdi?
? Sahip olduklarını seç
= Bir web adresi (M3U)
1. [[Enter manually]] seç, sonra [[M3U bağlantısı]].
2. Tam adresi yaz, *http://* ya da *https://* ile birlikte.
3. [[Ekle]] seç.
= Sunucu, kullanıcı adı ve parola (Xtream)
1. [[Enter manually]] seç, sonra [[Xtream-Login]].
2. Sunucuyu, kullanıcı adını ve parolayı gir. Büyük harfler önemlidir.
3. [[Ekle]] seç.
= Portal adresi ve MAC adresi (Stalker)
1. [[Enter manually]] seç, sonra [[Stalker portalı]].
2. Portal adresini ve MAC adresini gir, örneğin *00:1A:79:12:34:56*.
3. [[Ekle]] seç.
= Bir dosya
[[Cihazdan dosya]] seç. Televizyonunda dosya seçici yoksa [dosyayı telefondan gönder](phone-setup).
= Henüz yok
[[Oynatma listesi olmadan devam et]] seç. Örnek kanallarla bir demo açılır, böylece önce bir bakabilirsin. Hiçbir şey kaydedilmez.
{img:add-playlist|Liste ekle ekranı}
## Yazmak çok uzun sürüyor mu?
Formun yanındaki QR kodu okut ve [telefondan yaz](phone-setup). En kolay yol budur.
## Yalnızca ihtiyacın olanı seç
Büyük listeler hangi dilleri ve kategorileri yükleyeceğini sorar. Yalnızca kendininkileri seç: uygulama daha hızlı açılır ve daha az bellek kullanır. Bunu sonra [[Ayarlar > Listeler > İçerik seç]] yolundan değiştirebilirsin.
Yüklenmiyor mu? [Liste yüklenmiyor](playlist-not-loading) sayfasına git.
[IPVIO'dan en iyi şekilde yararlan](best-setup)

=== best-setup | start | en iyi ayarlar,ipuçları,püf noktaları,önerilen,ilk adımlar,kurulum,özelleştirme,kişiselleştirme,blog,nasıl kullanılır
# IPVIO'dan en iyi şekilde yararlan
Uygulamayı bir kez doğru sırayla ayarla, sanki senin için yapılmış gibi olsun.
! IPVIO Stream hiçbir içerik sağlamaz. IPTV sağlayıcısı olmadan kanal, film veya dizi yoktur. Uygulama yalnızca bir oynatıcıdır.
Hepsini yapman gerekmez. Hoşuna gideni al, gerisini atla. Zamanın mı az? En büyük farkı 1. ile 3. arasındaki adımlar yaratır.
## 1. Listeni ekle ve yalnızca izlediklerini tut
Liste olmadan görülecek bir şey yoktur, bu yüzden [önce onu ekle](add-playlist). Sonra hemen düzenle. Hangi dilleri konuşuyorsun? Hangi kategorileri hiç açmayacaksın? Dışarıda bıraktığın her şey uygulamayı daha hızlı ve düzenli yapar.
- Fikrini mi değiştirdin? Ayarlarda [[Playlistler > İçerik seç]] ile yeniden seç.
- Tek tek kategorileri [[Ayarlar > Türler ve kategoriler > Kategorileri göster ve gizle]] altında gizle.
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
! Çocuk bölümü bir kilit değildir. Uygulamanın geri kalanı açık kalır. Kilitlemek için [PIN'li profilleri](profiles-parental) kullan.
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
4. [[Sports Hub’ı özelleştir]] ile sekmeleri sıralar ya da gizlersin.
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
- **Fragmanlar:** ana sayfada, bir film ya da dizinin sayfasında veya hiçbir yerde. [[Ayarlar > Genel > Fragman]] altında sen karar verirsin.
- **Ekran koruyucu yok:** [[Ayarlar > Genel > Kumanda]] altındaki [[Gezinirken ekranı açık tut]], uygulama açıkken televizyonu uyanık tutar. Odadan kısa süreliğine çıktığında kullanışlıdır. Normalde zaten açıktır.
- **DNS:** [[Ayarlar > Genel > DNS & VPN]] altında kendi DNS sunucunu ayarlayabilirsin. Çoğu kişinin buna ihtiyacı yoktur.
## 10. Birden çok televizyon mu var? Hepsini eşit tut
[[Ayarlar > Yedekleme]] altında Google Drive'ı bağla ve her cihazda *Live sync* seçeneğini aç. Favoriler ve geçmiş her yerde aynı olur. [Google Drive nasıl kurulur](google-drive)
Hepsi bu. İyi seyirler!

=== phone-setup | start | telefon,qr kodu,uzaktan kumanda,klavye,yazmak,okutmak,4 haneli kod,akıllı telefon,arama
# Yazmak, aramak ve kontrol etmek için telefonunu kullan
Bir QR kodu okut, telefonun klavye ve uzaktan kumanda olsun. Telefona uygulama kurmana gerek yok.
## Bağlan
1. Telefonun ve televizyonun **aynı Wi-Fi'de** olduğundan emin ol.
2. Televizyonda menünün altındaki [[Telefonla ara]] seçeneğini aç. Yeni bir televizyonda *Liste ekle* ekranındaki QR kodunu kullan.
3. QR kodu telefonunun kamerasıyla okut.
4. Televizyonda görünen **4 haneli kodu** gir.
{img:phone-remote|Telefonda uzaktan kumanda}
## Orada neler yapabilirsin
- **Uzaktan kumanda:** ok tuşları, OK, ses, kanallar, duraklatma ve atlama.
- **Arama:** bir film, dizi ya da kanal bul ve televizyonda başlat.
- **Kurulum:** liste ekle, kategorileri sırala ve gizle, API anahtarlarını gir, dili değiştir.
! Bağlantı ev ağında kalır ve şifreli değildir. Herkese açık bir Wi-Fi'de kullanma.
Sayfa açılmıyor mu? [Telefon sayfası açılmıyor](phone-page) sayfasına git.

=== remote-keys | start | uzaktan kumanda,tuşlar,düğmeler,uzun basma,ok basılı tut,menü,kanal değiştirme,kısayol,numaralar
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
| Kırmızı | Şu anki programı kaydet |
## Film oynatılırken
| Tuş | Ne olur |
| Sol / Sağ | Geri ya da ileri atla |
| OK | Duraklat ve devam et |
| Yukarı / Aşağı | Kontrolleri göster |
| 0 - 9 | %0 ile %90 arasına atla |
Yukarı ve aşağı ters mi çalışıyor? [[Ayarlar > Canlı TV ve rehber]] altından değiştir.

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

=== tv-guide | watch | epg,rehber,program,çizelge,ne var,hatırlatma,yakalama,arşiv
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
- **Geçmiş bir programda OK:** kanalda varsa arşivden izle
! Hangi kanalların arşivi olduğunu ve kaç gün geriye gittiğini sağlayıcın belirler.
Rehber boş ya da yanlış mı? [Rehber boş ya da yanlış](guide-empty) sayfasına git.

=== rewind-record | watch | kayıt,kaydetme,duraklatma,geri sarma,timeshift,arabellek,usb,kırmızı tuş
# Canlı TV'yi duraklat, geri sar ve kaydet
Canlı TV'yi durdur, geri dön ya da bir programı sonra izlemek için sakla.
## Duraklat ve geri sar
1. [[Ayarlar > Canlı TV ve rehber]] yolunu aç ve *Geri sar ve kaydet* bölümüne git.
2. [[Canlı TV'yi geri sar]] seçeneğini aç ve bir [[Arabellek boyutu]] seç. HD'de yaklaşık 10 ila 20 dakika için 512 MB yeter.
3. Artık canlı bir kanalı duraklatabilir ve geri sarma tuşlarıyla geri dönebilirsin.
4. [[Canlıya dön]] seni şimdiye geri getirir.
! Bu, normal canlı akışlarla çalışır, HLS akışlarıyla çalışmaz. Oynatıcıyı kapattığında arabellek silinir.
## Kaydet
1. Bir kanal oynarken **kırmızı tuşa** bas. Kırmızı tuşun yok mu? OK'ye bas ve [[Kaydet]] seç.
2. Program, TV rehberindeki bitişine kadar kaydedilir.
3. [[Canlı TV > Kayıtlar]] altında bul.
Aynı ayarlarda [[Kayıtların konumu]] altından bir USB bellek seç.
! Bir kanalı izlerken başka bir kanalı kaydetmek sağlayıcında ikinci bir bağlantı gerektirir. Uygulamayı kaldırdığında uygulama klasöründeki kayıtlar silinir.

=== audio-subtitles | watch | dil,ses kanalı,dublaj,orijinal,altyazı,cc,yazı boyutu,stil
# Dili ve altyazıları değiştir
Yalnızca bu film için ya da her şey için varsayılan olarak.
## İzlerken
1. Kontrolleri göster: filmde **Yukarı** ya da **Aşağı**'ya, canlı TV'de **OK**'ye bas.
2. [[Ses ve altyazı]] seçeneğini aç.
3. Ses kanalını ve altyazıları seç. Uygulama bu başlık için seçimini hatırlar.
{img:audio-subtitles|Oynatıcıda ses ve altyazı}
## Varsayılanını belirle
[[Ayarlar > Ses ve altyazı]] bölümünü aç. Tercih ettiğin ses kanalını, ikinci bir seçeneği ve altyazı dilini seç. Altyazının boyutu, rengi ve arka planı da burada.
## Dilin yok mu?
Yayın yalnızca sağlayıcının eklediklerini sunar. Altyazı yoksa [internette altyazı ara](find-subtitles).
=== find-subtitles | watch | subdl,opensubtitles,altyazı arama,anahtarsız,altyazı indir,günlük sınır
# İnternetten altyazı bul
Oynatıcı internette altyazı arayabilir. Bir kez ücretsiz bir anahtar gerekir.
## Bir kez ayarla
1. **subdl.com** adresinde ücretsiz bir hesap aç ve hesap sayfandaki **API anahtarını** kopyala.
2. Televizyonda [[Ayarlar > API anahtarları]] bölümünü aç ve *SubDL* altına gir. Anahtar uzun olduğu için [telefonunu kullan](phone-setup).
3. [[Kaydet ve kontrol et]] tuşuna bas. Yeşil bir *Anahtar geçerli* yazısı çalıştığını gösterir.
## Ara
1. Film oynarken [[Ses ve altyazı]] bölümünü aç.
2. [[Altyazıyı çevrimiçi ara]] seç.
3. Bir sonuç seç. Uygulama bir dahaki sefere onu kendisi yeniden yükler.
## Çalışmıyorsa
| Mesaj | Ne yapmalı |
| Altyazı araması için anahtar yok | Yukarıda anlatıldığı gibi bir anahtar gir |
| Günlük sınıra ulaşıldı | Yarını bekle ya da SubDL'i kullan |
| Sonuç yok | Servisin bu başlık ya da dil için altyazısı yok |
OpenSubtitles de çalışır, ama ücretsiz erişimi çok sınırlıdır.

=== posters-ratings | setup | tmdb,omdb,mdblist,api anahtarı,afiş yok,kapak,imdb,puan,fragman,açıklama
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
! Anahtarları uzaktan kumandayla yazmak keyifli değildir. [Sayfayı telefonunda aç](phone-setup) ve yapıştır. Anahtarlar cihazında kalır.

=== categories-languages | setup | gizle,kategoriler,dil,filtre,gruplar,çok fazla kanal,yabancı,türler
# İhtiyacın olmayan kategorileri ve dilleri gizle
Binlerce yabancı kanal mı var? Yalnızca kendininkileri tut.
## Yalnızca dillerini yükle
1. [[Ayarlar > Türler ve kategoriler > İçerik dilleri]] bölümünü aç.
2. İhtiyacın olmayan dilleri kapat ya da [[Yalnızca benim dilim]] seç.
3. Liste yeniden yüklenir. Artık daha küçük ve daha hızlıdır.
## Tek tek kategorileri gizle
[[Ayarlar > Türler ve kategoriler > Kategorileri göster ve gizle]] bölümünü aç. *Spor* gibi bir ad ara ve tüm sonuçları birlikte kapat ya da aç. Hemen çalışır.
Çok kategori varsa [telefonunda](phone-setup) *Kurulum* altında daha hızlıdır.
{img:hide-categories|Kategorileri göster ve gizle}
## Türe göre sırala
[[Otomatik türler]] filmleri ve dizileri Drama, Komedi, Anime gibi türlere ayırır. Bir [TMDB anahtarı](posters-ratings) ister ve ilk seferde birkaç dakika sürer.

=== design-menu | setup | renk,tema,yazı boyutu,yazı tipi,daha büyük,kenar çubuğu,menü,sıra,ana ekran,kesik,taşma
# Görünümü, yazı boyutunu ve menüyü değiştir
Daha büyük, daha sakin ya da tamamen kendine göre yap.
| Yapmak istediğin | Git |
| Her şeyi büyütmek ya da küçültmek | [[Ayarlar > Tasarım ve renk > Ekran boyutu]] |
| Renkleri değiştirmek | [[Ayarlar > Tasarım ve renk > Renk teması]] |
| Daha sakin bir stil seçmek | [[Ayarlar > Tasarım ve renk > Stil]] |
| Kenarda kesilen bir resmi düzeltmek | [[Ayarlar > Tasarım ve renk > Ekranı ayarla]] |
| Menü öğelerini sıralamak ya da gizlemek | [[Ayarlar > Menü]] |
| Ana ekrandaki satırları seçmek | [[Ayarlar > Ana sayfayı özelleştir]] |
| Menüyü sağa ya da üste taşımak | [[Ayarlar > Görünüm]] |
{img:design|Tasarım ve renk}
## Bir şey mi ters gitti?
Her ayar sayfasının altında [[Bu sayfayı sıfırla]] vardır. Yalnızca o sayfayı sıfırlar. Listelerin ve favorilerin kalır.

=== profiles-parental | setup | çocuklar,pin,yetişkin,18,profil,kim izliyor,kilit
# Profiller ve ebeveyn denetimi
Herkes için ayrı favoriler ve yetişkin içerikleri için bir PIN.
## Profil ekle
1. [[Ayarlar > Profiller]] bölümünü aç ve [[Profil ekle]] seç.
2. Uygulamanın her seferinde sormasını istiyorsan [[Başlangıçta sor: Kim izliyor?]] seçeneğini aç.
Her profilin kendi geçmişi, favorileri ve ebeveyn denetimi vardır. Liste herkes için aynıdır.
## Yetişkin içeriklerini gizle
1. [[Ayarlar > Ebeveyn kontrolü]] bölümünü aç.
2. [[Yetişkin içeriklerini gizle]] seçeneğini aç.
3. Kimsenin bunu tekrar kapatamaması için [[PIN belirle]] seç.
! Filtre, adlarda *XXX*, *Adult* ya da *18+* gibi kelimeleri arar. Her şeyi yakalayamaz. Çocuklar uygulamayı kullanmadan önce kendin kontrol et.
## Diğer profilleri kilitle
Kendi profiline *PIN ekle* ile bir PIN ver. Böylece yalnızca bu PIN ile açılabilir.

=== boomer-mode | setup | basit,kolay,ebeveynler,büyükanne,yaşlılar,büyük kutucuklar,çıkmak,takılmak
# Boomer Mode: ebeveynler ve büyükanne-büyükbaba için çok basit
Büyük kutucuklar, menü yok, arama yok. Sen kurarsın, onlar sadece seçer.
## Kurmak
1. [[Ayarlar > Boomer Mode]] bölümünü aç.
2. Kanalları seçmek için [[Choose channels …]] ile kanalları seç. Seçim yoksa favorilerin gösterilir.
3. Film ve dizileri ve kutucukların boyutunu seç.
4. [[Start Boomer Mode now]] ile başlat.
{img:boomer-mode|Boomer Mode}
## Nasıl çıkılır
**Geri tuşunu 10 saniye** basılı tut, sonra PIN'ini gir. Telefonda üstteki başlığa uzun dokun.

=== autostart | setup | televizyonla başlat,açılış,otomatik aç,izin,son kanal,başlangıç kanalı
# Televizyon açıldığında uygulamayı aç
İstersen doğrudan kanalına git.
## Televizyonla başlat
1. [[Ayarlar > Genel]] bölümünü aç ve [[Cihaz açıldığında başlat]] seçeneğini etkinleştir.
2. Bir izin eksikse [[Ayarı aç]] seç ve IPVIO Stream için *Diğer uygulamaların üzerinde göster* iznini ver.
! Bazı cihazlar, örneğin bazı Fire TV modelleri, bunu hâlâ engeller. Uygulama bunu değiştiremez.
## Bir kanalla başlat
- **Son kanal:** [[Ayarlar > Genel]] altında *Başlangıçta son kanalı oynat* seçeneğini aç.
- **Hep aynı kanal:** kanalda **OK**'yi basılı tut ve [[Başlangıç kanalı olarak ayarla]] seç.

=== backup-transfer | setup | yedek,geri yükleme,yeni televizyon,taşıma,ikinci cihaz,aktarma,dışa aktarma
# Her şeyi yeni bir televizyona taşı
Listelerini, favorilerini ve geçmişini yanında götür. Hesap gerekmez.
## Eski televizyonda
1. [[Ayarlar > Depolama > Yedekleme]] bölümünü aç.
2. [[Wi-Fi ile aktarımı başlat]] seç ve QR kodunu telefonunla okut.
3. Yedeği telefonuna indir. Girişleri saklamak istiyorsan listeleri de ekle.
## Yeni televizyonda
1. Uygulamayı kur. *Liste ekle* ekranında [[Başka cihazdan yedeği yükle]] seç.
2. Dosyayı telefonundan yükle. Uygulama yeniden başlar ve her şey orada olur.
{img:backup|Yedekleme sayfası}
! **Listeleri içeren** bir yedek parolalarını içerir. Kimseye gönderme.
Birkaç televizyonun her zaman senkron kalmasını mı istiyorsun? [Google Drive](google-drive) kullan.

=== google-drive | setup | senkronizasyon,bulut,google,birkaç televizyon,canlı senkron,parola,cihazlar
# Google Drive ile birden çok televizyonu senkron tut
Favoriler ve geçmiş seninle odadan odaya gider.
## Bağlan
1. [[Ayarlar > Depolama > Yedekleme]] bölümünü aç ve *Google Drive*'ı bul.
2. [[Google ile bağlan]] seç. Televizyon bir kod gösterir.
3. Telefonunda **google.com/device** adresini aç, kodu gir ve onayla.
4. *Canlı senkron*'u etkinleştir.
5. Her televizyonda aynısını yap.
## Listeler de mi?
Listeler ve API anahtarları yalnızca istersen kaydedilir. En az 8 karakterlik bir **senkronizasyon parolası** ile şifrelenirler. Tüm cihazlarda aynı parolayı kullan.
! Senkronizasyon parolasını unutursan Drive'daki listeler artık okunamaz. Biz bile okuyamayız.
Uygulama Drive'ında yalnızca kendi *IPVIO Stream Sync* klasörünü görür.

=== playlist-not-loading | fix | yükleniyor,başarısız,401,403,404,512,884,zaman aşımı,sunucu bulunamadı,xtream,stalker,kesildi
# Liste yüklenmiyor
Televizyondaki mesaj zaten çok şey anlatıyor.
## Televizyon ne gösteriyor?
? Mesajını seç
= Erişim reddedildi (401 ya da 403) {401 403}
Sunucu girişini kabul etmiyor.
1. Kullanıcı adını ve parolayı harf harf kontrol et. Büyük harfler önemlidir.
2. Aboneliğinin hâlâ aktif olup olmadığını kontrol et.
3. Giriş başka bir uygulamada çalışıyor mu? O zaman [bize bildir](report-problem). Bazı sağlayıcılar belirli uygulamaları engeller.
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
= Sonsuza kadar yükleniyor
Büyük listeler ilk seferde birkaç dakika sürebilir. Uzun süre bir şey olmuyorsa iptal et ve yalnızca kendi dillerini ve kategorilerini seç.
## Hâlâ bir şey yok mu?
Girişi başka bir cihazda dene. Orada da başarısız olursa yalnızca sağlayıcın yardımcı olabilir.

=== channel-not-playing | fix | kanal,siyah ekran,başlamıyor,bağlantı kesildi,yeniden deneniyor,maksimum bağlantı,401,403,458,çevrimdışı
# Bir kanal ya da film oynamıyor
Önce tek bir kanal mı yoksa hepsi mi olduğunu anla.
## Ne oluyor?
? Tek kanal mı yoksa hepsi mi?
= Yalnızca bu kanal ya da film
Muhtemelen sağlayıcıda kesinti var.
1. Birkaç dakika bekle ve tekrar dene.
2. Kanalda **OK**'yi basılı tut ve varsa başka bir [[Kalite]] seç.
3. [[Ayarlar > Listeler]] altında [[Yeniden yükle]] seç. Sağlayıcı adresi değiştirmiş olabilir.
= Tüm kanallar
1. İnterneti başka bir uygulamayla kontrol et.
2. Başka bir cihazda mı izliyorsun? Birçok abonelik yalnızca **bir bağlantıya** izin verir. Orada durdur ve bir dakika bekle.
3. Aboneliğinin süresinin dolup dolmadığını kontrol et: sağlayıcın gönderiyorsa [[Ayarlar > Listeler]] tarihi gösterir.
4. VPN açık mı? Test etmek için kapat ya da sağlayıcın istiyorsa aç.
= Filmler çalışıyor, canlı TV çalışmıyor
Çoğu zaman tüm bağlantılar kullanımdadır. [[Ayarlar > Oynatıcı > Network and frame rate]] altında [[Ana ekranda canlı önizleme]] seçeneğini kapat. Bu ikinci bir bağlantı kullanır.
= Ses var ama ekran siyah
Cihazın bu video biçimini desteklemiyor olabilir. Daha düşük bir [[Kalite]] dene. *Tunneled playback*'i açtıysan tekrar kapat.
= Sürekli "Connection lost, retrying" yazıyor
Akış kopuyor. [Görüntü takılıyor ya da duruyor](buffering) sayfasına git.
## Televizyon hangi mesajı gösteriyor?
? Mesajını seç
= Erişim reddedildi (401 ya da 403) {401 403}
1. Aboneliğini kontrol et. Süresi dolmuş olabilir: sağlayıcın gönderiyorsa [[Ayarlar > Listeler]] tarihi gösterir.
2. Kullanıcı adını ve parolayı kontrol et. Sağlayıcın yenilerini verdi mi? O zaman listede değiştir.
3. Test etmek için VPN'i kapat ya da sağlayıcın istiyorsa aç.
= Bu kanal ya da başlık erişimi reddediyor (403) {geo}
Girişin doğru. Bu genellikle yalnızca bazı ülkelerde ya da yalnızca yayıncının web sitesinde kullanılabilir. Başka bir kanal dene. Bu da başarısız olursa *Erişim reddedildi* bölümüne bak.
= Artık yok (404 ya da 410) {404 410}
Sağlayıcın kaldırdı ya da taşıdı. [[Ayarlar > Listeler]] altında [[Yeniden yükle]] seç ve tekrar dene.
= Maksimum bağlantıya ulaşıldı (429, 458, 509) {429 458 509}
1. Tüm cihazlarında IPVIO'yu ve diğer oynatıcıları durdur.
2. Bir dakika bekle ve tekrar dene.
3. Sık oluyor mu? [[Ayarlar > Oynatıcı > Network and frame rate]] altında [[Ana ekranda canlı önizleme]] seçeneğini kapat. Bu ikinci bir bağlantı kullanır.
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
! Mesajın burada yok mu? [Hata mesajları ne anlama gelir](error-messages) sayfasına bak.

=== error-messages | fix | hata,kod,401,403,404,410,429,458,509,512,500,503,sertifika,biçim,hatalı
# Hata mesajları ne anlama gelir?
Numaranı ya da metnini bul. Hataların çoğu uygulamadan değil, sağlayıcıdan kaynaklanır.
| Mesaj | Anlamı | Ne yapmalı |
| 401 / 403 Erişim reddedildi | Giriş yanlış ya da abonelik süresi dolmuş | Girişi kontrol et, sağlayıcıya sor |
| 404 / 410 Artık yok | Kanal ya da başlık kaldırıldı | Listeyi [yeniden yükle](playlist-not-loading) |
| 429 / 458 / 509 Maksimum bağlantı | Aynı anda çok fazla cihaz | Diğer cihazları durdur, bir dakika bekle |
| 512 Bağlantı reddedildi | Sunucu adresi eski ya da engelli | Güncel adresi iste |
| 500 ile 599 arası | Sağlayıcının bir sorunu var | Daha sonra tekrar dene |
| Sağlayıcıya bağlantı yok | İnternet ya da sunucu kapalı | İnterneti, modemi ve VPN'i kontrol et |
| Sertifika eşleşmiyor | Adres sunucuya uymuyor | Güncel adresi iste |
| Bu video biçimi oynatılamıyor | Bu cihaz için fazla | Daha düşük kalite seç, 4K yerine HD |
| Akış hatalı ya da desteklenmiyor | Bozuk akış | Başka kalite ya da kanal dene |
| Boş depolama alanı yetersiz | Televizyon dolu | Kullanmadığın uygulamaları sil |
| İçerik bellek için çok büyük | Liste çok büyük | [Daha az dil yükle](categories-languages) |
## Kim çözebilir?
Uygulama yalnızca sağlayıcının gönderdiğini gösterir. 401, 403, 458, 512 ve 5xx için yalnızca sağlayıcı yardımcı olabilir.

=== buffering | fix | takılma,gecikme,arabellek,donma,yavaş internet,yükleniyor dönen simge,4k,titreme,wifi
# Görüntü takılıyor ya da duruyor
Genellikle bağlantıdır. Bunu şu sırayla dene.
## Hızlı test
1. **Başka bir kanal** dene. O sorunsuz çalışıyorsa ilk kanal sorunludur.
2. Daha düşük bir **kalite** seç. 4K çok hız ister.
3. Televizyonu modemin yakınına getir ya da bir **ağ kablosu** kullan.
4. Modemi ve televizyonu yeniden başlat.
## Yardımcı olan ayarlar
| Ayar | Nerede |
| Daha büyük arabellek | [[Ayarlar > Oynatıcı > Network and frame rate > Buffer (for slow internet)]] |
| Mola sonrası daha uzun bekleme | [[Ayarlar > Oynatıcı > Network and frame rate > Automatic retries]], *Daha fazla* seç |
| Kaliteyi sınırla | [[Ayarlar > Oynatıcı > Kaynak ve kalite]] |
| Zayıf bir çubuğu rahatlat | [[Ayarlar > Genel > Cihaz performansı > Zayıf cihaz]] |
## Yalnızca akşamları mı?
O zaman sağlayıcı ya da internet hattın aşırı yüklüdür. Daha büyük bir arabellek biraz yardımcı olur. Gerisi sağlayıcıya bağlıdır.
## Filmlerde görüntü yükleme olmadan titriyor mu?
Aynı oynatıcı sayfasında [[Kare hızını eşle]] seçeneğini aç.

=== no-sound | fix | ses,ses kanalı,sessiz,kısık,sessizlik,ses seviyesi,ac3,dts,dolby,soundbar,yüksek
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

=== guide-empty | fix | epg yok,boş rehber,yanlış program,yanlış saat,xmltv,bilgi yok,saat dilimi
# TV rehberi boş ya da yanlış
Üç farklı neden, üç hızlı çözüm.
? Ne yanlış?
= Rehber tüm kanallarda boş
1. Listeyi yükledikten sonra birkaç dakika bekle.
2. [[Ayarlar > Canlı TV ve rehber]] bölümünü aç ve *TV programı (EPG)* altında [[Yeniden yükle]] seç.
3. Hâlâ boş mu? Sağlayıcın rehber göndermiyor olabilir. **XMLTV adresi** varsa onu oraya gir ve [[Kaydet ve yükle]] seç.
= Yalnızca bazı kanallar boş ya da yanlış program gösteriyor
1. Kanalda **OK**'yi basılı tut.
2. [[TV rehberi seç …]] seçeneğini seç.
3. Adı biraz farklı olsa bile eşleşen kanalı seç.
= Tüm saatler saatlerce kaymış
[[Ayarlar > Dil ve bölge]] altında [[Saat dilimi]] ayarını kontrol et.

=== titles-missing | fix | eksik,bulunamadı,arama,kanallar gitti,diziler,bölümler,kategoriler eksik,kayboldu
# Kanallar, filmler ya da diziler eksik
Çoğu zaman yalnızca filtrelenmişlerdir.
## Şu sırayla kontrol et
1. **Diller:** [[Ayarlar > Türler ve kategoriler > İçerik dilleri]] bölümünü aç. Dil açık mı?
2. **Kategoriler:** kategori [[Kategorileri göster ve gizle]] altında gizli mi?
3. **Ebeveyn denetimi:** [[Yetişkin içeriklerini gizle]] başlıkları yanlışlıkla da gizleyebilir.
4. **Eklerken seçim:** [[Ayarlar > Listeler > İçerik seç]] bölümünü aç. Bir şeyi atladın mı?
5. **Yenile:** [[Ayarlar > Listeler]] altında [[Yeniden yükle]] seç.
## Hâlâ eksik mi?
[[Ayarlar > Listeler]] altında [[Listeyi sıfırdan yeniden yükle]] seç. Favorilerin ve girişlerin kalır.
## Bir Stalker portalı kullanıyorsun
Uygulama başta her kategorinin yalnızca bir kısmını yükler. **Aramayı** kullan: portaldaki başlıkları da bulur.
## Yeniden başlattıktan sonra listen kayboldu
En son sürüme güncelle ve listeyi tekrar yükle. Tekrar olursa lütfen [bize bildir](report-problem).

=== app-slow | fix | yavaş,gecikme,ağır,çökme,bellek,fire tv stick,donma,depolama,önbellek
# Uygulama yavaş ya da çöküyor
Küçük çubuklarda bellek azdır. Bu adımlar en çok yardımcı olur.
1. [[Ayarlar > Genel > Cihaz performansı]] bölümünü aç ve [[Zayıf cihaz]] seç. Bu, animasyonları ve önizlemeleri kapatır.
2. [daha az dil ve kategori yükle](categories-languages). Büyük listelerde bu her şeyden çok yardımcı olur.
3. Televizyonu yeniden başlat: on saniye fişini çek.
4. Depolama alanı aç. Kullanmadığın uygulamaları sil ve [[Ayarlar > Depolama > Önbellek]] altında önbelleği boşalt.
5. [En son sürümü kur](update-fails).
! Bir güncellemeden sonra uygulama listeni arka planda bir kez sıralar. Birkaç dakika açık bırak.
Hâlâ çöküyor mu? [Raporu bize gönder](report-problem). Neyin olduğunu gösterir.

=== phone-page | fix | qr,sayfa açılmıyor,yanlış kod,kilitli,bağlı değil,wifi,misafir ağı
# Telefon sayfası açılmıyor
Çoğu durumda telefon ve televizyon aynı ağda değildir.
## Bunları kontrol et
1. Telefon ve televizyon **aynı Wi-Fi**'de. Misafir ağı ya da mobil veri değil.
2. Telefonda **VPN kapalı**.
3. Uygulama televizyonda **açık**.
4. QR kodunun altındaki adresi gösterildiği gibi ve *http://* ile birlikte elle yaz.
| Mesaj | Ne yapmalı |
| Yanlış kod | Televizyondaki 4 haneli kodu yeniden oku |
| Kilitli | Çok fazla yanlış kod girildi. Bir dakika bekle |
| Cihaz bir Wi-Fi'ye bağlı değil | Önce televizyonu ev ağına bağla |
## Hâlâ bir şey yok mu?
Bazı modemler cihazları birbirinden ayırır. Modemde *AP isolation* ya da *client isolation* ara ve kapat.

=== update-fails | fix | güncelleme,kurulum,imza,play protect,engellendi,zararlı,bilinmeyen kaynaklar,kurulamadı
# Güncellemeyi kur ya da başarısız olanı düzelt
Eski sürümün üzerine kurduğunda listelerin ve favorilerin kalır.
## Güncelleme
1. [[Ayarlar > IPVIO Stream hakkında]] bölümünü aç.
2. Güncelleme ara ve [[İndir ve yükle]] seç.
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

=== privacy | about | gizlilik,veri,izleme,çerez,güvenlik,şifreleme,trakt,depolama,parola
# Gizlilik ve güvenlik
Uygulamanın ve bu web sitesinin verilerinle ne yaptığı.
## Uygulama
IPVIO Stream ücretsiz ve açık kaynaklıdır (GPL-3.0). Kendi hesapları ve kendi sunucusu yoktur. Geliştirici verilerini almaz; uygulamada analiz ya da reklam yoktur.
## Cihazında kalanlar
- Oynatma listeleri ve giriş bilgileri, favoriler, izleme geçmişi, ayarlar ve API anahtarları yalnızca cihazında saklanır.
- Oynatma listesi adresleri ve giriş bilgileri, cihazda Android keystore varsa onunla şifrelenir. Keystore yoksa şifresiz saklanır.
- Yedek dosyası yalnızca sen istersen oluşturulur. Nereye gideceğini sen seçersin: bir dosya, telefonun ya da açarsan kendi Google Drive'ın.
## Uygulamanın bağlandığı yerler
- **Oynatma listesi sağlayıcın** içeriği oynatmak ve listelemek için gereken istekleri alır.
- **GitHub**: uygulama güncellemeleri orada kontrol eder.
- **TMDB, OMDb ve altyazı servisleri** yalnızca senin girdiğin anahtarlarla kullanılır. Aradığın başlıkları alırlar. TheIntroDB anahtar gerektirmez.
- **MDBList** (isteğe bağlı): bir anahtarla uygulama, puanlar ve liste öğeleri almak için başlık kimliklerini ve liste adreslerini api.mdblist.com'a gönderir. Anahtar yoksa hiçbir şey gönderilmez. Anahtar cihazda şifrelenir ve yedeklere dahil edilmez.
- **Xtream yedek sunucuları** kendi listelerinin girişini alır. Yalnızca güvendiğin adresleri ekle.
## Trakt (isteğe bağlı)
IPVIO Stream Trakt kullanır ama Trakt tarafından onaylanmamış ya da sertifikalandırılmamıştır. [[Ayarlar > Import & Trakt]] altında bağlayana kadar kapalıdır.
- Uygulama izlediğin film ve bölümleri ile izleme listeni okur. **Yalnızca okur**, Trakt hesabını asla değiştirmez.
- Başlıklar cihazındaki listenle eşleştirilir. Trakt dışında hiçbir yere bir şey gönderilmez.
- trakt.tv'ye telefonundan giriş yaparsın. Trakt sonra telefonu bu sitenin [bir sayfasına](https://emrodev.github.io/IPVIO-Stream/trakt-callback/) yönlendirir; bu sayfa yalnızca tek kullanımlık bir kod gösterir ve hiçbir şey saklamaz ya da göndermez.
- Erişim ve yenileme belirteçleri Android keystore ile şifrelenir. Keystore yoksa hiçbir şey saklanmaz ve giriş reddedilir. Belirteçler yedek dosyasına dahil edilmez.
- Aynı sayfadaki [[Bağlantıyı kes]] belirteci Trakt'ta iptal eder ve cihazdan siler.
## Bilmen gerekenler
- **Telefonla uzaktan kumanda** sayfaları yerel ağında düz HTTP kullanır ve yalnızca 4 haneli bir kodla korunur. Yalnızca kendi güvendiğin Wi-Fi'nde kullan. Kodu bilen, örneğin parola içerebilen liste adreslerini görebilir ve değiştirebilir.
- **Şifresiz bağlantılara** uygulamada izin verilir, çünkü birçok IPTV sağlayıcısı akışlarını düz HTTP ile sunar.
- **Sertifika sorunları:** bir sertifika sunucu adıyla eşleşmezse uygulama uyarı vermeden HTTPS'ten HTTP'ye geçebilir. Bu, Stalker girişi için kullanılır; bu yüzden giriş bilgileri şifresiz gönderilebilir.
- **VPN:** henüz kill switch yok. Tünel koparsa trafik VPN olmadan devam eder.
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

=== quick-start-pc | start | pc,bilgisayar,telefonsuz,emülatör,klavye,android studio,windows,mac,linux,başlangıç,kurulum
# Bilgisayarda hızlı başlangıç (telefonsuz)
! IPVIO Stream hiçbir içerik sağlamaz. IPTV sağlayıcısı olmadan kanal, film veya dizi yoktur. Uygulama yalnızca bir oynatıcıdır.
Yanınızda telefon yoksa bu kılavuzu kullanın. Her şey bilgisayar klavyesiyle yazılır. Uygulama bilgisayarınızda bir Android TV emülatöründe çalışır. Tüm emülatörleri test etmedik, bu yüzden ayrıntılar sizinkinde farklı olabilir.
Klavye yerine telefonla: TV'de QR kodu telefonunuzla tarayın ve adresi orada yazın. Diğer adımlar aynıdır.
## 1. Liste adresinizi alın
Sağlayıcınız bir web adresi (M3U) ya da sunucu, kullanıcı adı ve şifre (Xtream) verir. Bunlardan biri olmadan uygulama kanal göstermez.
Sadece denemek mi istiyorsunuz? Herkese açık test listesini kullanın: https://iptv-org.github.io/iptv/index.m3u
Bu, bir topluluk projesinden ücretsiz ve herkese açık bir listedir. İnternetten yaklaşık 11.000 kanal içerir, yalnızca örnekler değil. Listeyi biz işletmiyoruz; birçok kanal çalışmayı durdurur veya değişir. Yalnızca uygulamayı denemek için kullanın.
## 2. Bir Android TV emülatörü başlatın
Bilgisayarınızda komut satırından ya da Android Studio'dan bir Android TV emülatörü başlatın. Açık bırakın.
## 3. Uygulamayı emülatöre kurun
Proje sayfasındaki en son sürümden IPVIO-Stream.apk dosyasını indirin. **adb install IPVIO-Stream.apk** komutuyla emülatöre kurun.
## 4. Add playlist'i açın
Emülatörde IPVIO Stream'i başlatın ve [[Add playlist]] seçin.
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 5. Listeyi klavyeyle girin
[[Enter it here]], sonra [[M3U link]] (veya [[Xtream-Login]]) seçin. Adresi veya giriş bilgilerini bilgisayar klavyesiyle yazın. [[Add]] seçin. Ardından TV, QR kodlu "Choose on the phone" penceresini gösterir. Burada telefona gerek yok: pencereyi kapatıp devam etmek için [[Choose on the TV]] seçin.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 6. Ülkeleri seçin ve kanalları yükleyin
TV "Which countries do you want to watch?" ekranını gösterir. Seçeneklerden birini seçin: [[Download]], [[Choose on the phone]], [[Choose single categories]] veya [[Load everything]]. Yalnızca ihtiyacınız olan ülkeleri seçmek için [[Choose single categories]] seçin. Daha az ülke daha hızlı yüklenir. Sonra kanal listesinin görünmesini bekleyin.
{img:quick-countries|The country screen}
## 7. Bir şey olmazsa
- **"Not found (404) or server not found"**: Adres yanlış olabilir ya da emülatör sunucuya ulaşamıyordur. Adresi harf harf kontrol edin. Ayrıntılar: [Liste yüklenmiyor](playlist-not-loading).
