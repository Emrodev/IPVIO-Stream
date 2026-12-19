# T-464 – Protect encrypted playlist setup and native PIN entry

The encrypted playlist setup accepts a password-protected setup file, and the browser remote QR carries the pairing code in a URL fragment. The page clears the fragment after loading. Protected parental settings require native entry.

During the merge with current `dev`, the existing paired browser API key, EPG, playlist file upload and playlist editing flows were retained. These flows still use local HTTP. The API key form requires a valid pairing code before it is served.
