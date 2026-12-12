### 🚀 Features & improvements

- Customize light rendering with light stepping and dithering effect
- Easy property match for `GraphicsConfigurationEvent`
- Configure pixel snapping of the `Camera`

### 🪛 Bug Fixes

- Eliminated sudden internal flow surges at smoke simulation boundaries
- Fixed wrong light offset on camera shake
- Normalized imported images to `ARGB` format to ensure compatibility with internal rendering tools

### 🧽 Cleanup & refactoring

- Renamed `GraphicsConfiguration.setLightFalloff()` for consistency
- Slightly improved rendering performance when using orthographic walls
- Allowed double values for grid size in `MathUtil.snapToGrid()` and `Vector.snap()`

### 📦 Dependency updates

- Bump Node dependencies