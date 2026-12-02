package com.initseq.scrollactionsmac;

// What one key combination does with one input, in the order the Settings dropdowns list them; names are stored
enum ScrollAction {
    NOTHING("Nothing", false, false, false),
    SCROLL_VERTICAL("Pan vertically", false, false, false),
    SCROLL_VERTICAL_FAST("Pan vertically, fast", false, false, true),
    SCROLL_HORIZONTAL("Pan horizontally", false, true, false),
    SCROLL_HORIZONTAL_FAST("Pan horizontally, fast", false, true, true),
    ZOOM_VERTICAL("Zoom vertically", true, false, false),
    ZOOM_VERTICAL_FAST("Zoom vertically, fast", true, false, true),
    ZOOM_HORIZONTAL("Zoom horizontally", true, true, false),
    ZOOM_HORIZONTAL_FAST("Zoom horizontally, fast", true, true, true);

    // A pinch only zooms, so its dropdowns offer nothing else
    static final ScrollAction[] PINCH_CHOICES =
            {NOTHING, ZOOM_VERTICAL, ZOOM_VERTICAL_FAST, ZOOM_HORIZONTAL, ZOOM_HORIZONTAL_FAST};

    final String label;
    final boolean zoom;
    final boolean horizontal;
    final boolean fast;

    ScrollAction(String label, boolean zoom, boolean horizontal, boolean fast) {
        this.label = label;
        this.zoom = zoom;
        this.horizontal = horizontal;
        this.fast = fast;
    }

    // Bitwig's vertical wheel rules: Ctrl zooms, Alt turns the axis, Shift scrolls (but never zooms) faster
    static ScrollAction bitwigWheelDefault(boolean shift, boolean control, boolean alt) {
        return find(control, alt, shift && !control);
    }

    // The same action along the other axis, which sideways input takes
    ScrollAction turned() {
        return this == NOTHING ? NOTHING : find(zoom, !horizontal, fast);
    }

    private static ScrollAction find(boolean zoom, boolean horizontal, boolean fast) {
        for (ScrollAction action : values())
            if (action != NOTHING && action.zoom == zoom && action.horizontal == horizontal && action.fast == fast)
                return action;
        throw new IllegalStateException("no scroll action is that combination");
    }

    // Bitwig's pinch rule: Alt zooms vertically, anything else horizontally
    static ScrollAction bitwigPinchDefault(boolean alt) {
        return alt ? ZOOM_VERTICAL : ZOOM_HORIZONTAL;
    }
}
