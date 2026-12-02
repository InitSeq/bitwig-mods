# Interface: Scroll Actions Mac

A macOS version of [Scroll Actions](https://github.com/eynsai/bitwig-mods/tree/main/scroll-actions) by eynsai (MIT License, see `LICENSE`), with the **Cmd key (⌘)** added. Built for Bitwig Studio 6.1.7 on macOS. It has its own ID (`scroll-actions-mac`) and its own settings, so turn off the original Scroll Actions while using this one.

## Overview

This mod lets you choose what the wheel/trackpad do with various key combinations, as well as set custom speed/scaling.
Supports horizontal and high-resolution wheels, as well as trackpad pinching.

## Settings

Eight different actions are available:
- Panning or zooming...
- Along the horizontal or vertical axis...
- At normal or fast speed.

Scrolling, using a wheel or trackpad, can be mapped to any of these actions.
You can map any combination of Ctrl, Alt, Shift and Cmd to a different action.

With Cmd there are 16 rows per input. Each Cmd row starts out as the same row without Cmd, as in Bitwig. The settings are in **Settings > Mods > Scroll Actions Mac**.

### Info for trackpad users

The settings control the behavior of two-finger-scrolling **up and down** on the trackpad.
Two-finger-scrolling **left and right** will automatically flip the choice of horizontal/vertical axis.
Pinching can also be remapped just like scrolling.
(Unfortunately, Bitwig cannot tell the difference between different pinch directions.)

### Info for fancy mousewheel users

The settings control the behavior of vertical wheel input.
Horizontal wheel input will automatically flip the choice of horizontal/vertical axis.

### Speed Settings

| Setting | Description |
|---|---|
| Pan speed | How fast to pan. |
| Zoom speed | How fast to zoom. |
| Fast multiplier | Speed multiplier for "fast" actions. |
| Pinch multiplier | Speed multiplier for trackpad pinch. |

## Requirements

Bitwig Studio 6.0 or newer.
The settings need Framework: Settings, which Patchbay ticks along with this mod.
Please note that this mod has not been tested extensively on trackpads; feedback is welcome.
