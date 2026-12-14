### 🚀 Features & improvements

- Customize light rendering with light stepping and dithering effect
- Easy property match for `GraphicsConfigurationEvent`
- Configure pixel snapping of the `Camera`
- Moved light rendering code back into asynchronous context (after it was moved out in 4.42.0) to improve performance

### 🪛 Bug Fixes

- Eliminated sudden internal flow surges at smoke simulation boundaries
- Fixed wrong light offset on camera shake
- Normalized imported images to `ARGB` format to ensure compatibility with internal rendering tools
- Use fixed pixel perfect zoom in viewport up to zoom level 16 to reduce light shimmering when zooming
- Order of light operation no longer matters for rendering result
- Fixed line intersections not found in certain edge cases

### 🧽 Cleanup & refactoring

- Renamed `GraphicsConfiguration.setLightFalloff()` for consistency
- Slightly improved rendering performance when using orthographic walls

### 📦 Dependency updates

- Bump Node dependencies
- Bump Mockito to 5.25.0
- Bump actions/setup-java to v6.3.0
- Removed pinning for Maven 3.9.9 (#1109)