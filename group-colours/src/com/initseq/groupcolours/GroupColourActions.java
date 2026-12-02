package com.initseq.groupcolours;

import bml.actions.ActionProvider;
import bml.actions.Actions;
import bml.actions.Menu;

/**
 * One action: a row in the track header's right-click menu, and a real Bitwig action (no key of
 * its own) that can be given a shortcut in Settings > Shortcuts, category Arranger.
 */
public final class GroupColourActions implements ActionProvider {
    @Override
    public void declare(Actions actions) {
        actions.action("group_colours_like_group", "Colour Tracks Like Their Group")
               .in(Menu.selection("track"))
               .category("arranger")
               .visibleWhen(context -> GroupColours.anyInGroup(GroupColours.selected(context)))
               .onRun(context -> GroupColours.likeGroup(GroupColours.selected(context)));
    }
}
