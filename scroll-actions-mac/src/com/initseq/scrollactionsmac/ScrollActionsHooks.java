package com.initseq.scrollactionsmac;

import bitwig.obf.dLl; // a wheel event for a widget
import bitwig.obf.dUD; // a viewport's scroll offset and zoom along one axis
import bitwig.obf.dVg; // the scroll viewport, which almost every scrollable panel is
import bitwig.obf.dVk; // the scroll handler a viewport gives a wheel event
import bitwig.obf.dVm; // the zoom handler a viewport gives a wheel event
import bitwig.obf.dty; // a wheel handler, which also takes pinches
import bitwig.obf.dxL; // a pinch handler
import bitwig.obf.eqw; // the modifier keys held during an event
import com.initseq.scrollactionsmac.ScrollActionsSettings.Input;
import bml.api.Arg;
import bml.api.At;
import bml.api.Bml;
import bml.api.Hook;
import bml.api.Return;
import bml.api.This;
import com.bitwig.base.geom.mLC; // an axis: horizontal or vertical

public final class ScrollActionsHooks {
    private static final Bml.Mod MOD = Bml.mod("scroll-actions-mac");
    private static volatile boolean failureReported;

    // The viewport's wheel decision follows the table instead of Bitwig's modifier rules
    @Hook(target = dVg.class, method = "beI(DDLcom/bitwig/base/geom/mLC;Leqw;)Ldty;", at = At.WRAP_RETURN,
          allReturns = true, id = "wheel-decision")
    public static dty decide(@Return dty bitwigHandler, @This dVg viewport, @Arg(2) mLC inputAxis,
                             @Arg(3) eqw keys) {
        return wheelHandler(bitwigHandler, viewport, inputAxis, keys);
    }

    // Trackpad input Bitwig sends straight to panning follows the same table; other widgets keep their own handling
    @Hook(target = dVg.class, method = "Gef(DDLcom/bitwig/base/geom/mLC;Leqw;)Ldty;", at = At.WRAP_RETURN,
          allReturns = true, id = "pan-lookup")
    public static dty pan(@Return dty bitwigHandler, @This dVg viewport, @Arg(2) mLC inputAxis, @Arg(3) eqw keys) {
        return wheelHandler(bitwigHandler, viewport, inputAxis, keys);
    }

    // The table's handler for the keys, along the other axis for sideways input
    private static dty wheelHandler(dty bitwigHandler, dVg viewport, mLC inputAxis, eqw keys) {
        try {
            if (viewport.af) // the sampler's waveform panels, whose rules stay Bitwig's
                return bitwigHandler;
            int combination = ScrollActionsSettings.combination(keys.beI(), keys.sCA(), keys.BBg(), keys.MgQ()); // Shift, Ctrl, Alt, Cmd
            ScrollAction action = ScrollActionsSettings.action(Input.WHEEL, combination);
            return handlerFor(inputAxis.Gef() ? action : action.turned(), viewport); // axis vertical
        } catch (Throwable failure) {
            reportFailure(failure);
            return bitwigHandler;
        }
    }

    // A pinch follows its own table
    @Hook(target = dVg.class, method = "a_(DDLeqw;)LdxL;", at = At.WRAP_RETURN, allReturns = true,
          id = "pinch-lookup")
    public static dxL pinch(@Return dxL bitwigHandler, @This dVg viewport, @Arg(2) eqw keys) {
        try {
            int combination = ScrollActionsSettings.combination(keys.beI(), keys.sCA(), keys.BBg(), keys.MgQ()); // Shift, Ctrl, Alt, Cmd
            return handlerFor(ScrollActionsSettings.action(Input.PINCH, combination), viewport);
        } catch (Throwable failure) {
            reportFailure(failure);
            return bitwigHandler;
        }
    }

    // A handler turning a pinch into a smooth zoom marks it, so the zoom takes the pinch multiplier
    @Hook(target = dty.class, method = "beI(LdLm;)V", at = At.ENTRY, id = "pinch-begin")
    public static void pinchBegin(@This dty handler) {
        ScrollSpeeds.beginPinch(handler);
    }

    @Hook(target = dty.class, method = "beI(LdLm;)V", at = At.REPLACE_CALL, callOwner = eqw.class, call = "beI()Z",
          occurrence = 1, id = "pinch-fine")
    public static boolean pinchFine(eqw keys) {
        return ScrollSpeeds.pinchShift(keys.beI()); // Shift held
    }

    @Hook(target = dty.class, method = "beI(LdLm;)V", at = At.BEFORE_RETURN, allReturns = true, id = "pinch-end")
    public static void pinchEnd() {
        ScrollSpeeds.endPinch();
    }

