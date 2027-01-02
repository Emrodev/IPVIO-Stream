# T-788: the Kids screen shows the last list while it loads

## Problem

A profile switch restarts the app. The Kids screen then has nothing to show until the whole playlist is read and the Kids
hub is matched. On a TV with 2 GB RAM and a list of about 48,000 titles a child waited about a minute. The normal home page
has a saved copy of its rows for this (T-285c); the Kids screen had none.

## Change

- When the list is final, it is saved per playlist and profile (`pl_<key>_p<id>.kids`, the same format as the home copy).
- At the next start it is shown until the new list is final: playlist loaded, cover data read, matching done. While the silent
  refresh waits for a calm moment and the database is not entered, the list can be only its first window: not final.
- The load itself is not faster.

## A saved list never shows a blocked title

The file carries a signature of the age, the "unrated" switch, the ratings consent, the picked channels, titles taken out or
added by hand, the private categories and the shown playlists with their language and content choice. Any difference: not
used. Adult and private categories are filtered again when it is read. An empty result deletes the file.

Not covered by the signature: an age rating that TMDB changes between two starts. Such a title is visible until the new list
replaces the saved one.

## While the saved list is shown

Movies and channels with an address of their own play at once. A series or a portal title opens with its entry of the loaded
list; as long as that list does not hold it, the loading text is shown and it opens when it does.

## Not tested

A real device, Stalker portals, several playlists.
