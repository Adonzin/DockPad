# DockPad

**Dock your Android handheld, pick up any controller, and play. No remapping.**

DockPad makes Bluetooth and USB controllers act exactly like your handheld's **built-in controls**. Every emulator you've already set up for the built-in controls just works with a PlayStation, Xbox, 8BitDo or Switch-style pad, with nothing to configure per app or per controller.

Built for and tested on the **Retroid Pocket 5** (Android 13). It works without root.

[**⬇ Download the latest DockPad.apk**](../../releases/latest)

---

## Why DockPad?

Docked play on a handheld usually means setting up every emulator again for an external controller, and doing it again for the next controller. DockPad skips all of that. Player 1's controller is sent straight into the built-in controls' own input device, so apps can't tell the difference. RetroArch, Dolphin, NetherSX2, PPSSPP, Azahar, Eden, Vita3K and others keep the settings they already have.

## Features

**Controllers**
- Any Bluetooth or USB gamepad becomes the built-in controls. Keyboards are left alone.
- **Multiplayer:** extra controllers become players 2–4 ("DockPad Controller 2", "3", "4"). Optionally, players join by pressing A.
- **Names:** give any controller its own name (e.g. "Red PS4"), shown in the app and the quick menu.
- **Per-controller fixes:** swap A/B and X/Y, auto-map by button labels (Nintendo-style pads), change or turn off any button, and reset to default.
- **Fine-tuning:** stick dead zone, stick response curve, trigger press point, swap sticks, invert Y, and left stick as D-pad.
- **Made for aiming:** sticks pass through without smoothing, with a round dead zone that doesn't add to the game's own, and DockPad's input threads run ahead of the game. Diagnostics shows how long DockPad holds each controller's input and how often the controller reports. New controllers are taken over the moment they connect, so games don't get their input twice. Players 2 and up get exactly the same buttons as the built-in controls: if Android gives their virtual controller a different button layout, DockPad re-codes the buttons to match.
- **Rapid fire** on any buttons, with an adjustable speed and a master on/off.
- **Rumble pass-through** to controllers that support it.
- **Battery levels**, with a low-battery warning.
- **Pair new controllers** without leaving your game.
- Detects the built-in controls on other handhelds automatically, or by asking you to press a built-in button.

**Shortcuts & macros**
- Any button or combo, held or pressed, can do:
  - Home, Back, or another button
  - a keyboard key
  - a **key combination** such as Ctrl + Alt + Delete, Alt + Tab or Alt + F4: pick a ready-made one, or make your own from Ctrl / Alt / Shift / Windows plus a key. The held keys always go down first and come up last, so the combination registers properly.
  - a system action: screenshot, clear recent apps, force close the game, previous app, brightness, media keys, sleep, open an app…
  - a recorded sequence of presses
- Adjustable hold time per shortcut, and **several hold times on one button** (e.g. tap Select for Select, hold 1 s for Back, hold 3 s for Home). Letting go runs the last one reached, and a small message shows which is ready.
- DualShock 4 / DualSense touchpad click as a button.
- **Handheld controls** (off by default, Settings → Controllers): shortcuts on the handheld itself, for when no controller is in hand. Its own buttons, the volume buttons, or a quick swipe in from a corner of the screen you pick can open the quick menu or do anything a shortcut can (keys, key combinations, actions, macros). **Open the quick menu from the handheld** sets it up: record a combo or hold on the handheld, or touch and hold the corner you want to swipe from. **Drawn gestures:** teach DockPad your own shapes (a spiral, a circle, a Z, a check mark…) drawn with two fingers together (or one, if you prefer). Draw it three times, name it, and choose what it does. Size and place on the screen don't matter; the shape and direction do. Manage them under **Your drawn gestures** (choose what it does, rename, draw again, delete). DockPad only watches: the handheld's presses still reach the game too, so pick combos or holds the game doesn't need. Presses from external controllers (which DockPad writes into the built-in controls) never count as the handheld's own. The power button is never used.
- **Extra buttons** (back buttons, paddles, capture, C/Z…): every controller's page has an **Extra buttons** section. Press **Add an extra button**, press it on the controller, and it becomes Extra 1, Extra 2… (rename it, e.g. "Left paddle"). Then choose what it does: act as any button, a key or key combination, an action or a macro. Its name shows up in shortcuts too. A button with no match on the built-in controls is no longer dropped without a word: the first time you press one, DockPad says so and points you here. To see exactly what a controller sends, use **Settings → Diagnostics → Check buttons**: it records 10 seconds of everything every device reports, including the controller's raw data, so buttons Android ignores show up too. Diagnostics list each controller's unmatched buttons, and any other input devices, since some controllers send extra buttons through a second device.

