# T-091 BuyCoffee.to QR code and Polish donation label

- Rename the Polish donation entry and page heading to “Postaw mi kawę” in `DictPl4.kt`.
- Show the supplied BuyCoffee.to QR image, public profile address and localised scan instruction in `Donate.kt`. The settings tile subtitle identifies BuyCoffee.to.
- To verify on a TV, choose Polish in Settings, then open the last settings entry. Check the label on the tile and page. Scan the QR with a phone and confirm the expected profile opens.
- The copied resource is byte-for-byte identical to the supplied image. The display address comes from the public URL supplied by the maintainer.
- The debug APK built successfully and contains both the QR image and the supplied public address. All 14 translation tests and 59 behaviour markers passed.
