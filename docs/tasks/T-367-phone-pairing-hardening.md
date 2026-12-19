# T-367 – Harden phone pairing without removing routes

Split from draft #366. Increase the pairing code to six digits, refresh it when the local server starts, reject cross-site browser requests before they reach any callback, limit concurrent sockets, and reject incomplete small form bodies. Keep the existing API-key, EPG, and playlist upload routes for T-219 and current TV setup flows.

Checks: 19 `PhoneImportTest` cases pass, including cross-origin policy and all three protected routes. Device check: pair from a phone, use API-key, EPG, and M3U upload screens, then check wrong-code lockout and cross-site denial.
