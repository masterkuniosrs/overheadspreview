# Overheads Preview

A [RuneLite](https://runelite.net/) plugin that previews the overhead protection
prayer you're **hovering** (Protect from Melee, Missiles, or Magic) as a
semi-transparent icon next to your player, so you can keep your eyes on
switch-intensive encounters instead of glancing down at the prayer tab.

![Overheads Preview demo](overheads-demo.webp)

## Features

- Shows a live preview of whichever overhead prayer is currently under your
  cursor, before you click it.
- Preview is anchored above your player and stays stable relative to your
  active overhead icon as the camera moves.
- Nothing is drawn until you're actually hovering a prayer switch, so it
  stays out of the way the rest of the time.
- Fully configurable position, size, and opacity so it fits however you like
  to lay out your interface.

## Configuration

![Overheads Preview configuration panel](overheads-config-menu.png)

| Setting | Description |
|---|---|
| **Preview opacity** | How transparent the preview icon is, from barely visible to fully solid. |
| **Show when no prayer active** | Shows the preview in its offset position even when you have no overhead prayer currently active. |
| **Side gap** | Pixels of clearance between your active overhead icon and the preview next to it. |
| **Adjacent direction** | Which side of your active overhead icon the preview appears on. |
| **Preview scale** | Size of the preview relative to the native overhead icon. |
| **Scaling type** | How the preview is resampled when scaled down below 100%. |

## Feedback

Found a bug, or have an idea for how this plugin could work better? Please
open a pull request against this repo; feedback and contributions are
welcome.
