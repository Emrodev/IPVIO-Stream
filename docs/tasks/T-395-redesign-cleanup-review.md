# T-395 – Redesign: clean-up and code review of the whole branch

## Goal
Package 9a of the redesign. One look without a switch, no code left over from the old one, and a review of everything that differs from `dev`. Package 9b then looks at all pages together and writes the test list for the maintainer.

## Steps
1. `origin/dev` (d783488) is an ancestor of `redesign`: nothing to merge.
2. The switch is gone: `LocalKeyLook`, `KeyLookScope`, `KeyLookPages`, the parameter `keyLook` of `AppDialog` and every branch behind them, with the three button rows of the detail page. Only the channel picker of a game (opened from the player) was drawn outside a scope before; it now has the same look as in the Sports Hub.
