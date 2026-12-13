# T-243 – Optional VPN automation

Open Settings → General → VPN and select OpenVPN. All three options start off. For a password profile, enable Remember credentials before the first successful connection.

- **Remember credentials** saves the accepted username and password using Android Keystore encryption. Anyone using IPVIO on this device can use the saved VPN. Disconnect and switch this off to erase the login. A rejected login also clears it.
- **Auto-connect** starts the chosen protocol on a fresh IPVIO launch once Android permission is available. Password profiles require a remembered login. Launch skips another active VPN. WireGuard also offers this setting. Only one protocol can start automatically.
- **Auto-reconnect** retries an interrupted OpenVPN session after 2, 5 and 15 seconds, with a maximum of three retries per session. It works with session-only credentials. Manual disconnect, revocation and terminal authentication or certificate errors stop recovery. Traffic may leave outside the tunnel during reconnect. There is no kill switch.

Replacing or deleting a profile clears its options and stored login. The login has a dedicated encrypted entry in ipvio_vpn. Profile exports read only the protocol configuration. General backup and sync exclude this store. Android app backup is disabled.

AppVpn owns credentials and preferences. MainActivity calls the launch path. VpnSettings exposes the options. OpenVpnService and bridge.cpp hand off recovery after a successful session to the bounded worker policy in VpnAutomationLogic. The controls apply device-wide across IPVIO profiles.

## Verification

The JVM suite passed with 1,701 executed tests and two optional measurements skipped. The behaviour register check found all 718 markers. A disposable Android TV API 34 emulator connected to a local OpenVPN server using a synthetic profile. Instrumentation verified the encrypted record, a fresh launch, automatic reconnection after the server restarted, manual disconnect staying off, and forgetting the login preventing unattended launch. The visible TV emulator showed all three controls. Real provider behavior, a physical TV and a live WireGuard connection remain unverified.
