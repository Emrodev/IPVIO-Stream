=== install | start | download,apk,fire tv,firestick,google tv,android tv,downloader,4200542,vega
# Install the app on Fire TV or Android TV
Two minutes with the free Downloader app. No account needed.
## Which device do you have?
? Choose your device to see how to install
= Fire TV
Some new Fire TV models run Vega OS instead of Android. Android apps such as this one cannot be installed on them.
1. Open the app store on your TV and install **Downloader** (by AFTVnews).
2. Open Downloader and enter the code **4200542**. The app file downloads.
3. The TV asks for permission. Allow [[Install unknown apps]] for Downloader.
4. Choose **Install**, then **Open**.
**Where is the permission?** Open [[Settings > My Fire TV > Developer options > Install unknown apps]] and switch Downloader on. If you do not see *Developer options*, open [[My Fire TV > About]] and press OK seven times on the name of your device.
= Google TV, Android TV or Android box
1. Open the app store on your TV and install **Downloader** (by AFTVnews).
2. Open Downloader and enter the code **4200542**. The app file downloads.
3. The TV asks for permission. Allow [[Install unknown apps]] for Downloader.
4. Choose **Install**, then **Open**.
**Where is the permission?** Open the TV settings and look for [[Apps > Security & restrictions > Unknown sources]]. Switch Downloader on. The names differ a little between brands.
= Android phone or tablet
Download the file from the [releases page](https://github.com/Emrodev/IPVIO-Stream/releases/latest) in your browser, open it and allow the installation.
= Fire TV with Vega OS
**IPVIO does not run here.** Vega OS is not Android. Android apps such as this one cannot be installed on it.
= Samsung TV (Tizen) or LG TV (webOS)
**IPVIO does not run here.** There is no version for Samsung Tizen or LG webOS.
= Apple TV
**IPVIO does not run here.** There is no version for Apple TV.
! You need Android 7.0 or newer.
Want to be sure about the file? [Verify the APK](verify-apk).
Next step: [add your playlist](add-playlist).

=== add-playlist | start | m3u,xtream,stalker,mac,login,link,url,portal,demo,add playlist,which link,user agent,identifier,serial number,device id,countries,tidy up,drm,clearkey,widevine,incomplete
# Add your playlist
IPVIO is only a player. The channels come from your own playlist.
! The app contains no channels, movies or series, and we cannot give you a link. You get the login from your IPTV provider.
## What did your provider give you?
? Choose what you have
= A web address (M3U)
1. Choose [[Enter it here]], then [[M3U link]].
2. Type the full address, including *http://* or *https://*.
3. Choose [[Add]].
= Server, user name and password (Xtream)
1. Choose [[Enter it here]], then [[Xtream-Login]].
2. Enter server, user name and password. Capital letters matter.
3. Choose [[Add]].
= Portal address and MAC address (Stalker)
1. Choose [[Enter it here]], then [[Stalker portal]].
2. Enter the portal address and the MAC address, for example *00:1A:79:12:34:56*.
3. Choose [[Add]].
The portal rejects the login? Open [[Advanced]] and change *Empty fields: Automatic* to *Empty fields: Send empty*. Do this only if your provider requires it or the login fails otherwise.
= A file
Choose [[Enter it here]], then [[File from device]]. If your TV has no file picker, [send the file from your phone](phone-setup).
= Nothing yet
Choose [[Continue without playlist]]. A demo with sample channels opens, so you can look around first. Nothing is saved.
{img:add-playlist|The Add playlist screen}
## Typing takes too long?
Scan the QR code next to the form and [type on your phone](phone-setup). This is the easiest way.
## Choose only what you need
The app asks which countries and categories to load. Everything is selected at first: leave out what you do not want. The app then starts faster and needs less memory. You can change it later under [[Settings > Playlists > Choose content]].
## Special cases
- **Your provider accepts only a certain app:** open [[Advanced]] and switch the identifier to *Identifier: custom*. Later you find it under [[Settings > Playlists > Edit]].
- **Protected channels:** channels with ClearKey play. Widevine and PlayReady do not. Such streams cannot be downloaded.
- **Too much in the list:** [[Settings > Playlists > Tidy up the playlist]] helps you clean up. [How it works](categories-languages)
- **Your own server at home:** [Jellyfin and Tvheadend](own-servers)
Does it not load? Go to [The playlist does not load](playlist-not-loading).
[Get the most out of IPVIO](best-setup)

=== best-setup | start | best settings,tips,tricks,recommended,get started,first setup,optimize,personalize,customize,blog,how to use,kids profile,start checklist
# Get the most out of IPVIO
Set the app up once, in the right order, and it feels like it was made for you.
! IPVIO Stream does not provide any content. Without an IPTV provider there are no channels, movies or series. The app is only a player.
You do not have to do everything here. Take what you like and skip the rest. Short on time? Steps 1 to 3 make the biggest difference.
## 1. Add your playlist and keep only what you watch
Without a playlist there is nothing to see, so [add it first](add-playlist). Then clean up right away. Which languages do you speak? Which categories will you never open? Everything you leave out makes the app faster and tidier.
- Changed your mind? Choose again with [[Playlists > Choose content]] in the settings.
- Hide single categories under [[Settings > Genres & categories > Show and hide categories]], or let [[Settings > Playlists > Tidy up the playlist]] help you.
- Set how often the playlist is refreshed under [[Settings > Playlists > Update automatically]]. Once a day is a good start.
## 2. Take your phone, not the remote
Sorting, typing and picking favorites is much quicker on the phone. Open [[Phone search]] at the bottom of the menu and scan the QR code. No app needed. [How to connect your phone](phone-setup)
{img:shots/29-phone-setup-s|Setup on the phone: playlists, categories, favorite teams and API keys}
## 3. You like movies and series? Enter the API keys
The keys are free and bring posters, descriptions, ratings and subtitles. Many of the extras below need the TMDB key. Enter them on the phone under [[Setup > API keys]] or on the TV under [[Settings > API keys]].
| Key | What you get |
| TMDB | Posters, descriptions, cast, trailers, Discover and smart categories |
| OMDb | Ratings from IMDb and Rotten Tomatoes |
| OpenSubtitles, SubDL | [Subtitles to download](find-subtitles) |
| MDBList | More ratings, for example Metacritic and Letterboxd |
Restart the app once afterwards. [Where to get the keys](posters-ratings)
## 4. Make movies and series yours
- **Discover:** tell it your mood and your time, and it suggests titles from your own playlist. Great for finding movies you did not know you had. Switch it on under [[Settings > Discover]].
- **Smart categories:** heists, prison, time travel, slashers and many more that normal genres do not have. You find them under [[Settings > Genres & categories > Smart categories]].
- **Clean titles:** [[Settings > Genres & categories > Clean up titles]] hides prefixes such as *DE |* in front of the names.
- **Anime fan?** Switch on the [[Anime hub]]. It gets its own menu entry. The switch is on the smart categories page.
- **Children at home?** The [[Kids hub]] on the same page shows only children's and family titles up to the age you choose.
- **Your lists:** bring your Letterboxd watchlist or your MyAnimeList, or connect Trakt, under [[Settings > Import & Trakt]].
- **Straight to the categories:** you do not need the start pages of Movies and Series? Switch on [[Movies and series straight to categories]] under [[Settings > General > At startup]].
{img:shots/13-discover-suggestion-s|Discover suggests a title from your playlist}
! The Kids hub is not a lock. The rest of the app stays open. For a locked area, add a [Kids profile](profiles-parental).
**The stream keeps stopping?** Use the download button on the page of a movie or episode and watch it later without loading breaks. Download only what you are allowed to, and check the terms of your provider.
## 5. Tidy up Live TV
1. On the phone, open [[Setup > Live TV categories]]. Move your categories to the top and hide the others.
2. Search for your channels on the phone and tap the star. They are now in your [favorites](favorites). On the TV, hold **OK** on a channel instead.
3. You do not need the app's own categories for sports, movies, documentaries, kids, news and music? Switch off [[Genre categories in Live TV]] under [[Settings > Live TV & guide > Channels]].
4. On the same page, [[Bundle channel qualities]] decides whether HD, FHD and 4K of a channel share one row.
5. You have your own XMLTV address? Enter it under [[Settings > Live TV & guide > TV guide]]. It fills gaps in the TV guide.
6. Choose the player buttons you want to see, and their order, under [[Settings > Live TV & guide > Controls]].
{img:shots/03-live-list-s|The channel list in Live TV}
## 6. Build your own Sports Hub
Live games, schedule, leagues and tables in one place. It gets really good when it shows only your sport.
1. Under [[Settings > Sports Hub > Sports]], switch off every sport you do not watch. [[Competitions]] does the same for single leagues and cups.
2. Open the Sports Hub, go to your team and choose [[Add to favorites]]. On the phone it is [[Setup > Favorite teams]].
3. Do the same with your favorite leagues.
4. With [[Customize Sports Hub]] you sort the tabs or hide them. [All about the Sports Hub](sports-hub)
{img:shots/34-sports-favorites-s|Your teams and leagues in the Sports Hub}
You do not watch sports at all? Hide the Sports Hub in the menu, see step 8.
## 7. Set sound and subtitles once
All of this is under [[Settings > Audio & subtitles]].
- Choose your language under [[Audio track]]. The app then picks it by itself.
- You prefer the original? Switch on [[Original language first]].
- You always want subtitles? Set [[Subtitles]] to [[Always on]] and choose the language.
- Pick size, color and background under [[Subtitle style]]. You see the result at once.
## 8. Make it look good
You look at the app every day, so choose something you like.
- **Colors and style:** [[Settings > Design and color]]. [[Ready-made designs]] change the whole look in one step.
- **Menu:** hide what you never use and sort the rest under [[Settings > Menu]].
- **Home screen:** choose the rows you want under [[Settings > Customize home]].
{img:shots/24-design-colour-s|Design and color with a live preview}
## 9. A few settings that are worth a look
- **Trailers:** they are off on new installations. Switch them on for the home screen or for the page of a movie or series under [[Settings > General > Trailer]].
- **No screensaver:** [[Keep the screen awake while browsing]] under [[Settings > General > Controls]] keeps the TV awake while the app is open. Handy when you leave the room for a moment. It is normally already on.
- **DNS and VPN:** you can set your own DNS server or [use a VPN](vpn) under [[Settings > General > DNS & VPN]]. Most people do not need it.
## 10. Several TVs? Keep them in sync
Connect Google Drive under [[Settings > Backup > Google Drive]] and switch on *Live sync* on every device. Favorites and history are then the same everywhere. [How to set up Google Drive](google-drive)
That is it. Enjoy watching!

=== phone-setup | start | phone,qr code,remote,keyboard,typing,scan,4-digit code,smartphone,6-digit code,type with phone,paste,dictate,color keys
# Use your phone to type, search and control
Scan a QR code, and your phone becomes keyboard and remote. No app needed on the phone.
## Connect
1. Make sure phone and TV are on the **same Wi-Fi**.
2. On the TV, open [[Phone search]] at the bottom of the menu. On a new TV, use the QR code on the *Add playlist* screen.
3. Scan the QR code with your phone camera.
4. Enter the **6-digit code** shown on the TV. The phone remembers it until the app on the TV is restarted.
{img:phone-remote|The remote on the phone}
## What you can do there
- **Remote:** arrows, OK, volume, channels, pause and skipping. While something plays you can also change audio and subtitles or search subtitles online.
- **Search:** find a movie, series or channel and start it on the TV.
- **Setup:** add, edit and delete playlists, sort and hide categories, enter API keys, assign the color keys, change the language.
## Type on the TV with the phone keyboard
1. Connect the phone once as above.
2. On the TV, move to an input field, for example the search.
3. The phone shows *Type with your phone*. Type, paste or dictate, then choose *Done*.
Passwords, keys and addresses that are already on the TV are never shown on the phone. What you type replaces them. A PIN can only be entered with the TV remote.
## Send a playlist from the phone
Keep the phone page open after you send the playlist. When the TV asks for the content, you choose it right there.
! The connection stays inside your home network and is not encrypted. Do not use it on public Wi-Fi.
Does the page not open? Go to [The phone page does not open](phone-page).

=== remote-keys | start | remote,buttons,keys,long press,hold ok,menu,zap,shortcut,numbers,color keys,colour buttons,red key,green,yellow,blue,assign,customize buttons,reset keys
# What the remote buttons do
The most useful trick: hold OK. It opens a menu almost everywhere.
{remote}
## The trick: hold OK
Hold **OK** for half a second on a channel, movie, category or list. A menu opens with *Add to favorites*, *Move up* and more. If your remote has a **menu button**, that works too.
## While live TV is playing
| Button | What happens |
| Up / Down | Previous or next channel |
| Left | Channel list |
| Right | TV guide |
| OK | Show the controls |
| Hold OK or press 0 | Back to the last channel |
| Numbers | Go to that channel number |
| Red, green, yellow, blue | Nothing at first. You choose the function yourself |
## While a movie is playing
| Button | What happens |
| Left / Right | Skip back or forward |
| OK | Pause and continue |
| Up / Down | Show the controls |
| 0 to 9 | Jump to 0 % to 90 % |
Are Up and Down the wrong way round for you? Change it under [[Settings > Live TV & guide > Controls]].
## Give the keys your own function
Color keys, a held OK, held arrows in the Live TV player, and keys such as Info, Guide and Menu can do what you want.
1. Open [[Settings > General > Remote]].
2. Choose a key, then [[Press]] or [[Hold]], then the function. For example *Last channel*, *Incognito mode on/off* or *Technical info (stays on)*.
3. Your key is missing? Choose [[Add key]] and press it. If nothing happens, the device keeps that key for itself.
You can also assign the color keys [on your phone](phone-setup) under *Setup*, *Color keys*. Only there you can choose a certain channel or category.
Does holding a key do nothing on your remote? Press it twice quickly. That counts as holding.
! Something no longer works? Hold **Back** for 5 seconds in the player. All keys except the color keys are then back to normal.
No key records. To record, use the [Record button in the player](rewind-record).

=== favorites | watch | favourite,favorite,heart,channel list,own list,sort,order,move
# Save favourites and make your own channel lists
Hold OK on a channel. Everything starts there.
## Add a favourite channel
1. Go to the channel in **Live TV**.
2. Hold **OK**.
3. Choose [[Add to favorites]].
For a movie or series, open it and choose [[Add to favorites]] on its page.
{img:hold-ok-menu|The menu after holding OK on a channel}
## Sort your favourites
Hold **OK** on a favourite and choose [[Move up]] or [[Move down]]. Channel up and down on the remote follows this order.
## Make your own list
1. Hold **OK** on a channel and choose [[New channel list …]].
2. Give the list a name, for example *Kids* or *News*.
3. On other channels, hold **OK** again and add them to the list.
## Favourites or My list?
**Favourites** (heart) are things you like, including channels. **My list** (bookmark) is for movies and series you want to watch later.

=== tv-guide | watch | epg,guide,programme,schedule,what's on,reminder,catch-up,archive,automatic reminder,remind me,record later,event,pay-per-view,ppv
# Open and use the TV guide
See what is on now and later, set reminders and watch past shows.
## Open the guide
While a channel is playing, press **Right**.
You want it in the menu? It is hidden there at first. Show it under [[Settings > Menu]].
{img:tv-guide|The TV guide}
## In the guide
- **Left / Right:** earlier and later shows
- **Up / Down:** channels
- **OK on a running show:** watch it
- **OK on a later show:** set a reminder
- **Hold OK on a later show:** [record it](rewind-record) or remind you every time
- **OK on a past show:** watch it from the archive, if the channel has one
## Automatic reminders
The app can remind you of a show, a team or a league by itself.
1. In the TV guide, hold **OK** on a show and choose [[Remind automatically …]].
2. Or enter names under [[Settings > Live TV & guide > Reminders]].
The app searches only while it is open, and only in the loaded TV guide.
## Event channels without a guide
Some channels have the game and the time in their name. Switch on [[Event times from channel names]] under [[Settings > Live TV & guide > Channels]]. The event then shows as a show, and Live TV gets the category *Events by time*.
! Your provider decides which channels have an archive and how many days it goes back.
Is the guide empty or wrong? Go to [The TV guide is empty or wrong](guide-empty).

=== rewind-record | watch | record,recording,pause,rewind,timeshift,buffer,usb,red button,plan recording,schedule,timer,rewind time,hours,fat32,4 gb,nas,webdav,recording broke off
# Pause, rewind and record live TV
Stop live TV, jump back, or keep a show for later.
## Pause and rewind
1. Open [[Settings > Live TV & guide > Rewind and record]].
2. Switch on [[Rewind live TV]]. Under [[Rewind time]] choose 30 minutes to 4 hours, or leave it at *By buffer size* and choose a [[Buffer size]]. 512 MB is enough for about 10 to 20 minutes in HD.
3. Now you can pause a live channel and jump back with the rewind keys.
4. [[Back to live]] brings you back to the present.
5. To jump far, show the controls and press **Up** to the bar. Hold Left or Right and press OK. On a phone, tap or drag the bar.
One hour needs about 2 to 7 GB. If storage gets short, you can go back less far. With a USB stick or SD card, choose it under [[Storage for the buffer]].
! This works with normal live streams, not with HLS streams. The buffer is deleted when you change the channel, close the player or leave the app for 5 minutes. Recordings go on.
## Record
1. While a channel is playing, press **OK** and choose the round [[Record]] button. The red key of the remote does not record.
2. The show is recorded until its end in the TV guide.
3. Find it under [[Live TV > Recordings]].
Choose a USB stick under [[Storage for recordings]] in the same settings.
! Recording one channel while you watch another needs a second connection at your provider. Recordings in the app folder are deleted when you uninstall the app.
## Plan a recording
1. In the TV guide, hold **OK** on a later show and choose [[Record]].
2. If you like, add minutes before and after the show.
3. All planned recordings are under [[Settings > Live TV & guide > Rewind and record]].
Leave the device on and the app open. We have not tested whether a device also records from standby or with the app closed. You cannot plan a whole series yet.
## Copy recordings
On the same settings page you can copy finished recordings to Google Drive or to a [network folder at home](own-servers). The recording on the device stays. During a copy to Google Drive a notification shows. Android 15 limits how long one copy may take.
## A recording stopped or does not start
| Message | What to do |
| Storage almost full | Free up storage or choose another place |
| File reached the 4 GB limit (FAT32) | The stick or card is formatted with FAT32. Use the internal storage or a stick with another format |
| Cannot record: less than 300 MB free at the storage location | Delete old recordings or use another stick |
| not saved completely (app or device shut down?) | Leave the device on while it records |

=== audio-subtitles | watch | language,audio track,dub,original,subtitle,cc,font size,style,several languages,original language,delay,lip sync
# Change the language and subtitles
For this movie only, or as your default for everything.
## While you watch
1. Show the controls: press **Up** or **Down** in a movie, **OK** on live TV.
2. Open [[Audio & subtitles]].
3. Choose the audio track and the subtitles. The app remembers your choice for this title.
{img:audio-subtitles|Audio and subtitles in the player}
## Set your default
Open [[Settings > Audio & subtitles]]. Choose your preferred audio track, a second choice and the subtitle language. Size, colour and background of the subtitles are there too.
You prefer the original? Switch on [[Original language first]]. Movies then start in their original language if your provider has it.
## One title in several languages
On its page, [[Play]] starts the language that suits you best. With [[Language]] you choose another one. For a series, hold **OK** in that list to choose a language without playing. *Automatic* undoes the choice.
## Sound or subtitles come too early or too late
Open [[Settings]] in the player and change [[Audio delay]] or [[Subtitle delay]]. On live channels the app corrects subtitles with a wrong clock by itself.
## Your language is missing?
The stream only offers what your provider put into it. If there are no subtitles, you can [search for them online](find-subtitles).

=== find-subtitles | watch | subdl,opensubtitles,subtitle search,no key,download subtitles,daily limit,change search term,wrong episode,delete key
# Find subtitles online
The player can search the internet for subtitles. You need a free key once.
## Set it up once
1. Create a free account on **subdl.com** and copy your **API key** from your account page.
2. On the TV open [[Settings > API keys > Subtitles]] and enter it under *SubDL*. The key is long, so [use your phone](phone-setup).
3. Press [[Save and check]]. A green *Key valid* means it works.
## Search
1. While the movie is playing, open [[Audio & subtitles]].
2. Choose [[Search subtitles online]].
3. Pick a result. The app loads it again by itself next time.
Wrong hits? Change the search term above the list, for example to another name or to *S02E05*. You can search on the [phone remote](phone-setup) too.
## If it does not work
| Message | What to do |
| No key for the subtitle search | Enter a key as described above |
| Daily limit reached | Wait until tomorrow or use SubDL |
| No results | The service has no subtitles for this title or language |
OpenSubtitles also works, but its free access is very limited.

=== sports-hub | watch | sports,football,soccer,games,match,scores,live,table,league,team,goal alert,kick-off,knockout,conference,filter,hide results,spoiler
# Sports Hub: games, scores and your channels
See which game is on now, on which of your channels, and open it with one press.
! Scores and schedules come from public data, mostly from ESPN. They can be late or missing. Which games you can watch depends on your playlist.
## Set it up
1. Under [[Settings > Sports Hub > Sports]], switch off every sport you do not watch. [[Competitions]] does the same for leagues and cups. Many smaller ones are off at first, for example boxing, darts, rugby and MotoGP.
2. Open the Sports Hub and add your teams and leagues as favorites.
3. Choose [[Customize Sports Hub]]. Under [[Arrangements]] you set up everything in one step, for example [[Live first]] or [[My teams]].
You liked the hub better before? Choose [[Classic]] under [[Settings > Sports Hub > Sports Hub view]].
## Watch a game
- **OK on a game:** opens its page with events, statistics and the table. [[Watch live]] starts the channel.
- **Several channels:** channels in your languages come first. The app uses your audio languages and the app language.
- **Wrong channel or none?** Open the game and choose [[Assign channel]].
- **Several games at once:** on the *Live* tab choose [[Conference]]. Each game needs its own connection at your provider.
- **Other games while you watch:** open *Running games* in the menu of the Live TV player. OK switches to the game.
## Show only what you can watch
Open the filter button at the top of the hub.
- [[On my channels]] shows only games that one of your channels shows.
- [[In my languages]] shows only games on a channel in your languages.
- [[Save this filter]] keeps your choice under a name. One press brings it back. Hold **OK** on it to rename or delete it.
The list is empty? Choose [[Reset filters]]. The app reads the language from the names of your provider, so it can be missing or wrong.
## Find a team or look ahead
- **Search:** the magnifier at the top finds teams, competitions, games and sports shows.
- **Whole week:** on the *Schedule* tab change [[Day]] to [[Week]].
- **Cup games:** the page of a cup or tournament has the tab [[Knockout]] as soon as that round begins.
- **Close games:** [[Exciting now]] on the overview shows close games shortly before the end, for now only NBA, NHL and college football.
## Reminders and goal alerts
1. Switch on [[Live results]] under [[Settings > Sports Hub]]. Without it there are no alerts.
2. Under [[Alerts]] choose what you want to hear about. [[Remind me]] sets how early: 5, 10, 15 or 30 minutes before the start.
3. The competition must be switched on. The own league of a favorite team always counts.
Marked games and shows also remind you while the app is closed. The device must be on, and the app needs the permission for notifications.
Do alerts come before the goal on your screen? Raise [[Delay]] on the same page.
## No spoilers
Switch on [[Hide results]] under [[Settings > Sports Hub > Sports Hub tabs]]. It also covers the page of a finished game and the phone remote. [[Show result]] shows one game. Headlines in the news can still name results.
## If something is missing
? What is wrong?
= No games or no scores
1. Is [[Live results]] on under [[Settings > Sports Hub]]?
2. Is the competition on under [[Competitions]]?
3. Some smaller competitions have no live minute and load slowly.
= No channel for a game
The app compares the game with your TV guide and the channel names. Is your [TV guide empty](guide-empty)? Then it finds less. You can always use [[Assign channel]].
= "Exciting now" is missing
It shows only while a close game is running, and never with [[Hide results]] on.

=== live-tv | watch | live tv,channel list,search channel,new channels,quality,hd,4k,logo,picture-in-picture,multi view,recently watched,player buttons,incognito,sleep,still watching
# Get more out of Live TV
Find channels faster and arrange the player the way you like it.
## Find a channel
- **Search in the list:** choose [[Search channels]] above the channel list. Several words work too, for example *4K UK*. [[Close]] shows the full list again.
- **Only categories or only catch-up:** use [[Categories only]] and [[Catch-up only]] above the input field.
- **New channels:** the category [[New]] shows what your provider added in the last 7 days. It appears only when there is something new.
## Qualities of a channel
[[Bundle channel qualities]] puts HD, FHD and 4K of a channel in one row. Hold **OK** on the channel to choose another quality. With [[Qualities from all categories]] the menu also lists those from other categories. Both are under [[Settings > Live TV & guide > Channels]].
## Logos and genres
On the same page:
- [[Add channel logos]] fills in missing logos. For a single channel, hold **OK** on it and choose [[Own logo]].
- [[Use open channel data]] sorts more channels into the genres and recognizes more adult channels.
Both are off at first and load lists from the free project iptv-org.
## Arrange the player
- **Buttons:** open [[Settings]] in the player and choose [[Arrange buttons]]. OK picks up a button, Left and Right move it, Up hides it.
- **Position:** [[Button position]] under [[Settings > Live TV & guide > Controls]] moves the buttons to the left, center or right.
- **Recently watched:** hide the row with [[Show “Recently watched”]] on the same page.
- **Black picture between channels?** Leave [[Keep last picture when changing channels]] on under [[Settings > Player > Source & quality]].
## Watch something else at the same time
- **Small window over other apps:** open [[Settings]] in the player and choose [[Android picture-in-picture]]. Or switch on [[Picture-in-picture when pressing Home]] under [[Settings > Player > Source & quality]]. Not every device has it.
- **Several channels:** choose [[Multi view]] in Live TV. Each channel needs its own connection.
## Leave no trace
[[Incognito mode]] is in the menu of the player and under [[Settings > Storage > History]]. While it is on, the app remembers nothing you watch or search. It ends when you close the app.

=== movies-series | watch | movies,series,episodes,trailer,download,next episode,still watching,continue watching,seasons,discover,offline,spoiler picture
# Movies and series: episodes, trailers and downloads
Small settings that make a long evening easier.
## Series
- **Next episode:** it starts by itself. After three episodes without a key press the app asks [[Still watching?]]. Switch this off with [[Ask after three episodes]] under [[Settings > Player > Intro and next episode]].
- **No wait between episodes:** [[Preload the next episode]] on the same page is on at first. It does not work with Stalker portals.
- **Layout:** choose [[Two columns]], [[Classic]] or *TIVIM8* under [[Settings > View > Series page]].
- **No spoilers:** [[Hide episode pictures]] on the page of the series covers the pictures.
## Continue watching
Hold **OK** on a title to remove it from the row. [[Undo]] brings it back for a few seconds.
## Trailers
On new installations no trailer starts by itself. Switch it on under [[Settings > General > Trailer]]. On the home screen you can also hold **OK** on a title and choose [[Trailer]]. Without a TMDB key you get trailers only if your Xtream provider sends them.
## Downloads
1. Open the movie or series and choose [[Download]].
2. You find it in the menu under [[Downloads]]. It plays without internet.
3. Under [[Settings > Downloads]] you choose the place, Wi-Fi only, and [[Delete automatically]] after 14, 30 or 90 days.
Every profile has its own downloads. Protected streams cannot be downloaded. Download only what you are allowed to.
## Find something new
- **Discover** suggests titles from your playlist. [[Like]] and [[Dislike]] teach it your taste. You need a [TMDB key](posters-ratings).
- **Details while you browse:** on the TV, the grid shows year, genre, rating and description of the marked title above the posters.

=== posters-ratings | setup | tmdb,omdb,mdblist,api key,no posters,covers,imdb,rating,trailer,description,delete key,remove key,trakt,letterboxd
# Get posters, descriptions and ratings
Pictures missing? Two free keys fix that.
## Do you need this?
With an Xtream login the app often gets pictures and descriptions from your provider. With a plain M3U address there are usually none. Then a TMDB key helps.
## TMDB: posters, cast, trailers
1. Create a free account on [themoviedb.org](https://www.themoviedb.org/signup) and log in.
2. Open your profile picture, then **Settings > API**, and request a key for personal use.
3. Copy the **API Key** with 32 characters. Not the long *Read Access Token*.
4. On the TV open [[Settings > API keys]], enter it under *TMDB* and press [[Save and check]].
5. Restart the app once.
## OMDb: IMDb and Rotten Tomatoes ratings
1. Request a **FREE** key on [omdbapi.com](https://www.omdbapi.com/apikey.aspx).
2. Click the **activation link** in the e-mail. Without it the key does not work.
3. Enter it under *OMDb* in [[Settings > API keys]].
## Change or delete a key
The keys are shown as text, so you can check them. The red **X** behind a key deletes it.
! Typing keys with the remote is no fun. [Open the page on your phone](phone-setup) and paste them. The keys stay on your device.

=== categories-languages | setup | hide,categories,language,filter,groups,too many channels,foreign,genres,tidy up,clean up,prefix,sort,newest first,kids hub,anime,smart categories,urdu,bengali,portuguese
# Hide categories and languages you do not need
Thousands of foreign channels? Keep only yours.
## Load only your languages
1. Open [[Settings > Genres & categories > Content languages]].
2. Switch off the languages you do not need, or choose [[Only my language]].
3. The playlist loads again. It is now smaller and faster.
The app reads the language from the names of the categories, for example *TR |*. Names it does not know stay visible.
## Tidy up in one go
1. Open [[Settings > Playlists]] and choose [[Tidy up the playlist]].
2. Go through the questions: countries for Live TV, categories that are only divider lines, readable names, duplicates, logos.
3. Nothing changes before you choose [[Apply]]. [[Undo the clean-up]] brings everything back.
## Hide single categories
Open [[Settings > Genres & categories > Show and hide categories]]. Search for a name, for example *Sport*, and switch all hits off or on at once. This works immediately.
With many categories this is quicker [on your phone](phone-setup) under *Setup*.
{img:hide-categories|Show and hide categories}
## Sort by genre
[[Automatic genres]] sorts movies and series into Drama, Comedy, Anime and so on. It needs a [TMDB key](posters-ratings) and takes a few minutes the first time.
## Smart categories, Anime hub and Kids hub
Under [[Settings > Genres & categories > Smart categories]] you get collections such as heists or time travel. The [[Anime hub]] and the [[Kids hub]] add their own menu entry. All of them need a TMDB key, and the app asks before it loads anything.
## Shorter names
[[Settings > Genres & categories > Clean up titles]] hides tags such as *DE |* or *NF -* in front of names. You can add your own.
## Sort titles
- **One category:** use the button [[This category]] above the posters. [[Like everywhere]] undoes it.
- **All categories:** open the quick settings in the header and use [[Title sort]]. [[Category order]] sorts the names of the categories.

=== design-menu | setup | color,theme,text size,font,bigger,sidebar,menu,order,home screen,cut off,overscan,app icon,logo,ready-made designs,card style,series page,reset settings
# Change the look, text size and menu
Make it bigger, calmer or simply yours.
| You want to | Go to |
| Make everything bigger or smaller | [[Settings > Design and color > Display size]] |
| Change the colours | [[Settings > Design and color > Color theme]] |
| Choose a calmer style | [[Settings > Design and color > Style]] |
| Change the whole look in one step | [[Settings > Design and color > Ready-made designs]] |
| Choose another app icon | [[Settings > Design and color > App icon]] |
| Change the layout of the series page | [[Settings > View > Series page]] |
| Get coloured channel cards | [[Settings > Live TV & guide > Channels > Card style]] |
| Fix a picture that is cut off at the edge | [[Settings > Design and color > Adjust screen edge]] |
| Sort or hide menu entries | [[Settings > Menu]] |
| Choose the rows on the home screen | [[Settings > Customize home]] |
| Move the menu to the right or top | [[Settings > Menu > Position]] |
{img:design|Design and color}
Ready-made designs: 8 complete ones change colours, font and style, 15 change only the colours. Some devices show a new app icon only after a restart.
## Something went wrong?
Every settings page has [[Reset this page]] at the bottom. It resets all settings of that page and no others. [[Settings > Reset all]] does it for every page. Your playlists, favourites and history stay.

=== profiles-parental | setup | kids,children,pin,adult,18,profile,who's watching,lock,kids profile,child lock,profile picture,forgot pin,age rating,main pin
# Profiles and parental controls
Separate favourites for everyone, and a PIN for adult content.
## Add a profile
1. Open [[Settings > Profiles]] and choose [[Add profile]].
2. Switch on [[Ask at start: who's watching?]] if the app should ask each time.
3. With [[Choose picture]] you give the profile a picture.
Each profile has its own history, favourites, downloads and parental controls. Trakt is connected for each profile too. The playlist is the same for everyone. Deleting a profile deletes all its data.
## Add a Kids profile
A Kids profile shows only movies and series up to the age you choose, and the channels you pick. There is no menu and there are no settings.
1. Enter a [TMDB key](posters-ratings). Without it the app does not know the age ratings.
2. Open [[Settings > Profiles]] and choose [[Add Kids profile]]. Choose the highest age.
3. Set a PIN for the main profile if it has none. **Write it down.**
4. Choose [[Allow age ratings]], then [[Choose channels for kids]].
To leave, choose [[Leave Kids profile]] and enter the PIN of the main profile. This also applies after a restart.
! Forgot the PIN? The only way out is to clear the app data in the settings of the device and then restore a [backup](backup-transfer). So make one first. The Kids profile locks only this app, not the TV.
## Hide adult content
1. Open [[Settings > Parental controls]].
2. Switch on [[Hide adult content]].
3. Choose [[Set PIN]] so that nobody can switch it off again.
! The filter looks for words such as *XXX*, *Adult* or *18+* in the names. It cannot catch everything. Check it yourself before children use the app.
## Lock other profiles
Give your own profile a PIN with [[Add PIN]]. It can then only be opened with that PIN. Should the app ask for it at every start? Switch on [[Always ask for the PIN at start]].

=== boomer-mode | setup | simple,easy,parents,grandparents,seniors,big tiles,leave,exit,stuck,simple mode,boomer mode,senior mode,forgot pin
# Simple Mode: extra simple for parents and grandparents
Big tiles, no menu, no search. You set it up, they just choose. Earlier versions called it *Boomer Mode*.
## Set it up
1. Open [[Settings > Simple Mode]].
2. Use [[Choose channels]] to pick the channels. Without a choice, your favourites are shown.
3. Choose movies and series and the size of the tiles.
4. Start with [[Start Simple Mode]].
{img:boomer-mode|Simple Mode}
## How to leave it
Choose [[Exit Simple Mode]] at the very bottom, or hold the **Back button for 10 seconds**. If [[PIN when leaving]] is on, enter your PIN. On a phone, touch and hold the heading at the top.

=== autostart | setup | start with tv,boot,open automatically,permission,last channel,start channel,display over other apps,adb,no settings page
# Open the app when the TV turns on
And go straight to your channel if you like.
## Start with the TV
1. Open [[Settings > General > At startup]] and switch on [[Open when the device starts]].
2. If a permission is missing, choose [[Open setting]] and allow *Display over other apps* for IPVIO Stream.
3. Nothing opens? Choose [[Instructions]]. The app then shows the way by hand, with a command for a computer (adb).
4. Go back to the app. It checks the permission by itself.
! Some devices, for example certain Fire TV models, still block this. The app cannot change that.
## Start with a channel
- **The last channel:** switch on *Play last channel at start* in [[Settings > General]].
- **Always the same channel:** hold **OK** on the channel and choose [[Set as start channel]].

=== vpn | setup | vpn,wireguard,kill switch,conf,privacy,ip address,dns,reconnect,vpn disconnected,tunnel
# Use a VPN in the app
Send the traffic through your VPN provider, with your own WireGuard file.
## Set it up
1. Download a **WireGuard file** (.conf) from your VPN provider. OpenVPN files do not work.
2. Open [[Settings > General > DNS & VPN]].
3. Choose [[Choose WireGuard file]], or [[Start import over Wi-Fi]] to send the file from your phone.
4. Choose [[Connect VPN]] and allow the question of Android.
! The app contains no VPN service. We have not tested it on every device.
## Two useful switches
- [[Connect when the app starts]]: the app connects by itself at every start.
- [[Kill switch]]: without the VPN this app uses no internet. It covers only this app, not external players, other apps or the device.
Both are off at first. They work best together.
## If something does not work
? What does the TV show?
= "VPN disconnected"
Your traffic no longer goes through the VPN. Often another VPN app took over, because Android allows only one at a time. Close it and choose [[Reconnect]].
= "The VPN server does not answer"
The app has no internet at the moment.
1. Choose [[Reconnect]].
2. Still nothing? The server is down, or the file is out of date. Download a file for another server from your VPN provider.
= "The VPN server name was not found"
Check the internet of the TV. If other apps work, download a new file from your VPN provider.
= "VPN not connected"
The kill switch blocks the internet of the app. Choose [[Reconnect]], or [[Continue without VPN]] if you do not need it now.
= "The VPN could not connect. See Settings > General > DNS & VPN."
The app could not connect at the start. Open the page and choose [[Connect VPN]]. Android may ask for the permission again.
= The app warns that the file does not send all traffic through the VPN
The file covers only a part of the traffic. The kill switch does not fully protect then. Get a file for all traffic from your VPN provider.
= No video, lists or pictures with the kill switch on
The VPN is not connected. Videos from a server at home do not play then either. Recordings and updates while the app is closed pause too.

=== own-servers | setup | jellyfin,tvheadend,nas,webdav,network folder,smb,home server,media server,own server
# Use your own server: Jellyfin, Tvheadend, network folder
Only for people who run a server at home, for example on a computer or NAS.
You find everything under [[Settings > Playlists > Own servers]].
! These functions have not been tested with every server. Please [tell us](report-problem) if something does not work.
## Jellyfin: your own movies and series
1. Choose [[Open Jellyfin]].
2. Enter the address, for example *192.168.1.10:8096*, and your name and password.
3. Choose a movie or an episode. It starts where you stopped on the server.
The app only reads: your progress is not sent back to Jellyfin.
## Tvheadend: TV from aerial, cable or satellite
Add the channel list of Tvheadend as an M3U playlist, for example *http://192.168.1.10:9981/playlist/channels*. The TV guide comes by itself. A login with name and password is not supported.
## Network folder for recordings
1. Choose [[Set up folder]].
2. Enter the WebDAV address, for example *http://192.168.1.10/webdav/recordings*, and the login.
3. With [[Copy recordings automatically]] every finished recording is copied, only on Wi-Fi or LAN.
Windows shares (SMB) do not work. With *http* instead of *https*, login and recording cross your network unencrypted.

=== backup-transfer | setup | backup,restore,new tv,move,second device,transfer,export,backup password,encrypted,restore playlists,forgot password,usb stick
# Move everything to a new TV
Take playlists, favourites and history with you. No account needed.
## On the old TV
1. Open [[Settings > Backup > Phone (Wi-Fi)]].
2. Choose [[Start transfer over Wi-Fi]] and scan the QR code with your phone.
3. You want to take the playlists with you? On the TV choose [[Release playlists with a password]] and type a password with at least 8 characters.
4. Download the backup to your phone.
## On the new TV
1. Install the app. On the *Add playlist* screen choose [[Restore backup]], then [[From phone or computer (Wi-Fi)]].
2. Upload the file from your phone. If it holds playlists, type the password on the TV. The app restarts and everything is there.
An empty home screen offers [[Restore backup]] too, and later you find it under [[Settings > Backup]]. For a USB stick, use the tab [[File]] there.
{img:backup|The Backup page}
! Without the password nobody can open the playlists in the backup. Versions before 1.7 do not restore them from such a file. Older backup files are not encrypted and contain your passwords. Do not send them to anyone.
## What is not in the backup
The PIN of the parental controls, the MDBList key, recordings, downloads and the app icon. The address of your own TV guide is only in the encrypted Google Drive backup.
Do you want several TVs to stay in step all the time? Use [Google Drive](google-drive).

=== google-drive | setup | sync,cloud,google,several tvs,live sync,password,devices,daily backup,automatic backup,sync playlists,sync settings,undo sync
# Keep several TVs in sync with Google Drive
Favourites and history follow you from room to room.
## Connect
1. Open [[Settings > Backup > Google Drive]].
2. Choose [[Connect with Google]]. The TV shows a code.
3. On your phone open **google.com/device**, enter the code and confirm.
4. Switch on *Live sync*.
5. Do the same on every TV.
*Live sync* and [[Back up automatically every day]] are two separate switches. Did the daily backup stop after an update? Switch it on again.
## Sync more than favourites and history
Under [[Sync more areas]] you can also switch on playlists and logins, your own lists, hidden categories, the order, the TV guide, profiles and settings. Do it on every TV.
- Changes from other devices apply at the next start. [[Restart now]] does it at once.
- Something went wrong? Choose [[Undo last applied changes]].
- The sync never deletes playlists or profiles.
## Playlists too?
Playlists and API keys are only saved if you want that. They are encrypted with a **sync password** of at least 8 characters. Use the same password on all devices.
! If you forget the sync password, the playlists in Drive cannot be read any more. Not even by us.
The app only sees its own folder *IPVIO Stream Sync* in your Drive.

=== playlist-not-loading | fix | loading,failed,401,403,404,512,884,timeout,server not found,xtream,stalker,interrupted,incomplete,missing titles after loading,429,458
# The playlist does not load
The message on the TV already tells you a lot.
## What does the TV show?
? Choose your message
= Access denied (401 or 403) {401 403}
The server does not accept your login.
1. Check user name and password letter by letter. Capital letters matter.
2. Check whether your subscription is still active.
3. Does the login work in another app? Then [report it to us](report-problem). Some providers block certain apps.
Still refused? Some providers accept only a certain [identifier](add-playlist). For a Stalker portal, try *Empty fields: Send empty*.
= Not found (404) or server not found {404 dns}
The address is wrong or out of date.
1. Look for typing mistakes, spaces and a missing port such as *:8080*.
2. Ask your provider for the current address.
= 512 or connection refused {512 refused}
The server is refusing you. Usually the address is old or blocked. Ask your provider for the current address.
= Timeout, no connection, or 5xx {timeout 5xx}
1. Open another app, for example YouTube, to check your internet.
2. Restart your router and TV.
3. If the internet works, the provider has a problem. Try again in an hour.
= The provider limits the connections (429, 458, 509) {429 458 509}
1. Stop IPVIO and other players on all your devices.
2. Wait one minute and load the playlist again.
= The certificate does not match, or the secure connection failed {tls}
Ask your provider for the current address. Also check that date and time on the TV are correct.
= Too large for the memory of this device {memory}
Load fewer languages. The app offers this directly with *Choose languages*. More in [Hide categories and languages](categories-languages).
= Not enough free storage {storage}
Delete unused apps on the TV and try again.
= The portal returned no channels {portal empty}
Check the MAC address with your provider. It usually starts with *00:1A:79*.
= The playlist arrived incomplete
The provider sent only a part of the list.
1. Close the app on other devices that use the same login.
2. Wait a few minutes and load the playlist again.
3. Still incomplete? Delete the playlist and add it again. The app then starts fresh.
= It loads forever
Large playlists can take several minutes the first time. If nothing moves for a long time, cancel, and choose only your languages and categories.
## Still nothing?
Test the login on another device. If it fails there too, only your provider can help.

=== channel-not-playing | fix | channel,black screen,does not start,connection lost,retrying,maximum connections,401,403,458,offline,frozen picture,another device,drm,widevine,try again,other source,broken,kill switch
# A channel or movie does not play
First find out whether it is one channel or all of them.
## What is happening?
? Is it one channel or everything?
= Only this channel or movie
It is probably down at the provider.
1. Wait a few minutes and try again.
2. Hold **OK** on the channel and choose another [[Quality]] if there is one.
3. Choose [[Reload]] under [[Settings > Playlists]]. The provider may have changed the address.
= All channels
1. Check your internet with another app.
2. Are you watching on another device? Many subscriptions allow only **one connection**. Stop it there and wait a minute.
3. Check whether your subscription has expired: [[Settings > Playlists]] shows the date if your provider sends it.
4. Is a VPN on? Switch it off to test, or on if your provider needs one. With the [kill switch](vpn) on, nothing plays while the VPN is not connected.
5. Error 403 on every channel, but the playlist loads? [Install the latest version](update-fails). If it stays, set an [identifier](add-playlist) that your provider accepts.
= Movies work, live TV does not
Often all connections are in use. Switch off [[Live preview on the home screen]] under [[Settings > Player > Network and frame rate]]. It uses a second connection.
= There is sound but the screen is black
Your device may not support this video format. Try a lower [[Quality]]. If you switched on *Tunneled playback*, switch it off again.
= It keeps saying "Connection lost, retrying"
The stream breaks off. Go to [The picture stutters or stops](buffering).
= It says "Another device may be using the connection – retrying …"
1. Stop other devices that use the same login.
2. Wait. The app tries again by itself, with longer pauses.
= The picture freezes, the sound goes on
The app restarts the picture by itself. If it happens often, choose a lower [[Quality]].
= The channel is protected (DRM)
Channels with ClearKey play. Widevine and PlayReady do not work, and the app cannot change that.
= The channel has a warning sign or is gone
It did not play several times. With [[Settings > Player > Source & quality > Retry broken channels]] the app tests such channels once a week. Leave it off if your login allows only one connection and you use several devices.
= No picture or strong stutter although the internet is fast
Switch on [[Settings > Player > Source & quality > FFmpeg decoder for H.264 video]]. It works only on devices that have this decoder.
## Which message does the TV show?
? Choose your message
= Access denied (401 or 403) {401 403}
1. Check your subscription. It may have expired: [[Settings > Playlists]] shows the date if your provider sends it.
2. Check user name and password. Has your provider given you new ones? Then change them in the playlist.
3. Switch a VPN off to test, or on if your provider needs one.
= This channel or title refuses access (403) {geo}
Your login is fine. This one is often available only in some countries or only on the broadcaster's website. Try another channel. If it fails too, look at *Access denied*.
= No longer exists (404 or 410) {404 410}
Your provider removed it or moved it. Choose [[Reload]] under [[Settings > Playlists]] and try again.
= Maximum connections reached (429, 458, 509) {429 458 509}
1. Stop IPVIO and other players on all your devices.
2. Wait one minute and try again.
3. Does it happen often? Switch off [[Live preview on the home screen]] under [[Settings > Player > Network and frame rate]]. It uses a second connection.
= The server refuses the connection (512) {512}
The server address is usually old or blocked. Ask your provider for the current address.
= The provider has a problem (500 to 599) {5xx}
You can only wait here. Try again later, or choose another channel.
= No connection to the provider {timeout}
1. Open another app, for example YouTube, to check your internet.
2. Restart your router and TV.
3. Does the internet work? Then the provider's server is down. Try again later.
= The certificate does not match {tls}
Ask your provider for the current address. Also check that date and time on the TV are correct.
= This device cannot play the format, or the stream is faulty {format}
1. Hold **OK** on the channel or title and choose a lower [[Quality]], for example HD instead of 4K.
2. If you switched on *Tunneled playback*, switch it off again.
3. Try another channel. If only this one fails, the stream is broken at the provider.
= The portal returned no playback address {portal}
Wait a few minutes and try again. If it stays, ask your provider whether your MAC address is still active.
! Your message is not here? See [What the error messages mean](error-messages).
## The buttons under the message
| Button | What it does |
| Try again | Starts the channel or title again |
| Other source | Takes another source of the same title, if there is one |
| Previous channel | Goes back to the channel you watched before |
| Back | Closes the player |
A channel that does not start shows these buttons after about 30 to 50 seconds. The app keeps trying in the background.

=== error-messages | fix | error,code,401,403,404,410,429,458,509,512,500,503,certificate,format,faulty,vpn disconnected,vpn not connected,recording broke off,incomplete,another device,send empty
# What the error messages mean
Find your number or text. Most errors come from the provider, not from the app.
| Message | Meaning | What to do |
| 401 / 403 Access denied | Login wrong or subscription expired | Check the login, ask the provider |
| 404 / 410 No longer exists | The channel or title was removed | [[Reload]] the playlist |
| 429 / 458 / 509 Maximum connections | Too many devices at the same time | Stop other devices, wait a minute |
| Another device may be using the connection – retrying … | Your login is used on another device | Stop it there. The app keeps trying |
| 512 Connection refused | Server address old or blocked | Ask for the current address |
| 500 to 599 | The provider has a problem | Try again later |
| No connection to the provider | Internet or server is down | Check internet, router and VPN |
| Certificate does not match | The address does not fit the server | Ask for the current address |
| Cannot play this video format | Too much for this device | Choose a lower quality, HD instead of 4K |
| Stream is faulty or not supported | Broken stream | Try another quality or channel |
| Not enough free storage | The TV is full | Delete unused apps |
| Content too large for the memory | Playlist too big | [Load fewer languages](categories-languages) |
| The playlist arrived incomplete. Please try again later. | The provider sent only a part | [Load it again later](playlist-not-loading) |
| The portal rejected the login. Check the address and the MAC address. | Portal address or MAC address wrong | Check both, then try [*Send empty*](add-playlist) |
| Recording broke off | Storage full, 4 GB limit or no connection | [See recordings](rewind-record) |
| VPN not connected | The kill switch blocks the internet of the app | [Reconnect the VPN](vpn) |
| VPN disconnected | The VPN ended | [Reconnect the VPN](vpn) |
| The VPN server does not answer | The VPN server is down or wrong | [Try another server](vpn) |
## Who can fix it?
The app only shows what your provider sends. With 401, 403, 458, 512 and 5xx only the provider can help.

=== buffering | fix | stutter,lag,buffer,freeze,slow internet,loading circle,4k,judder,wifi,fallback channel,backup channel,read-ahead,switch quality,stops in movies
# The picture stutters or stops
Usually it is the connection. Test it in this order.
## Quick test
1. Try **another channel**. If that one runs smoothly, the first channel is the problem.
2. Choose a **lower quality**. 4K needs a lot of speed.
3. Move the TV closer to the router or use a **network cable**.
4. Restart router and TV.
## Settings that help
| Setting | Where |
| Larger buffer | [[Settings > Player > Network and frame rate > Buffer (for slow internet)]] |
| Try longer after a break | [[Settings > Player > Network and frame rate > Automatic retries]], choose *More* |
| Limit the quality | [[Settings > Player > Source & quality]] |
| Switch to another quality by itself | [[Settings > Player > Source & quality > Live TV: other quality on stutter]] |
| Load movies further ahead | [[Settings > Player > Network and frame rate > Larger read-ahead for movies (beta)]] |
| Relieve a weak stick | [[Settings > General > Device performance > Weak device]] |
The read-ahead works only with Android 8.1 or newer and more than 3 GB of memory. It bridges short breaks. It does not help if your connection is always too slow.
## Choose your own replacement channel
If a channel stutters, hangs or does not start, the app can switch to a channel you choose.
1. Hold **OK** on the channel and choose [[Choose fallback channel]].
2. Hold **OK** on the other channel and choose *Use as fallback for “…”*.
3. Switch on [[Live TV: other quality on stutter]], see the table above.
You can choose up to three. The app goes back only when you change the channel.
## Only in the evening?
Then the provider or your internet line is overloaded. A larger buffer helps a little. The rest is up to the provider.
## The picture judders in movies, without loading?
Switch on [[Match frame rate]] on the same player page.

=== no-sound | fix | sound,audio,mute,quiet,silent,volume,ac3,dts,dolby,soundbar,loud,lip sync,audio delay,sound too early,sound too late,sound stops
# No sound, or the sound is too quiet
Often just one wrong audio track.
## No sound at all
? Where is the sound missing?
= Only on the home screen
That is intended. The small preview on the home screen is always silent.
= On one channel or movie
Open [[Audio & subtitles]] in the player and choose **another audio track**.
= Everywhere in the app
1. Check the volume and mute on the TV **and** on the soundbar.
2. Did you press mute on the phone remote? Press it again.
3. Set [[Settings > Audio & subtitles > Sound levelling]] to *Off* to test.
4. Restart the TV.
= In other apps too
Then it is the TV or the cable. Check the sound output in the settings of the TV.
## Too quiet, or voices are hard to understand
Open [[Settings > Audio & subtitles > Sound levelling]] and choose *Clear speech*. *Night mode* makes loud scenes quieter.
## Sound and picture do not match
Open [[Settings]] in the player and change [[Audio delay]]. It applies to all titles on this device.
## The player pauses by itself
Another app or a voice assistant took over the sound. Press play to continue.

=== guide-empty | fix | no epg,empty guide,wrong programme,wrong time,xmltv,no information,time zone,public tv guide,xz,gz,time offset,one hour off,wrong by hours,set up guide
# The TV guide is empty or wrong
Three different causes, three quick fixes.
? What is wrong?
= The guide is empty for all channels
1. Wait a few minutes after loading the playlist.
2. Choose [[Set up guide]] in the empty guide, or open [[Settings > Live TV & guide > TV guide]], and choose [[Reload]].
3. Still empty? Your provider may not send a guide. If they have an **XMLTV address**, enter it there and choose [[Save & load]]. Files ending in .xml, .gz and .xz work.
4. No address? Choose up to three countries under [[Public TV guides]] on the same page. This free collection fills channels that have no guide. It can disappear at any time.
= Only some channels are empty or show the wrong programme
1. Hold **OK** on the channel.
2. Choose [[Choose TV guide …]].
3. Pick the matching channel, even if the name is slightly different.
= All times are off by hours
1. Check the [[Time zone]] under [[Settings > Language & region]].
2. Is [[Correct the TV guide's time zone automatically]] on under [[Settings > Live TV & guide > TV guide]]? The app then compares the guide with your provider's short guide and shows the detected correction. It does not change your own TV guide.
= The times are wrong on one channel only
1. Hold **OK** on the channel and choose *Time offset in the TV guide …*.
2. Choose the row with the show that is really on now.
= Event channels have no guide
The app can read the game and the time from the channel name. [How to switch it on](tv-guide)

=== titles-missing | fix | missing,not found,search,channels gone,series,episodes,categories missing,disappeared,hidden by your choice,load everything,incomplete,portal filter,keep searching
# Channels, movies or series are missing
They are often just filtered out.
## Check in this order
1. **Languages:** open [[Settings > Genres & categories > Content languages]]. Is the language switched on?
2. **Categories:** is the category hidden under [[Show and hide categories]]?
3. **Parental controls:** [[Hide adult content]] can also hide titles by mistake.
4. **Choice when adding:** look at your playlist under [[Settings > Playlists]]. Does it say that entries are hidden by your choice? Open [[Choose content]] and choose [[Load everything]].
5. **Broken titles:** is [[Hide broken titles]] on under [[Settings > Player > Source & quality]]?
6. **Refresh:** choose [[Reload]] under [[Settings > Playlists]].
## Still missing?
Choose [[Reload playlist from scratch]] under [[Settings > Playlists]]. Your favourites and logins stay.
Did the app say that the playlist arrived incomplete? [What to do then](playlist-not-loading)
## You use a Stalker portal
At first the app loads only part of each category. Use the **search**: it also finds titles on the portal. The search page shows how far the title index is. You can search everything before it is finished.
A filter in a category goes on searching by itself. If it asks, choose [[Keep searching]].
## Your playlist is gone after a restart
Update to the latest version, then load the playlist again. If it happens again, please [report it](report-problem).

=== app-slow | fix | slow,lag,sluggish,crash,memory,fire tv stick,freeze,storage,cache
# The app is slow or crashes
Small sticks have little memory. These steps help most.
1. Open [[Settings > General > Device performance]] and choose [[Weak device]]. This switches off animations and previews.
2. Load [fewer languages and categories](categories-languages). This helps more than anything else with large playlists.
3. Restart the TV: unplug it for ten seconds.
4. Free up storage. Delete unused apps, and empty the cache under [[Settings > Storage > Cache]].
5. [Install the latest version](update-fails).
! After an update the app sorts your playlist once in the background. Leave it open for a few minutes.
Does it still crash? [Send us the report](report-problem). It shows what happened.

=== phone-page | fix | qr,page does not open,wrong code,locked,not connected,wifi,guest network,6-digit code,asks for the code again
# The phone page does not open
In most cases, phone and TV are not in the same network.
## Check this
1. Phone and TV use the **same Wi-Fi**. Not a guest network, not mobile data.
2. **VPN off** on the phone.
3. The app is **open** on the TV.
4. Type the address under the QR code by hand, exactly as shown and with *http://*.
| Message | What to do |
| Wrong code | Read the 6-digit code on the TV again. It changes when the app is restarted |
| Locked | Too many wrong codes. Wait one minute |
| The device is not connected to a Wi-Fi | Connect the TV to your home network first |
## Still nothing?
Some routers separate devices from each other. Look for *AP isolation* or *client isolation* in the router and switch it off.

=== update-fails | fix | update,install,signature,play protect,blocked,harmful,unknown sources,not installed
# Install an update, or fix one that fails
Your playlists and favourites stay when you install over the old version.
## Update
1. Open [[Settings > Updates]].
2. Choose [[Check for updates now]], then [[Download and install]].
## If it fails
? What does the TV say?
= Not allowed / unknown apps
Allow [[Install unknown apps]] for **IPVIO Stream** in the settings of the TV. [Where to find it](install).
= The signature does not match
Your installed version comes from another source. First [make a backup](backup-transfer), then uninstall it and install the [official version](install).
= Play Protect blocks the app
Check that you downloaded the official file. If you trust it, choose [[Install anyway]] under *More details*. Some boxes do not offer this. We have no solution for them yet.
= Download incomplete or checksum wrong
Check the free storage and try again. If it fails again, use the Downloader code **4200542**.
! Do not uninstall the app without a backup. Uninstalling deletes playlists, favourites and recordings.

=== report-problem | fix | bug,contact,help,support,reddit,github,report,diagnostics,log
# Report a problem
Nothing helped? Then we need to know what your TV sees.
## Get the report
1. Open [[Settings > Diagnostics]].
2. Choose [[Open on phone]] and scan the QR code.
3. Copy the text on your phone.
The report contains no addresses, user names or passwords.
## Send it
{report}
Please write what you did, what happened and which device you use. **Never post your playlist address or login.**

=== privacy | about | privacy,data,tracking,cookies,security,encryption,trakt,storage,password,vpn,kill switch,incognito,iptv-org,epgshare01,jellyfin,webdav,live sync
# Privacy and security
What the app and this website do with your data.
## The app
IPVIO Stream is free and open source (GPL-3.0). It has no accounts of its own and no server of its own. The developer does not receive your data, and the app has no analytics or advertising.
## What stays on your device
- Playlists and their login data, favorites, watch history, settings and API keys are stored on your device only.
- Playlist addresses with their login data are encrypted with the Android keystore where the device has one. Without a keystore they are stored unencrypted.
- A backup file is only created when you ask for it. You choose where it goes: a file, your phone, or your own Google Drive if you turn that on. Playlists in a backup are encrypted with your password. Backup files made before version 1.7 are not encrypted.
- "Continue watching" is backed up and synced without stream addresses. Backup files made with version 1.5.8 or older still contain them, and with them your login. Delete such files.
- **Incognito mode:** while it is on, the app stores no history, no resume points, no watched marks and no search terms. Your provider still sees what you play.
## What the app connects to
- **Your playlist provider** receives the requests needed to play and list content.
- **GitHub**: the app checks for updates there.
- **TMDB, OMDb and subtitle services** are only used with keys you enter yourself. They receive the titles you look up. TheIntroDB needs no key.
- **MDBList** (optional): with a key, the app sends title IDs and list addresses to api.mdblist.com to get ratings and list items. Without a key nothing is sent. The key is encrypted on the device and is not part of backups.
- **Xtream backup servers** receive the login of their playlist. Add only addresses you trust.
- **TMDB, smart categories and Kids** (optional): after you agree, the app asks TMDB for general lists of titles. For the Kids hub and the Kids profile it also asks for the age rating of children's and family titles, by their TMDB number.
- **iptv-org** (optional, off at first): channel logos and open channel data. That server and the servers of the logos see your IP address.
- **epgshare01.online** (optional, off at first): public TV guides for the countries you choose. That server sees your IP address.
- **Your own servers** (optional): Jellyfin receives your name and password once, the device model and the app version. A network folder receives your recordings and the login you entered. Passwords and access keys are not in any backup.
- **Google Drive** (optional): backups and live sync go to a folder of the app in your own Drive. Playlists, logins and API keys go there only encrypted with your sync password. Names of hidden categories, lists and profiles, and settings, are not encrypted there.
- **Help QR codes:** the TV sends nothing. The link holds the topic, the error code, the language, the app version and the device model.
## Trakt (optional)
IPVIO Stream uses Trakt but is not endorsed or certified by Trakt. It is off until you connect it under [[Settings > Import & Trakt]].
- The app reads your watched movies and episodes and your watchlist. It **only reads** and never changes your Trakt account. Each profile has its own connection.
- The titles are matched with your playlist on the device. Nothing is sent anywhere except to Trakt.
- You sign in at trakt.tv on your phone. Trakt then sends the phone to a [page of this website](https://emrodev.github.io/IPVIO-Stream/trakt-callback/) that only shows a one-time code and stores or sends nothing.
- The access and refresh token are encrypted with the Android keystore. Without a keystore nothing is stored and the sign-in is refused. The tokens are not part of the backup file.
- [[Disconnect Trakt]] on the same page revokes the token at Trakt and deletes it from the device.
## What you should know
- **Phone remote** pages use plain HTTP on your local network and are protected only by a 6-digit code. Use them only on your own, trusted Wi-Fi. Whoever has the code can, for example, see and change playlist addresses, which can contain passwords. What you type on the phone can be read by others in the same network.
- **Unencrypted connections** are allowed in the app, because many IPTV providers serve their streams over plain HTTP.
- **Certificate problems:** if a certificate does not match the server name, the app can switch from HTTPS to HTTP without a warning. This is used for the Stalker login, so login data can be sent unencrypted.
- **VPN:** the kill switch is off at first. Without it, traffic continues without the VPN if the tunnel drops. It covers this app only, not external players or other apps. [More about the VPN](vpn)
- **Own DNS server:** plain DNS sends the names of visited hosts unencrypted. Use an https address for encrypted lookups. The setting does not cover the video stream.
All known items are listed in the [security notes](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/SECURITY.md). This page is a summary of them and of the [privacy text](https://github.com/Emrodev/IPVIO-Stream/blob/main/docs/PRIVACY.md).
## This website
- No cookies, no analytics, no advertising. Pages, fonts and pictures all come from this website.
- **Local storage** in your browser keeps one thing: the language, if you click the language switch.
- **Session storage** keeps the app version, device and error code from a QR code of the app, to prefill a problem report. The browser deletes it when you close the tab.
- The **search** runs in your browser.
- The **problem report** sends nothing by itself. If you choose Reddit or GitHub, your text is part of the link that opens there.
- The site is hosted by **GitHub Pages**. GitHub receives what every web server receives, such as your IP address and the address of the page, including what a QR code of the app adds to it. See [GitHub's privacy statement](https://docs.github.com/en/site-policy/privacy-policies/github-general-privacy-statement).
## Questions
Ask on [GitHub](https://github.com/Emrodev/IPVIO-Stream/issues). Never post your playlist address or login.

=== verify-apk | about | verify,apk,signature,certificate,sha-256,checksum,attestation,genuine,official
# Verify the APK
Check that your IPVIO-Stream.apk is signed by the project.
You need a computer and the downloaded file. The official file is on the [releases page](https://github.com/Emrodev/IPVIO-Stream/releases/latest).
## Check the certificate
Every release APK is signed with the project certificate. The SHA-256 digest of that certificate is:
```
e447a64b67fa17ad8caf0372e93e8b52fc9809b9e4c17c75e8477538ebe8b560
```
To check a downloaded file:
```
apksigner verify --print-certs IPVIO-Stream.apk
```
The line *certificate SHA-256 digest* must show the digest above. *apksigner* is part of the Android SDK build-tools.
! If the digest is different, do not install the file.
## Check the build (optional)
Releases built by GitHub Actions also carry a build provenance attestation, which shows that the file was built from this repository by its release workflow. Check it with the [GitHub CLI](https://cli.github.com/):
```
gh attestation verify IPVIO-Stream.apk --repo Emrodev/IPVIO-Stream
```
Releases published before the attestation step was added have no attestation.
Next step: [install the app](install).

=== quick-start-tv | start | tv,first start,remote,beginner,setup,test list,fire tv,google tv,android tv
# Quick start on your TV
From the installation to the first channel, step by step. All you need is your TV and the remote.
! IPVIO Stream does not provide any content. Without an IPTV provider there are no channels, movies or series. The app is only a player.
Faster with your phone: scan the QR code on the TV with your phone and type the address there. The other steps stay the same.
## 1. Get your playlist address
Your provider gives you a web address (M3U), or a server, user name and password (Xtream). Without one of them the app shows no channels.
Just trying it out? Use the public test list: https://iptv-org.github.io/iptv/index.m3u
This is a free public list from a community project. It holds about 11,000 channels from the internet, not only examples. We do not run them, and many of them stop working or change. Use it only to try the app.
## 2. Install the app on your TV
IPVIO Stream runs on Fire TV, Google TV and Android TV. This guide shows how to install it: [Install the app](install).
## 3. Open Add playlist
Open IPVIO Stream on your TV and choose [[Add playlist]].
{img:quick-add-playlist|Add playlist, choosing Enter it here}
## 4. Enter the playlist
Choose [[Enter it here]], then [[M3U link]] (or [[Xtream-Login]]). Type the address or the login with the remote. Choose [[Add]]. Then the TV shows a dialog "Choose on the phone" with a QR code. You can do it without a phone: choose [[Choose on the TV]] to close it and continue.
{img:quick-m3u-form|M3U link form on the TV}
{img:quick-url-typed|Address typed into the field, then Add}
{img:quick-choose-on-phone|Choose on the phone dialog, closed with Choose on the TV}
## 5. Choose countries and load the channels
The TV shows the screen "Which countries do you want to watch?". Everything is selected at first. Leave out the countries you do not need, then choose [[Download]]. With [[Choose single categories]] you can choose more exactly, with [[Choose on the phone]] you do it there, and [[Load everything]] skips the question. Fewer countries load faster. Then wait until the channel list appears.
{img:quick-countries|The country screen}
## 6. If nothing happens
- **"Not found (404) or server not found"**: the address is wrong, or the TV cannot reach the server. Check the address letter by letter. Details: [The playlist does not load](playlist-not-loading).
