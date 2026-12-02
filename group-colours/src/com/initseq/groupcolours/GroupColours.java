package com.initseq.groupcolours;

import bitwig.obf.GRp; // a selection of document objects
import bitwig.obf.SZB; // a colour
import bitwig.obf.aZJ; // an arranger panel
import bitwig.obf.bju; // the view's selection object a selection menu opens on
import bitwig.obf.dwF; // a widget
import bml.actions.ActionContext;
import bml.api.Bml;
import com.bitwig.flt.app.Hvv; // the application window controller (shows notifications)
import com.bitwig.flt.document.core.master.CmH; // a project
import com.bitwig.flt.document.core.master.GJy; // a group track (the project's top level is one too)
import com.bitwig.flt.document.core.master.sJU; // a track: audio, instrument, hybrid, group

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Gives the tracks inside a group the group's colour. Names are Bitwig 6.1.7 (macOS)'s; each says
 * what it is. Every action is one undo step; if anything fails, that step is undone.
 */
final class GroupColours {
    static final Bml.Mod MOD = Bml.mod("group-colours");

    private GroupColours() {
    }

    // ---- what the action works on ------------------------------------------------------------

    /** The selected objects: of the menu's selection, or of the arranger panel for a shortcut or the Commander. */
    static List<Object> selected(ActionContext context) {
        List<Object> items = new ArrayList<>();
        GRp selection = null;
        if (context.selection() instanceof bju view) {
            selection = view.unz(); // the selection behind the view
        } else if (context.widget() instanceof dwF window) {
            Object panel = window.Bqk(aZJ.class).findFirst().orElse(null); // first arranger panel below the window
            if (panel instanceof aZJ arranger) selection = arranger.vlg(); // its track selection
        }
        if (selection != null) items.addAll(selection.MgQ()); // the selected objects
        return items;
    }

    /** True if a selected object is a group, or a track inside one. */
    static boolean anyInGroup(List<Object> items) {
        for (Object item : items) {
            if (item instanceof GJy group && isGroup(group)) return true;
            if (item instanceof sJU track && isGroup(track.QJW())) return true; // QJW: the group holding it
        }
        return false;
    }

    /** True if a selected object is a group. */
    static boolean anyGroup(List<Object> items) {
        for (Object item : items) {
            if (item instanceof GJy group && isGroup(group)) return true;
        }
        return false;
    }

    /** A real group track: not null and not the project's top level (which has no group above it). */
    private static boolean isGroup(GJy group) {
        return group != null && group.QJW() != null;
    }

    // ---- the actions -------------------------------------------------------------------------

    /**
     * A selected group: each track inside takes the colour of the group it sits in, so a group
     * inside keeps its own colour and passes it on to its own tracks. A selected track inside a
     * group: takes that group's colour.
     */
    static void likeGroup(List<Object> items) {
        CmH project = projectOf(items);
        if (project == null) return;
        int[] changed = {0};
        boolean ok = inOneStep(project, "Colour Tracks Like Their Group", () -> {
            for (Object item : items) {
                if (item instanceof GJy group && isGroup(group)) {
                    changed[0] += colourByNearestGroup(group);
                } else if (item instanceof sJU track && !(item instanceof GJy)) {
                    GJy parent = track.QJW();
                    if (isGroup(parent)) changed[0] += paint(track, parent.Gak()); // Gak: its colour
                }
            }
        });
        if (ok) report(changed[0]);
    }

    /** A selected group: everything inside it, groups inside included, takes its colour. */
    static void wholeGroup(List<Object> items) {
        CmH project = projectOf(items);
        if (project == null) return;
        int[] changed = {0};
        boolean ok = inOneStep(project, "Colour Everything Inside Like Group", () -> {
            for (Object item : items) {
                if (item instanceof GJy group && isGroup(group)) changed[0] += colourAllInside(group, group.Gak());
            }
        });
        if (ok) report(changed[0]);
    }

    /** Every group in the project: each track takes the colour of the group it sits in. */
    static void project(ActionContext context) {
        CmH project = projectOf(selected(context));
        if (project == null) return;
        int[] changed = {0};
        boolean ok = inOneStep(project, "Colour All Tracks Like Their Group", () -> {
            for (Object item : children(project.svk())) { // svk: the project's top level
                if (item instanceof GJy group) changed[0] += colourByNearestGroup(group);
            }
        });
        if (ok) report(changed[0]);
    }

    // ---- colouring ---------------------------------------------------------------------------

    /** Each track inside the group takes the group's colour; a group inside does the same with its own. */
    private static int colourByNearestGroup(GJy group) {
        SZB colour = group.Gak();
        int changed = 0;
        for (Object item : children(group)) {
            if (item instanceof GJy inner) changed += colourByNearestGroup(inner);
            else if (item instanceof sJU track) changed += paint(track, colour);
        }
        return changed;
    }

    /** Everything inside the group, groups inside and their tracks too, takes the colour. */
    private static int colourAllInside(GJy group, SZB colour) {
        int changed = 0;
        for (Object item : children(group)) {
            if (item instanceof sJU track) changed += paint(track, colour);
            if (item instanceof GJy inner) changed += colourAllInside(inner, colour);
        }
        return changed;
    }

    /** The group's own tracks, in order (no effect tracks, no master). A copy, so changes can't upset the loop. */
    private static List<Object> children(GJy group) {
        List<?> list = group == null ? null : group.xDy(); // xDy: the group's main tracks
        return list == null ? List.of() : new ArrayList<>(list);
    }

    /** Sets the track's colour; 1 if that changed it. */
    private static int paint(sJU track, SZB colour) {
        if (colour == null) return 0;
        if (Objects.equals(track.Gak(), colour)) return 0;
        track.beI(colour); // set the colour (Bitwig's own setter, recorded for undo)
        return 1;
    }

    // ---- project, undo, messages -------------------------------------------------------------

    /** The project of the first selected track, or null (and a message) if nothing usable is selected. */
    private static CmH projectOf(List<Object> items) {
        for (Object item : items) {
            if (item instanceof sJU track) {
                CmH project = track.cc_(); // its project
                if (project != null) return project;
            }
        }
        note("Select a group or a track first.");
        return null;
    }

    /** Runs the change as one undo step named label; if it fails, what it did is undone. */
    private static boolean inOneStep(CmH project, String label, Runnable change) {
        boolean open = false;
        try {
            project.beI(label, false); // open one undo step
            open = true;
            change.run();
            project.beI(false); // close the undo step
            open = false;
            return true;
        } catch (Throwable failure) {
            MOD.log(label + " failed", failure);
            if (open) {
                try {
                    project.beI(false);
                    project.cov(); // undo what was done
                } catch (Throwable ignored) {
                    // already reported
                }
            }
            note(label + " failed, nothing was changed. See the Bitwig log.");
            return false;
        }
    }

    private static void report(int changed) {
        MOD.log("coloured " + changed + " tracks");
        if (changed == 0) note("The tracks already have their group's colour.");
    }

    /** A message in Bitwig's notification bar. */
    static void note(String text) {
        MOD.log(text);
        Hvv.mEL().Anf(text);
    }
}
