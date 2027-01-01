# Privacy

IPVIO Stream is a free, open-source (GPL-3.0) IPTV player for Android TV, Google TV and Fire TV. It has no accounts of its own and no server of its own. The developer does not receive your data, and the app has no analytics or advertising.

## What stays on your device

Playlists and their login data, favorites, watch history, settings and API keys are stored on your device only. Playlist addresses with their login data are encrypted with the Android keystore where the device has one. A backup file is only created when you ask for it, and you choose where it goes (a file, your phone, or your own Google Drive if you turn that on).

In the *incognito mode* (player menu or *Settings > Storage > History*) the app stores no history, no resume points, no watched marks and no search terms. Your provider still sees what you play.

## Trakt (optional)

IPVIO Stream uses Trakt but is not endorsed or certified by Trakt.

Connecting Trakt is optional and off until you do it in *Settings > Import & Trakt*.

- **What the app reads:** your watched movies and episodes and your watchlist. **It only reads. It never changes your Trakt account.**
- **What it does with it:** the titles are matched with your playlist on the device. Matches get a watched mark and appear in two categories named "Trakt" in Movies and Series. Nothing is sent anywhere except to Trakt.
- **The sign-in:** you sign in at trakt.tv on your phone (PKCE, no password and no client secret in the app). Trakt sends the phone to a static page at `https://emrodev.github.io/IPVIO-Stream/trakt-callback/`. The page only shows a one-time code and stores or sends nothing. The code can only be exchanged with a secret that never leaves your TV.
- **What is stored:** the access and refresh token, encrypted with the Android keystore. If the device has no keystore, nothing is stored and the sign-in is refused. The tokens are not part of the app's backup file.
- **Disconnecting:** *Settings > Import & Trakt > Disconnect* revokes the token at Trakt, deletes it from the device and removes the two Trakt categories. You can also remove the app at any time in your Trakt account settings.
- **Update interval:** the app reads Trakt at app start, at most as often as you set under "Automatically sync", and when you tap "Sync now".

## Other services

Metadata services (TMDB, OMDb, subtitle services) are only used with keys you enter yourself, and receive the titles you look up. If you switch on *Smart categories* and agree, the app also asks TMDB for general lists of titles (for example all heist movies; with the *Anime hub* switched on also lists of anime), about once a month; your playlist is compared with them on the device and not sent. With the *Kids hub* switched on and agreed to, the app additionally asks TMDB for the age rating of every title of your playlist with the genre Kids, Family or Animation, by its TMDB number (again after six months, unrated ones after one month). Your playlist provider receives the requests needed to play and list content. The app checks GitHub for updates. With an MDBList key, MDBList receives the TMDB or IMDb numbers of the titles whose ratings the app looks up: of a title you open, and of the titles of a list once you sort or filter it by an MDBList platform (*Rating from*).

## Channel logos (optional)

Off by default (*Settings > Live TV > Add channel logos*). When on, the app downloads the channel and logo lists of the open project iptv-org (`https://iptv-org.github.io/api/`, hosted on GitHub Pages) about once a week and loads the pictures from the addresses listed there. These servers see your device's IP address and which pictures it asks for. No playlist addresses, logins or channel names are sent. A logo address you enter yourself is contacted the same way.

## Open channel data (optional)

Off by default (*Settings > Live TV > Use open channel data*). When on, the app downloads the channel list of iptv-org from the same address as the channel logos, about once a week. That server sees your device's IP address. The comparison with your playlist happens on the device; nothing about your playlist is sent.

## Public TV guides (optional)

Off until you choose a country (*Settings > Live TV > TV guide > Public TV guides*). The app then reads the file list and downloads the guide files of those countries from `https://epgshare01.online/`. That server sees your device's IP address. Nothing about your playlist is sent.

## Your own Jellyfin server (optional)

Only when you sign in (*Settings > Playlists > Own servers*). The app talks to the server you enter; the server receives your name and password once, the device model and the app version. The password is not stored; the access token is stored encrypted on the device and is not in any backup. Stream addresses carry the token.

## Network folder (optional)

Only when you set it up (*Settings > Live TV > Network folder (WebDAV)*). The app sends your recordings, their file names and your login to the server you enter. The password is stored encrypted and is in no backup. With `http` the transfer is not encrypted.

## Ask Vio

*Settings > Help > Ask Vio* searches the guides that are part of the app. Without an AI key your question is not sent anywhere, not stored and not logged. If you use speech input, the speech service of your device turns your voice into text; what it does with the recording is up to its provider, as with the voice search.

### Answers from an AI service (optional)

Off until you enter your own key for **Gemini** (Google), **Claude** (Anthropic) or **Groq** under *Settings > API keys > Ask Vio*. Before the first question to a service the app says what is sent and asks.

- **What is sent, only when you ask:** your question, the sections the app found in its guides, the app language, fixed instructions, your key, and the name and version of the app. The service also sees your device's IP address. If the guides hold nothing about your question, nothing is sent. "Save and check" sends a short fixed test question.
- **What is not sent:** playlists, logins, channel names from the app, history, device model.
- **Your question:** the app removes addresses, mail addresses, portal MACs and API keys from it. It cannot recognise a name or a password written as an ordinary word, so do not type private data.
- **What is stored:** the key, encrypted with the Android keystore, the chosen service and the model, on this device only. Without a keystore nothing is stored. The keys are in no backup and no sync. Questions and answers are neither stored nor logged.
- **Typing the key on the phone:** the phone page sends it to the TV over your home network without encryption (`http`), like every key typed there.
- **What the services do with it** (read on their pages on 2027-01-01, can change): Google uses questions on the free plan to improve its products, and people may read them; not so on the paid plan, and not for people in the European Economic Area, Switzerland and the United Kingdom. Anthropic does not train on content of customers. Groq does not keep content by default, up to 30 days for faults or abuse. Their own terms apply.
- **Turning it off:** delete the key with the red X behind its field.

## Help on your phone

The help QR codes and buttons open the project's help website on GitHub Pages (`https://emrodev.github.io/IPVIO-Stream/`). The TV itself sends nothing. The link contains the topic, the error code, the app language, the app version and the device model, never playlist addresses, logins or channel names. The website sets no cookies and has no tracking; GitHub, as the host, sees the request like for any website.

## AI help notebook (optional)

*Settings > Help* also shows a QR code and the address of a help notebook on **NotebookLM**, a Google service (on a phone or tablet: a button). The app sends nothing: the address is the same for everyone and carries no data. If you open it, you use Google's service in your browser, it may ask you to sign in with a Google account, and what you type there goes to Google under Google's terms. Answers can be wrong.

## Contact

Questions and bug reports: https://github.com/Emrodev/IPVIO-Stream/issues

Issues on GitHub are public. An automatic helper (Claude by Anthropic) reads new issues and may answer them. Do not post playlist addresses or logins.
