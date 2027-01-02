# T-776 The cursor stays when a category jumps away

Reported by a tester (2027-01-01).

## Change
`CatStayLogic.kt` (new), `LiveTab.kt`, `CategoriesScreen.kt`. The player's category column is unchanged (its rows have no keys, the
cursor already stays at its place).

## Device steps
1. Live TV: long OK on a category far down, "favorite": the cursor is on the category below it (last one: above).
2. Again with "Move to top"; with "Move to end" from far up.
3. "Move with Up/Down" still carries the cursor.
4. Same in Movies and Series.

## Status
Done in code. Not device tested.