    // The nearest viewport from here outwards that can scroll or zoom along the action's axis handles it
    private static dty handlerFor(ScrollAction action, dVg viewport) {
        if (action == ScrollAction.NOTHING)
            return null;
        mLC axis = mLC.beI(action.horizontal); // the axis, horizontal for true
        dVg owner = action.zoom ? dVg.MgQ(viewport, axis) : dVg.beI(viewport, axis); // the zoom or scroll finder
        if (owner == null)
            return null;
        dty handler = action.zoom ? owner.sCA(axis) : owner.Gef(axis); // a new zoom or scroll handler
        ScrollSpeeds.markFast(handler, action.fast);
        return handler;
    }

    // Scrolling: note the event's speed before Bitwig reads Shift, the step size and the pixel distance
    @Hook(target = dVk.class, method = "beI(LdLl;)V", at = At.ENTRY, id = "scroll-input")
    public static void scrollInput(@This dVk handler, @Arg(0) dLl event) {
        try {
            ScrollSpeeds.beginScroll(handler, handler.sCA.Gef(), event.ymo().beI()); // axis vertical, Shift held
        } catch (Throwable failure) {
            ScrollSpeeds.end();
            reportFailure(failure);
        }
    }

    // Bitwig's Shift reads, which shorten click scrolls and lengthen smooth ones, see Shift only where Bitwig chose
    @Hook(target = dVk.class, method = "beI(LdLl;)V", at = At.REPLACE_CALL, callOwner = eqw.class, call = "beI()Z",
          occurrence = 1, id = "scroll-shift-clicks")
    public static boolean scrollShiftClicks(eqw keys) {
        return ScrollSpeeds.scrollShift(keys.beI());
    }

    @Hook(target = dVk.class, method = "beI(LdLl;)V", at = At.REPLACE_CALL, callOwner = eqw.class, call = "beI()Z",
          occurrence = 2, id = "scroll-shift-pixels")
    public static boolean scrollShiftPixels(eqw keys) {
        return ScrollSpeeds.scrollShift(keys.beI());
    }

    @Hook(target = dVk.class, method = "beI(LdLl;)V", at = At.REPLACE_CALL, callOwner = dVg.class, call = "Lna()D",
          occurrence = 1, id = "scroll-click-step")
    public static double scrollClickStep(dVg viewport) {
        return viewport.Lna() * ScrollSpeeds.speed(); // the viewport's step size for one click
    }

    @Hook(target = dVk.class, method = "beI(LdLl;)V", at = At.REPLACE_CALL, callOwner = dVg.class, call = "wGt(J)J",
          occurrence = 1, id = "scroll-pixels")
    public static long scrollPixels(dVg viewport, long pixels) {
        return ScrollSpeeds.scaledPixels(viewport.wGt(pixels)); // the viewport's pixel distance for the input
    }

    // Zooming: clicks become the smooth distance that zooms as far, so any speed applies, and smooth input scales
    @Hook(target = dVm.class, method = "beI(LdLl;)V", at = At.ENTRY, id = "zoom-input")
    public static void zoomInput(@This dVm handler) {
        try {
            ScrollSpeeds.beginZoom(handler, handler.sCA.Gef()); // axis vertical
        } catch (Throwable failure) {
            ScrollSpeeds.end();
            reportFailure(failure);
        }
    }

    @Hook(target = dVm.class, method = "beI(LdLl;)V", at = At.REPLACE_CALL, callOwner = dUD.class, call = "beI(ID)V",
          occurrence = 1, id = "zoom-clicks")
    public static void zoomClicks(dUD axis, int clicks, double anchor) {
        if (ScrollSpeeds.speed() == 1.0)
            axis.beI(clicks, anchor); // Bitwig's click zoom
        else
            axis.Gef(ScrollSpeeds.zoomClickPixels(clicks), anchor); // Bitwig's smooth zoom
    }

    @Hook(target = dVm.class, method = "beI(LdLl;)V", at = At.REPLACE_CALL, callOwner = dUD.class, call = "Gef(ID)V",
          occurrence = 1, id = "zoom-pixels")
    public static void zoomPixels(dUD axis, int pixels, double anchor) {
        axis.Gef((int) ScrollSpeeds.scaledPixels(pixels), anchor);
    }

    private static void reportFailure(Throwable failure) {
        if (failureReported)
            return;
        failureReported = true;
        MOD.log("scroll actions failed, Bitwig's own wheel handling applies", failure);
    }
}
