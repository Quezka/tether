# Changelog

All notable changes to Tether. Versions follow [Semantic Versioning](https://semver.org).

## [0.7.0] - 2026-12-14

- **A fresh look for every screen.** Bigger text and bigger buttons and click targets, easier to read and to hit.
- Empty lists and pages now say what goes there and how to add the first item, instead of showing a blank space.
- Dialog buttons always stay visible, even when the dialog is taller than the window.
- Every screen fits small laptop screens (1366x768) and narrow windows.
- Fields and buttons match the other Quezka apps, and the connection status is clearer.

## [0.6.1] - 2026-12-09

- **One look everywhere:** buttons, dropdowns, list rows and toolbar buttons now look and respond the same in every suite app: a soft highlight under the pointer, a press effect, and a clear ring around whatever has the keyboard focus. Dropdowns open the suite's own menu instead of the plain one.

## [0.6.0] - 2026-11-30

- **Tether on Windows.** The computer app now runs on Windows 10 and 11 too: tray icon, notifications, clipboard, sending files, start with the computer. Quay offers it. Bluetooth stays Linux-only (Wi-Fi and the relay work on both).

## [0.5.1] - 2026-11-30

- **Start-up screen:** the app's icon and name in its own colour for a moment while it opens, like the other suite apps.

## [0.5.0] - 2026-11-30

- **Find my phone:** Phone › Find my phone rings it loudly for a minute, even on silent (stop it from either side).
- **Now playing:** what the phone is playing shows under Phone, with previous / play-pause / next.
- **Send a link:** under Files, type or paste a link (or leave the box empty to send the one on your clipboard); the phone shows it as a notification that opens it.
- **New conversations:** type a number above the conversation list to text someone new.
- **Low battery:** the computer tells you when the phone drops to 15% unplugged.
- The sidebar and the conversation list can be widened by dragging their edge.

## [0.4.0] - 2026-11-19

- **Bluetooth:** with no Wi-Fi around, the phone reaches a computer it's Bluetooth-paired with directly. Turn on "Also connect over Bluetooth" on both (Linux computers).
- **Fixed:** after leaving the Wi-Fi the phone kept trying the old address and never switched to the relay.
- Test builds of the phone app install beside the regular one.

## [0.3.0] - 2026-11-16

- **One phone, several computers:** pair the phone with as many computers as you like; each keeps its own link.
- **Away from Wi-Fi:** a small relay (`tether-relay`, on a server you own) joins phone and computer over the internet when they aren't on the same Wi-Fi. Messages stay encrypted end to end; the relay only passes bytes along.
- **Tray icon** on the computer: click to show Tether, menu to quit, and the link status as its tooltip.
- **Phone updates itself:** Check for updates downloads the newest Tether and installs it.
- **Fixed:** the phone's screen didn't refresh after pairing.

## [0.2.0] - 2026-11-15

- **A real desktop app:** the phone and its sections in a sidebar; Messages shows your conversations beside the open one, with bubbles, and Enter sends. A narrow window goes back to tabs.
- **Works by itself in the background:** closing the window keeps Tether connected (notifications keep coming); it starts with the computer, without a window; opening Tether again just shows the window. "Quit Tether" in the sidebar ends it.
- Drop files anywhere on the window to send them to the phone; Ctrl+1…4 switch sections.
- **Phone:** asks once to run without a battery limit, so the link comes back on its own (on Xiaomi phones also turn on Autostart).
- **New icon**, drawn like every other Quezka app.

## [0.1.0] - 2026-11-14

- First version: your Android phone on your computer, over the home network, end-to-end encrypted.
- **Notifications** from the phone show on the computer; reply from there when the app allows it, or dismiss them.
- **Text messages:** read your latest conversations and send new messages from the computer; new messages pop up.
- **Calls:** see who's calling and answer or reject from the computer (the talking stays on the phone).
- **Files** both ways (share with Tether on the phone; *Send a file* on the computer) and the **clipboard** both ways.
- Pair once with an 8-character code shown on the computer; after that they find each other by themselves.
