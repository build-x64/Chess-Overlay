# Chess Overlay

A floating chess board for Android that sits on top of other apps and shows Stockfish's best moves for the position on the board. You can drag it, resize it, flip it, or minimize it to a small bubble.

## Requirements

- Java 17 (JDK 17). The project uses `jvmToolchain(17)` and compiles with Java 17. Android Studio can use its bundled JDK if it is version 17 or newer. For command line builds, set `JAVA_HOME` to a JDK 17.
- Android Studio Ladybug (2024.2.1) or newer.
- Android SDK Platform 35. The project uses `compileSdk = 35` and `minSdk = 26` (Android 8.0).
- A phone or emulator running Android 8.0 or newer. The app builds for `arm64-v8a` (most phones) and `x86_64` (emulators).

## Stockfish binary (Releases page)

The Stockfish binary is not in this repository. Go to the **Releases** page on GitHub and download the ZIP file from the latest release. The ZIP contains `libstockfish.so`.

Copy it into the project:

- `app/src/main/jniLibs/arm64-v8a/libstockfish.so` for a real phone
- `app/src/main/jniLibs/x86_64/libstockfish.so` for an x86_64 emulator

Use the folder that matches the device CPU. Keep the exact file name `libstockfish.so`. The app runs it from the native library folder and talks UCI to it with `MultiPV 3`. Without this file the app still builds, but the footer shows "Stockfish binary not found".

## How to build

### Android Studio

1. Open this folder in Android Studio and wait for Gradle sync to finish.
2. Copy `libstockfish.so` into the right `jniLibs` folder (see above).
3. Connect a phone with USB debugging on, or start an emulator.
4. Select the `app` run configuration and press Run.

For an installable APK, use **Build > Build App Bundle(s) / APK(s) > Build APK(s)**. The APK is saved to `app/build/outputs/apk/debug/app-debug.apk`.

### Command line

You need JDK 17 as `JAVA_HOME` and Android SDK Platform 35 installed. Gradle finds the SDK from the `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) environment variable, or from a `local.properties` file in the project root with `sdk.dir=<path to your SDK>`. Android Studio creates that file when you open the project.

On Windows:

```
gradlew.bat assembleDebug
```

On Linux or macOS:

```
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it with `adb install app/build/outputs/apk/debug/app-debug.apk`, or copy it to the phone and open it.

## How to use the overlay

1. Install and open Chess Overlay.
2. Tap **Grant overlay permission** and turn on **Display over other apps**. On Android 13 and newer, allow notifications when asked (the overlay runs as a foreground service).
3. Tap **Start overlay**. The floating board appears on top of everything.
4. Tap the squares on the floating board to play moves. The board enforces the rules: legal moves, castling, en passant, promotion to queen, check, checkmate and stalemate.
5. The footer shows the top 3 Stockfish lines. Tap 1, 2 or 3 to select which line is drawn as an arrow (green is the first, orange the second, blue the third). The footer also shows the move, score and search depth.
6. Drag the header to move the window. Drag the diagonal marks in the bottom right corner to resize it. The header buttons flip the board, reset the game, minimize to a bubble and close the overlay.

## Playing over a chess app (a little engine help)

You can float the overlay over a mobile chess app and use it for hints:

1. Open your chess app (Chess.com, Lichess, Chess Time, etc.) and start a game, such as a game against a bot or a friend.
2. Open Chess Overlay and tap **Start overlay**.
3. Make the overlay board look the same way as the chess app board. It starts with White at the bottom, so leave it as it is if you play White, and tap the flip button once if you play Black.
4. Keep the overlay position in sync with the game. Enter every move played in the chess app on the overlay board too. After your move and the opponent's reply, the overlay shows the same position with your turn to move.
5. On your turn, look at the arrow and the footer for Stockfish's suggestion, then play that move in the chess app.
6. Tap **Reset game** between games.

Tips:

- Make the overlay smaller if it covers the board or the move list in your chess app.
- You can also use the overlay as a normal analysis board without any other app.

Fair warning: most online chess apps and sites ban engine help in rated or ranked games. Use it only for fun in casual games against bots or friends, or you may lose your account.

## Project layout

- `app/src/main/java/com/chessoverlay/chess` - board state, move rules and FEN output
- `app/src/main/java/com/chessoverlay/engine` - Stockfish process, UCI commands and score parsing
- `app/src/main/java/com/chessoverlay/overlay` - foreground service, floating window and session
- `app/src/main/java/com/chessoverlay/ui` - Compose screens, overlay panel and board drawing
- `app/src/main/jniLibs` - place for `libstockfish.so`

# Preview
<img width="491" height="1024" alt="image" src="https://github.com/user-attachments/assets/dae54f07-b957-4a32-9ed5-854fcb9b6986" />

