# Bitwig Mods

Mods for Bitwig Studio, loaded with [Patchbay](https://github.com/shaboogen-dev/Patchbay). Not affiliated with Bitwig GmbH.

| Mod | Download |
|---|---|
| Piano Roll: Note Generator | `note-generator-0.7.0-dev.1.zip` |
| Track: Colour Tracks by Group | `group-colours-0.1.0-dev.1.zip` |
| Interface: Scroll Actions Mac | `scroll-actions-mac-0.1.0-dev.1.zip` |

Get the ZIPs from [Releases](../../releases) and add them in Patchbay with **Mods → Add Mod…**, or add this repository as a mod source in Patchbay Launcher.

- [Piano Roll: Note Generator](note-generator/README.md): generates chords or a melody in the project's key, laid out in a form such as A A A B, over a time selection or the whole clip, with the options in a dialog. Prototype, for Bitwig Studio 6.1.7 on macOS.
- [Track: Colour Tracks by Group](group-colours/README.md): gives the tracks inside a group (folder) the group's colour, from the track header's right-click menu, one undo step. Prototype, for Bitwig Studio 6.1.7 on macOS.
- [Interface: Scroll Actions Mac](scroll-actions-mac/README.md): a macOS version of eynsai's [Scroll Actions](https://github.com/eynsai/bitwig-mods/tree/main/scroll-actions) (MIT) with the Cmd key added: choose what the mouse wheel does with each combination of Shift, Ctrl, Alt and Cmd. For Bitwig Studio 6.1.7 on macOS.

## Devices

Native Bitwig devices, loaded with Patchbay's Framework: Nitro Devices.

| Device | Type | What it does | Download |
|---|---|---|---|
| [Hybrid Reverb](devices/hybrid-reverb) | Audio FX | Two reverb engines, Space (Hall, Room, Chamber, Plate, Spring, Cathedral, Ambience) and Algorithm (Dark Hall, Quartz, Shimmer, Tides, Prism), chained or in parallel, with wet EQ and Freeze, in the look of a 1970s studio unit with VU meters. Early version | [Hybrid Reverb.bwdevice](devices/hybrid-reverb/Hybrid%20Reverb.bwdevice) |
| [Spectral Resonator](devices/spectral-resonator) | Audio FX | Spectral resonator: the input rings 32 tuned partials per channel (Hz, note or chord), with Stretch, Shift, damping, Chorus/Wander/Grain modulation, Unison and Hold. Work in progress: not yet tried in Bitwig | [Spectral Resonator.bwdevice](devices/spectral-resonator/Spectral%20Resonator.bwdevice) |
