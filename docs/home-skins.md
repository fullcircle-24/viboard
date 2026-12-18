# Viboard home skins

All three built-in themes use the same home layout and gesture map. Theme changes replace colors and materials. Keep key labels, indicators, hit targets and Bluetooth state in the Android views.

## Coordinates and controls

- `ui/main/StitchHomeLayoutSpec.java` defines the grid. Its 226 × 512 layout is mapped to the 853 × 1896 reference coordinate system. Width and height adapt independently. The ball uses the smaller scale on both axes.
- The four columns share an 8-unit side margin and 3-unit gutters. `KeyboardDeckLayout.Entry` supplies each row, column and span. Space spans two columns. Below Delete, Mic and Enter split the remaining three rows evenly.
- `KeyboardDeckReferenceBounds` uses those same rectangles for down, drag cancellation and release. `HomeTouchMap` keeps the edge scroll areas between the top and bottom of the bearing. The clear button owns a separate 23 × 23 layout region within Draft.
- `DeckFinish` owns the material colors. `ControlButtonPainter` draws each keycap at the exact size of its control. Paint the shadow inside the bounds. Keep text, icons, selected marks and feedback separate from the base surface.
- The theme chooser shares the face images and palette with the home screen. The Display tab uses native Android views for hit testing.

## Blender source and export

The three active trackball faces use the following files under `res/drawable-nodpi/`.

| Theme ID | File |
| --- | --- |
| hardware_dark | viboard_dark_trackball.webp |
| fresh_light | viboard_fresh_trackball.webp |
| warm_code | viboard_warm_trackball.webp |

Each file is a 1040 × 1040 transparent WebP. The orthographic frame is 520 units wide, the center is (260, 260), the sphere radius is 201 and the case radius is 254. This leaves a 6-unit transparent margin. Preserve that margin when replacing a skin. `TrackballFace.SPHERE_RATIO` sets the rolling surface and the circular hit boundary.

Run these commands from the project root with Blender 4.5 and cwebp available. The scene generator writes three editable .blend files and three master PNGs. Review the outputs before replacing the corresponding WebP files.

```bash
blender -b --factory-startup --python-exit-code 1 --python tools/skins/bearing.py -- build/skin-master 1040 40
for source in build/skin-master/*.png
do
  cwebp -q 94 -m 6 -alpha_q 100 "$source" -o "${source%.png}.webp"
done
```

The three faces above are the only raster artwork in the APK. The launcher uses a separate vector icon in `res/drawable/ic_launcher_foreground.xml`. Keep master renders and historical reference screens outside the public source tree.

## Motion and checks

`BallRotation` integrates rotation in three dimensions. `DynamicTrackballOverlay` projects the engraved marks over the fixed lighting and bearing. Only the visual surface coasts after release. `PointerGain` uses touch event time, stroke length and fractional remainders to control relative HID motion. The pointer speed limit scales with elapsed time and direction reversals reset the ramp. Wheel scrolling uses its own scale.

After changing a skin, compare the center and edges of Delete, Mic, Enter, Hold, the right-side key, Send and the clear control. Check long labels, FN, disconnected and pressed states. Repeat on a shorter screen. Confirm that starting a swipe on the ball and lifting outside it sends no click. Check pointer travel and vibration with a real connected host.
