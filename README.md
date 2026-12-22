# MACtouchMC — Minecraft 1.21.11 update

Context-aware Touch Bar integration for Minecraft on macOS: a bar that changes with the screen you are in, buttons for common actions and F3 debug tools, and user-defined buttons that press virtual keys.

This repository is an updated build of **MACtouchMC 1.0.0-beta** by [ROOCKYdev](https://modrinth.com/mod/mactouchmc), itself based on [MCTouchBar](https://github.com/MaximumFX/MCTouchBar) by MaximumFX, ported to Minecraft 1.21.11. The original source repository is gone, so the code was reconstructed from the published jar and updated to the 1.21.11 API. The original MIT license and credits are kept.

## What changed in this update

- Ported to Minecraft 1.21.11 (Yarn `1.21.11+build.6`, Fabric Loader `0.20.1`): debug toggles, permission checks, entity NBT, virtual key injection and the YACL list option were moved to their new APIs.
- jTouchBar is bundled into the mod jar: classes plus a universal `libJTouchBar.dylib` (x86_64 and arm64), rebuilt from the upstream source with a small patch (`scripts/patches/jtouchbar-button-tweaks.patch`) that adds `TouchBarButton.setPreferredWidth` for compact hotbar buttons, white titles on text buttons and clearing the button bezel when no colour is set. A single jar is enough, no separate library mod is needed.
- Fixed the mod icon size, the Mixin shadow field, the debug layout state and the `fabric.mod.json` metadata (client-only environment, Fabric API dependency, Mod Menu and YACL as recommendations).
- Custom buttons were broken and undocumented. The default example is valid now, the icon and bezel color are actually applied, the parser is tolerant, `keyId` is checked and assigned to the first free slot (0–12), and the format is explained in the config screen.
- Hotbar on the Touch Bar: the nine slots mirror the hotbar with icons rendered at Retina resolution from the game's own item models and special renderers: fences, logs, observers, sculk shriekers and other 3D block items, plus chests, beds, banners (with patterns), shulker boxes, signs, decorated pots, mob heads, the default player head, copper golem statues, tridents, the shield and the conduit match the hotbar on screen. Animated textures use the first frame; if a model fails to render, the slot shows a neutral placeholder instead of a flat texture. The selected slot is highlighted across the whole button (blue button background under the item icon) and tapping a slot switches to it. Banner patterns are captured from the banner model as well. A player head without a profile uses the default skin; a custom profile shows the default Steve/Alex skin until its skin is loaded, and the dynamic skin texture is not readable by the icon renderer yet. The in-game bar is nine 40pt slots plus a `•••` popover with `Buttons`, HUD and Screenshot and a separate `Debug` button for the F3 actions, so everything fits the Touch Bar; text buttons use white titles.
- Full localization: `en_us` and `ru_ru`; all built-in strings go through the language files, and switching the game language rebuilds the Touch Bar layouts without a restart. Custom button names are user data and stay as written (the default button name is generated in the game language at first run).
- F3 debug buttons show the vanilla action-bar message (localized by the game) instead of only writing to the log; `Copy data` copies the targeted block or entity as a command (with NBT when the player has gamemaster permission) and reports it in the action bar. Toggle buttons keep a white icon in both states; active toggles (hidden HUD, hitboxes, chunk boundaries) get the same blue button background as the selected slot, and inactive ones keep the default dark button.

## Requirements

- macOS with a Touch Bar (MacBook Pro 2016–2019, or any Mac with a Touch Bar).
- Minecraft 1.21.11, Fabric Loader 0.16.5 or newer (tested with 0.20.1).
- [Fabric API](https://modrinth.com/mod/fabric-api) 0.141.7+1.21.11.
- Optional: [Mod Menu](https://modrinth.com/mod/modmenu) and [Yet Another Config Lib](https://modrinth.com/mod/yacl) — both are needed to edit custom buttons in game; without them edit `config/mactouchmc.json` by hand.

## Install

Download `mactouchmc-1.1.0-1.21.11.jar` from the Releases page and put it into your `mods` folder.

## What is on the bar

- **Main menu / most screens**: the mod title.
- **In game**: nine hotbar slots with item icons (tap a slot to switch, the selected slot is highlighted) and a `•••` popover with `Buttons`, HUD toggle and `Screenshot`, and a separate `Debug` button with F3 actions (reload chunks, hitboxes, chunk boundaries, copy data, cycle gamemode, reload resources, pause without the pause menu).
- **Custom bar** (the `Buttons` button in game): the buttons you define in the config.
- **Controls and config screens**: your custom buttons are shown automatically so you can bind them.

## Custom buttons

A custom button sends a virtual key press (F13, F14, … F25) and shows a label and icon on the Touch Bar. To make it do something, bind a Minecraft action to that virtual key.

Format, one button per line:

```
Name,Icon,Color,Type[,keyId]
```

- **Name** — the label on the Touch Bar and the key name shown in Controls.
- **Icon** — one of: `GAME_SWAP_HANDS`, `TOGGLE_HUD`, `SCREENSHOT`, `DEBUG_SCREEN`, `F3_HELP`, `F3_RELOAD_CHUNKS`, `F3_SHOW_HITBOXES`, `F3_COPY_LOCATION`, `F3_CLEAR_CHAT`, `F3_CYCLE_RENDER_DISTANCE`, `F3_SHOW_CHUNK_BOUNDARIES`, `F3_ADVANCED_TOOLTIPS`, `F3_COPY_DATA`, `F3_CYCLE_GAMEMODE`, `F3_TOGGLE_AUTO_PAUSE`, `F3_RELOAD_RESOURCE_PACKS`, `F3_PAUSE_WITHOUT_PAUSE_MENU`, `DISABLE_SHADERS`, `CYCLE_CAMERA`, `STREAM_ON_OF`, `PAUSE_STREAM`, `TOGGLE_FULLSCREEN`. Unknown values fall back to `TOGGLE_HUD`. Case does not matter.
- **Color** — hex RGB such as `FF0000` (also `#FF0000` or `0xFF0000`); sets the button bezel color.
- **Type** — `PRESS` (momentary) or `TOGGLE` (on/off).
- **keyId** — optional, 0–12, and it is **not** the F-key number: the button presses the virtual key `F13 + keyId` (`0 → F13`, `1 → F14`, …, `12 → F25`; F12 is never used). When omitted, the mod assigns the first free number on save.

Steps:

1. Open **Mod Menu → MACtouchMC → Buttons** (or edit `config/mactouchmc.json` in your instance folder), add a line, for example `Swap Hands,GAME_SWAP_HANDS,FF0000,PRESS,0`, and save.
2. Open **Options → Controls → Key Binds**, click the action you want (for example `Use`/`Place`), and **tap the custom button on the Touch Bar** while the Controls screen is open. The Touch Bar switches to your custom buttons on that screen (you see `Back` and your buttons instead of the menu title), so the tap presses the button's virtual key and binds the action to it. The key list shows the button's name instead of the key. Do not press F12 on the keyboard: a button with `keyId 12` sends F25, so the Touch Bar button will not trigger a binding made with F12.
3. In game, tap `Buttons` and then the button — it presses the bound key.

Up to 13 custom buttons are supported (one per virtual key F13–F25). The default config contains one button, `Swap Hands`, bound to `F13`. Example: `ПКМ,STREAM_ON_OF,000000,PRESS,12` sends F25 — bind it by tapping `ПКМ` on the Touch Bar in Controls.

## Localization

The mod ships `en_us` and `ru_ru`. All built-in strings live in `src/main/resources/assets/mactouchmc/lang/<code>.json`; F3 debug messages use the vanilla translation keys, so they follow the game language too. Custom button names come from your config and are not translated. To add a language, copy `en_us.json` to `<code>.json` and translate the `mactouchmc.*` keys. Layouts wait for the game language to load and are rebuilt when the language changes in game.

## Build

Requires JDK 21 and network access for Gradle and Loom dependencies.

```
./gradlew build
```

The jar appears in `build/libs/`. `./gradlew build` also runs Spotless (`spotlessCheck`, google-java-format) and the JUnit 5 tests in `src/test/java`; run `./gradlew spotlessApply` to format the sources. GitHub Actions runs the same build on pushes and pull requests (`.github/workflows/ci.yml`). Gradle 9.2.0 is pinned in the wrapper, Fabric Loom is 1.14.9. `libs/jtouchbar-1.0.0.jar` holds the jTouchBar classes and the universal native library; `build.gradle` shades them into the mod jar. `scripts/build-jtouchbar.sh` rebuilds that library jar from pinned Thizzer/jtouchbar source (commit `ee71253`) and Maven Central.

## Credits

- **ROOCKYdev** — MACtouchMC.
- **MaximumFX** — the original MCTouchBar.
- **Thizzer** — [jTouchBar](https://github.com/Thizzer/jtouchbar), used under the MIT License; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- **Grawl** — port to Minecraft 1.21.11, fixes and localization.

## License

MIT — see [LICENSE](LICENSE).
