<div align="center">

# SoundLogger

SoundLogger is a client-side Fabric mod that records the sounds the game plays, lets you replay them in a GUI, and exports them as `/playsound` commands, timed command-block builds, or Spigot/Paper plugin code. It is designed as a utility for map makers, datapack authors and plugin developers.

[![Issues](https://img.shields.io/github/issues-raw/BitByLogics/SoundLogger)](https://github.com/BitByLogics/SoundLogger/issues)
[![Stars](https://img.shields.io/github/stars/BitByLogics/SoundLogger)](https://github.com/BitByLogics/SoundLogger/stargazers)
<a href="https://modrinth.com/mod/soundlogger">

<img src="https://raw.githubusercontent.com/intergrav/devins-badges/v3/assets/compact/available/modrinth_vector.svg" height="35"></a>

</div>

---

### Overview
Press a key, do something in the game, press it again. Every sound you heard is stored with its timing, volume, pitch, source and position.

* **Recording:** Hotkey recording with a live status line on the action bar.
* **History:** Open, rename, replay, delete, or clear every capture.
* **Audible only:** Sounds too far away to be heard are not captured.
* **Replay:** Play a whole capture or a single sound in a GUI, with optional positional playback.
* **Cleanup:** Remove one sound, or every sound of the same type.
* **Client-side:** No server-side installation required.

---

### Usage
1. Press **R** to start recording and **R** again to stop. The capture is saved to your history.
2. Press **Y** to open the menu and select a capture.
3. **Open** it to replay it, play single sounds (double-click a row), rename it, or remove sounds you don't want.
4. Press **Export...** and choose a format.

---

### Exports
* **Commands:** A list of `/playsound` commands to copy or save. Choose relative (`~ ~ ~`), absolute or same-spot positions, set the target selector, and optionally add delay comments and the leading slash.
* **Command blocks:** Builds a working sequence in front of you. Later sounds are timed with a scoreboard objective (`soundlogger`) that a repeating command block increments. Press the stone button to play it. Needs operator permissions, and builds are capped at 600 blocks.
* **Spigot / Paper code:** Generates a Java class with a `play(...)` method that schedules each sound with the right delay through the Bukkit scheduler.

Files saved from the export screen go to `config/soundlogger/exports/`. Capture history is stored in `config/soundlogger/captures.json`.

---

### Keybinds
* **R:** Start / stop recording
* **Y:** Open the capture menu

Both can be rebound under Options > Controls > Key Binds > SoundLogger.

---

### Building
Gradle must run on JDK 25.

```
./gradlew build
```

* `common/` holds the shared code, mixin and resources.
* `legacy/` builds the 1.21.11 jar and holds its GUI, chat and key-registration shims.
* `modern/` builds the 26.x jar with its own shims.

The modern build can target another 26.x release with `-Pmodern_mc=<version> -Pmodern_api=<fabric api version>`.

---

### License
SoundLogger is licensed under the MIT License.
