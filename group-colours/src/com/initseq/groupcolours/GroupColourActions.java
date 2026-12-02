package com.initseq.groupcolours;

import bml.actions.ActionProvider;
import bml.actions.Actions;
import bml.actions.Menu;

/**
 * The mod's actions: rows in the track header's right-click menu, and real Bitwig actions (no key
 * of their own) that can be given a shortcut in Settings > Shortcuts, category Arranger.
 */
public final class GroupColourActions implements ActionProvider {
    @Override
    public void declare(Actions actions) {
        actions.action("group_colours_like_group", "Colour Tracks Like Their Group")
               .in(Menu.selection("track"))
               .category("arranger")
               .visibleWhen(context -> GroupColours.anyInGroup(GroupColours.selected(context)))
               .onRun(context -> GroupColours.likeGroup(GroupColours.selected(context)));
        actions.action("group_colours_whole_group", "Colour Everything in Group Like Group")
               .menuLabel("Colour Everything Inside Like Group")
               .in(Menu.selection("track"))
               .category("arranger")
               .visibleWhen(context -> GroupColours.anyGroup(GroupColours.selected(context)))
               .onRun(context -> GroupColours.wholeGroup(GroupColours.selected(context)));
        actions.action("group_colours_project", "Colour All Tracks Like Their Group")
               .menuLabel("Colour All Tracks Like Their Group (Project)")
               .in(Menu.selection("track"))
               .category("arranger")
               .onRun(context -> GroupColours.project(context));
    }
}
