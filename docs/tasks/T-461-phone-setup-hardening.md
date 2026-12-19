# T-461 – Phone setup hardening

Phone setup, remote control and local transfers use a six-digit session code. Verification uses a synchronized attempt counter and a monotonic one-minute lock. Starting a new session on the TV resets the counter.

The phone playlist editor no longer sends saved URLs, Stalker identifiers or backup server addresses. Blank connection fields preserve their saved values. Backup addresses can be replaced or explicitly cleared. The page warns that new values are sent over HTTP and can be entered directly on the TV instead.

Network transport remains HTTP. This change limits credential exposure and guessing without changing provider TLS behavior. Test by pairing the phone, rejecting five wrong codes, and confirming that a rename preserves the original connection details.

The signed test APK built successfully. The suite passed 1,705 tests with two skipped. The Android TV emulator accepted a six-digit code, returned an edit form with a blank saved-address field and rejected the correct code after five wrong attempts. The temporary test forwarding and editor session were closed.
