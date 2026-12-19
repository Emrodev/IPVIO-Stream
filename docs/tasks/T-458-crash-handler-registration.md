# T-458 – Crash-handler registration

Recreating MainActivity used to wrap the current process handler again. Each wrapper saved the same crash record and called the previous wrapper. CrashLog now installs one synchronized handler per process and delegates to the handler that was in place before IPVIO registered.

An emulator probe called install 30 times and checked that the process's handler identity did not change.

The security review also updated the documentation for host consent to use HTTP and for Google Drive's installed-device OAuth client. The app still allows HTTP for user-configured sources and Wi-Fi phone features. The Google TV OAuth client values are app configuration. A user's Drive refresh token is stored separately with Keystore encryption.
