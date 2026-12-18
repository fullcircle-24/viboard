# Viboard visual assets

The three trackball faces in `res/drawable-nodpi/` are project artwork prepared for Viboard using Blender. The project also uses AI-assisted design tools. The original vector launcher icon combines a speech waveform with a pointer. The README uses the same mark and screenshots of the app. Android draws the keycaps, labels and interaction states. See the [skin guide](docs/home-skins.md) for the Blender generator and export settings.

## Distribution

The project distributes the included artwork under the [MIT license](LICENSE) to the extent that the contributors hold rights in it. Keep the copyright and permission notice with copies or substantial portions of the project, including redistributions of the artwork.

This grant covers the files distributed here. It does not grant rights in third-party trademarks, product names, external references or source materials outside the repository. The project makes no claim of exclusive rights over AI-generated elements.

## Preparing assets

- Update the resource IDs in `TrackballFace` if you rename a face.
- Preserve the transparent margin and use WebP for exported faces.
- Keep concept sheets and high-resolution working originals outside the APK resource directory. Document the source and redistribution terms for new third-party artwork before including it.