**Quick menu overlay**
- Opens over any game with a button combo, and is fully navigable with a controller.
- Has Home, Back, Cursor mode, an on-screen keyboard, rapid fire, face-button swaps, screenshot, force close, your own commands (including key combinations and macros, e.g. a "Ctrl + Alt + Delete" item), live controllers list (with battery and disconnect), and pairing. Disconnect your last controller and the menu closes by itself, since you're back to handheld play (can be turned off).
- You choose which items it shows.
- **Organise it your way** in its own Quick menu tab: show or hide items, put them in order, move any item or command to another section, rename sections and items (e.g. "Tools" → "Utilities"), give them icons from a built-in library or your own images, and make your own sections.
- Volume, brightness and media commands keep the menu open, so you can press them again and again.
- Covers the whole screen, hiding the status and navigation bars while it's open.
- **Its own look:**
  - palettes (Midnight, Ocean, Sunset, Neon, Retro terminal, Candy and more), or your own colours, including linear, radial and sweep gradients
  - panel transparency, and a backdrop over the game (any colour, any strength)
  - corner roundness, borders and a glowing edge, with their own colour and opacity
  - text size and font, including your own imported `.ttf` / `.otf` fonts
  - highlight style (filled, outline, glow, grow or underline)
  - an optional clock and handheld battery in the header
- **Pictures and video:**
  - a background picture, animated GIF or looping video, either behind the whole menu or inside its panel, with fill/fit, blur and darken
  - your own images as icons
  - **decorations:** PNGs and GIFs placed anywhere (corners, edges, centre), sized, moved, rotated, mirrored or upside down, behind or in front of the menu, repeated along an edge, and moving (float, sway, spin, pulse, blink, or drift across the screen)
- **Themes:**
  - built-in themes (Default, Glass, Retro terminal, Neon ring, Console, Sunset dock)
  - save your own look as a theme and switch between them, including from the quick menu; update a saved theme with your current look, or delete it
  - share a theme as one `.dockpadtheme` file, with its pictures, sounds and font packed in
  - picture buttons with a separate highlighted picture, per-item icons and buttons, and a pointer that follows the highlight (set up in the PC editor)
  - **Get themes:** browse the theme catalog with previews and install with one press; [how to make and share themes](docs/THEMES.md)
  - **PC theme editor:** design themes on a computer with a live preview of the handheld's screen, then import the file into DockPad ([details below](#pc-theme-editor))
- **Animation and sound:**
  - opening and closing animations (fade, slide, pop, zoom, spin) at three speeds
  - items appearing one after another
  - highlight motions (bump, hop, wiggle, shake, jelly, flip, spin, flash, or the ongoing pulse, float and sway), with an animation-strength slider
  - section changes (opening a section and going back, tabs, XMB columns, radial rings) that fade, slide or zoom, with a smoothness slider from instant to very smooth
  - sound packs (Soft, Retro, Glass, Clicky) or your own sounds for open, close, move, select and back
  - background music while the menu is open
  - an optional little buzz of the handheld
- **Twelve styles:**
  - list
  - compact list
  - grid
  - **carousel** (big cards sliding past the middle)
  - **XMB** (console-style cross bar: sections across, items down)
  - **dock** (icons that magnify as you pass)
  - **wheel** (a vertical drum)
  - **tabs** (one per section, L1/R1)
  - **rail** (a thin icon column with a name bubble)
  - **radial** (a segmented wheel: pick a section, then its items around the ring, with the name in the centre; point the stick or D-pad at a slice, B goes back; centred, on a side or in a corner)
  - grid, carousel, dock, rail and edge arc show the **sections first** (A opens one, B goes back), so the screen isn't flooded with every item; can be turned off
  - changing section (XMB, tabs, radial, sections first) can land on the item you were last on there, or always on its first item
  - **edge arc** (a half-ring along the side, around your thumb)
  - **freeform** (put every item anywhere, at any size)
