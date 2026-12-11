# Mobile audit, December 2026 (T-224 phase 1)

Read-only audit of every screen for phones and tablets in landscape (task `docs/tasks/T-224-phone-usability-audit.md`).
Nothing in the app was changed for this file. Found by reading the code only: **not compiled, not device tested**.

**Scope:** phone and tablet (`SizeClass.PHONE`, `SizeClass.TABLET`), landscape. Portrait is out of scope (D1).
**Rule for every fix:** it applies only when `currentSizeClass()` is not `SizeClass.TV` (D2). TV and Fire TV keep today's code path.
**Device check:** once, after the main-flow subtasks (D3).

Severity: **blocker** = a feature cannot be used on a phone; **major** = an element is hidden, clipped or hard to hit, or an action needs a key; **minor** = cosmetic or a detour exists.
Checklist points (task file 1b): 1 touch path, 2 visible without focus, 3 fits, 4 touch scroll, 5 target size, 6 system areas, 7 keyboard, 8 Back, 9 player, 10 orientation, 11 TV-style pickers.

Sources of the findings: the global part, Add playlist, Home and the app shell were read by the main agent. The other screen groups were swept by read-only search agents with one brief; every finding taken over below was checked against the code by the main agent (file and line opened). Findings that could not be confirmed were dropped.

<!-- SECTIONS FOLLOW -->
