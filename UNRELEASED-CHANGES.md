### 🚀 Features & improvements

- Stroke width of rectangles scales with zoom
- `CornerSlideComponent` lets physics entities slide around corners rather than making them stuck (#979)
- Cast raycast relative to start position
- Retrieve frame from animated sprite using progress value

### 🪛 Bug Fixes

- Fixed NPE in `PathMovementSystem`

### 🧽 Cleanup & refactoring

- Added `ListUtil.emptyWhenNull(List)`
- Access top right, bottom left and bottom right cornor of `ScreenBounds`

### 📦 Dependency updates

- Bump maven-surefire-plugin to 3.7.0