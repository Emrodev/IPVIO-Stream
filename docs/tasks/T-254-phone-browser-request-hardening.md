# T-254 – Phone browser request hardening

## Goal and scope

Reject browser requests from another origin before pairing code validation. Limit referrer information sent by IPVIO's phone pages. The existing LAN HTTP endpoint remains available for trusted local networks.

## Changes and acceptance

`PhoneImport.kt` checks supplied Origin and Fetch Metadata headers on pairing-protected routes. Requests marked as cross-site, or as same-site from a different origin, are rejected. An Origin must match the request host. Headerless clients still need the pairing code. Phone pages use a no-referrer policy for outgoing requests.

The paired Android phone remote in T-256 uses pinned TLS. This task does not encrypt the optional browser remote.

## Checks and remaining risk

The local phone endpoint and origin cases were exercised in the T-245 session. Recheck the browser flow on a physical phone and TV before release. LAN HTTP remains visible to other devices on the network.
