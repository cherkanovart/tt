# Android tablet demo

The app has a size form and a table screen. Generating a table requires the local server. The form and table are available when the current smallest screen width is at least 600 dp. Smaller configurations display a tablet requirement message.

1. Android launches [MainActivity](app/src/main/java/com/example/table/MainActivity.kt) in `:app`. Its `setContent` block uses `safeDrawingPadding()` to keep the screen clear of the system bars.
2. [TableSizeScreen](ui/src/main/java/com/example/table/ui/TableSizeScreen.kt) in `:ui` lets you enter rows and columns. The inputs survive rotation. **Generate table** is enabled when both dimensions are valid. The form shows a request error if generation fails.
3. [TableScreen](ui/src/main/java/com/example/table/ui/TableScreen.kt) displays the received cells. It composes rows as they become visible. Tap a cell to toggle its green fill. Double-tap a cell to edit its text without changing its fill. Edits and highlights are local to the current table and survive rotation. Back returns to the form with its previous inputs.

## Modules and tests

- `:app` creates the table repository, passes it to the ViewModel, and collects screen state with the Android lifecycle.
- `:ui` renders the form and table with Jetpack Compose.
- `:domain` validates the table dimensions with plain Kotlin.
- `:data` exposes the table repository. Its HTTP implementation sends the request and parses the response.

Run `./gradlew :domain:test :data:testDebugUnitTest :app:testDebugUnitTest` to check input validation, the HTTP contract, duplicate submissions, retry after a network error, and local edits. With a tablet emulator running, use `./gradlew :ui:connectedDebugAndroidTest` to check the table gestures and cell accessibility.

## Run from the android directory

Use JDK 17 and Android SDK Platform 35. Set `ANDROID_HOME`, put `adb` on your PATH, and start a tablet emulator. Run `npm run dev` from `server/` first. The debug app reaches the host server at `http://10.0.2.2:8080/table`.

```sh
./gradlew :app:installDebug
adb shell am start -n com.example.table/.MainActivity
```