- Small tiles show the item's name over a faded icon, so they stay readable.
- Side panels go left, right, centre or full screen, at any width. Strips (carousel, dock) go at the top, middle or bottom, and rings, cards and icons are sized as a share of the screen.
- **Arrange it from the menu itself:** press Y to move items, or in Freeform to move and resize them with the stick, D-pad or touch.

**Cursor mode**
- Turns controllers into a mouse and keyboard, for Moonlight, remote desktop, or apps without controller support.

**DockPad keyboard**
- An on-screen keyboard you type on with a controller.
- Letters, symbols and F-key pages, with sticky Ctrl/Alt/Shift.

**Comfort**
- Starts by itself after a restart and survives sleep.
- Can switch Wireless debugging off again once it has started.
- Quick Settings tiles for DockPad and Cursor mode.
- The whole app can be used with a controller. Its tabs (Home, Controllers, Shortcuts, Quick menu, Settings) switch with L1/R1, lists wrap around, and L2/R2 jump to the top or bottom.
- Updates itself from inside the app. With DockPad on, the update installs silently and DockPad reopens. If DockPad is off, it tries to turn itself on first. If that fails, the update goes through Android's installer, which asks you to confirm (the first time, Android also asks you to allow DockPad to install apps).
- **Backup & sharing:** save your whole setup (shortcuts, quick menu, controller layouts, settings) to one file, restore it later, or share it with friends.
- Built-in diagnostics, button checker and rumble test.

## PC theme editor

A theme editor that runs in any desktop browser.

