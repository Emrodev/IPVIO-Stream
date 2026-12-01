# Google Drive device sync (optional)

NexoTV can sync its data between devices over the user's Google Drive
(Settings > Storage > Backup > Google Drive). Each device writes its own backups.
Restoring is always a manual step: pick a backup, see what it contains, choose the areas, confirm.

Enable **Automatic backups** on each device you want to back up. Android schedules a backup every 48 hours when the device is online and may defer it while the device is off or idle. NexoTV keeps the seven most recent automatic copies from each device and replaces the oldest after the next successful upload. The manual backup remains available separately. Both appear in **Show backups in Drive**. Automatic copies include playlists and API keys in encrypted form when **Also back up playlists and API keys** is enabled and a sync password has been saved.

What travels:

- Favorites and lists, history and continue watching, settings, profiles and hidden items
- Optionally the playlists (with backup servers) and own API keys, **encrypted** with a sync password chosen by the
  user (AES-256-GCM, key from PBKDF2-HMAC-SHA256). Without the password nobody can read them, not even Google.
- Never: the parental control PIN and the update state stay on the device.

Before every restore the app saves the current data on the device; "Undo last restore" brings it back.

Sign-in works like on other TV apps: the TV shows a code (and a QR code for the page), you confirm it on your phone
at google.com/device. This also works on Fire TV, which has no Google services.

The app uses the scope `https://www.googleapis.com/auth/drive.file` to access the folder and files it created.
New backups use the **NexoTV Sync** folder. The next backup or live sync upload renames the original **IPVIO Stream Sync** folder in place when possible. If both folders exist, NexoTV writes to **NexoTV Sync** and reads backups from both.
(The hidden app folder, scope `drive.appdata`, is refused by Google in the TV sign-in with `invalid_scope`.)

Builds without the two values below show a configuration message in the Google Drive section. The transfer over Wi-Fi
(Settings > Storage > Transfer over Wi-Fi) always works without any setup.

## Setup (once, free)

1. Open the [Google Cloud Console](https://console.cloud.google.com/) and create a project (e.g. "NexoTV").
   Do not add a billing account, it is not needed.
2. **APIs & Services > Library**: enable the **Google Drive API**.
3. **Google Auth Platform** (OAuth consent screen):
   - User type **External**, app name "NexoTV", your e-mail as support and developer contact.
   - Data access / scopes: add `.../auth/drive.file` (non-sensitive, no security assessment needed).
   - While the app is in "Testing", only the **test users** you add here can sign in (up to 100). Add your own Google account.
     To let everybody sign in, publish the app (Google may check name, logo and privacy policy).
4. **Clients > Create client**
   - Application type: **TVs and Limited Input devices**
   - Copy the **Client ID** and **Client secret**.
5. In the project root, in `secrets.properties` (ignored by Git):

```properties
GOOGLE_CLIENT_ID=1234567890-abc.apps.googleusercontent.com
GOOGLE_CLIENT_SECRET=GOCSPX-...
```

6. Build the app again. Settings > Storage > Backup shows **Google Drive > Connect with Google**.

For this client type Google does not treat the client secret as a real secret (it is part of every APK), but keep it
out of the repository anyway. Since 1.4.3 the release build gets the two values from the GitHub secrets
`GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`. Set both repository secrets for the NexoTV fork's **Personal release** workflow as well. Use the Google account and OAuth client previously used for existing backups.
