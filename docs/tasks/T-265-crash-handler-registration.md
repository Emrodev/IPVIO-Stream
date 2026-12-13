# T-265 – Crash-handler registration

Recreating MainActivity used to wrap the current process handler again. Each wrapper saved the same crash record and called the previous wrapper. `CrashLog.install` now installs one synchronized handler per process and delegates to the handler that was in place before IPVIO registered. It does not change the stored crash record or the separate DriveSync snapshot crash.

An earlier Android emulator probe called `install` 30 times and checked that the process handler identity did not change. The isolated branch is based on current `dev`. `compileDebugKotlin` passed locally and the behaviour check found 760 markers, none missing. A fresh emulator and physical-device check remain open.