**▶ [Open the theme editor](https://adonzin.github.io/DockPad/tools/theme-editor.html)**

It needs no install, and nothing you add is uploaded anywhere: it all stays in your browser. To use it offline, download [`tools/theme-editor.html`](tools/theme-editor.html) (the **Download raw file** button) and open the file.

- A live preview of the Retroid Pocket 5's screen with all twelve styles. Move around it with the arrow keys, and put your own game screenshot behind it.
- Every setting from the handheld: layout, palettes, gradients, colours with see-through, borders, highlight, fonts, header.
- Drag and drop pictures, GIFs, videos, sounds and `.ttf`/`.otf` fonts. Move, rotate and resize decorations right on the preview, and give them movement (float, sway, spin, pulse, blink, or drift across the screen). Arrange Freeform items by dragging.
- **Picture buttons:** use your own pictures as the items' buttons, with a different picture for the highlighted one, sharp edges on any size (nine-slice), per-item buttons and icons, hidden names, and a pointer picture (like a hand or arrow) that follows the highlight.
- Preview the opening and closing animations, highlight motions, sound packs, your own sounds and music.
- Start from the built-in themes, open any `.dockpadtheme` file, undo and redo, edit the raw `theme.json`, and checks for missing or oversized files.
- **Share to the catalog** straight from the editor: it makes the preview picture and sends the theme in (a GitHub pull request) without going through the handheld.
- Your work is kept in the browser between visits.

To use a theme you made: press **Save theme file**, copy the `.dockpadtheme` file to the handheld, then in DockPad go to **Quick menu → Theme → Import a theme file**. (If the file ends in `.dockpadtheme.zip`, DockPad imports it just the same.)

## Install

1. On your handheld, download **DockPad.apk** from [the latest release](../../releases/latest) and install it.
2. Open DockPad and choose **Set up automatically** (new, still being tested): DockPad goes through Android's settings for you (Developer options, Wireless debugging, allowing the network, reading the pairing code and pairing) and starts. Android needs you to switch on **DockPad automatic setup** in Accessibility once (for apps not from the Play Store, first: App info → ⋮ → Allow restricted settings). It's only used for setup, only inside Settings, and switches itself off when done. If your handheld has a screen lock, Android asks for your PIN once. If any step doesn't work on your handheld, DockPad hands over to the guide at that step.

   Or go step by step: a short guide walks you through setup (with the touch screen or a controller). Each step ticks itself when it's done and moves on by itself:
   1. Turn on Developer options.
   2. Connect to Wi-Fi.
   3. Pair and turn on: tap **Pair**, and DockPad's pairing screen opens with Wireless debugging next to it (DockPad opens the Wireless debugging page directly where Android allows it). Turn Wireless debugging on; if Android asks "Allow wireless debugging on this network?", tick **Always allow on this network**. Tap **Pair device with pairing code** (not the QR code one), and type the code into DockPad. It connects and turns on by itself.

   You only pair once. No PC and no other apps needed.
   4. Connect a controller.
   5. Choose your quick-menu button and try it.
3. From then on it starts by itself. To update later, go to **Settings → Updates**. The guide can be opened again from **Settings → First-run guide**, and until setup is done the Home tab has a **Continue** button that opens it at the next step.

**Keeping it connected:**
- **Pairing doesn't expire.** Android forgets a pairing that isn't used for 7 days. DockPad turns on Android's "Disable adb authorization timeout" so its pairing stays (**Settings → Keep DockPad's pairing from expiring**, on by default; turning it off restores Android's 7 days).
- **No Wi-Fi when the handheld starts** (for example docked on Ethernet with Wi-Fi off)? A notification turns Wi-Fi on or picks a network in one tap, and DockPad starts the moment Wi-Fi connects. Any network works, even a phone hotspot without internet; Ethernet stays in use. Leaving Wi-Fi switched on next to Ethernet means nothing to tap at all.
- **Turning on is quick and hands-off.** Turn on shows each step on the Home card, waits less than before, and if Wireless debugging isn't reachable right away, DockPad restarts it and tries once more by itself before asking you anything.
- **Quiet while asleep.** Background checks don't restart DockPad while the screen is off (unless **Stay ready while docked** needs it on), and a service that's just slow to answer is never mistaken for a stopped one, so the handheld doesn't play Android's "Wireless debugging connected" sound in its sleep. Diagnostics list recent starts, what started each and whether the screen was off.
- **Turns on when a controller connects.** If DockPad is off (say, after a restart without Wi-Fi), connecting a Bluetooth controller turns it on (**Settings → Turn on when a controller connects**, on by default; not after you turned DockPad off yourself).
- **Off?** The Home tab says why the last try failed, and **Turn on** opens the connection screen with the fix.

### Connection screen

Pairing and connecting both happen on one screen inside DockPad. It shows live checks (Developer options, Wi-Fi, Wireless debugging, pairing, service) and what it's doing right now. You type the pairing code there, with Wireless debugging opened next to DockPad. If your device won't split the screen, the code can still go into DockPad's notification. The notification also has an **Open Wireless debugging** button, so you can get to that setting without digging through Developer options.

If DockPad can't turn on, the screen says exactly why and offers the fix for that case:

| What went wrong | What DockPad offers |
|---|---|
| Developer options are off | Open About, then tries again by itself once they're on |
| No Wi-Fi | Open Wi-Fi settings, then tries again by itself once Wi-Fi connects |
| Wireless debugging is off (before the first pairing) | Open Wireless debugging, then tries again by itself once it's on |
| Android hasn't allowed this Wi-Fi network | Try again (tick "Always allow on this network"), or open Wireless debugging |
| Wireless debugging couldn't be reached | Try again, restart Wireless debugging and try again, or pair again |
| The pairing isn't accepted any more | Pair again |
| The service didn't start | Try again, or pair again |

**Settings → Diagnostics** shows how much processor time DockPad's service uses (and warns if more than one copy is running; only one is ever allowed now), and the last start attempt: when it happened, the network state, and each step it reached. Send it along when starting keeps failing.

While DockPad is being set up or isn't on, it shows up in recent apps, so you can switch to Settings and back during pairing. Once it's on, it hides from recent apps again.

A start that fails from a quick-settings tile or after a restart opens this screen too (tap the notification). When Wireless debugging is the problem, that notification has an **Open Wireless debugging** button as well.

### Ethernet

Android only runs Wireless debugging over Wi-Fi. So DockPad needs Wi-Fi joined to a network **while it starts**: any network works, even a phone hotspot with no internet. Once DockPad is on, Ethernet alone is fine: unplugging Wi-Fi doesn't stop it. Updates restart it without Wi-Fi too. Only a restart of the handheld needs Wi-Fi again. Keeping Wi-Fi switched on next to Ethernet works as well.

## Docked play (optional)

**Settings → Starting up → Stay ready while docked** (off by default). While the handheld is on a charger (a dock or a desk charger), DockPad keeps it out of deep sleep, so DockPad and your controllers are ready the moment you wake it, even after a night asleep. Off the charger, sleep goes back to normal straight away. It uses a little more power while charging, which is why it's off unless you turn it on. **Diagnostics** shows a log of each night (screen, charger, Wi-Fi, controllers), to see what happened if something wasn't ready.

**Settings → Starting up → Handheld screen off again after waking** (off by default, Retroid handhelds). Retroid turns the handheld's screen off when you dock it, but not when it wakes up on the TV. With this on, DockPad presses Retroid's own "turn off the handheld screen" switch (Settings → Connect TV) again after waking, or when the TV comes on, and the firmware turns the screen off. DockPad never switches a screen itself, and leaves Retroid's switch as you set it.

## Good to know

- **Player 1** goes into the built-in controls, so there's nothing to set up. **Players 2–4** appear as "DockPad Controller 2–4". Set those up once in each emulator's multiplayer settings.
- Some controller buttons and features never reach Android on Retroid devices. For example, the 8BitDo SF30 Pro's Home and Star buttons, its battery level and its rumble are not passed along. Use shortcuts for missing buttons. **Controllers → Test controllers** shows what each controller sends.
- Games rumble player 1 through the handheld's own motor. DockPad copies that to your controller, so the handheld may buzz too unless you turn device vibration off in the emulator.
- On Retroid devices, the **first Bluetooth controller** you connect is replaced by the system's own copy, which has no rumble. Controllers connected after it keep their rumble. The Controllers tab's **Rumble test** shows which of your controllers can rumble.
- Stopping DockPad or restarting the device releases every controller.

## How it works

DockPad uses Android's own developer tools (Wireless debugging), the same access a PC gets over ADB, to start a small background service with "shell" privileges. That service:

- **Takes over each external controller** by holding exclusive access to its `/dev/input/eventN` device, so apps stop seeing it directly.
- **Translates** any layout to a normalized state: Linux standard, PlayStation, Xbox, Nintendo, or Retroid's own. It fills in missing analog or digital triggers and D-pad/hat forms. The translation code is in `core/` and is pure Java, unit-testable off-device.
- **Writes player 1** straight into the built-in controls' own input device, in the exact form the built-in controls use. Apps see real built-in input, not "Virtual" injected events (Android 13 relabels those).
- **Creates players 2–4** as virtual controllers with Android's `uinput` tool. The virtual controllers accept rumble, which is passed on to the real controller.
- **Handles everything else:** shortcuts, macros, rapid fire, Cursor mode, the keyboard, battery, pairing and Bluetooth disconnect.

| Folder | What's in it |
|---|---|
| `app/src/main/java/.../core` | Device parsing, controller mapping, shortcuts, layouts, fine-tuning (no Android dependency) |
| `app/src/main/java/.../service` | The background service: input bridge, virtual devices, actions, Bluetooth, rumble, updates |
| `app/src/main/java/.../adb` | Built-in Wireless debugging pairing and service start-up |
| `app/src/main/java/...` | App screens, quick menu, keyboard overlay, tiles, dialogs |

## Building

Every push to `main` is built by GitHub Actions and published as its own release (`build-N`), with the changes since the previous build listed. Older releases stay available on the [Releases page](../../releases). To build locally with JDK 17 and the Android SDK, run:

```
gradle :app:assembleRelease
```

The APK is in `app/build/outputs/apk/release/`.
