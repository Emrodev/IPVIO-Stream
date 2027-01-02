=== install | start | télécharger,apk,fire tv,firestick,google tv,android tv,downloader,4200542,vega
# Installer l'app sur Fire TV ou Android TV
Deux minutes avec l'app gratuite Downloader. Aucun compte n'est nécessaire.
## Quel appareil avez-vous ?
? Choisissez votre appareil pour voir comment installer
= Fire TV
Certains nouveaux modèles de Fire TV utilisent Vega OS au lieu d'Android. Les apps Android comme celle-ci ne peuvent pas y être installées.
1. Ouvrez la boutique d'applications de votre télé et installez **Downloader** (par AFTVnews).
2. Ouvrez Downloader et saisissez le code **4200542**. Le fichier de l'app se télécharge.
3. La télé demande une autorisation. Autorisez [[Install unknown apps]] pour Downloader.
4. Choisissez **Install**, puis **Open**.
**Où se trouve l'autorisation ?** Ouvrez [[Settings > My Fire TV > Developer options > Install unknown apps]] et activez Downloader. Si vous ne voyez pas *Developer options*, ouvrez [[My Fire TV > About]] et appuyez sept fois sur OK au-dessus du nom de votre appareil.
= Google TV, Android TV ou boîtier Android
1. Ouvrez la boutique d'applications de votre télé et installez **Downloader** (par AFTVnews).
2. Ouvrez Downloader et saisissez le code **4200542**. Le fichier de l'app se télécharge.
3. La télé demande une autorisation. Autorisez [[Install unknown apps]] pour Downloader.
4. Choisissez **Install**, puis **Open**.
**Où se trouve l'autorisation ?** Ouvrez les réglages de la télé et cherchez [[Apps > Security & restrictions > Unknown sources]]. Activez Downloader. Les noms varient un peu selon la marque.
= Téléphone ou tablette Android
Téléchargez le fichier depuis la [page des versions](https://github.com/Emrodev/IPVIO-Stream/releases/latest) dans votre navigateur, ouvrez-le et autorisez l'installation.
= Fire TV avec Vega OS
**IPVIO ne fonctionne pas ici.** Vega OS n'est pas Android. Les apps Android comme celle-ci ne peuvent pas y être installées.
= TV Samsung (Tizen) ou TV LG (webOS)
**IPVIO ne fonctionne pas ici.** Il n'existe pas de version pour Samsung Tizen ni pour LG webOS.
= Apple TV
**IPVIO ne fonctionne pas ici.** Il n'existe pas de version pour Apple TV.
! Il faut Android 7.0 ou plus récent.
Vous voulez être sûr du fichier ? [Vérifiez l'APK](verify-apk).
Étape suivante : [ajoutez votre playlist](add-playlist).

=== add-playlist | start | m3u,xtream,stalker,mac,identifiant,lien,url,portail,démo,ajouter une playlist,quel lien,user agent,identifiant,numéro de série,device id,pays,ranger la playlist,drm,clearkey,widevine,incomplète
# Ajoutez votre playlist
IPVIO est seulement un lecteur. Les chaînes viennent de votre propre playlist.
! L'app ne contient ni chaînes, ni films, ni séries, et nous ne pouvons pas vous donner de lien. Vos identifiants viennent de votre fournisseur IPTV.
## Que vous a donné votre fournisseur ?
? Choisissez ce que vous avez
= Une adresse web (M3U)
1. Choisissez [[Saisir ici]], puis [[Lien M3U]].
2. Saisissez l'adresse complète, avec *http://* ou *https://*.
3. Choisissez [[Ajouter]].
= Serveur, nom d'utilisateur et mot de passe (Xtream)
1. Choisissez [[Saisir ici]], puis [[Xtream-Login]].
2. Saisissez le serveur, le nom d'utilisateur et le mot de passe. Les majuscules comptent.
3. Choisissez [[Ajouter]].
= Adresse du portail et adresse MAC (Stalker)
1. Choisissez [[Saisir ici]], puis [[Portail Stalker]].
2. Saisissez l'adresse du portail et l'adresse MAC, par exemple *00:1A:79:12:34:56*.
3. Choisissez [[Ajouter]].
Le portail refuse la connexion ? Ouvrez [[Avancé]] et passez *Champs vides : Automatique* à *Champs vides : Envoyer vide*. Faites-le seulement si votre fournisseur l'exige ou si la connexion échoue autrement.
= Un fichier
Choisissez [[Saisir ici]], puis [[Fichier de l’appareil]]. Si votre télé n'a pas de sélecteur de fichiers, [envoyez le fichier depuis votre téléphone](phone-setup).
= Rien pour l'instant
Choisissez [[Continuer sans playlist]]. Une démo avec des chaînes d'exemple s'ouvre, pour que vous puissiez regarder d'abord. Rien n'est enregistré.
{img:add-playlist|L'écran Ajouter une playlist}
## La saisie est trop longue ?
Scannez le code QR à côté du formulaire et [tapez sur votre téléphone](phone-setup). C'est le moyen le plus simple.
## Ne choisissez que ce dont vous avez besoin
L'app demande quels pays et catégories charger. Au début, tout est sélectionné : retirez ce que vous ne voulez pas. L'app démarre alors plus vite et utilise moins de mémoire. Vous pouvez changer cela plus tard sous [[Réglages > Playlists > Choisir le contenu]].
## Cas particuliers
- **Votre fournisseur n'accepte qu'une certaine app :** ouvrez [[Avancé]] et réglez l'identifiant sur *Identifiant : personnalisé*. Plus tard, vous le trouvez sous [[Réglages > Playlists > Modifier]].
- **Chaînes protégées :** les chaînes avec ClearKey fonctionnent. Widevine et PlayReady non. Ces flux ne peuvent pas être téléchargés.
- **Trop de choses dans la liste :** [[Réglages > Playlists > Nettoyer la playlist]] vous aide à ranger. [Comment ça marche](categories-languages)
- **Votre propre serveur à la maison :** [Jellyfin et Tvheadend](own-servers)
Ça ne charge pas ? Allez à [La playlist ne se charge pas](playlist-not-loading).
[Tirez le meilleur parti d'IPVIO](best-setup)

=== best-setup | start | meilleurs réglages,conseils,astuces,recommandé,premiers pas,configurer,optimiser,personnaliser,blog,comment utiliser,profil enfant,liste des étapes
# Tirez le meilleur parti d'IPVIO
Configurez l'app une fois, dans le bon ordre, et elle semblera faite pour vous.
! IPVIO Stream ne fournit aucun contenu. Sans fournisseur IPTV, il n'y a ni chaînes, ni films, ni séries. L'application est seulement un lecteur.
Vous n'avez pas à tout faire. Prenez ce qui vous plaît et sautez le reste. Peu de temps ? Les étapes 1 à 3 changent le plus de choses.
## 1. Ajoutez votre playlist et ne gardez que ce que vous regardez
Sans playlist, il n'y a rien à voir, alors [ajoutez-la d'abord](add-playlist). Faites ensuite le tri tout de suite. Quelles langues parlez-vous ? Quelles catégories n'ouvrirez-vous jamais ? Tout ce que vous laissez de côté rend l'app plus rapide et plus claire.
- Vous avez changé d'avis ? Choisissez à nouveau avec [[Playlists > Choisir le contenu]] dans les réglages.
- Masquez des catégories sous [[Réglages > Genres et catégories > Afficher et masquer les catégories]], ou laissez [[Réglages > Playlists > Nettoyer la playlist]] vous aider.
- Réglez la fréquence de mise à jour de la playlist sous [[Réglages > Playlists > Mettre à jour automatiquement]]. Une fois par jour est un bon début.
## 2. Prenez votre téléphone, pas la télécommande
Trier, écrire et choisir des favoris va beaucoup plus vite sur le téléphone. Ouvrez [[Recherche par téléphone]] en bas du menu et scannez le code QR. Aucune app nécessaire. [Comment connecter votre téléphone](phone-setup)
{img:shots/29-phone-setup-s|Configuration sur le téléphone : playlists, catégories, équipes préférées et clés API}
## 3. Vous aimez les films et les séries ? Saisissez les clés API
Les clés sont gratuites et apportent affiches, descriptions, notes et sous-titres. Beaucoup d'extras plus bas ont besoin de la clé TMDB. Saisissez-les sur le téléphone sous [[Configuration > Clés API]] ou sur la télé sous [[Réglages > Clés API]].
| Clé | Ce que vous obtenez |
| TMDB | Affiches, descriptions, distribution, bandes-annonces, Discover et catégories intelligentes |
| OMDb | Notes d'IMDb et de Rotten Tomatoes |
| OpenSubtitles, SubDL | [Sous-titres à télécharger](find-subtitles) |
| MDBList | D'autres notes, par exemple Metacritic et Letterboxd |
Redémarrez ensuite l'app une fois. [Où obtenir les clés](posters-ratings)
## 4. Des films et des séries à votre goût
- **Discover :** indiquez votre humeur et votre temps, et il propose des titres de votre propre playlist. Idéal pour trouver des films que vous ne saviez pas avoir. Activez-le sous [[Réglages > Discover]].
- **Catégories intelligentes :** braquages, prison, voyages dans le temps, slashers et bien d'autres que les genres habituels n'ont pas. Elles sont sous [[Réglages > Genres et catégories > Catégories intelligentes]].
- **Titres propres :** [[Réglages > Genres et catégories > Nettoyer les titres]] masque les préfixes comme *DE |* devant les noms.
- **Fan d'anime ?** Activez l'[[Espace anime]]. Il a sa propre entrée dans le menu. L'interrupteur se trouve sur la page des catégories intelligentes.
- **Des enfants à la maison ?** L'[[Espace enfants]], sur la même page, ne montre que des titres pour enfants et pour la famille jusqu'à l'âge choisi.
- **Vos listes :** importez votre watchlist Letterboxd ou votre MyAnimeList, ou connectez Trakt, sous [[Réglages > Import et Trakt]].
- **Directement aux catégories :** vous n'avez pas besoin des pages d'accueil Films et Séries ? Activez [[Films et séries directement vers les catégories]] sous [[Réglages > Général > Au démarrage]].
{img:shots/13-discover-suggestion-s|Discover propose un titre de votre playlist}
! L'espace enfants n'est pas un verrou. Le reste de l'app reste ouvert. Pour un espace fermé, ajoutez un [profil enfant](profiles-parental).
**La lecture s'arrête sans cesse ?** Utilisez le bouton de téléchargement sur la page d'un film ou d'un épisode et regardez-le plus tard sans pause de chargement. Ne téléchargez que ce que vous avez le droit de télécharger et vérifiez les conditions de votre fournisseur.
## 5. Rangez la TV en direct
1. Sur le téléphone, ouvrez [[Configuration > Catégories Live TV]]. Placez vos catégories en haut et masquez les autres.
2. Cherchez vos chaînes sur le téléphone et touchez l'étoile. Elles sont maintenant dans vos [favoris](favorites). Sur la télé, maintenez plutôt **OK** sur la chaîne.
3. Vous n'avez pas besoin des catégories de l'app pour le sport, les films, les documentaires, les enfants, les infos et la musique ? Désactivez [[Catégories de genre dans Live TV]] sous [[Réglages > TV en direct et guide > Chaînes]].
4. Sur la même page, [[Regrouper les qualités des chaînes]] décide si HD, FHD et 4K d'une chaîne partagent une seule ligne.
5. Vous avez votre propre adresse XMLTV ? Saisissez-la sous [[Réglages > TV en direct et guide > Programme TV]]. Elle comble les trous du guide TV.
6. Choisissez les boutons du lecteur à afficher, et leur ordre, sous [[Réglages > TV en direct et guide > Commandes]].
{img:shots/03-live-list-s|La liste des chaînes en TV en direct}
## 6. Composez votre Sports Hub
Matchs en direct, calendrier, ligues et classements au même endroit. Il devient vraiment bon quand il ne montre que votre sport.
1. Sous [[Réglages > Sports Hub > Sports]], désactivez tous les sports que vous ne regardez pas. [[Compétitions]] fait de même pour les ligues et les coupes.
2. Ouvrez le Sports Hub, allez à votre équipe et choisissez [[Ajouter aux favoris]]. Sur le téléphone, c'est sous [[Configuration > Équipes préférées]].
3. Faites de même avec vos ligues préférées.
4. Avec [[Personnaliser le Sports Hub]], vous triez les onglets ou les masquez. [Tout sur le Sports Hub](sports-hub)
{img:shots/34-sports-favorites-s|Vos équipes et vos ligues dans le Sports Hub}
Vous ne regardez pas de sport du tout ? Masquez le Sports Hub dans le menu, voir l'étape 8.
## 7. Réglez le son et les sous-titres une fois pour toutes
Tout cela se trouve sous [[Réglages > Audio et sous-titres]].
- Choisissez votre langue sous [[Piste audio]]. L'app la prend ensuite toute seule.
- Vous préférez la version originale ? Activez [[Langue originale en premier]].
- Vous voulez toujours des sous-titres ? Mettez [[Sous-titres]] sur [[Toujours activés]] et choisissez la langue.
- Choisissez la taille, la couleur et le fond sous [[Style des sous-titres]]. Vous voyez le résultat aussitôt.
## 8. Faites-la belle
Vous voyez l'app tous les jours, alors choisissez quelque chose qui vous plaît.
- **Couleurs et style :** [[Réglages > Design et couleur]]. Les [[Thèmes prêts à l'emploi]] changent toute l'apparence d'un coup.
- **Menu :** masquez ce que vous n'utilisez jamais et triez le reste sous [[Réglages > Menu]].
- **Page d'accueil :** choisissez vos rangées sous [[Réglages > Personnaliser l’accueil]].
{img:shots/24-design-colour-s|Design et couleur avec aperçu en direct}
## 9. Quelques réglages qui valent le détour
- **Bandes-annonces :** elles sont désactivées sur les nouvelles installations. Activez-les pour l'écran d'accueil ou pour la page d'un film ou d'une série sous [[Réglages > Général > Bande-annonce]].
- **Pas d'économiseur d'écran :** [[Garder l'écran allumé pendant la navigation]], sous [[Réglages > Général > Commandes]], garde la télé allumée tant que l'app est ouverte. Pratique si vous quittez la pièce un instant. En général, c'est déjà activé.
- **DNS et VPN :** vous pouvez définir votre propre serveur DNS ou [utiliser un VPN](vpn) sous [[Réglages > Général > DNS & VPN]]. La plupart des gens n'en ont pas besoin.
## 10. Plusieurs télés ? Gardez-les synchronisées
Connectez Google Drive sous [[Réglages > Sauvegarde > Google Drive]] et activez *Live sync* sur chaque appareil. Les favoris et l'historique sont alors les mêmes partout. [Comment configurer Google Drive](google-drive)
C'est tout. Bon visionnage !

=== phone-setup | start | téléphone,code qr,télécommande,clavier,saisie,scanner,code à 4 chiffres,smartphone,recherche,code à 6 chiffres,écrire avec le téléphone,coller,dicter,touches de couleur
# Utilisez votre téléphone pour saisir, chercher et commander
Scannez un code QR, et votre téléphone devient clavier et télécommande. Aucune app n'est nécessaire sur le téléphone.
## Se connecter
1. Vérifiez que le téléphone et la télé sont sur le **même Wi-Fi**.
2. Sur la télé, ouvrez [[Recherche par téléphone]] en bas du menu. Sur une télé neuve, utilisez le code QR de l'écran *Ajouter une playlist*.
3. Scannez le code QR avec l'appareil photo de votre téléphone.
4. Saisissez le **code à 6 chiffres** affiché sur la télé. Le téléphone le retient jusqu'au redémarrage de l'app sur la télé.
{img:phone-remote|La télécommande sur le téléphone}
## Ce que vous pouvez faire
- **Télécommande :** flèches, OK, volume, chaînes, pause et sauts. Pendant la lecture, vous pouvez aussi changer l'audio et les sous-titres ou chercher des sous-titres en ligne.
- **Recherche :** trouvez un film, une série ou une chaîne et lancez-la sur la télé.
- **Réglages :** ajoutez, modifiez et supprimez des playlists, triez et masquez des catégories, saisissez des clés API, attribuez les touches de couleur, changez la langue.
## Écrire sur la télé avec le clavier du téléphone
1. Connectez le téléphone une fois, comme ci-dessus.
2. Sur la télé, allez sur un champ de saisie, par exemple la recherche.
3. Le téléphone affiche *Écrire avec le téléphone*. Tapez, collez ou dictez, puis choisissez *Terminé*.
Les mots de passe, clés et adresses déjà présents sur la télé ne s'affichent jamais sur le téléphone. Ce que vous tapez les remplace. Un code PIN se saisit uniquement avec la télécommande de la télé.
## Envoyer une playlist depuis le téléphone
Laissez la page du téléphone ouverte après l'envoi. Quand la télé demande le contenu, vous le choisissez directement là.
! La connexion reste dans votre réseau domestique et n'est pas chiffrée. Ne l'utilisez pas sur un Wi-Fi public.
La page ne s'ouvre pas ? Allez à [La page du téléphone ne s'ouvre pas](phone-page).

=== remote-keys | start | télécommande,touches,boutons,appui long,maintenir ok,menu,zapping,raccourci,chiffres,touches de couleur,touche rouge,verte,jaune,bleue,attribuer,personnaliser les touches,réinitialiser les touches
# Ce que font les touches de la télécommande
L'astuce la plus utile : maintenez OK. Un menu s'ouvre presque partout.
{remote}
## L'astuce : maintenir OK
Maintenez **OK** une demi-seconde sur une chaîne, un film, une catégorie ou une liste. Un menu s'ouvre avec *Ajouter aux favoris*, *Monter* et plus. Si votre télécommande a une **touche menu**, elle fonctionne aussi.
## Pendant la TV en direct
| Touche | Ce qui se passe |
| Haut / Bas | Chaîne précédente ou suivante |
| Gauche | Liste des chaînes |
| Droite | Guide TV |
| OK | Afficher les commandes |
| Maintenir OK ou appuyer sur 0 | Retour à la dernière chaîne |
| Chiffres | Aller à ce numéro de chaîne |
| Rouge, vert, jaune, bleu | Rien au début. Vous choisissez la fonction |
## Pendant la lecture d'un film
| Touche | Ce qui se passe |
| Gauche / Droite | Retour ou avance |
| OK | Pause et reprise |
| Haut / Bas | Afficher les commandes |
| 0 à 9 | Aller de 0 % à 90 % |
Haut et Bas sont inversés pour vous ? Changez cela sous [[Réglages > TV en direct et guide > Commandes]].
## Donnez votre propre fonction aux touches
Les touches de couleur, OK maintenu, les flèches maintenues dans le lecteur de TV en direct et des touches comme Info, Guide et Menu peuvent faire ce que vous voulez.
1. Ouvrez [[Réglages > Général > Télécommande]].
2. Choisissez une touche, puis [[Appui]] ou [[Maintenir]], puis la fonction. Par exemple *Dernière chaîne*, *Mode incognito oui/non* ou *Infos techniques (restent affichées)*.
3. Il manque votre touche ? Choisissez [[Ajouter une touche]] et appuyez dessus. Si rien ne se passe, l'appareil garde cette touche pour lui.
Vous pouvez aussi attribuer les touches de couleur [sur votre téléphone](phone-setup), sous *Configuration*, *Touches de couleur*. Seulement là, vous pouvez choisir une chaîne ou une catégorie précise.
Maintenir une touche ne fait rien avec votre télécommande ? Appuyez deux fois rapidement. Cela compte comme maintenir.
! Quelque chose ne marche plus ? Maintenez **Retour** 5 secondes dans le lecteur. Toutes les touches, sauf celles de couleur, redeviennent normales.
Aucune touche n'enregistre. Pour enregistrer, utilisez le [bouton d'enregistrement du lecteur](rewind-record).

=== favorites | watch | favori,favoris,cœur,liste des chaînes,liste perso,trier,ordre,déplacer
# Enregistrer des favoris et créer vos propres listes de chaînes
Maintenez OK sur une chaîne. Tout commence là.
## Ajouter une chaîne aux favoris
1. Allez sur la chaîne dans **TV en direct**.
2. Maintenez **OK**.
3. Choisissez [[Ajouter aux favoris]].
Pour un film ou une série, ouvrez-le et choisissez [[Ajouter aux favoris]] sur sa page.
{img:hold-ok-menu|Le menu après avoir maintenu OK sur une chaîne}
## Trier vos favoris
Maintenez **OK** sur un favori et choisissez [[Monter]] ou [[Descendre]]. Les touches Haut et Bas de la télécommande suivent cet ordre.
## Créer votre propre liste
1. Maintenez **OK** sur une chaîne et choisissez [[Nouvelle liste de chaînes …]].
2. Donnez un nom à la liste, par exemple *Enfants* ou *Infos*.
3. Sur d'autres chaînes, maintenez de nouveau **OK** et ajoutez-les à la liste.
## Favoris ou Ma liste ?
Les **favoris** (cœur) sont ce que vous aimez, y compris des chaînes. **Ma liste** (marque-page) sert aux films et séries à regarder plus tard.

=== tv-guide | watch | epg,guide,programme,horaire,qu'est-ce qui passe,rappel,rattrapage,archive,rappel automatique,me rappeler,enregistrer plus tard,événement,pay-per-view,ppv
# Ouvrir et utiliser le guide TV
Voyez ce qui passe maintenant et plus tard, programmez des rappels et regardez les émissions passées.
## Ouvrir le guide
Pendant qu'une chaîne est lue, appuyez sur **Droite**.
Vous ne le voyez pas dans le menu ? Il est caché au début. Affichez-le dans [[Réglages > Menu]].
{img:tv-guide|Le guide TV}
## Dans le guide
- **Gauche / Droite :** émissions précédentes et suivantes
- **Haut / Bas :** chaînes
- **OK sur une émission en cours :** la regarder
- **OK sur une émission à venir :** programmer un rappel
- **Maintenir OK sur une émission à venir :** [l'enregistrer](rewind-record) ou la rappeler à chaque fois
- **OK sur une émission passée :** la regarder depuis l'archive, si la chaîne en a une
## Rappels automatiques
L'app peut vous rappeler d'elle-même une émission, une équipe ou une ligue.
1. Dans le guide TV, maintenez **OK** sur une émission et choisissez [[Rappeler automatiquement …]].
2. Ou saisissez des noms sous [[Réglages > TV en direct et guide > Rappels]].
L'app cherche seulement quand elle est ouverte, et seulement dans le guide TV chargé.
## Chaînes d'événements sans guide
Certaines chaînes ont le match et l'heure dans leur nom. Activez [[Horaires d’événements depuis les noms de chaînes]] sous [[Réglages > TV en direct et guide > Chaînes]]. L'événement s'affiche alors comme une émission, et la TV en direct reçoit la catégorie *Événements par heure*.
! Votre fournisseur décide quelles chaînes ont une archive et sur combien de jours.
Le guide est vide ou faux ? Allez à [Le guide TV est vide ou faux](guide-empty).

=== rewind-record | watch | enregistrer,enregistrement,pause,retour arrière,timeshift,mémoire tampon,usb,touche rouge,programmer un enregistrement,minuterie,temps de retour,heures,fat32,4 go,nas,webdav,enregistrement interrompu
# Mettre en pause, revenir en arrière et enregistrer la TV en direct
Arrêtez la TV en direct, revenez en arrière, ou gardez une émission pour plus tard.
## Pause et retour en arrière
1. Ouvrez [[Réglages > TV en direct et guide > Retour arrière et enregistrement]].
2. Activez [[Revenir en arrière en direct]]. Sous [[Durée de retour]], choisissez de 30 minutes à 4 heures, ou laissez *Selon la taille du tampon* et choisissez une [[Taille de la mémoire tampon]]. 512 Mo suffisent pour environ 10 à 20 minutes en HD.
3. Vous pouvez maintenant mettre une chaîne en direct en pause et revenir en arrière avec les touches de retour.
4. [[Retour au direct]] vous ramène au présent.
5. Pour sauter loin, affichez les commandes et montez à la barre avec **Haut**. Maintenez Gauche ou Droite et appuyez sur OK. Sur un téléphone, touchez ou faites glisser la barre.
Une heure demande environ 2 à 7 Go. Si l'espace manque, vous pouvez revenir moins loin. Avec une clé USB ou une carte SD, choisissez-la sous [[Emplacement du tampon]].
! Cela marche avec les flux en direct normaux, pas avec les flux HLS. Le tampon est effacé quand vous changez de chaîne, fermez le lecteur ou quittez l'app pendant 5 minutes. Les enregistrements continuent.
## Enregistrer
1. Pendant qu'une chaîne est lue, appuyez sur **OK** et choisissez le bouton rond [[Enregistrer]]. La touche rouge de la télécommande n'enregistre pas.
2. L'émission est enregistrée jusqu'à sa fin dans le guide TV.
3. Retrouvez-la dans [[TV en direct > Enregistrements]].
Choisissez une clé USB dans [[Emplacement des enregistrements]], dans les mêmes réglages.
! Enregistrer une chaîne pendant que vous en regardez une autre demande une deuxième connexion chez votre fournisseur. Les enregistrements du dossier de l'app sont supprimés quand vous la désinstallez.
## Programmer un enregistrement
1. Dans le guide TV, maintenez **OK** sur une émission à venir et choisissez [[Enregistrer]].
2. Si vous voulez, ajoutez des minutes avant et après l'émission.
3. Tous les enregistrements prévus sont sous [[Réglages > TV en direct et guide > Retour arrière et enregistrement]].
Laissez l'appareil allumé et l'app ouverte. Nous n'avons pas testé si un appareil enregistre aussi en veille ou avec l'app fermée. Vous ne pouvez pas encore programmer une série entière.
## Copier des enregistrements
Sur la même page, vous pouvez copier les enregistrements terminés vers Google Drive ou vers un [dossier réseau à la maison](own-servers). L'enregistrement sur l'appareil reste. Pendant une copie vers Google Drive, une notification s'affiche. Android 15 limite la durée d'une copie.
## Un enregistrement s'arrête ou ne démarre pas
| Message | Que faire |
| Stockage presque plein | Libérez de l'espace ou choisissez un autre emplacement |
| Le fichier a atteint la limite de 4 Go (FAT32) | La clé ou la carte est formatée en FAT32. Utilisez le stockage interne ou une clé avec un autre format |
| Enregistrement impossible : moins de 300 Mo libres à l’emplacement de stockage | Supprimez d'anciens enregistrements ou utilisez une autre clé |
| pas entièrement enregistré (appli ou appareil arrêté ?) | Laissez l'appareil allumé pendant l'enregistrement |

=== audio-subtitles | watch | langue,piste audio,doublage,original,sous-titres,cc,taille de police,style,plusieurs langues,langue originale,décalage,désynchronisé
# Changer la langue et les sous-titres
Pour ce film seulement, ou comme réglage par défaut pour tout.
## Pendant la lecture
1. Affichez les commandes : appuyez sur **Haut** ou **Bas** dans un film, sur **OK** pour la TV en direct.
2. Ouvrez [[Audio et sous-titres]].
3. Choisissez la piste audio et les sous-titres. L'app garde votre choix pour ce titre.
{img:audio-subtitles|Audio et sous-titres dans le lecteur}
## Régler votre valeur par défaut
Ouvrez [[Réglages > Audio et sous-titres]]. Choisissez votre piste audio préférée, un deuxième choix et la langue des sous-titres. La taille, la couleur et le fond des sous-titres s'y trouvent aussi.
Vous préférez la version originale ? Activez [[Langue originale en premier]]. Les films démarrent alors dans leur langue d'origine si votre fournisseur l'a.
## Un titre en plusieurs langues
Sur sa page, [[Lire]] lance la langue qui vous convient le mieux. Avec [[Langue]], vous en choisissez une autre. Pour une série, maintenez **OK** dans cette liste pour choisir une langue sans lancer la lecture. *Automatique* annule le choix.
## Le son ou les sous-titres arrivent trop tôt ou trop tard
Ouvrez [[Réglages]] dans le lecteur et changez [[Décalage du son]] ou [[Décalage des sous-titres]]. Sur les chaînes en direct, l'app corrige d'elle-même les sous-titres dont l'heure est fausse.
## Il vous manque votre langue ?
Le flux n'offre que ce que votre fournisseur y a mis. S'il n'y a pas de sous-titres, vous pouvez [les chercher en ligne](find-subtitles).

=== find-subtitles | watch | subdl,opensubtitles,recherche de sous-titres,sans clé,télécharger des sous-titres,limite quotidienne,changer la recherche,mauvais épisode,supprimer la clé
# Chercher des sous-titres en ligne
Le lecteur peut chercher des sous-titres sur internet. Il vous faut une clé gratuite, une seule fois.
## À configurer une fois
1. Créez un compte gratuit sur **subdl.com** et copiez votre **clé API** depuis la page de votre compte.
2. Sur la télé, ouvrez [[Réglages > Clés API > Sous-titres]] et saisissez-la sous *SubDL*. La clé est longue, alors [utilisez votre téléphone](phone-setup).
3. Appuyez sur [[Enregistrer et vérifier]]. Un *Clé valide* en vert signifie que cela fonctionne.
## Chercher
1. Pendant la lecture du film, ouvrez [[Audio et sous-titres]].
2. Choisissez [[Rechercher des sous-titres en ligne]].
3. Choisissez un résultat. La prochaine fois, l'app le charge d'elle-même.
Mauvais résultats ? Changez le terme de recherche au-dessus de la liste, par exemple pour un autre nom ou *S02E05*. Vous pouvez aussi chercher sur la [télécommande du téléphone](phone-setup).
## Si cela ne marche pas
| Message | Que faire |
| Pas de clé pour la recherche de sous-titres | Saisissez une clé comme décrit plus haut |
| Limite quotidienne atteinte | Attendez demain ou utilisez SubDL |
| Aucun résultat | Le service n'a pas de sous-titres pour ce titre ou cette langue |
OpenSubtitles fonctionne aussi, mais son accès gratuit est très limité.

=== sports-hub | watch | sport,football,matchs,scores,résultats,direct,classement,ligue,équipe,alerte but,coup d'envoi,phase finale,multiplex,filtre,masquer les résultats,spoiler
# Sports Hub : matchs, scores et vos chaînes
Voyez quel match passe maintenant, sur laquelle de vos chaînes, et ouvrez-le d'une pression.
! Les scores et calendriers viennent de données publiques, surtout d'ESPN. Ils peuvent être en retard ou manquer. Les matchs que vous pouvez voir dépendent de votre playlist.
## Le configurer
1. Sous [[Réglages > Sports Hub > Sports]], désactivez chaque sport que vous ne regardez pas. [[Compétitions]] fait de même pour les ligues et les coupes. Beaucoup de petites sont désactivées au début, par exemple la boxe, les fléchettes, le rugby et le MotoGP.
2. Ouvrez le Sports Hub et ajoutez vos équipes et ligues en favoris.
3. Choisissez [[Personnaliser le Sports Hub]]. Sous [[Modèles]], vous réglez tout en une étape, par exemple [[Le direct d'abord]] ou [[Mes équipes]].
Vous préfériez l'ancien hub ? Choisissez [[Classique]] sous [[Réglages > Sports Hub > Affichage du Sports Hub]].
## Regarder un match
- **OK sur un match :** ouvre sa page avec les actions, les statistiques et le classement. [[Regarder en direct]] lance la chaîne.
- **Plusieurs chaînes :** les chaînes dans vos langues viennent en premier. L'app utilise vos langues audio et la langue de l'app.
- **Mauvaise chaîne ou aucune ?** Ouvrez le match et choisissez [[Associer une chaîne]].
- **Plusieurs matchs à la fois :** dans l'onglet *Direct*, choisissez [[Multiplex]]. Chaque match demande sa propre connexion chez votre fournisseur.
- **D'autres matchs pendant que vous regardez :** ouvrez *Matchs en cours* dans le menu du lecteur de TV en direct. OK passe à ce match.
## Afficher seulement ce que vous pouvez voir
Ouvrez le bouton de filtre en haut du hub.
- [[Sur mes chaînes]] montre seulement les matchs diffusés par une de vos chaînes.
- [[Dans mes langues]] montre seulement les matchs sur une chaîne dans vos langues.
- [[Enregistrer ce filtre]] garde votre choix sous un nom. Une pression le rappelle. Maintenez **OK** dessus pour le renommer ou le supprimer.
La liste est vide ? Choisissez [[Réinitialiser les filtres]]. L'app lit la langue dans les noms de votre fournisseur, elle peut donc manquer ou être fausse.
## Trouver une équipe ou regarder plus loin
- **Recherche :** la loupe en haut trouve les équipes, compétitions, matchs et émissions de sport.
- **Toute la semaine :** dans l'onglet *Calendrier*, passez de [[Jour]] à [[Semaine]].
- **Matchs de coupe :** la page d'une coupe ou d'un tournoi a l'onglet [[Phase finale]] dès que cette phase commence.
- **Matchs serrés :** [[Suspense en cours]] dans la vue d'ensemble montre les matchs serrés peu avant la fin, pour l'instant seulement NBA, NHL et football universitaire américain.
## Rappels et alertes de but
1. Activez [[Résultats en direct]] sous [[Réglages > Sports Hub]]. Sans cela, il n'y a pas d'alertes.
2. Sous [[Alertes]], choisissez ce que vous voulez savoir. [[Me rappeler]] règle l'avance : 5, 10, 15 ou 30 minutes avant le début.
3. La compétition doit être activée. La ligue propre d'une équipe favorite compte toujours.
Les matchs et émissions marqués vous sont aussi rappelés quand l'app est fermée. L'appareil doit être allumé, et l'app a besoin de l'autorisation pour les notifications.
Les alertes arrivent avant le but sur votre écran ? Augmentez [[Délai]] sur la même page.
## Sans spoilers
Activez [[Masquer les résultats]] sous [[Réglages > Sports Hub > Onglets du Sports Hub]]. Cela vaut aussi pour la page d'un match terminé et la télécommande du téléphone. [[Afficher le score]] montre un seul match. Les titres des actualités peuvent quand même donner des résultats.
## S'il manque quelque chose
? Qu'est-ce qui ne va pas ?
= Pas de matchs ou pas de scores
1. [[Résultats en direct]] est-il activé sous [[Réglages > Sports Hub]] ?
2. La compétition est-elle activée sous [[Compétitions]] ?
3. Certaines petites compétitions n'ont pas de minute en direct et chargent lentement.
= Pas de chaîne pour un match
L'app compare le match avec votre guide TV et les noms des chaînes. Votre [guide TV est vide](guide-empty) ? Alors elle trouve moins. Vous pouvez toujours utiliser [[Associer une chaîne]].
= « Suspense en cours » manque
Cela s'affiche seulement pendant un match serré, et jamais avec [[Masquer les résultats]] activé.

=== live-tv | watch | tv en direct,liste des chaînes,chercher une chaîne,nouvelles chaînes,qualité,hd,4k,logo,image dans l'image,multi-vues,vues récemment,boutons du lecteur,incognito,écran noir
# Profiter davantage de la TV en direct
Trouvez les chaînes plus vite et arrangez le lecteur comme vous l'aimez.
## Trouver une chaîne
- **Chercher dans la liste :** choisissez [[Rechercher des chaînes]] au-dessus de la liste des chaînes. Plusieurs mots marchent aussi, par exemple *4K UK*. [[Fermer]] affiche à nouveau toute la liste.
- **Seulement les catégories ou seulement le replay :** utilisez [[Catégories seulement]] et [[Catch-up seulement]] au-dessus du champ de saisie.
- **Nouvelles chaînes :** la catégorie [[Nouveau]] montre ce que votre fournisseur a ajouté ces 7 derniers jours. Elle n'apparaît que s'il y a du nouveau.
## Qualités d'une chaîne
[[Regrouper les qualités des chaînes]] réunit HD, FHD et 4K d'une chaîne sur une ligne. Maintenez **OK** sur la chaîne pour choisir une autre qualité. Avec [[Qualités de toutes les catégories]], le menu montre aussi celles des autres catégories. Les deux sont sous [[Réglages > TV en direct et guide > Chaînes]].
## Logos et genres
Sur la même page :
- [[Compléter les logos de chaînes]] ajoute les logos manquants. Pour une seule chaîne, maintenez **OK** dessus et choisissez [[Logo personnel]].
- [[Utiliser les données libres des chaînes]] classe plus de chaînes dans les genres et reconnaît plus de chaînes pour adultes.
Les deux sont désactivés au début et chargent des listes du projet libre iptv-org.
## Arranger le lecteur
- **Boutons :** ouvrez [[Réglages]] dans le lecteur et choisissez [[Organiser les boutons]]. OK prend un bouton, Gauche et Droite le déplacent, Haut le masque.
- **Position :** [[Position des boutons]] sous [[Réglages > TV en direct et guide > Commandes]] place les boutons à gauche, au centre ou à droite.
- **Vues récemment :** masquez la ligne avec [[Afficher « Vu récemment »]] sur la même page.
- **Écran noir entre les chaînes ?** Laissez [[Garder la dernière image au changement de chaîne]] activé sous [[Réglages > Lecteur > Source et qualité]].
## Regarder autre chose en même temps
- **Petite fenêtre par-dessus d'autres apps :** ouvrez [[Réglages]] dans le lecteur et choisissez [[Image dans l’image Android]]. Ou activez [[Image dans l’image avec la touche Accueil]] sous [[Réglages > Lecteur > Source et qualité]]. Tous les appareils ne l'ont pas.
- **Plusieurs chaînes :** choisissez [[Vue multiple]] dans la TV en direct. Chaque chaîne demande sa propre connexion.
## Ne laisser aucune trace
Le [[Mode incognito]] se trouve dans le menu du lecteur et sous [[Réglages > Stockage > Historique]]. Tant qu'il est activé, l'app ne retient rien de ce que vous regardez ou cherchez. Il s'arrête quand vous fermez l'app.

=== movies-series | watch | films,séries,épisodes,bande-annonce,télécharger,épisode suivant,reprendre,saisons,discover,hors ligne,spoiler
# Films et séries : épisodes, bandes-annonces et téléchargements
De petits réglages pour une longue soirée.
## Séries
- **Épisode suivant :** il démarre de lui-même. Après trois épisodes sans appuyer sur une touche, l'app demande [[Vous regardez toujours ?]]. Désactivez-le avec [[Demander après trois épisodes]] sous [[Réglages > Lecteur > Intro et épisode suivant]].
- **Pas d'attente entre les épisodes :** [[Précharger l’épisode suivant]] sur la même page est activé au début. Cela ne marche pas avec les portails Stalker.
- **Disposition :** choisissez [[Deux colonnes]], [[Classique]] ou *TIVIM8* sous [[Réglages > Affichage > Page de la série]].
- **Sans spoilers :** [[Masquer les images des épisodes]] sur la page de la série cache les images.
## Reprendre la lecture
Maintenez **OK** sur un titre pour le retirer de la ligne. [[Annuler]] le ramène pendant quelques secondes.
## Bandes-annonces
Sur les nouvelles installations, aucune bande-annonce ne démarre seule. Activez-les sous [[Réglages > Général > Bande-annonce]]. Sur l'écran d'accueil, vous pouvez aussi maintenir **OK** sur un titre et choisir [[Bande-annonce]]. Sans clé TMDB, il n'y a de bandes-annonces que si votre fournisseur Xtream les envoie.
## Téléchargements
1. Ouvrez le film ou la série et choisissez [[Télécharger]].
2. Vous le trouvez dans le menu sous [[Téléchargements]]. Il se lit sans internet.
3. Sous [[Réglages > Téléchargements]], vous choisissez l'emplacement, le Wi-Fi seulement et [[Supprimer automatiquement]] après 14, 30 ou 90 jours.
Chaque profil a ses propres téléchargements. Les flux protégés ne peuvent pas être téléchargés. Téléchargez seulement ce que vous avez le droit de garder.
## Trouver du nouveau
- **Discover** propose des titres de votre playlist. [[J’aime]] et [[Je n’aime pas]] lui apprennent vos goûts. Il faut une [clé TMDB](posters-ratings).
- **Détails en parcourant :** sur la télé, la grille montre au-dessus des affiches l'année, le genre, la note et la description du titre marqué.

=== posters-ratings | setup | tmdb,omdb,mdblist,clé api,pas d'affiches,jaquettes,imdb,note,bande-annonce,description,supprimer la clé,retirer la clé,trakt,letterboxd
# Obtenir les affiches, descriptions et notes
Des images manquent ? Deux clés gratuites règlent cela.
## En avez-vous besoin ?
Avec un accès Xtream, l'app reçoit souvent les images et les descriptions de votre fournisseur. Avec une simple adresse M3U, il n'y en a en général aucune. Une clé TMDB aide alors.
## TMDB : affiches, distribution, bandes-annonces
1. Créez un compte gratuit sur [themoviedb.org](https://www.themoviedb.org/signup) et connectez-vous.
2. Ouvrez votre photo de profil, puis **Settings > API**, et demandez une clé pour un usage personnel.
3. Copiez l'**API Key** de 32 caractères. Pas le *Read Access Token*, qui est long.
4. Sur la télé, ouvrez [[Réglages > Clés API]], saisissez-la sous *TMDB* et appuyez sur [[Enregistrer et vérifier]].
5. Redémarrez l'app une fois.
## OMDb : notes IMDb et Rotten Tomatoes
1. Demandez une clé **GRATUITE** sur [omdbapi.com](https://www.omdbapi.com/apikey.aspx).
2. Cliquez sur le **lien d'activation** dans le courriel. Sans lui, la clé ne fonctionne pas.
3. Saisissez-la sous *OMDb* dans [[Réglages > Clés API]].
## Changer ou supprimer une clé
Les clés s'affichent en clair, vous pouvez donc les vérifier. Le **X** rouge derrière une clé la supprime.
! Taper des clés avec la télécommande n'est pas amusant. [Ouvrez la page sur votre téléphone](phone-setup) et collez-les. Les clés restent sur votre appareil.

=== categories-languages | setup | masquer,catégories,langue,filtre,groupes,trop de chaînes,étranger,genres,ranger,nettoyer,préfixe,trier,plus récents d'abord,enfants,anime,catégories intelligentes,ourdou,bengali,portugais
# Masquer les catégories et les langues dont vous n'avez pas besoin
Des milliers de chaînes étrangères ? Ne gardez que les vôtres.
## Charger seulement vos langues
1. Ouvrez [[Réglages > Genres et catégories > Langues des contenus]].
2. Désactivez les langues dont vous n'avez pas besoin, ou choisissez [[Seulement ma langue]].
3. La playlist se recharge. Elle est maintenant plus petite et plus rapide.
L'app lit la langue dans les noms des catégories, par exemple *TR |*. Les noms qu'elle ne connaît pas restent visibles.
## Tout ranger d'un coup
1. Ouvrez [[Réglages > Playlists]] et choisissez [[Nettoyer la playlist]].
2. Répondez aux questions : pays pour la TV en direct, catégories faites seulement de lignes de séparation, noms lisibles, doublons, logos.
3. Rien ne change avant que vous choisissiez [[Appliquer]]. [[Annuler le nettoyage]] rétablit tout.
## Masquer des catégories une par une
Ouvrez [[Réglages > Genres et catégories > Afficher et masquer les catégories]]. Cherchez un nom, par exemple *Sport*, et désactivez ou activez tous les résultats d'un coup. Cela fonctionne immédiatement.
Avec beaucoup de catégories, c'est plus rapide [sur votre téléphone](phone-setup), sous *Setup*.
{img:hide-categories|Afficher et masquer les catégories}
## Trier par genre
[[Genres automatiques]] classe les films et séries en Drame, Comédie, Anime et ainsi de suite. Il faut une [clé TMDB](posters-ratings) et cela prend quelques minutes la première fois.
## Catégories intelligentes, anime et enfants
Sous [[Réglages > Genres et catégories > Catégories intelligentes]], vous trouvez des collections comme les braquages ou les voyages dans le temps. [[Espace anime]] et [[Espace enfants]] ajoutent leur propre entrée de menu. Toutes demandent une clé TMDB, et l'app demande avant de charger quoi que ce soit.
## Des noms plus courts
[[Réglages > Genres et catégories > Nettoyer les titres]] masque des étiquettes comme *DE |* ou *NF -* devant les noms. Vous pouvez ajouter les vôtres.
## Trier les titres
- **Une catégorie :** utilisez le bouton [[Cette catégorie]] au-dessus des affiches. [[Comme partout]] l'annule.
- **Toutes les catégories :** ouvrez les réglages rapides dans l'en-tête et utilisez [[Tri des titres]]. [[Ordre des catégories]] trie les noms des catégories.

=== design-menu | setup | couleur,thème,taille du texte,police,plus grand,barre latérale,menu,ordre,écran d'accueil,coupé,bords,icône de l'app,logo,designs prêts,style des cartes,page de série,réinitialiser les réglages
# Changer l'apparence, la taille du texte et le menu
Rendez-la plus grande, plus calme ou tout simplement à vous.
| Vous voulez | Allez à |
| Tout agrandir ou réduire | [[Réglages > Design et couleur > Taille d'affichage]] |
| Changer les couleurs | [[Réglages > Design et couleur > Thème de couleur]] |
| Choisir un style plus calme | [[Réglages > Design et couleur > Style]] |
| Changer tout l'aspect en une fois | [[Réglages > Design et couleur > Thèmes prêts à l'emploi]] |
| Choisir une autre icône pour l'app | [[Réglages > Design et couleur > Icône de l'application]] |
| Changer la disposition de la page de série | [[Réglages > Affichage > Page de la série]] |
| Avoir des cartes de chaînes colorées | [[Réglages > TV en direct et guide > Chaînes > Style des cartes]] |
| Corriger une image coupée sur le bord | [[Réglages > Design et couleur > Régler le bord de l'écran]] |
| Trier ou masquer les entrées du menu | [[Réglages > Menu]] |
| Choisir les rangées de l'écran d'accueil | [[Réglages > Personnaliser l’accueil]] |
| Déplacer le menu à droite ou en haut | [[Réglages > Menu > Position]] |
{img:design|Design et couleur}
Designs prêts : 8 complets changent les couleurs, la police et le style, 15 changent seulement les couleurs. Certains appareils affichent la nouvelle icône seulement après un redémarrage.
## Un problème ?
Chaque page de réglages a [[Réinitialiser cette page]] en bas. Cela réinitialise tous les réglages de cette page et aucun autre. [[Réglages > Tout réinitialiser]] le fait pour toutes les pages. Vos playlists, favoris et historique restent.

=== profiles-parental | setup | enfants,pin,adulte,18,profil,qui regarde,verrou,profil enfant,contrôle parental,photo de profil,pin oublié,âge conseillé,profil principal
# Profils et contrôle parental
Des favoris séparés pour chacun, et un code PIN pour les contenus pour adultes.
## Ajouter un profil
1. Ouvrez [[Réglages > Profils]] et choisissez [[Ajouter un profil]].
2. Activez [[Demander au démarrage : qui regarde ?]] si l'app doit demander à chaque fois.
3. Avec [[Choisir une image]], vous donnez une image au profil.
Chaque profil a son propre historique, ses favoris, ses téléchargements et son contrôle parental. Trakt se connecte aussi par profil. La playlist est la même pour tous. Supprimer un profil supprime toutes ses données.
## Ajouter un profil enfant
Un profil enfant montre seulement les films et séries jusqu'à l'âge que vous choisissez, et les chaînes que vous sélectionnez. Il n'y a ni menu ni réglages.
1. Saisissez une [clé TMDB](posters-ratings). Sans elle, l'app ne connaît pas les âges conseillés.
2. Ouvrez [[Réglages > Profils]] et choisissez [[Ajouter un profil enfant]]. Choisissez l'âge maximal.
3. Définissez un code PIN pour le profil principal s'il n'en a pas. **Notez-le.**
4. Choisissez [[Autoriser les classifications d’âge]], puis [[Choisir les chaînes pour les enfants]].
Pour sortir, choisissez [[Quitter le profil enfant]] et saisissez le code PIN du profil principal. C'est aussi vrai après un redémarrage.
! PIN oublié ? La seule issue est d'effacer les données de l'app dans les réglages de l'appareil, puis de restaurer une [sauvegarde](backup-transfer). Faites-en donc une avant. Le profil enfant verrouille seulement cette app, pas la télé.
## Masquer les contenus pour adultes
1. Ouvrez [[Réglages > Contrôle parental]].
2. Activez [[Masquer les contenus pour adultes]].
3. Choisissez [[Définir le code PIN]] pour que personne ne puisse le désactiver.
! Le filtre cherche des mots comme *XXX*, *Adult* ou *18+* dans les noms. Il ne peut pas tout attraper. Vérifiez vous-même avant que les enfants n'utilisent l'app.
## Verrouiller les autres profils
Donnez un code PIN à votre propre profil avec [[Ajouter un PIN]]. Il ne s'ouvre alors qu'avec ce code. L'app doit-elle le demander à chaque démarrage ? Activez [[Toujours demander le code PIN au démarrage]].

=== boomer-mode | setup | simple,facile,parents,grands-parents,seniors,grandes vignettes,quitter,sortie,bloqué,mode simple,boomer mode,mode senior,pin oublié
# Mode simple : très facile pour les parents et grands-parents
De grandes tuiles, pas de menu, pas de recherche. Vous le configurez, ils n'ont qu'à choisir. Les versions précédentes l'appelaient *Boomer Mode*.
## Le régler
1. Ouvrez [[Réglages > Mode simple]].
2. Utilisez [[Choisir des chaînes]] pour choisir les chaînes. Sans choix, vos favoris s'affichent.
3. Choisissez les films et séries et la taille des vignettes.
4. Commencez avec [[Démarrer le mode simple]].
{img:boomer-mode|Le mode simple}
## Comment en sortir
Choisissez [[Quitter le mode simple]] tout en bas, ou maintenez la touche **Retour pendant 10 secondes**. Si [[PIN pour quitter]] est activé, saisissez votre code PIN. Sur un téléphone, touchez longuement le titre en haut.

=== autostart | setup | démarrer avec la télé,démarrage,ouvrir automatiquement,autorisation,dernière chaîne,chaîne de départ,afficher par-dessus les autres apps,adb,aucune page de réglages
# Ouvrir l'app quand la télé s'allume
Et aller directement à votre chaîne si vous le voulez.
## Démarrer avec la télé
1. Ouvrez [[Réglages > Général > Au démarrage]] et activez [[Ouvrir au démarrage de l'appareil]].
2. Si une autorisation manque, choisissez [[Ouvrir le réglage]] et autorisez *Afficher par-dessus d'autres apps* pour IPVIO Stream.
3. Rien ne s'ouvre ? Choisissez [[Mode d’emploi]]. L'app montre alors le chemin à la main, avec une commande pour un ordinateur (adb).
4. Revenez à l'app. Elle vérifie l'autorisation d'elle-même.
! Certains appareils, par exemple certains modèles de Fire TV, bloquent encore cela. L'app ne peut pas y changer quoi que ce soit.
## Démarrer avec une chaîne
- **La dernière chaîne :** activez *Lire la dernière chaîne au démarrage* dans [[Réglages > Général]].
- **Toujours la même chaîne :** maintenez **OK** sur la chaîne et choisissez [[Définir comme chaîne de démarrage]].

=== vpn | setup | vpn,wireguard,kill switch,conf,adresse ip,dns,reconnecter,vpn déconnecté,tunnel
# Utiliser un VPN dans l'app
Faites passer le trafic par votre fournisseur VPN, avec votre propre fichier WireGuard.
## Le configurer
1. Téléchargez un **fichier WireGuard** (.conf) chez votre fournisseur VPN. Les fichiers OpenVPN ne fonctionnent pas.
2. Ouvrez [[Réglages > Général > DNS & VPN]].
3. Choisissez [[Choisir un fichier WireGuard]], ou [[Démarrer l’import par Wi-Fi]] pour envoyer le fichier depuis votre téléphone.
4. Choisissez [[Connecter la VPN]] et acceptez la question d'Android.
! L'app ne contient aucun service VPN. Nous ne l'avons pas testée sur tous les appareils.
## Deux interrupteurs utiles
- [[Se connecter au démarrage de l’appli]] : l'app se connecte d'elle-même à chaque démarrage.
- [[Coupe-circuit]] : sans le VPN, cette app n'utilise pas internet. Il couvre seulement cette app, pas les lecteurs externes, les autres apps ni l'appareil.
Les deux sont désactivés au début. Ils marchent mieux ensemble.
## Si quelque chose ne marche pas
? Que montre la télé ?
= « VPN déconnecté »
Votre trafic ne passe plus par le VPN. Souvent, une autre app VPN a pris la place, car Android n'en autorise qu'une à la fois. Fermez-la et choisissez [[Se reconnecter]].
= « Le serveur VPN ne répond pas »
L'app n'a pas d'internet pour le moment.
1. Choisissez [[Se reconnecter]].
2. Toujours rien ? Le serveur est en panne ou le fichier est périmé. Téléchargez chez votre fournisseur VPN un fichier pour un autre serveur.
= « Le nom du serveur VPN est introuvable »
Vérifiez l'internet de la télé. Si d'autres apps marchent, téléchargez un nouveau fichier chez votre fournisseur VPN.
= « VPN non connecté »
Le coupe-circuit bloque l'internet de l'app. Choisissez [[Se reconnecter]], ou [[Continuer sans VPN]] si vous n'en avez pas besoin maintenant.
= « Le VPN n’a pas pu se connecter. Voir Réglages > Général > DNS & VPN. »
L'app n'a pas pu se connecter au démarrage. Ouvrez la page et choisissez [[Connecter la VPN]]. Android redemandera peut-être l'autorisation.
= L'app avertit que le fichier n'envoie pas tout le trafic par le VPN
Le fichier couvre seulement une partie du trafic. Le coupe-circuit ne protège alors pas complètement. Demandez à votre fournisseur VPN un fichier pour tout le trafic.
= Pas de vidéo, de listes ni d'images avec le coupe-circuit activé
Le VPN n'est pas connecté. Les vidéos d'un serveur à la maison ne sont alors pas lues non plus. Les enregistrements et mises à jour quand l'app est fermée sont aussi en pause.

=== own-servers | setup | jellyfin,tvheadend,nas,webdav,dossier réseau,smb,serveur maison,serveur multimédia,propre serveur
# Votre propre serveur : Jellyfin, Tvheadend, dossier réseau
Seulement pour ceux qui ont un serveur à la maison, par exemple sur un ordinateur ou un NAS.
Vous trouvez tout sous [[Réglages > Playlists > Serveurs personnels]].
! Ces fonctions n'ont pas été testées avec tous les serveurs. [Dites-le-nous](report-problem) si quelque chose ne marche pas.
## Jellyfin : vos propres films et séries
1. Choisissez [[Ouvrir Jellyfin]].
2. Saisissez l'adresse, par exemple *192.168.1.10:8096*, ainsi que votre nom et votre mot de passe.
3. Choisissez un film ou un épisode. Il reprend là où vous vous étiez arrêté sur le serveur.
L'app lit seulement : votre progression n'est pas renvoyée à Jellyfin.
## Tvheadend : la télé par antenne, câble ou satellite
Ajoutez la liste des chaînes de Tvheadend comme playlist M3U, par exemple *http://192.168.1.10:9981/playlist/channels*. Le guide TV vient de lui-même. Une connexion avec nom et mot de passe n'est pas prise en charge.
## Dossier réseau pour les enregistrements
1. Choisissez [[Configurer le dossier]].
2. Saisissez l'adresse WebDAV, par exemple *http://192.168.1.10/webdav/recordings*, et les identifiants.
3. Avec [[Copier les enregistrements automatiquement]], chaque enregistrement terminé est copié, seulement en Wi-Fi ou LAN.
Les partages Windows (SMB) ne fonctionnent pas. Avec *http* au lieu de *https*, les identifiants et l'enregistrement traversent votre réseau sans chiffrement.

=== backup-transfer | setup | sauvegarde,restaurer,nouvelle télé,déplacer,deuxième appareil,transfert,exporter,mot de passe de sauvegarde,chiffrée,restaurer les playlists,mot de passe oublié,clé usb
# Tout déplacer vers une nouvelle télé
Emportez playlists, favoris et historique. Aucun compte n'est nécessaire.
## Sur l'ancienne télé
1. Ouvrez [[Réglages > Sauvegarde > Téléphone (Wi-Fi)]].
2. Choisissez [[Démarrer le transfert par Wi-Fi]] et scannez le code QR avec votre téléphone.
3. Vous voulez emporter les playlists ? Sur la télé, choisissez [[Autoriser les playlists avec mot de passe]] et tapez un mot de passe d'au moins 8 caractères.
4. Téléchargez la sauvegarde sur votre téléphone.
## Sur la nouvelle télé
1. Installez l'app. Sur l'écran *Ajouter une playlist*, choisissez [[Restaurer la sauvegarde]], puis [[Depuis un téléphone ou un ordinateur (Wi-Fi)]].
2. Envoyez le fichier depuis votre téléphone. S'il contient des playlists, tapez le mot de passe sur la télé. L'app redémarre et tout est là.
Un écran d'accueil vide propose aussi [[Restaurer la sauvegarde]], et plus tard vous le trouvez sous [[Réglages > Sauvegarde]]. Pour une clé USB, utilisez là l'onglet [[Fichier]].
{img:backup|La page Sauvegarde}
! Sans le mot de passe, personne ne peut ouvrir les playlists de la sauvegarde. Les versions avant la 1.7 ne les restaurent pas depuis un tel fichier. Les anciennes sauvegardes ne sont pas chiffrées et contiennent vos mots de passe. Ne les envoyez à personne.
## Ce qui n'est pas dans la sauvegarde
Le code PIN du contrôle parental, la clé MDBList, les enregistrements, les téléchargements et l'icône de l'app. L'adresse de votre propre guide TV est seulement dans la sauvegarde chiffrée de Google Drive.
Vous voulez que plusieurs télés restent synchronisées en permanence ? Utilisez [Google Drive](google-drive).

=== google-drive | setup | synchronisation,cloud,google,plusieurs télés,synchro en direct,mot de passe,appareils,sauvegarde quotidienne,sauvegarde automatique,synchroniser les playlists,synchroniser les réglages,annuler la synchro
# Garder plusieurs télés synchronisées avec Google Drive
Les favoris et l'historique vous suivent de pièce en pièce.
## Se connecter
1. Ouvrez [[Réglages > Sauvegarde > Google Drive]].
2. Choisissez [[Se connecter avec Google]]. La télé affiche un code.
3. Sur votre téléphone, ouvrez **google.com/device**, saisissez le code et confirmez.
4. Activez *Live sync*.
5. Faites de même sur chaque télé.
*Live sync* et [[Sauvegarde automatique quotidienne]] sont deux interrupteurs distincts. La sauvegarde quotidienne s'est arrêtée après une mise à jour ? Réactivez-la.
## Synchroniser plus que les favoris et l'historique
Sous [[Synchroniser d’autres domaines]], vous pouvez aussi activer les playlists et identifiants, vos propres listes, les catégories masquées, l'ordre, le guide TV, les profils et les réglages. Faites-le sur chaque télé.
- Les changements des autres appareils s'appliquent au prochain démarrage. [[Redémarrer maintenant]] le fait tout de suite.
- Quelque chose s'est mal passé ? Choisissez [[Annuler les derniers changements appliqués]].
- La synchronisation ne supprime jamais de playlists ni de profils.
## Les playlists aussi ?
Les playlists et les clés API ne sont enregistrées que si vous le voulez. Elles sont chiffrées avec un **mot de passe de synchronisation** d'au moins 8 caractères. Utilisez le même mot de passe sur tous les appareils.
! Si vous oubliez le mot de passe de synchronisation, les playlists dans Drive ne peuvent plus être lues. Même pas par nous.
L'app ne voit que son propre dossier *IPVIO Stream Sync* dans votre Drive.

=== playlist-not-loading | fix | chargement,échec,401,403,404,512,884,délai,serveur introuvable,xtream,stalker,interrompu,incomplète,titres manquants après le chargement,429,458
# La playlist ne se charge pas
Le message affiché sur la télé vous dit déjà beaucoup.
## Que montre la télé ?
? Choisissez votre message
= Accès refusé (401 ou 403) {401 403}
Le serveur n'accepte pas votre identifiant.
1. Vérifiez le nom d'utilisateur et le mot de passe lettre par lettre. Les majuscules comptent.
2. Vérifiez si votre abonnement est toujours actif.
3. L'identifiant fonctionne-t-il dans une autre app ? Alors [signalez-le-nous](report-problem). Certains fournisseurs bloquent certaines apps.
Toujours refusé ? Certains fournisseurs n'acceptent qu'un certain [identifiant](add-playlist). Pour un portail Stalker, essayez *Champs vides : Envoyer vide*.
= Introuvable (404) ou serveur introuvable {404 dns}
L'adresse est fausse ou périmée.
1. Cherchez les fautes de frappe, les espaces et un port manquant comme *:8080*.
2. Demandez à votre fournisseur l'adresse actuelle.
= 512 ou connexion refusée {512 refused}
Le serveur vous refuse l'accès. En général, l'adresse est ancienne ou bloquée. Demandez l'adresse actuelle à votre fournisseur.
= Délai dépassé, pas de connexion ou 5xx {timeout 5xx}
1. Ouvrez une autre app, par exemple YouTube, pour vérifier votre internet.
2. Redémarrez votre box et la télé.
3. Si internet fonctionne, le fournisseur a un problème. Réessayez dans une heure.
= Le fournisseur limite les connexions (429, 458, 509) {429 458 509}
1. Arrêtez IPVIO et les autres lecteurs sur tous vos appareils.
2. Attendez une minute et rechargez la playlist.
= Le certificat ne correspond pas, ou la connexion sécurisée a échoué {tls}
Demandez l'adresse actuelle à votre fournisseur. Vérifiez aussi que la date et l'heure de la télé sont correctes.
= Trop grand pour la mémoire de cet appareil {memory}
Chargez moins de langues. L'app le propose directement avec *Choisir les langues*. Plus d'infos dans [Masquer les catégories et les langues](categories-languages).
= Pas assez d'espace libre {storage}
Supprimez les apps inutilisées sur la télé et réessayez.
= Le portail n'a renvoyé aucune chaîne {portal empty}
Vérifiez l'adresse MAC auprès de votre fournisseur. Elle commence en général par *00:1A:79*.
= La playlist est arrivée incomplète
Le fournisseur n'a envoyé qu'une partie de la liste.
1. Fermez l'app sur les autres appareils qui utilisent le même compte.
2. Attendez quelques minutes et rechargez la playlist.
3. Toujours incomplète ? Supprimez la playlist et ajoutez-la à nouveau. L'app repart alors de zéro.
= Le chargement n'en finit pas
Les grandes playlists peuvent prendre plusieurs minutes la première fois. Si rien ne bouge pendant longtemps, annulez et choisissez seulement vos langues et catégories.
## Toujours rien ?
Testez l'identifiant sur un autre appareil. S'il échoue aussi là, seul votre fournisseur peut aider.

=== channel-not-playing | fix | chaîne,écran noir,ne démarre pas,connexion perdue,nouvelle tentative,nombre maximal de connexions,401,403,458,hors ligne,image figée,autre appareil,drm,widevine,réessayer,autre source,en panne,kill switch
# Une chaîne ou un film ne se lance pas
Commencez par voir si c'est une seule chaîne ou toutes.
## Que se passe-t-il ?
? Est-ce une chaîne ou tout ?
= Seulement cette chaîne ou ce film
Il est probablement en panne chez le fournisseur.
1. Attendez quelques minutes et réessayez.
2. Maintenez **OK** sur la chaîne et choisissez une autre [[Qualité]] s'il y en a.
3. Choisissez [[Recharger]] sous [[Réglages > Playlists]]. Le fournisseur a peut-être changé l'adresse.
= Toutes les chaînes
1. Vérifiez votre internet avec une autre app.
2. Regardez-vous sur un autre appareil ? Beaucoup d'abonnements n'autorisent qu'**une connexion**. Arrêtez-la là-bas et attendez une minute.
3. Vérifiez si votre abonnement a expiré : [[Réglages > Playlists]] affiche la date si votre fournisseur l'envoie.
4. Un VPN est-il actif ? Désactivez-le pour tester, ou activez-le si votre fournisseur en exige un. Avec le [coupe-circuit](vpn) activé, rien n'est lu tant que le VPN n'est pas connecté.
5. Erreur 403 sur toutes les chaînes, mais la playlist se charge ? [Installez la dernière version](update-fails). Si cela reste, définissez un [identifiant](add-playlist) accepté par votre fournisseur.
= Les films marchent, la TV en direct non
Souvent, toutes les connexions sont utilisées. Désactivez [[Aperçu en direct sur l'écran d'accueil]] sous [[Réglages > Lecteur > Réseau et fréquence d’images]]. Cela utilise une deuxième connexion.
= Il y a du son mais l'écran est noir
Votre appareil ne prend peut-être pas en charge ce format vidéo. Essayez une [[Qualité]] plus basse. Si vous avez activé *Tunneled playback*, désactivez-le.
= Le message « Connection lost, retrying » revient
Le flux s'interrompt. Allez à [L'image saccade ou s'arrête](buffering).
= Il affiche « Un autre appareil utilise peut-être la connexion – nouvelle tentative … »
1. Arrêtez les autres appareils qui utilisent le même compte.
2. Attendez. L'app réessaie d'elle-même, avec des pauses plus longues.
= L'image se fige, le son continue
L'app relance l'image d'elle-même. Si cela arrive souvent, choisissez une [[Qualité]] plus basse.
= La chaîne est protégée (DRM)
Les chaînes avec ClearKey fonctionnent. Widevine et PlayReady non, et l'app ne peut rien y changer.
= La chaîne a un signe d'avertissement ou a disparu
Elle a échoué plusieurs fois. Avec [[Réglages > Lecteur > Source et qualité > Réessayer les chaînes en panne]], l'app teste ces chaînes une fois par semaine. Laissez désactivé si votre compte n'autorise qu'une connexion et que vous utilisez plusieurs appareils.
= Pas d'image ou fortes saccades malgré un internet rapide
Activez [[Réglages > Lecteur > Source et qualité > Décodeur FFmpeg pour la vidéo H.264]]. Cela marche seulement sur les appareils qui ont ce décodeur.
## Quel message affiche la télé ?
? Choisissez votre message
= Accès refusé (401 ou 403) {401 403}
1. Vérifiez votre abonnement. Il a peut-être expiré : [[Réglages > Playlists]] affiche la date si votre fournisseur l'envoie.
2. Vérifiez le nom d'utilisateur et le mot de passe. Votre fournisseur vous en a-t-il donné de nouveaux ? Alors changez-les dans la playlist.
3. Coupez le VPN pour tester, ou activez-le si votre fournisseur en a besoin.
= Cette chaîne ou ce titre refuse l'accès (403) {geo}
Votre identifiant est correct. Celle-ci n'est souvent disponible que dans certains pays ou seulement sur le site du diffuseur. Essayez une autre chaîne. Si cela échoue aussi, regardez *Accès refusé*.
= N'existe plus (404 ou 410) {404 410}
Votre fournisseur l'a retirée ou déplacée. Choisissez [[Recharger]] sous [[Réglages > Playlists]] et réessayez.
= Nombre maximal de connexions atteint (429, 458, 509) {429 458 509}
1. Arrêtez IPVIO et les autres lecteurs sur tous vos appareils.
2. Attendez une minute et réessayez.
3. Cela arrive souvent ? Désactivez [[Aperçu en direct sur l'écran d'accueil]] sous [[Réglages > Lecteur > Réseau et fréquence d’images]]. Cela utilise une deuxième connexion.
= Le serveur refuse la connexion (512) {512}
L'adresse du serveur est en général ancienne ou bloquée. Demandez l'adresse actuelle à votre fournisseur.
= Le fournisseur a un problème (500 à 599) {5xx}
Vous ne pouvez qu'attendre ici. Réessayez plus tard ou choisissez une autre chaîne.
= Pas de connexion au fournisseur {timeout}
1. Ouvrez une autre app, par exemple YouTube, pour vérifier votre internet.
2. Redémarrez votre box et la télé.
3. Internet fonctionne-t-il ? Alors le serveur du fournisseur est en panne. Réessayez plus tard.
= Le certificat ne correspond pas {tls}
Demandez l'adresse actuelle à votre fournisseur. Vérifiez aussi que la date et l'heure de la télé sont correctes.
= Cet appareil ne peut pas lire le format, ou le flux est défectueux {format}
1. Maintenez **OK** sur la chaîne ou le titre et choisissez une [[Qualité]] plus basse, par exemple HD au lieu de 4K.
2. Si vous avez activé *Tunneled playback*, désactivez-le.
3. Essayez une autre chaîne. Si seule celle-ci échoue, le flux est cassé chez le fournisseur.
= Le portail n'a renvoyé aucune adresse de lecture {portal}
Attendez quelques minutes et réessayez. Si cela persiste, demandez à votre fournisseur si votre adresse MAC est toujours active.
! Votre message n'est pas là ? Voir [Que signifient les messages d'erreur](error-messages).
## Les boutons sous le message
| Bouton | Ce qu'il fait |
| Réessayer | Relance la chaîne ou le titre |
| Autre source | Prend une autre source du même titre, s'il y en a une |
| Chaîne précédente | Revient à la chaîne que vous regardiez avant |
| Retour | Ferme le lecteur |
Si une chaîne ne démarre pas, ces boutons apparaissent après environ 30 à 50 secondes. L'app continue d'essayer en arrière-plan.

=== error-messages | fix | erreur,code,401,403,404,410,429,458,509,512,500,503,certificat,format,défectueux,vpn déconnecté,vpn non connecté,enregistrement interrompu,incomplète,autre appareil,envoyer vide
# Ce que signifient les messages d'erreur
Trouvez votre numéro ou votre texte. La plupart des erreurs viennent du fournisseur, pas de l'app.
| Message | Signification | Que faire |
| 401 / 403 Accès refusé | Identifiant erroné ou abonnement expiré | Vérifiez l'identifiant, demandez au fournisseur |
| 404 / 410 N'existe plus | La chaîne ou le titre a été retiré | [Rechargez](playlist-not-loading) la playlist |
| 429 / 458 / 509 Nombre maximal de connexions | Trop d'appareils en même temps | Arrêtez les autres appareils, attendez une minute |
| Un autre appareil utilise peut-être la connexion – nouvelle tentative … | Votre compte est utilisé sur un autre appareil | Arrêtez-le là-bas. L'app continue d'essayer |
| 512 Connexion refusée | Adresse du serveur ancienne ou bloquée | Demandez l'adresse actuelle |
| 500 à 599 | Le fournisseur a un problème | Réessayez plus tard |
| Pas de connexion au fournisseur | Internet ou le serveur est en panne | Vérifiez internet, la box et le VPN |
| Le certificat ne correspond pas | L'adresse ne correspond pas au serveur | Demandez l'adresse actuelle |
| Impossible de lire ce format vidéo | Trop lourd pour cet appareil | Choisissez une qualité plus basse, HD au lieu de 4K |
| Le flux est défectueux ou non pris en charge | Flux cassé | Essayez une autre qualité ou une autre chaîne |
| Pas assez d'espace libre | La télé est pleine | Supprimez les apps inutilisées |
| Contenu trop grand pour la mémoire | Playlist trop volumineuse | [Chargez moins de langues](categories-languages) |
| La playlist est arrivée incomplète. Réessaie plus tard. | Le fournisseur n'a envoyé qu'une partie | [Rechargez-la plus tard](playlist-not-loading) |
| Le portail a refusé la connexion. Vérifiez l'adresse et l'adresse MAC. | L'adresse du portail ou l'adresse MAC est fausse | Vérifiez les deux, puis essayez [*Envoyer vide*](add-playlist) |
| Enregistrement interrompu | Stockage plein, limite de 4 Go ou pas de connexion | [Voir les enregistrements](rewind-record) |
| VPN non connecté | Le coupe-circuit bloque l'internet de l'app | [Reconnectez le VPN](vpn) |
| VPN déconnecté | Le VPN s'est arrêté | [Reconnectez le VPN](vpn) |
| Le serveur VPN ne répond pas | Le serveur VPN est en panne ou incorrect | [Essayez un autre serveur](vpn) |
## Qui peut le résoudre ?
L'app n'affiche que ce que votre fournisseur envoie. Avec 401, 403, 458, 512 et 5xx, seul le fournisseur peut aider.

=== buffering | fix | saccades,décalage,tampon,gel,internet lent,cercle de chargement,4k,tremblement,wifi,chaîne de secours,chaîne de remplacement,lecture anticipée,changer la qualité,films qui s'arrêtent
# L'image saccade ou s'arrête
En général, c'est la connexion. Testez dans cet ordre.
## Test rapide
1. Essayez **une autre chaîne**. Si elle fonctionne bien, la première chaîne est le problème.
2. Choisissez une **qualité plus basse**. La 4K demande beaucoup de débit.
3. Rapprochez la télé de la box ou utilisez un **câble réseau**.
4. Redémarrez la box et la télé.
## Réglages qui aident
| Réglage | Où |
| Mémoire tampon plus grande | [[Réglages > Lecteur > Réseau et fréquence d’images > Tampon (internet lent)]] |
| Attendre plus longtemps après une pause | [[Réglages > Lecteur > Réseau et fréquence d’images > Nouvelles tentatives automatiques]], choisissez *Plus* |
| Limiter la qualité | [[Réglages > Lecteur > Source et qualité]] |
| Passer seule à une autre qualité | [[Réglages > Lecteur > Source et qualité > TV en direct : autre qualité en cas de saccades]] |
| Charger les films plus à l'avance | [[Réglages > Lecteur > Réseau et fréquence d’images > Préchargement étendu pour les films (bêta)]] |
| Soulager une clé faible | [[Réglages > Général > Performances de l'appareil > Appareil peu puissant]] |
La lecture anticipée marche seulement avec Android 8.1 ou plus récent et plus de 3 Go de mémoire. Elle couvre les coupures courtes. Elle n'aide pas si votre connexion est toujours trop lente.
## Choisir votre propre chaîne de remplacement
Si une chaîne saccade, se bloque ou ne démarre pas, l'app peut passer à une chaîne que vous choisissez.
1. Maintenez **OK** sur la chaîne et choisissez [[Choisir une chaîne de secours]].
2. Maintenez **OK** sur l'autre chaîne et choisissez *Secours pour « … »*.
3. Activez [[TV en direct : autre qualité en cas de saccades]], voir le tableau ci-dessus.
Vous pouvez en choisir jusqu'à trois. L'app revient seulement quand vous changez de chaîne.
## Seulement le soir ?
Alors le fournisseur ou votre ligne internet est surchargé. Une mémoire tampon plus grande aide un peu. Le reste dépend du fournisseur.
## L'image tremble dans les films, sans chargement ?
Activez [[Adapter la fréquence d'images]] sur la même page du lecteur.

=== no-sound | fix | son,audio,muet,faible,silence,volume,ac3,dts,dolby,barre de son,fort,désynchronisé,décalage audio,son en avance,son en retard,le son s'arrête
# Pas de son, ou le son est trop faible
Souvent, une seule piste audio est mal choisie.
## Pas de son du tout
? Où manque le son ?
= Seulement sur l'écran d'accueil
C'est voulu. La petite vignette de l'écran d'accueil est toujours muette.
= Sur une chaîne ou un film
Ouvrez [[Audio et sous-titres]] dans le lecteur et choisissez **une autre piste audio**.
= Partout dans l'app
1. Vérifiez le volume et le mode muet sur la télé **et** sur la barre de son.
2. Avez-vous appuyé sur muet sur la télécommande du téléphone ? Appuyez de nouveau.
3. Mettez [[Réglages > Audio et sous-titres > Égalisation du son]] sur *Désactivé* pour tester.
4. Redémarrez la télé.
= Aussi dans les autres apps
Alors c'est la télé ou le câble. Vérifiez la sortie son dans les réglages de la télé.
## Trop faible, ou les voix sont difficiles à comprendre
Ouvrez [[Réglages > Audio et sous-titres > Égalisation du son]] et choisissez *Clear speech*. *Night mode* adoucit les scènes bruyantes.
## Le son et l'image ne correspondent pas
Ouvrez [[Réglages]] dans le lecteur et changez [[Décalage du son]]. Cela vaut pour tous les titres sur cet appareil.
## Le lecteur se met en pause tout seul
Une autre app ou un assistant vocal a pris le son. Appuyez sur lecture pour continuer.

=== guide-empty | fix | pas d'epg,guide vide,mauvaise émission,mauvaise heure,xmltv,pas d'information,fuseau horaire,guides publics,xz,gz,décalage horaire,une heure d'écart,heures décalées,configurer le guide
# Le guide TV est vide ou faux
Trois causes différentes, trois solutions rapides.
? Qu'est-ce qui ne va pas ?
= Le guide est vide pour toutes les chaînes
1. Attendez quelques minutes après avoir chargé la playlist.
2. Choisissez [[Configurer le guide]] dans le guide vide, ou ouvrez [[Réglages > TV en direct et guide > Programme TV]], et choisissez [[Recharger]].
3. Toujours vide ? Votre fournisseur n'envoie peut-être pas de guide. S'il a une **adresse XMLTV**, saisissez-la là et choisissez [[Enregistrer et charger]]. Les fichiers en .xml, .gz et .xz fonctionnent.
4. Pas d'adresse ? Choisissez jusqu'à trois pays sous [[Guides TV libres]] sur la même page. Cette collection gratuite remplit les chaînes sans guide. Elle peut disparaître à tout moment.
= Seules certaines chaînes sont vides ou affichent une autre émission
1. Maintenez **OK** sur la chaîne.
2. Choisissez [[Choisir un guide TV …]].
3. Choisissez la chaîne correspondante, même si le nom est un peu différent.
= Toutes les heures sont décalées de plusieurs heures
1. Vérifiez le [[Fuseau horaire]] sous [[Réglages > Langue et région]].
2. [[Corriger automatiquement le fuseau du guide TV]] est-il activé sous [[Réglages > TV en direct et guide > Programme TV]] ? L'app compare alors le guide avec le guide court de votre fournisseur et affiche la correction détectée. Elle ne change pas votre propre guide TV.
= Les heures sont fausses sur une seule chaîne
1. Maintenez **OK** sur la chaîne et choisissez *Décalage horaire du guide TV …*.
2. Choisissez la ligne avec l'émission qui passe vraiment maintenant.
= Les chaînes d'événements n'ont pas de guide
L'app peut lire le match et l'heure dans le nom de la chaîne. [Comment l'activer](tv-guide)

=== titles-missing | fix | manquant,introuvable,recherche,chaînes disparues,séries,épisodes,catégories manquantes,disparu,masqués par votre choix,tout charger,incomplète,filtre du portail,continuer la recherche
# Des chaînes, films ou séries manquent
Ils sont souvent simplement filtrés.
## Vérifiez dans cet ordre
1. **Langues :** ouvrez [[Réglages > Genres et catégories > Langues des contenus]]. La langue est-elle activée ?
2. **Catégories :** la catégorie est-elle masquée sous [[Afficher et masquer les catégories]] ?
3. **Contrôle parental :** [[Masquer les contenus pour adultes]] peut aussi masquer des titres par erreur.
4. **Choix lors de l'ajout :** regardez votre playlist sous [[Réglages > Playlists]]. Est-il écrit que votre choix masque des entrées ? Ouvrez [[Choisir le contenu]] et choisissez [[Tout charger]].
5. **Titres en panne :** [[Masquer les titres en panne]] est-il activé sous [[Réglages > Lecteur > Source et qualité]] ?
6. **Actualiser :** choisissez [[Recharger]] sous [[Réglages > Playlists]].
## Toujours absent ?
Choisissez [[Recharger la playlist depuis zéro]] sous [[Réglages > Playlists]]. Vos favoris et identifiants restent.
L'app a dit que la playlist est arrivée incomplète ? [Que faire alors](playlist-not-loading)
## Vous utilisez un portail Stalker
Au début, l'app charge seulement une partie de chaque catégorie. Utilisez la **recherche** : elle trouve aussi les titres sur le portail. La page de recherche montre où en est l'index des titres. Vous pouvez tout chercher avant qu'il soit terminé.
Un filtre dans une catégorie continue de chercher de lui-même. S'il demande, choisissez [[Continuer la recherche]].
## Votre playlist a disparu après un redémarrage
Mettez à jour vers la dernière version, puis rechargez la playlist. Si cela se reproduit, [signalez-le](report-problem), s'il vous plaît.

=== app-slow | fix | lente,lag,ralentissement,plantage,mémoire,fire tv stick,gel,stockage,cache
# L'app est lente ou plante
Les petites clés ont peu de mémoire. Ces étapes aident le plus.
1. Ouvrez [[Réglages > Général > Performances de l'appareil]] et choisissez [[Appareil peu puissant]]. Cela désactive les animations et les aperçus.
2. Chargez [moins de langues et de catégories](categories-languages). Avec de grandes playlists, c'est le plus efficace.
3. Redémarrez la télé : débranchez-la dix secondes.
4. Libérez de l'espace. Supprimez les apps inutilisées et videz le cache sous [[Réglages > Stockage > Cache]].
5. [Installez la dernière version](update-fails).
! Après une mise à jour, l'app trie votre playlist une fois en arrière-plan. Laissez-la ouverte quelques minutes.
Elle plante encore ? [Envoyez-nous le rapport](report-problem). Il montre ce qui s'est passé.

=== phone-page | fix | qr,la page ne s'ouvre pas,mauvais code,verrouillé,pas connecté,wifi,réseau invité,code à 6 chiffres,redemande le code
# La page du téléphone ne s'ouvre pas
Dans la plupart des cas, le téléphone et la télé ne sont pas sur le même réseau.
## Vérifiez cela
1. Le téléphone et la télé utilisent le **même Wi-Fi**. Pas un réseau invité, pas les données mobiles.
2. **VPN désactivé** sur le téléphone.
3. L'app est **ouverte** sur la télé.
4. Saisissez à la main l'adresse sous le code QR, exactement comme affichée et avec *http://*.
| Message | Que faire |
| Mauvais code | Relisez le code à 6 chiffres sur la télé. Il change au redémarrage de l'app |
| Verrouillé | Trop de mauvais codes. Attendez une minute |
| L'appareil n'est pas connecté à un Wi-Fi | Connectez d'abord la télé à votre réseau domestique |
## Toujours rien ?
Certaines box isolent les appareils entre eux. Cherchez *AP isolation* ou *client isolation* dans la box et désactivez-le.

=== update-fails | fix | mise à jour,installation,signature,play protect,bloqué,dangereux,sources inconnues,non installée
# Installer une mise à jour, ou réparer une mise à jour qui échoue
Vos playlists et favoris restent quand vous installez par-dessus l'ancienne version.
## Mettre à jour
1. Ouvrez [[Réglages > Mises à jour]].
2. Choisissez [[Rechercher maintenant]], puis [[Télécharger et installer]].
## Si cela échoue
? Que dit la télé ?
= Non autorisé / apps inconnues
Autorisez [[Install unknown apps]] pour **IPVIO Stream** dans les réglages de la télé. [Où le trouver](install).
= La signature ne correspond pas
Votre version installée vient d'une autre source. Faites d'abord [une sauvegarde](backup-transfer), désinstallez-la, puis installez la [version officielle](install).
= Play Protect bloque l'app
Vérifiez que vous avez téléchargé le fichier officiel. Si vous lui faites confiance, choisissez [[Install anyway]] sous *Plus de détails*. Certains boîtiers ne proposent pas cela. Nous n'avons pas encore de solution pour eux.
= Téléchargement incomplet ou somme de contrôle erronée
Vérifiez l'espace libre et réessayez. Si cela échoue encore, utilisez le code Downloader **4200542**.
! Ne désinstallez pas l'app sans sauvegarde. La désinstallation supprime les playlists, les favoris et les enregistrements.

=== report-problem | fix | bogue,contact,aide,assistance,reddit,github,signaler,diagnostic,journal
# Signaler un problème
Rien n'a aidé ? Alors nous devons savoir ce que voit votre télé.
## Obtenir le rapport
1. Ouvrez [[Réglages > Diagnostic]].
2. Choisissez [[Ouvrir sur le téléphone]] et scannez le code QR.
3. Copiez le texte sur votre téléphone.
Le rapport ne contient ni adresses, ni noms d'utilisateur, ni mots de passe.
## L'envoyer
{report}
Décrivez ce que vous avez fait, ce qui s'est passé et quel appareil vous utilisez. **Ne publiez jamais l'adresse de votre playlist ni votre identifiant.**

=== privacy | about | confidentialité,données,traçage,cookies,sécurité,chiffrement,trakt,stockage,mot de passe,vpn,kill switch,incognito,iptv-org,epgshare01,jellyfin,webdav,live sync
# Confidentialité et sécurité
Ce que font l'app et ce site web avec vos données.
## L'app
IPVIO Stream est gratuite et open source (GPL-3.0). Elle n'a pas de comptes propres ni de serveur propre. Le développeur ne reçoit pas vos données, et l'app n'a ni analyse ni publicité.
## Ce qui reste sur votre appareil
- Les playlists et leurs identifiants, les favoris, l'historique de visionnage, les réglages et les clés API sont stockés uniquement sur votre appareil.
- Les adresses des playlists avec leurs identifiants sont chiffrées avec le trousseau Android lorsque l'appareil en a un. Sans trousseau, elles sont stockées non chiffrées.
- Une sauvegarde n'est créée que lorsque vous la demandez. Vous choisissez où elle va : un fichier, votre téléphone ou votre propre Google Drive si vous l'activez. Les playlists d'une sauvegarde sont chiffrées avec votre mot de passe. Les sauvegardes faites avant la version 1.7 ne sont pas chiffrées.
- « Reprendre la lecture » est sauvegardé et synchronisé sans adresses de flux. Les sauvegardes faites avec la version 1.5.8 ou plus ancienne les contiennent encore, et donc vos identifiants. Supprimez ces fichiers.
- **Mode incognito :** tant qu'il est activé, l'app n'enregistre ni historique, ni points de reprise, ni marques de lecture, ni recherches. Votre fournisseur voit toujours ce que vous lisez.
## À quoi l'app se connecte
- **Votre fournisseur de playlist** reçoit les requêtes nécessaires pour lire et lister les contenus.
- **GitHub** : l'app y cherche les mises à jour.
- **TMDB, OMDb et les services de sous-titres** ne sont utilisés qu'avec les clés que vous saisissez. Ils reçoivent les titres que vous cherchez. TheIntroDB n'a pas besoin de clé.
- **MDBList** (facultatif) : avec une clé, l'app envoie des identifiants de titres et des adresses de listes à api.mdblist.com pour obtenir des notes et des éléments de liste. Sans clé, rien n'est envoyé. La clé est chiffrée sur l'appareil et ne fait pas partie des sauvegardes.
- **Les serveurs de secours Xtream** reçoivent les identifiants de leur playlist. Ajoutez seulement des adresses de confiance.
- **TMDB, catégories intelligentes et enfants** (facultatif) : avec votre accord, l'app demande à TMDB des listes générales de titres. Pour l'espace enfants et le profil enfant, elle demande aussi l'âge conseillé des titres pour enfants et familles, par leur numéro TMDB.
- **iptv-org** (facultatif, désactivé au début) : logos de chaînes et données libres sur les chaînes. Ce serveur et ceux des logos voient votre adresse IP.
- **epgshare01.online** (facultatif, désactivé au début) : guides TV publics pour les pays que vous choisissez. Ce serveur voit votre adresse IP.
- **Vos propres serveurs** (facultatif) : Jellyfin reçoit une fois votre nom et votre mot de passe, le modèle de l'appareil et la version de l'app. Un dossier réseau reçoit vos enregistrements et les identifiants saisis. Les mots de passe et clés d'accès ne sont dans aucune sauvegarde.
- **Google Drive** (facultatif) : les sauvegardes et Live sync vont dans un dossier de l'app dans votre propre Drive. Les playlists, identifiants et clés API n'y vont que chiffrés avec votre mot de passe de synchronisation. Les noms des catégories masquées, des listes et des profils, ainsi que les réglages, n'y sont pas chiffrés.
- **Codes QR d'aide :** la télé n'envoie rien. Le lien contient le sujet, le code d'erreur, la langue, la version de l'app et le modèle de l'appareil.
## Trakt (facultatif)
IPVIO Stream utilise Trakt, mais n'est ni approuvée ni certifiée par Trakt. Elle est désactivée tant que vous ne la connectez pas sous [[Réglages > Import et Trakt]].
- L'app lit vos films et épisodes vus et votre liste à voir. Elle **lit seulement** et ne change jamais votre compte Trakt. Chaque profil a sa propre connexion.
- Les titres sont comparés à votre playlist sur l'appareil. Rien n'est envoyé ailleurs qu'à Trakt.
- Vous vous connectez sur trakt.tv depuis votre téléphone. Trakt renvoie alors le téléphone vers une [page de ce site web](https://emrodev.github.io/IPVIO-Stream/trakt-callback/) qui n'affiche qu'un code à usage unique et ne stocke ni n'envoie rien.
- Le jeton d'accès et le jeton de renouvellement sont chiffrés avec le trousseau Android. Sans trousseau, rien n'est stocké et la connexion est refusée. Les jetons ne font pas partie du fichier de sauvegarde.
- [[Déconnecter Trakt]] sur la même page révoque le jeton chez Trakt et le supprime de l'appareil.
## Ce qu'il faut savoir
- Les pages de la **télécommande du téléphone** utilisent du HTTP simple sur votre réseau local et sont protégées seulement par un code à 6 chiffres. Utilisez-les uniquement sur votre propre Wi-Fi de confiance. Qui a le code peut par exemple voir et changer les adresses de playlists, qui peuvent contenir des mots de passe. D'autres personnes sur le même réseau peuvent lire ce que vous tapez sur le téléphone.
- Les **connexions non chiffrées** sont autorisées dans l'app, car beaucoup de fournisseurs IPTV diffusent leurs flux en HTTP simple.
- **Problèmes de certificat :** si un certificat ne correspond pas au nom du serveur, l'app peut passer de HTTPS à HTTP sans avertissement. C'est utilisé pour la connexion Stalker, donc les identifiants peuvent être envoyés sans chiffrement.
- **VPN :** le coupe-circuit est désactivé au début. Sans lui, le trafic continue sans VPN si le tunnel tombe. Il couvre seulement cette app, pas les lecteurs externes ni les autres apps. [En savoir plus sur le VPN](vpn)
- **Serveur DNS propre :** le DNS classique envoie les noms des hôtes visités sans chiffrement. Utilisez une adresse https pour des recherches chiffrées. Le réglage ne couvre pas le flux vidéo.
Tous les points connus figurent dans les [notes de sécurité](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/SECURITY.md). Cette page en est un résumé, ainsi que de la [politique de confidentialité](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/PRIVACY.md).
## Ce site web
- Pas de cookies, pas d'analyse, pas de publicité. Les pages, les polices et les images viennent toutes de ce site web.
- Le **stockage local** de votre navigateur ne garde qu'une chose : la langue, si vous cliquez sur le choix de langue.
- Le **stockage de session** garde la version de l'app, l'appareil et le code d'erreur d'un code QR de l'app, pour préremplir un signalement de problème. Le navigateur le supprime à la fermeture de l'onglet.
- La **recherche** s'exécute dans votre navigateur.
- Le **signalement de problème** n'envoie rien par lui-même. Si vous choisissez Reddit ou GitHub, votre texte fait partie du lien qui s'ouvre là-bas.
- Le site est hébergé par **GitHub Pages**. GitHub reçoit ce que reçoit tout serveur web, comme votre adresse IP et l'adresse de la page, y compris ce qu'un code QR de l'app y ajoute. Voir la [déclaration de confidentialité de GitHub](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
## Questions
Posez-les sur [GitHub](https://github.com/Emrodev/IPVIO-Stream/issues). Ne publiez jamais l'adresse de votre playlist ni votre identifiant.

=== verify-apk | about | vérifier,apk,signature,certificat,sha-256,somme de contrôle,attestation,authentique,officiel
# Vérifier l'APK
Vérifiez que votre IPVIO-Stream.apk est signé par le projet.
Il vous faut un ordinateur et le fichier téléchargé. Le fichier officiel se trouve sur la [page des versions](https://github.com/Emrodev/IPVIO-Stream/releases/latest).
## Vérifier le certificat
Chaque APK publié est signé avec le certificat du projet. L'empreinte SHA-256 de ce certificat est :
```
e447a64b67fa17ad8caf0372e93e8b52fc9809b9e4c17c75e8477538ebe8b560
```
Pour vérifier un fichier téléchargé :
```
apksigner verify --print-certs IPVIO-Stream.apk
```
La ligne *certificate SHA-256 digest* doit afficher l'empreinte ci-dessus. *apksigner* fait partie des build-tools du SDK Android.
! Si l'empreinte est différente, n'installez pas le fichier.
## Vérifier la compilation (facultatif)
Les versions compilées par GitHub Actions portent aussi une attestation de provenance, qui montre que le fichier a été compilé à partir de ce dépôt par son workflow de publication. Vérifiez-la avec la [CLI GitHub](https://cli.github.com/) :
```
gh attestation verify IPVIO-Stream.apk --repo Emrodev/IPVIO-Stream
```
Les versions publiées avant l'ajout de l'étape d'attestation n'ont pas d'attestation.
Étape suivante : [installez l'app](install).

=== quick-start-tv | start | tv,télé,premier démarrage,télécommande,débutant,installation,liste de test,fire tv,google tv,android tv
# Démarrage rapide sur la télé
De l'installation à la première chaîne, étape par étape. Il vous faut seulement votre télé et la télécommande.
! IPVIO Stream ne fournit aucun contenu. Sans fournisseur IPTV, il n'y a ni chaînes, ni films, ni séries. L'application est seulement un lecteur.
Plus rapide avec le téléphone : scannez le code QR affiché sur la télé et saisissez-y l'adresse. Les autres étapes restent les mêmes.
## 1. Obtenez l'adresse de votre liste
Votre fournisseur vous donne une adresse web (M3U), ou un serveur, un nom d'utilisateur et un mot de passe (Xtream). Sans l'un de ces éléments, l'application n'affiche aucune chaîne.
Vous voulez seulement essayer ? Utilisez la liste de test publique : https://iptv-org.github.io/iptv/index.m3u
Il s'agit d'une liste publique gratuite issue d'un projet communautaire. Elle contient environ 11 000 chaînes d'internet, pas seulement des exemples. Nous ne l'exploitons pas, et beaucoup de chaînes ne fonctionnent plus ou changent. Utilisez-la uniquement pour tester l'application.
## 2. Installez l'app sur la télé
IPVIO Stream fonctionne sur Fire TV, Google TV et Android TV. Voici comment l'installer : [Installer l'app](install).
## 3. Ouvrez Add playlist
Ouvrez IPVIO Stream sur la télé et choisissez [[Ajouter une playlist]].
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 4. Saisissez la playlist
Choisissez [[Saisir ici]], puis [[Lien M3U]] (ou [[Xtream-Login]]). Saisissez l'adresse ou les identifiants avec la télécommande. Choisissez [[Ajouter]]. La télé affiche alors une boîte "Choose on the phone" avec un code QR. Vous pouvez continuer sans téléphone : choisissez [[Choisir sur le téléviseur]] pour fermer la boîte et continuer.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 5. Choisissez les pays et chargez les chaînes
La télé affiche l'écran « De quels pays veux-tu voir des contenus ? ». Au début, tout est sélectionné. Retirez les pays dont vous n'avez pas besoin, puis choisissez [[Charger]]. Avec [[Choisir catégorie par catégorie]], vous choisissez plus précisément, avec [[Choisir sur le téléphone]], vous le faites sur le téléphone, et [[Tout charger]] saute la question. Moins de pays se chargent plus vite. Attendez ensuite que la liste des chaînes apparaisse.
{img:quick-countries|The country screen}
## 6. Si rien ne se passe
- **"Not found (404) or server not found"** : l'adresse est fausse, ou la télé ne joint pas le serveur. Vérifiez l'adresse lettre par lettre. Détails : [La liste ne se charge pas](playlist-not-loading).
