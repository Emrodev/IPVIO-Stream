# T-297 – Billboard GPU load, stage 5: own hardware layer (plan only)

Depends on T-292 to T-296. **Not implemented. Needs the maintainer's measurement of stages 1 to 4 and his approval first** (order of the maintainer, 15 Dec 2026). The switch bit 16 (`OWN_LAYER`) exists in the mask but does nothing yet.

## Goal

If after T-293 to T-296 the target is not met (median `DrawFrame` at most 5 ms, at most 10 % janky frames, p50 at most 17 ms, p95 at most 33 ms), put the baked billboard picture on its own layer: a `SurfaceView` behind the compose view, drawn only when the title changes (`lockHardwareCanvas`), so the display compositor puts it together with the app window and the app paints only rows, cards and text per frame.

## Plan (not started)

1. `BillboardSurface`: a `SurfaceView` in the activity's content frame under the `ComposeView`, next to the trailer `WebView`. Z-order: video `WebView` / live preview `TextureView` / player surfaces must stay above or below it as today (the trailer plays "under" the compose view through a hole, T-032). The Compose window background above it must be transparent where the picture shows (the root fill skip of T-296 becomes a hole, like the trailer's).
2. On a new baked bitmap (`BakedDeck.show`), draw it once into the surface (`lockHardwareCanvas`, `drawBitmap`, `unlockCanvasAndPost`). The cross-fade then needs either two surfaces with the surface alpha or drawing the blend frame by frame into the surface (this uses the GPU again for 600 ms).
3. Calm mode, trailer hole and Search keep the compose way (bit 16 only for Home).
4. Fade in and out of the billboard (`fade()`): `SurfaceView.setAlpha` is supported but forces a composition layer.

## Risks (to check on the Fire TV)

- Order with the trailer `WebView`, the `LivePreview` `TextureView` and the player surface; the hole logic of `TrailerHole` assumes the video is the only thing below the compose view.
- Devices where SurfaceFlinger falls back to GPU composition (many overlays, alpha on a surface, rounded corners): then the layer costs what it saves. Fire TV generations differ; unverified.
- Behaviour when the page changes and when the app returns from the background (surface lifetime: `surfaceCreated`, `surfaceDestroyed`, the bitmap must be drawn again).
- Touch: `SurfaceView` and the hit test; screenshots of the screen (`PixelCopy` shows surfaces, `View.draw` does not).
- A change of the view hierarchy of the activity: `Manifest components` and `MainActivity` structure are protected (CLAUDE.md section 5 and 6): approval needed.

## Acceptance criteria

To be written with the maintainer after the measurement.

## Measurement plan for the Fire TV (same plan for every stage)

Per mask `0`, `1`, `2`, `4`, `8` and `15` (all old; `31` behaves like `15` until this stage exists), same playlist, same device, same output resolution:

```bash
adb shell cmd package compile -f -m speed-profile com.ipvio.stream
adb shell am force-stop com.ipvio.stream
adb shell am start -n com.ipvio.stream/com.ipvio.stream.MainActivity --ei bb_mask 0
# wait 60 s, then
adb shell dumpsys gfxinfo com.ipvio.stream reset
# Home: one row, 10 cards one by one to the right; then Right held for 5 s; then Down 5 rows
adb shell dumpsys gfxinfo com.ipvio.stream
```

Plus a 12 s Perfetto trace while Right is held (sections `bb.bake`, `bb.switch`, `bb.draw`; `DrawFrame` and `eglSwapBuffers` of the RenderThread). Settings > Diagnostics > Log shows `Billboard mask: <n> (...)` and the `Frames:` lines of the run.

## Status

planned (blocked: waits for the measurement and the approval).
