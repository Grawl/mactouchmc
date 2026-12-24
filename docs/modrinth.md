# MACtouchMC for Minecraft 1.21.11

**Unofficial update of [MACtouchMC](https://modrinth.com/mod/mactouchmc) by ROOCKYdev**, based on [MCTouchBar](https://github.com/MaximumFX/MCTouchBar) by MaximumFX, ported to Minecraft 1.21.11. The original repository is gone, so the source was reconstructed from the published 1.0.0-beta jar and updated to the new API. MIT license, original credits kept.

A context-aware Touch Bar for Minecraft on macOS: the bar changes with the screen you are in, with buttons for common actions, F3 debug tools and your own key-bound buttons.

## What is on the bar

- Main menu: `Minecraft <version>` followed by three tab buttons (gamepad/Buttons, sliders/Actions, bug/Debug) that switch the Touch Bar to that bar; the cross on that bar returns to the menu bar.
- In game: the default Touch Bar bar chosen on the General tab — the hotbar bar (a gamepad icon and nine hotbar slots with larger item icons (56 px, reading as large as the action icons), tap a slot to switch, the selected slot is highlighted, a sliders icon with quick actions and a bug icon with debug actions), or directly the custom buttons, the quick actions or the debug buttons. The menu bar has three tab buttons right of the Minecraft version; the custom, Actions and Debug bars have a cross back to the menu bar on menu screens and to the hotbar elsewhere. A tab picked on menu screens applies while moving between those screens and resets when you leave the menu; in game and on other screens the default bar is shown until you pick another bar from the Touch Bar there. Crosses in settings/Controls previews do not change the selected bar and are shown pale grey; tapping a custom button on the Touch Bar while the editor or its pickers are open selects that button in the editor. Minecraft item icons render on the game thread after resources load and retry until the item model is ready, falling back to the eye meanwhile. The sliders popover holds HUD toggle, screenshot, coordinates, clear chat, render distance (Shift decreases it and flips the icon), advanced tooltips, auto-pause and game mode cycles survival, creative, adventure and spectator (Shift returns to the previous mode and flips the icon); the bug popover holds reload chunks, hitboxes, chunk borders, copy data, resource packs, pause without menu and the other F3 debug keys (game mode switcher, debug options, texture dump, profiling, version info and FPS, network and profiling charts). The same default bar is shown in the pause menu, on Options sub-screens and on other mods' screens, so Custom buttons makes your buttons available in other mods' keybind dialogs; the Buttons tab, pickers and Controls always show the custom bar. Title, world select, Create World, Multiplayer and the main Options screen keep `Minecraft <version>`; switching bars on the Touch Bar does not change the saved default. Every built-in button is listed with its label, description and shortcut (F1, F2 or F3+…) on the Actions or Debug tab of the settings and can be switched off; a popover with no enabled buttons is hidden. HUD messages go to chat (the chat is hidden together with the HUD, so the note stays in chat until the HUD returns), screenshots and game mode use the game's own chat output, the pause without menu entry pauses the game without showing a menu, other actions report in the action bar, and a custom button shows its name in game.
- Gamepad icon: your custom buttons; it sits to the left of the hotbar, the custom bar closes with a native-style circular cross without a button background that returns to the hotbar in game, and in game a tap shows the button name in the action bar. The custom, Actions and Debug bars all have that cross; the hotbar gamepad icon opens the custom bar, so bars switch on the Touch Bar without changing the saved default.

## Custom buttons

A custom button presses a virtual key (`F13`–`F25`), so you bind a Minecraft action to it in Controls.

Open **Mod Menu → MACtouchMC**: the title shows the mod name and version, with four tabs: **General**, **Buttons**, **Actions** and **Debug**. On the General tab pick the default Touch Bar bar (Custom buttons, Hotbar, Debug or Actions); it is the starting bar in game, in the pause menu, on Options sub-screens and on other mods' screens (Title, world select, Create World, Multiplayer and the main Options screen keep `Minecraft <version>` with the three tab buttons), so Custom buttons lets you bind your buttons in other mods' keybind dialogs; the Buttons tab, pickers and Controls always show the custom bar. The menu bar's three tab buttons and the cross on the custom, Actions and Debug bars switch bars without changing the saved default. On the Buttons tab **Save** applies and stays, **Done** applies and closes, switching tabs saves the custom edits, `Esc` discards them. On the Actions and Debug tabs every built-in button of that popover is listed with its icon, label, description and shortcut (F1, F2 or F3+…) and an On/Off switch; switches apply immediately and the Touch Bar previews the buttons of the open tab (custom bar on Buttons, quick actions on Actions, debug buttons on Debug); Done or `Esc` closes to Mod Menu; the General tab previews the selected default bar. The custom, Actions and Debug bars close with a cross that returns to the menu bar on menu screens and to the hotbar elsewhere. The Shift hint is in the render-distance description, and the game mode description explains that Shift returns to the previous mode (if the mode changed from outside in between, it falls back to normal toggling).

- **Button list** on the left — click a name to select it; **Add** creates a button named `Button` (up to 13), **Delete** removes the selected one; the selected row is highlighted.
- **Name** — the label on the Touch Bar and the key name shown in Controls.
- **Icon** — the button shows the current icon name and opens a searchable grid with vertical scrolling and a draggable scrollbar over more than 3,000 icons: [Pixelarticons](https://github.com/halfmage/pixelarticons) (`pixel:<name>`, 24 px, MIT), [HackerNoon Pixel Icon Library](https://github.com/hackernoon/pixel-icon-library) (`hn:<name>`, 24 px, CC BY 4.0) and Minecraft items (`minecraft:<item>`, rendered from the game's own item models). Search matches icon names, ids and localized Minecraft item names, so `tag` finds `hn:tag` and the Name Tag.
- **Color** — hex field, a 16-colour palette (hidden on very small windows), and the `Aa` swatch opens an HSV picker (saturation/value square, hue bar, hex field, old/new preview); the swatch shows the auto-contrast text colour.
- **Type** — the button shows `Press` or `Toggle`; active toggles use the blue button background.
- **Key** — a radio row of `F13`–`F25` (keyId 0–12); the selected key is highlighted. The first free key is suggested for a new button; duplicates are reassigned on save; buttons beyond 13 are dropped.
- **Save** writes the config and stays; **Done** saves and closes; `Esc` closes without saving.

On the Touch Bar labels stay while all names fit; when space runs out the custom bar switches to icon-only buttons and then to 36 pt icons, so all 13 still fit. Text and icon switch to dark automatically on light bezel colours.

The raw file format is still supported: one button per line, `Name,Icon,Color,Type[,keyId]`. The same JSON file stores `disabledActionButtons` — the ids switched off on the Actions and Debug tabs — and `defaultTouchBar` (`custom`, `hotbar`, `actions` or `debug`); keep them when editing by hand.

| Field | Meaning |
| --- | --- |
| `Name` | label on the Touch Bar and the key name in Controls |
| `Icon` | `pixel:<name>` from Pixelarticons (e.g. `pixel:gamepad`), `hn:<name>` from HackerNoon Pixel Icon Library (e.g. `hn:tag`), or `minecraft:<item>` for a Minecraft item icon (e.g. `minecraft:name_tag`); legacy built-in names (`GAME_SWAP_HANDS`, `TOGGLE_HUD`, `SCREENSHOT`, `DEBUG_SCREEN`, `F3_*`, `DISABLE_SHADERS`, `CYCLE_CAMERA`, `STREAM_ON_OF`, `PAUSE_STREAM`, `TOGGLE_FULLSCREEN`, `CUSTOM_BUTTONS`) are accepted as aliases and mapped to pack icons |
| `Color` | hex RGB, e.g. `FF0000`, sets the button bezel color |
| `Type` | `PRESS` or `TOGGLE` |
| `keyId` | optional 0–12, **not** the F-key number; the button presses `F13 + keyId` (`0 → F13` … `12 → F25`; F12 is never used); when omitted the first free number is assigned |

Binding:

1. Options → Controls → Key Binds: click the action you want, then tap the custom button on the Touch Bar while the Controls screen is open. The bar switches to your custom buttons there (a cross and your buttons instead of the menu title), so the tap binds the action to `F13 + keyId`; the list shows the button's name instead of the key. Do not press F12 on the keyboard: `keyId 12` sends F25, so the Touch Bar button will not trigger a binding made with F12.
2. In game tap the gamepad icon, then the button.

The Coordinates button copies the same `/execute in <dimension> run tp @s x y z yaw pitch` command as vanilla F3+C. Up to 13 custom buttons (virtual keys F13–F25); labels are hidden or icons shrunk when the names do not fit, so all 13 stay reachable. Icons: [Pixelarticons](https://github.com/halfmage/pixelarticons) by Halfmage, MIT, and [HackerNoon Pixel Icon Library](https://github.com/hackernoon/pixel-icon-library) by HackerNoon, CC BY 4.0, for button, editor and popover icons; hotbar icons are rendered from Minecraft item models, and the circular close button is drawn in code.

## Localization

English and Russian (`en_us`, `ru_ru`). Changing the language in game rebuilds the bar live. F3 messages use vanilla translations.

## Requirements

- macOS with a Touch Bar.
- Minecraft 1.21.11, Fabric Loader 0.16.5+ (tested with 0.20.1).
- [Fabric API](https://modrinth.com/mod/fabric-api) 0.141.7+1.21.11.
- Optional: [Mod Menu](https://modrinth.com/mod/modmenu) — opens the in-game button editor; without it edit `config/mactouchmc.json` (the raw format still works).

## Install

Put `mactouchmc-1.1.0-1.21.11.jar` into your `mods` folder. jTouchBar is bundled (universal x86_64 + arm64 native library), no extra library mod is needed.

## Changes from 1.0.0-beta

- Settings: a title with the mod name and version and four tabs — General, Buttons, Actions and Debug. General selects the default Touch Bar bar (Custom buttons, Hotbar, Debug or Actions) shown in game, in the pause menu, on Options sub-screens and on other mods' screens; the Title screen, world select, Create World, Multiplayer and the main Options screen keep `Minecraft <version>` with three tab buttons, and choosing Custom buttons lets you bind your buttons in other mods' keybind dialogs. Bars switch on the Touch Bar without changing the saved default, and the cross on the custom, Actions and Debug bars returns to the menu bar on menu screens or to the hotbar elsewhere. A tab picked on menu screens resets when you leave the menu; in game, pause and other screens the default bar is shown until you pick another bar there. Buttons holds the editor: a button list on the left, name field, searchable scrollable icon picker (over 3,000 icons: Pixelarticons, HackerNoon Pixel Icon Library and Minecraft items; legacy built-in icons replaced by pack icons with aliases for old configs), colour field with palette and an HSV picker, auto-contrast text and icons on light bezels, Press/Toggle switch and an F13–F25 radio row; Add/Delete/Save/Done; new buttons are named `Button`; the gamepad icon to the left of the hotbar opens the buttons. The icon picker covers more than 3,000 icons: Pixelarticons (`pixel:gamepad`), HackerNoon Pixel Icon Library (`hn:tag`, `hn:instagram`) and Minecraft items rendered from the game's own models (`minecraft:name_tag`); search finds names, ids and localized item names. Actions and Debug toggle every built-in button (HUD, screenshot, coordinates, clear chat, render distance, advanced tooltips, auto-pause, game mode, reload chunks, hitboxes, chunk borders, copy data, resource packs, pause without menu, game mode switcher, debug options, texture dump, profiling, version info, profiling chart, FPS charts, network charts) with labels, descriptions and shortcuts (F1, F2 or F3+…), apply switches live and hide disabled ones; popovers with no enabled buttons disappear. The Touch Bar previews the buttons of the open tab.
- Hotbar on the Touch Bar: nine slots with larger Retina-resolution item icons (56 px, reading as large as the action icon size) rendered from the game's own item models and special renderers (3D block items, chests, beds, banners with patterns, shulker boxes, signs, decorated pots, mob heads, the default player head, copper golem statues, tridents, shield, conduit), animated textures use the first frame, selected slot highlighted across the whole button (blue button background), tap to switch. Banner patterns are captured from the banner model as well. A player head without a profile uses the default skin; a custom profile shows the default Steve/Alex skin until its skin is loaded, and the dynamic skin texture is not readable by the icon renderer yet. The in-game bar is a gamepad icon, nine 40pt slots, a sliders icon for quick actions and a bug icon for debug actions, so everything fits the Touch Bar. The custom bar hides labels or shrinks icons when names do not fit and closes with a native-style circular cross without a button background; custom buttons pick dark or white text and icon automatically from the bezel brightness.
- Ported to Minecraft 1.21.11.
- jTouchBar bundled into the mod jar; the separate library mod is no longer needed.
- Custom buttons fixed: the default example was invalid, icon and color were ignored, and the parser failed on extra commas. Icons and bezel colors work now, `keyId` is validated and auto-assigned.
- Full localization (English, Russian).
- F3 buttons show the vanilla action-bar message; hitbox and chunk-border buttons read the real state, Copy data copies the targeted block or entity as a command (with NBT when the player has gamemaster permission) and reports it in the action bar, and toggle buttons keep a white icon in both states; active toggles (visible HUD, hitboxes, chunk boundaries, chart toggles) get the same blue button background as the selected slot, inactive ones stay dark.
- Malformed config is logged and replaced by defaults instead of breaking startup.
- Icons: [Pixelarticons](https://github.com/halfmage/pixelarticons) by Halfmage, MIT, and [HackerNoon Pixel Icon Library](https://github.com/hackernoon/pixel-icon-library) by HackerNoon, CC BY 4.0 (license texts ship in the jar) for button, editor and popover icons; Minecraft item icons and hotbar icons are rendered from the game's own item models, and the circular close button is drawn in code.
- Source: https://github.com/Grawl/mactouchmc

## Credits

- ROOCKYdev — MACtouchMC.
- MaximumFX — MCTouchBar.
- Thizzer — jTouchBar (MIT).
- Grawl — 1.21.11 port, fixes, localization.

## License

MIT.
