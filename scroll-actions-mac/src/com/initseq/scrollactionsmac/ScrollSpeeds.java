package com.initseq.scrollactionsmac;

import bitwig.obf.dty; // a wheel handler, which also takes pinches

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

// Scales the scroll and zoom handlers' distances: a base speed, times the fast and pinch multipliers that apply
final class ScrollSpeeds {

    // Bitwig's zoom curve: a click zooms by 1 + ZOOM_STEP_FACTOR, smooth input doubles every ZOOM_PIXELS_PER_DOUBLING
    private static final double ZOOM_STEP_FACTOR = 1.0 / 3.0;
    private static final double ZOOM_PIXELS_PER_DOUBLING = 300.0;
    private static final double ZOOM_PIXELS_PER_CLICK =
            ZOOM_PIXELS_PER_DOUBLING * Math.log1p(ZOOM_STEP_FACTOR) / Math.log(2);

    // Whether the action behind each handler is fast; handlers Bitwig chose itself are absent
    private static final Map<dty, Boolean> FAST = Collections.synchronizedMap(new WeakHashMap<>());

    // The wheel event a handler is applying on this thread, and how Bitwig's Shift reads answer during it
    private record Input(boolean shiftRead, double speed, int axisSlot) {}
    private static final ThreadLocal<Input> CURRENT = new ThreadLocal<>();

    // The handler turning a pinch into its zoom on this thread
    private static final ThreadLocal<dty> PINCHING = new ThreadLocal<>();

    // Fractions of a pixel left by scaling, carried into the next event: scroll then zoom, horizontal then vertical
    private static final double[] REMAINDERS = new double[4];

    static void markFast(dty handler, boolean fast) {
        FAST.put(handler, fast);
    }

    // A scroll the table chose ignores Shift and takes its action's speed; one Bitwig chose keeps Bitwig's Shift
    static void beginScroll(dty handler, boolean vertical, boolean shiftHeld) {
        Boolean fast = FAST.get(handler);
        double speed = ScrollActionsSettings.scrollSpeed()
                * (Boolean.TRUE.equals(fast) ? ScrollActionsSettings.fastMultiplier() : 1.0);
        CURRENT.set(new Input(fast == null && shiftHeld, speed, vertical ? 1 : 0));
    }

    // A zoom takes the base zoom speed, times the fast multiplier for a fast action and the pinch one for a pinch
    static void beginZoom(dty handler, boolean vertical) {
        boolean pinch = PINCHING.get() != null;
        PINCHING.remove(); // one zoom per pinch event, so a pinch that failed midway cannot leave it set
        double speed = ScrollActionsSettings.zoomSpeed()
                * (Boolean.TRUE.equals(FAST.get(handler)) ? ScrollActionsSettings.fastMultiplier() : 1.0)
                * (pinch ? ScrollActionsSettings.pinchMultiplier() : 1.0);
        CURRENT.set(new Input(false, speed, vertical ? 3 : 2));
    }

    static void beginPinch(dty handler) {
        PINCHING.set(handler);
    }

    static void endPinch() {
        PINCHING.remove();
    }

    static void end() {
        CURRENT.remove();
    }

    // Bitwig's Shift reads in a scroll: held only for a handler Bitwig chose itself
    static boolean scrollShift(boolean shiftHeld) {
        Input input = CURRENT.get();
        return input != null ? input.shiftRead() : shiftHeld;
    }

    // Bitwig's Shift read in a pinch, which makes it zoom finely: held only for a handler Bitwig chose itself
    static boolean pinchShift(boolean shiftHeld) {
        dty handler = PINCHING.get();
        return shiftHeld && (handler == null || !FAST.containsKey(handler));
    }

    static double speed() {
        Input input = CURRENT.get();
        return input != null ? input.speed() : 1.0;
    }

    // A distance scaled by the speed, in whole pixels, carrying the rounding into the next event on its axis
    static long scaledPixels(double pixels) {
        Input input = CURRENT.get();
        if (input == null || input.speed() == 1.0 && REMAINDERS[input.axisSlot()] == 0.0)
            return Math.round(pixels);
        double scaled = pixels * input.speed() + REMAINDERS[input.axisSlot()];
        long whole = Math.round(scaled);
        REMAINDERS[input.axisSlot()] = scaled - whole;
        return whole;
    }

    // Wheel clicks as the smooth zoom distance that zooms as far
    static int zoomClickPixels(int clicks) {
        return (int) scaledPixels(clicks * ZOOM_PIXELS_PER_CLICK);
    }
}
