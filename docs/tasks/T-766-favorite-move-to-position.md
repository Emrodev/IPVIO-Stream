# T-766 Favorites: move an entry to any place in one step (#697)

## Problem
A favorite could only be moved one step up or down, or to the top.

## Change
- `FavReorder.kt`: entry "Move to position …" (from three favorites on) and `FavPlaceMenu`, a list of all places (number and the
  title that is there now) with the cursor on the current one. `FollowMovedRow` scrolls the Live TV favorites list to a channel
  that moved off screen, so it takes the cursor.
- `LiveTab.kt`: the channel menu of the Favorites category shows the same list.
- `FavOrderLogic.kt`: `placeRows`, `deltaTo`. The move itself is the existing `Library.moveFav` (insert, not swap).
- `Dropdown.kt`: `OptionPopup` has `own` for rows that are names, so a channel name is never translated.
- `DictT766.kt`: two texts in all languages (not checked by native speakers).

## Decisions
The issue offered a number entry or a "grab" mode. Chosen: a list of the places. It needs no number keyboard, works the same
with OK and with a tap, and reuses the menu list. A grab mode would need a new key state in every card and row layout.
Stored data is unchanged (the existing `favs` order).

## Acceptance criteria
B-1183.

## Risks
With very many favorites the list is long: holding Down (remote) or swiping (touch) is needed to reach a far place.
`FollowMovedRow` also applies to "Move to top" in the Live TV favorites list.

## Test results
- `testDebugUnitTest` for `*FavOrderLogicTest`, `*DictT766Test`, `*Dict*`, `*I18n*`, `*Coverage*`, `*Fav*`, `*Lang*`: successful.
- Key runs on Robolectric (TV, 30 favorite channels): in the Favorites page channel 1 moved to place 26, the page scrolled and
  the cursor was on it; then "Move to top" brought it back. In Live TV > Favorites channel 1 moved to place 23, the list
  scrolled and the cursor was on it. Pictures looked at.
- Not run: touch (the long press did not open the menu in Robolectric), movie and series cards (same menu as the channel cards),
  a device.

## Device steps
1. Favorites page, at least five channels: menu on the first card > "Move to position …": the list starts on place 1. Pick
   place 4: the card is fourth and has the cursor. Restart the app: the order is kept.
2. Same on a movie and on a series favorite: only entries of that section move.
3. Open the list and press Back: nothing changed, the cursor is on the card.
4. Live TV > Favorites, more than a screen of channels: move the first channel near the end: the list scrolls to it.
5. With two favorites the entry is not offered.
6. Phone or tablet: long press on a card > "Move to position …", swipe the list, tap a place.

## Status
Done in code. Device test open.
