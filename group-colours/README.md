# Track: Colour Tracks by Group

Gives the tracks inside a group (folder) the group's colour.

Right-click a group's track header, or tracks inside a group, and choose:

- **Colour Tracks Like Their Group**: each track takes the colour of the group it sits in. A group inside the group keeps its own colour and passes it on to its own tracks. On a track inside a group, it takes that group's colour.
- **Colour Everything Inside Like Group**: everything inside the group, groups inside included, takes the group's colour.
- **Colour All Tracks Like Their Group (Project)**: the first one for every group in the project.

Each is one undo step (Ctrl/Cmd+Z puts the old colours back). All three are also Bitwig actions without a key: give them a shortcut in **Settings > Shortcuts**, category **Arranger** (they work on the selected tracks of the arranger).

Tracks outside any group are left alone.

Prototype for Bitwig Studio 6.1.7 on macOS, loaded with Patchbay. Not affiliated with Bitwig GmbH.
