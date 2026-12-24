# MACtouchMC — Minecraft 1.21.11 update

Context-aware Touch Bar integration for Minecraft on macOS: a bar that changes with the screen you are in, buttons for common actions and F3 debug tools, and user-defined buttons that press virtual keys.

This repository is an updated build of **MACtouchMC 1.0.0-beta** by [ROOCKYdev](https://modrinth.com/mod/mactouchmc), itself based on [MCTouchBar](https://github.com/MaximumFX/MCTouchBar) by MaximumFX, ported to Minecraft 1.21.11. The original source repository is gone, so the code was reconstructed from the published jar and updated to the 1.21.11 API. The original MIT license and credits are kept.

## What changed in this update

- Ported to Minecraft 1.21.11 (Yarn `1.21.11+build.6`, Fabric Loader `0.20.1`): debug toggles, permission checks, entity NBT and virtual key injection were moved to their new APIs.
- jTouchBar is bundled into the mod jar: classes plus a universal `libJTouchBar.dylib` (x86_64 and arm64), rebuilt from the upstream source with a small patch (`scripts/patches/jtouchbar-button-tweaks.patch`) that adds `TouchBarButton.setPreferredWidth`, a per-button title colour (white by default, dark for light bezels), a transparent bezel and clearing the bezel when no colour is set. A single jar is enough, no separate library mod is needed.
- Fixed the mod icon size, the Mixin shadow field, the debug layout state and the `fabric.mod.json` metadata (client-only environment, Fabric API dependency, Mod Menu as a recommendation).
- Custom buttons were broken and undocumented. The default example is valid now, the icon and bezel color are actually applied, the parser is tolerant, `keyId` is checked and assigned to the first free slot (0–12), and the format is explained below.
- Hotbar on the Touch Bar: the nine slots mirror the hotbar with icons rendered at Retina resolution from the game's own item models and special renderers: fences, logs, observers, sculk shriekers and other 3D block items, plus chests, beds, banners (with patterns), shulker boxes, signs, decorated pots, mob heads, the default player head, copper golem statues, tridents, the shield and the conduit match the hotbar on screen. Animated textures use the first frame; if a model fails to render, the slot shows a neutral placeholder instead of a flat texture. The selected slot is highlighted across the whole button (blue button background under the item icon) and tapping a slot switches to it. Banner patterns are captured from the banner model as well. A player head without a profile uses the default skin; a custom profile shows the default Steve/Alex skin until its skin is loaded, and the dynamic skin texture is not readable by the icon renderer yet. The in-game bar is a gamepad icon, nine 40pt hotbar slots with larger item icons (56 px instead of 48 px, reading as large as the action icons), a sliders icon for quick actions and a bug icon for debug actions. The sliders popover holds HUD toggle, screenshot, coordinates, clear chat, render distance (Shift decreases it and flips its icon), advanced tooltips, auto-pause and game mode; the bug popover holds reload chunks, hitboxes, chunk borders, copy data, resource packs and the pause menu. The HUD toggle writes to chat (the chat is hidden together with the HUD, so the note stays in chat until the HUD returns), screenshots and game mode use the game's own chat output, the pause menu entry just opens the menu, and the other actions report in the action bar; a custom button shows its name in game. Settings shows the mod name and version in the title and has four tabs — General, Buttons, Actions and Debug. General picks the default Touch Bar bar: Custom buttons, Hotbar, Debug or Actions; it is the starting bar shown in game, in the pause menu, on Options sub-screens and on other mods' screens (the Title screen, world select, Create World, Multiplayer and the main Options screen keep `Minecraft <version>` with three tab buttons), so choosing Custom buttons makes your buttons available in other mods' keybind dialogs; the Buttons tab, pickers and Controls always show your custom buttons. Bars switch on the Touch Bar without changing the saved default: the menu bar has three tab buttons right of the Minecraft version — gamepad (Buttons), sliders (Actions) and bug (Debug); the custom bar and the standalone Actions and Debug bars have a cross that returns to the menu bar on menu screens and to the hotbar elsewhere; the hotbar gamepad icon opens the custom bar. A tab picked on menu screens applies while you move between Title, world select, Create World, Multiplayer and Options and resets when you leave the menu; in game and on other screens the default bar is shown until you pick another bar from the Touch Bar there. In settings and Controls previews the cross does not change the selected bar and is shown pale grey; tapping a custom button on the Touch Bar while the editor or its pickers are open selects that button in the editor. Minecraft item icons render on the game thread after resources load and retry until the item model is ready, falling back to the eye meanwhile. Picking a bar on the Touch Bar does not change the saved default. Actions lists the quick-action buttons and Debug lists the debug buttons; each row shows its icon, label, a description of what it does and its shortcut (F1, F2 or the F3 combination, where applicable), plus a live On/Off switch; disabled buttons disappear from the popovers and a popover with no enabled buttons is hidden. While a tab is open the Touch Bar previews its buttons: the custom bar for Buttons, the quick action buttons for Actions and the debug buttons for Debug. The Shift hint lives in the render-distance description, and the game mode description explains that Shift returns to the previous mode (if the mode changed from outside in between, it falls back to normal toggling). The custom bar closes with a native-style circular cross without a button background that returns to the menu bar on menu screens and to the hotbar in game; the standalone Actions and Debug bars have the same cross. It hides button labels (icon-only, 40 pt; 36 pt with 13 buttons) when the full names do not fit into the 685 pt bar, so 4–5 short buttons keep their labels. Custom buttons pick dark or white text and icon automatically from the bezel brightness. The button editor has a button list on the left, a searchable scrollable icon picker over more than 3,000 icons — Pixelarticons (`pixel:<name>`), HackerNoon Pixel Icon Library (`hn:<name>`, 24 px) and Minecraft items (`minecraft:<item>`, for example `minecraft:name_tag`, rendered from the game's own item models) — a colour field with a palette and an HSV picker, a Press/Toggle switch and an F13–F25 radio row. The picker searches icon names, ids and localized Minecraft item names, so `tag` finds `hn:tag` and the Name Tag. The broken-looking Pixelarticons Instagram glyphs are replaced by `hn:instagram`; old configs with `pixel:instagram`, `pixel:instagram-solid` or `mdi:...` map to a bundled pixel icon of the same name.
- Full localization: `en_us` and `ru_ru`; all built-in strings go through the language files, and switching the game language rebuilds the Touch Bar layouts without a restart. Custom button names are user data and stay as written (the default button name is generated in the game language at first run).
- F3 debug buttons show the vanilla action-bar message (localized by the game) instead of only writing to the log; `Copy data` copies the targeted block or entity as a command (with NBT when the player has gamemaster permission) and reports it in the action bar. Toggle buttons keep a white icon in both states; active toggles (hidden HUD, hitboxes, chunk boundaries) get the same blue button background as the selected slot, and inactive ones keep the default dark button.

## Requirements

- macOS with a Touch Bar (MacBook Pro 2016–2019, or any Mac with a Touch Bar).
- Minecraft 1.21.11, Fabric Loader 0.16.5 or newer (tested with 0.20.1).
- [Fabric API](https://modrinth.com/mod/fabric-api) 0.141.7+1.21.11.
- Optional: [Mod Menu](https://modrinth.com/mod/modmenu) — opens the in-game button editor; without it edit `config/mactouchmc.json` by hand (the raw format still works).

## Install

Download `mactouchmc-1.1.0-1.21.11.jar` from the Releases page and put it into your `mods` folder.

## What is on the bar

- **Main menu / most screens**: `Minecraft <version>`.
- **In game**: a gamepad icon that opens your custom buttons, nine hotbar slots with large item icons (tap a slot to switch, the selected slot is highlighted), a sliders icon with the quick actions (HUD toggle, screenshot, coordinates, clear chat, render distance — Shift decreases it and flips the icon — advanced tooltips, auto-pause, game mode cycles survival, creative, adventure and spectator — Shift returns to the previous mode and flips the icon) and a bug icon with debug actions (reload chunks, hitboxes, chunk borders, copy data, resource packs, pause menu). Every button is listed with its label, description and shortcut (F1, F2 or F3+…) on the Actions or Debug tab of the settings and can be switched off there; a popover with no enabled buttons is hidden. HUD messages go to chat (the chat is hidden together with the HUD, so the note stays in chat until the HUD returns), screenshots and game mode use the game's own chat output, the pause menu entry opens the menu, other actions report in the action bar, and a custom button shows its name in game.
- **Custom bar** (the gamepad icon button in game): the buttons you define in the editor.
- **Controls / Key Binds**: your custom buttons are shown automatically so you can bind them; while the Buttons tab, pickers and Controls are open the custom bar stays on the Touch Bar and refreshes on Save without flicker; the Actions and Debug tabs preview their own buttons instead.

## Custom buttons

A custom button sends a virtual key press (F13, F14, … F25) and shows a label and icon on the Touch Bar. To make it do something, bind a Minecraft action to that virtual key.

### Editor

Open **Mod Menu → MACtouchMC**: the settings title shows the mod name and version, with four tabs: **General**, **Buttons** (custom buttons), **Actions** (quick actions) and **Debug** (debug actions). On the General tab pick the default Touch Bar bar — **Custom buttons**, **Hotbar**, **Debug** or **Actions**; it is shown in game, in the pause menu, on Options sub-screens and on other mods' screens (the Title screen, world select, Create World, Multiplayer and the main Options screen keep `Minecraft <version>`). Choosing **Custom buttons** is what lets you bind your buttons in another mod's keybind dialog; the Buttons tab, pickers and Controls always show the custom bar anyway. The saved default is the starting bar: the Touch Bar switches bars without changing it — the menu bar has three tab buttons (gamepad, sliders, bug) right of the Minecraft version, and the custom, Actions and Debug bars have a cross that returns to the menu bar on menu screens and to the hotbar elsewhere. On the Buttons tab use the form; **Save** applies and stays, **Done** applies and closes, switching tabs saves the custom edits, `Esc` discards them. On the Actions and Debug tabs each built-in button of that popover is listed with its icon, label, description and shortcut (F1, F2 or F3+…) and an On/Off switch; switches apply immediately to the config and to the Touch Bar preview, which shows the buttons of the open tab (the custom bar on Buttons, the quick actions on Actions, the debug buttons on Debug, the selected default bar on General); Done or `Esc` closes to Mod Menu.

- **Button list** on the left — click a name to select it; **Add** creates a button named `Button` (up to 13), **Delete** removes the selected one. The selected row is highlighted.
- **Name** — the label on the Touch Bar and the key name shown in Controls.
- **Icon** — the button shows the current icon name and opens a searchable grid with vertical scrolling and a draggable scrollbar over more than 3,000 icons: [Pixelarticons](https://github.com/halfmage/pixelarticons) (`pixel:<name>`, 24 px, MIT), [HackerNoon Pixel Icon Library](https://github.com/hackernoon/pixel-icon-library) (`hn:<name>`, 24 px, CC BY 4.0) and Minecraft items (`minecraft:<item>`, rendered from the game's own item models). Search matches icon names, ids and localized Minecraft item names.
- **Color** — hex field, a 16-colour palette (hidden on very small windows), and the `Aa` swatch opens an HSV picker (saturation/value square, hue bar, hex field, old/new preview); the swatch shows the auto-contrast text colour.
- **Type** — the button shows `Press` (momentary) or `Toggle` (on/off); active toggles use the blue button background.
- **Key** — a radio row of `F13`–`F25` (keyId 0–12); the selected key is highlighted. The first free key is suggested for a new button; duplicates are reassigned to free keys on save; buttons beyond 13 are dropped.
- **Save** writes the config and stays in the editor; **Done** saves and closes. `Esc` closes without saving.

The gamepad icon to the left of the hotbar opens your buttons; the custom bar closes with a native-style circular cross without a button background that returns to the menu bar on menu screens and to the hotbar in game; in game a tap also shows the button name in the action bar. The Title screen, world select, Create World, Multiplayer and the main Options screen show `Minecraft <version>` followed by three tab buttons (gamepad, sliders, bug); a tab switches the Touch Bar to that bar and the cross on that bar returns to the menu bar. In game, in the pause menu, on Options sub-screens and on other mods' screens the default bar from the General tab is shown; a bar picked from the Touch Bar in game applies until you leave the menu or change the default, and a tab picked on menu screens resets when you leave the menu. The Buttons tab, pickers and Controls keep the custom bar visible, the Actions and Debug tabs preview their own buttons, and the General tab previews the selected default bar.

### Binding a button

1. Open **Options → Controls → Key Binds**, click the action you want (for example `Use`/`Place`), and **tap the custom button on the Touch Bar** while the Controls screen is open. The Touch Bar switches to your custom buttons on that screen (you see a cross and your buttons instead of the menu title), so the tap presses the button's virtual key and binds the action to it. The key list shows the button's name instead of the key. Do not press F12 on the keyboard: a button on `F25` will not trigger a binding made with F12.
2. In game, tap the gamepad icon and then the button — it presses the bound key.

The Coordinates button copies the same `/execute in <dimension> run tp @s x y z yaw pitch` command as vanilla F3+C. Up to 13 custom buttons (one per virtual key F13–F25). On the Touch Bar their labels stay while all names fit; when space runs out the bar switches to icon-only buttons and then to 36 pt icons, so all 13 still fit. For example, `ПКМ,STREAM_ON_OF,000000,PRESS,12` sends F25 — bind it by tapping `ПКМ` on the Touch Bar in Controls.

### Raw format

`config/mactouchmc.json` still stores one definition per button: `Name,Icon,Color,Type[,keyId]`. The same JSON file also stores `disabledActionButtons` — the ids of built-in actions switched off on the Actions and Debug tabs, and `defaultTouchBar` — the default bar from the General tab (`custom`, `hotbar`, `actions` or `debug`); keep them when editing the file by hand.

- **Name** — label on the Touch Bar and key name in Controls.
- **Icon** — `pixel:<name>` from Pixelarticons (for example `pixel:gamepad`), `hn:<name>` from HackerNoon Pixel Icon Library (for example `hn:tag`), or `minecraft:<item>` for a Minecraft item icon (for example `minecraft:name_tag`); the old built-in names (`GAME_SWAP_HANDS`, `TOGGLE_HUD`, `SCREENSHOT`, `DEBUG_SCREEN`, `F3_*`, `DISABLE_SHADERS`, `CYCLE_CAMERA`, `STREAM_ON_OF`, `PAUSE_STREAM`, `TOGGLE_FULLSCREEN`, `CUSTOM_BUTTONS`) are still accepted as aliases and mapped to pack icons. Unknown values fall back to `pixel:eye` (the HUD eye).
- **Color** — hex RGB such as `FF0000` (also `#FF0000` or `0xFF0000`).
- **Type** — `PRESS` or `TOGGLE`.
- **keyId** — optional 0–12, **not** the F-key number: the button presses `F13 + keyId` (`0 → F13` … `12 → F25`; F12 is never used).

## Localization

The mod ships `en_us` and `ru_ru`. All built-in strings live in `src/main/resources/assets/mactouchmc/lang/<code>.json`; F3 debug messages use the vanilla translation keys, so they follow the game language too. Custom button names come from your config and are not translated. To add a language, copy `en_us.json` to `<code>.json` and translate the `mactouchmc.*` keys. Layouts wait for the game language to load and are rebuilt when the language changes in game.

## Build

Requires JDK 21 and network access for Gradle and Loom dependencies.

```
./gradlew build
```

The jar appears in `build/libs/`. `./gradlew build` also runs Spotless (`spotlessCheck`, google-java-format) and the JUnit 5 tests in `src/test/java`; run `./gradlew spotlessApply` to format the sources. GitHub Actions runs the same build on pushes and pull requests (`.github/workflows/ci.yml`). While developing, F3+T reloads resource packs in game, so changed textures, icons and language files appear without restarting. Gradle 9.2.0 is pinned in the wrapper, Fabric Loom is 1.14.9. `libs/jtouchbar-1.0.0.jar` holds the jTouchBar classes and the universal native library; `build.gradle` shades them into the mod jar. `scripts/build-jtouchbar.sh` rebuilds that library jar from pinned Thizzer/jtouchbar source (commit `ee71253`) and Maven Central.

## Credits

- **ROOCKYdev** — MACtouchMC.
- **MaximumFX** — the original MCTouchBar.
- **Thizzer** — [jTouchBar](https://github.com/Thizzer/jtouchbar), used under the MIT License; the bundled build adds `setPreferredWidth`, per-button title colour, a transparent bezel and bezel clearing; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- **Halfmage** — [Pixelarticons](https://github.com/halfmage/pixelarticons), MIT, for the 24 px pixel icon pack; **HackerNoon** — [HackerNoon Pixel Icon Library](https://github.com/hackernoon/pixel-icon-library), CC BY 4.0, for the second 24 px pixel icon pack (license text ships in the jar and is listed in `THIRD_PARTY_NOTICES.md`); Minecraft item icons and hotbar icons are rendered from the game's own item models, and the circular close button is drawn in code; see [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
- **Grawl** — port to Minecraft 1.21.11, fixes and localization.

## License

MIT — see [LICENSE](LICENSE).
