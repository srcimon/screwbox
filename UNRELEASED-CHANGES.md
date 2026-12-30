Öl### 🚀 Features & improvements

- Significantly improved performance of raycasting used for light rendering
- Easily create names using `NameGenerator` (#1200)
- `CornerSlideComponent` lets physics entities slide around corners rather than making them stuck (#979)
- Stroke width of rectangles scales with zoom
- Cast raycast relative to start position
- Retrieve frame from animated sprite using progress value
- Use custom keys or aliases to move around using four keys in `Keyboard`
- Retrieve prgress of `Scheduler` tick
- Retrieve percentage of full circle from `Angle`
- Added `Vector.distanceSquared(Vector)`
- Added `RotationShader`
- Added `Color.darker()` and `.brighter()`
- Support rendering offset in `RenderComponent`
- Replace colors of complete `Tileset`
- Create bounds around line
- Load text lines from resource file

### 🪛 Bug Fixes

- Fixed `Color.adjustBrightness()` did not brighten certain colors
- Fixed NPE in `PathMovementSystem`

### 🧽 Cleanup & refactoring

- Added `ListUtil.emptyWhenNull(List)`
- Access top right, bottom left and bottom right cornor of `ScreenBounds`
- Slightly improved light performance when light is disabled
- Renamed `Scheduler.suspendUntil(Time)`
- Renamed `Vector.distance(Vector)`

### 📦 Dependency updates

- Bump Node dependencies
- Bump maven-surefire-plugin to 3.7.0