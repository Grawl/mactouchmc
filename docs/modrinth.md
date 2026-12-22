# MACtouchMC for Minecraft 1.21.11

**Unofficial update of [MACtouchMC](https://modrinth.com/mod/mactouchmc) by ROOCKYdev**, based on [MCTouchBar](https://github.com/MaximumFX/MCTouchBar) by MaximumFX, ported to Minecraft 1.21.11. The original repository is gone, so the source was reconstructed from the published 1.0.0-beta jar and updated to the new API. MIT license, original credits kept.

A context-aware Touch Bar for Minecraft on macOS: the bar changes with the screen you are in, with buttons for common actions, F3 debug tools and your own key-bound buttons.

## What is on the bar

- Main menu and most screens: `Minecraft <version>`.
- In game: nine hotbar slots with item icons (tap a slot to switch, the selected slot is highlighted), a gamepad icon button that opens your custom buttons, a `•••` popover with HUD toggle and `Screenshot`, and a `Debug` button (reload chunks, hitboxes, chunk boundaries, copy data, cycle gamemode, reload resources, pause without the pause menu).
- Gamepad icon: your custom buttons, opened by a tap.

## Custom buttons

A custom button presses a virtual key (`F13`–`F25`), so you bind a Minecraft action to it in Controls.

Open **Mod Menu → MACtouchMC → Buttons** and use the form:

- **Button list** on the left — click a name to select it; **Add** creates a button (up to 13), **Delete** removes the selected one; the selected row is highlighted.
- **Name** — the label on the Touch Bar and the key name shown in Controls.
- **Icon** — a searchable grid with vertical scrolling over the built-in icons and the bundled [Pixelarticons](https://github.com/halfmage/pixelarticons) pack (1035 crisp 24 px pixel icons, MIT).
- **Color** — hex field plus a 16-colour palette with a swatch preview.
- **Type** — `Press` or `Toggle`; active toggles use the blue button background.
- **Key** — a radio row of `F13`–`F25` (keyId 0–12); the selected key is highlighted. The first free key is suggested for a new button; duplicates are reassigned on save.
- **Save** writes the config and stays; **Done** saves and closes; `Esc` closes without saving.

The raw file format is still supported: one button per line, `Name,Icon,Color,Type[,keyId]`:

| Field | Meaning |
| --- | --- |
| `Name` | label on the Touch Bar and the key name in Controls |
| `Icon` | a built-in name (`GAME_SWAP_HANDS`, `TOGGLE_HUD`, `SCREENSHOT`, `DEBUG_SCREEN`, `F3_*`, `DISABLE_SHADERS`, `CYCLE_CAMERA`, `STREAM_ON_OF`, `PAUSE_STREAM`, `TOGGLE_FULLSCREEN`, `CUSTOM_BUTTONS`) or `pixel:<name>` from Pixelarticons (e.g. `pixel:gamepad`) |
| `Color` | hex RGB, e.g. `FF0000`, sets the button bezel color |
| `Type` | `PRESS` or `TOGGLE` |
| `keyId` | optional 0–12, **not** the F-key number; the button presses `F13 + keyId` (`0 → F13` … `12 → F25`; F12 is never used); when omitted the first free number is assigned |

Binding:

1. Options → Controls → Key Binds: click the action you want, then tap the custom button on the Touch Bar while the Controls screen is open. The bar switches to your custom buttons there (`Back` and your buttons instead of the menu title), so the tap binds the action to `F13 + keyId`; the list shows the button's name instead of the key. Do not press F12 on the keyboard: `keyId 12` sends F25, so the Touch Bar button will not trigger a binding made with F12.
2. In game tap the gamepad icon, then the button.

Up to 13 custom buttons (virtual keys F13–F25). Icons in the picker: [Pixelarticons](https://github.com/halfmage/pixelarticons) by Halfmage, MIT.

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

- Button editor: a button list on the left, name field, searchable scrollable icon picker (built-in icons plus 1035 crisp Pixelarticons), colour field with palette, Press/Toggle switch and an F13–F25 radio row; Add/Delete/Save/Done; the gamepad icon in the in-game bar opens the buttons, no manual config editing needed.
- Hotbar on the Touch Bar: nine slots with Retina-resolution icons rendered from the game's own item models and special renderers (3D block items, chests, beds, banners with patterns, shulker boxes, signs, decorated pots, mob heads, the default player head, copper golem statues, tridents, shield, conduit), animated textures use the first frame, selected slot highlighted across the whole button (blue button background), tap to switch. Banner patterns are captured from the banner model as well. A player head without a profile uses the default skin; a custom profile shows the default Steve/Alex skin until its skin is loaded, and the dynamic skin texture is not readable by the icon renderer yet. The in-game bar is nine 40pt slots plus a gamepad icon button, a `•••` popover with HUD and Screenshot and a separate Debug button, so everything fits the Touch Bar; text buttons use white titles.
- Ported to Minecraft 1.21.11.
- jTouchBar bundled into the mod jar; the separate library mod is no longer needed.
- Custom buttons fixed: the default example was invalid, icon and color were ignored, and the parser failed on extra commas. Icons and bezel colors work now, `keyId` is validated and auto-assigned.
- Full localization (English, Russian).
- F3 buttons show the vanilla action-bar message; hitbox and chunk-border buttons read the real state, Copy data copies the targeted block or entity as a command (with NBT when the player has gamemaster permission) and reports it in the action bar, and toggle buttons keep a white icon in both states; active toggles (hidden HUD, hitboxes, chunk boundaries) get the same blue button background as the selected slot, inactive ones stay dark.
- Malformed config is logged and replaced by defaults instead of breaking startup.
- Icons in the picker: [Pixelarticons](https://github.com/halfmage/pixelarticons) by Halfmage, MIT.
- Source: https://github.com/Grawl/mactouchmc

## Credits

- ROOCKYdev — MACtouchMC.
- MaximumFX — MCTouchBar.
- Thizzer — jTouchBar (MIT).
- Grawl — 1.21.11 port, fixes, localization.

## License

MIT.
