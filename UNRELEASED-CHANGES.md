### 🚀 Features & improvements

- Improved lighting stability with pixel-perfect rendering, eliminating camera-movement shimmer even at lower light resolutions
- Added Pixel-perfect rendering support to current zoom in `Viewport`
- Added property existence check in `GameObject` and `Properties`
- Automate objective based bot movement using `ObjectivePathingComponent`
- Add new synthetic values to `Properties` after beeing loaded from map
- Use tile type / class for matching tiles
- Retrieve all properties from a Tiles `Map`
- New color constant `DARK_RED`
- Get enum value from `Properties`
- Slightly improved light rendering performance

### 🪛 Bug Fixes

- Merging `Bounds` handles overlapping `Bounds`
- Baking no longer results in overlapping entities
- Removed jitter around orthographic walls when moving the camera
- Fixed light glitches when camera is moved during asynchronous lightmap rendering

### 🧽 Cleanup & refactoring

- Removed unused `ImageOperation` method
- Hide non public `Tileset.addTilesToTileset()`
- No more audio line reservation for silent sounds
- Throw exception on duplicate class entry in `Archetype`

### 📦 Dependency updates

- ...