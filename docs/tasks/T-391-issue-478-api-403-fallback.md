# T-391 - Xtream: HTTP 403 of the API must not stop the load (issue #478)

## Goal
A playlist that loaded in 1.5.7 through `get.php` loads again when the provider refuses `player_api.php`.

## Cause (from the code; the reporter's provider is not known, so this is unverified for them)
T-300: API first. An HTTP 401/403 of the API produced "Zugang abgelehnt (403)", which `isRefusal` took for a refused login, so
`get.php` was never tried. If the reporter's 403 comes from playback and not from loading, this task does not cover it.

## Affected files
`XtreamFirstLogic.kt`, `PlaylistStore.kt`.

## Acceptance criteria
API 401/403: one try of `get.php`; on success the login stays on `get.php`. `user_info` refusal: no second request.

## Risks
A panel that counts failed logins gets one more request for a really wrong password that is answered with HTTP 403 (as in 1.5.7).

## Documentation
CHANGELOG, B-455, T277.

## Test results
`XtreamFirstLogicTest` +1 (see the pull request for the run). Device: not tested.

## Status
Done in code.
