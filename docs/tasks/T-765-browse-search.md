# T-765 Films and Series: search inside an open category

Issue #696.

## Problem
An open Movies or Series category has filters but no search; only the global search finds a title by name.

## Cause
`BrowseScreen` has no search input. Live TV has its own (`LiveListSearch`).

## Plan
A "Search titles" tile in the filter row, second after Sort, opening a window with the input of the Live TV search.
The text is one more filter of the view (old path and database mode).

## Status
Code written, not compiled yet. Next: set up the container, compile, tests, key runs, documents.
