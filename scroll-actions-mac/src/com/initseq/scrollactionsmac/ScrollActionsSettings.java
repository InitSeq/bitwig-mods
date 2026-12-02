package com.initseq.scrollactionsmac;

import bml.api.Bml;
import bml.api.Settings;

import java.util.List;

// The user's scroll settings: stored in Patchbay's settings for this mod, cached for the hooks
final class ScrollActionsSettings {

    // Key combinations index the table as Shift 1 + Ctrl 2 + Alt 4 + Cmd 8; this is the order Settings shows them in:
    // without Cmd first, as before, then the same rows with Cmd (macOS's Command key, Super elsewhere)
    static final int[] DISPLAY_ORDER = {0, 1, 2, 4, 3, 5, 6, 7, 8, 9, 10, 12, 11, 13, 14, 15};
    static final int COMBINATIONS = 16;
    static final int SHIFT = 1;
    static final int CONTROL = 2;
    static final int ALT = 4;
    static final int CMD = 8;

    // Base speeds multiply Bitwig's unmodified steps, and the multipliers stack on them; fast borrows Shift's trackpad ratio
    static final double DEFAULT_SPEED = 1.0;
    static final double DEFAULT_FAST_MULTIPLIER = 5.0;
    static final double MIN_SPEED = 0.1;
    static final double MAX_SPEED = 20.0;

    // The inputs the table maps; the wheel's rows are for vertical input, with sideways input turned to the other axis
    enum Input {
        WHEEL("vertical"),
        PINCH("pinch");

        final String keyPrefix;

        Input(String keyPrefix) {
            this.keyPrefix = keyPrefix;
        }
    }

    private static final Settings STORE = Bml.mod("scroll-actions-mac").settings();
    private static volatile ScrollAction[] actions = loadActions();
    private static volatile double scrollSpeed = loadSpeed("scroll_speed", DEFAULT_SPEED);
    private static volatile double zoomSpeed = loadSpeed("zoom_speed", DEFAULT_SPEED);
    private static volatile double fastMultiplier = loadSpeed("fast_multiplier", DEFAULT_FAST_MULTIPLIER);
    private static volatile double pinchMultiplier = loadSpeed("pinch_multiplier", DEFAULT_SPEED);

    // One table entry per input and combination, stored by name so the dropdowns' order can change
    private static ScrollAction[] loadActions() {
        ScrollAction[] loaded = new ScrollAction[Input.values().length * COMBINATIONS];
        for (Input input : Input.values())
            for (int combination = 0; combination < COMBINATIONS; combination++) {
                ScrollAction fallback = bitwigDefault(input, combination);
                String stored = STORE.get(key(input, combination), fallback.name());
                loaded[index(input, combination)] = parse(input, stored, fallback);
            }
        return loaded;
    }

    // A stored name that is no action, or one this input cannot take, falls back to Bitwig's
    private static ScrollAction parse(Input input, String stored, ScrollAction fallback) {
        try {
            ScrollAction action = ScrollAction.valueOf(stored);
            boolean allowed = input != Input.PINCH || List.of(ScrollAction.PINCH_CHOICES).contains(action);
            return allowed ? action : fallback;
        } catch (IllegalArgumentException unknown) {
            return fallback;
        }
    }

    private static ScrollAction bitwigDefault(Input input, int combination) {
        boolean alt = (combination & ALT) != 0;
        if (input == Input.PINCH)
            return ScrollAction.bitwigPinchDefault(alt);
        return ScrollAction.bitwigWheelDefault((combination & SHIFT) != 0, (combination & CONTROL) != 0, alt);
    }

    // Speeds are stored in hundredths, since Patchbay's settings hold whole numbers
    private static double loadSpeed(String key, double fallback) {
        return clampSpeed(STORE.getInt(key, (int) Math.round(fallback * 100)) / 100.0);
    }

    private static double storeSpeed(String key, double value) {
        double speed = clampSpeed(Math.round(value * 100) / 100.0);
        STORE.putInt(key, (int) Math.round(speed * 100));
        return speed;
    }

    private static double clampSpeed(double value) {
        return Math.max(MIN_SPEED, Math.min(MAX_SPEED, value));
    }

    static String key(Input input, int combination) {
        // Cmd comes first, so the keys stored before Cmd existed keep their names
        String keys = ((combination & CMD) != 0 ? "_cmd" : "")
                + ((combination & CONTROL) != 0 ? "_ctrl" : "") + ((combination & ALT) != 0 ? "_alt" : "")
                + ((combination & SHIFT) != 0 ? "_shift" : "");
        return input.keyPrefix + (keys.isEmpty() ? "_plain" : keys);
    }

    private static int index(Input input, int combination) {
        return input.ordinal() * COMBINATIONS + combination;
    }

    static int combination(boolean shift, boolean control, boolean alt, boolean cmd) {
        return (shift ? SHIFT : 0) + (control ? CONTROL : 0) + (alt ? ALT : 0) + (cmd ? CMD : 0);
    }

    static ScrollAction action(Input input, int combination) {
        return actions[index(input, combination)];
    }

    // Copy on write, so the event thread always reads a whole table
    static void setAction(Input input, int combination, ScrollAction action) {
        ScrollAction[] changed = actions.clone();
        changed[index(input, combination)] = action;
        actions = changed;
        STORE.put(key(input, combination), action.name());
    }

    static double scrollSpeed() {
        return scrollSpeed;
    }

    static void setScrollSpeed(double value) {
        scrollSpeed = storeSpeed("scroll_speed", value);
    }

    static double zoomSpeed() {
        return zoomSpeed;
    }

    static void setZoomSpeed(double value) {
        zoomSpeed = storeSpeed("zoom_speed", value);
    }

    static double fastMultiplier() {
        return fastMultiplier;
    }

    static void setFastMultiplier(double value) {
        fastMultiplier = storeSpeed("fast_multiplier", value);
    }

    static double pinchMultiplier() {
        return pinchMultiplier;
    }

    static void setPinchMultiplier(double value) {
        pinchMultiplier = storeSpeed("pinch_multiplier", value);
    }
}
