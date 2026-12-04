package com.jax3.barelyfunctionalcontraptions.sheep.compat.guideme;

import com.jax3.barelyfunctionalcontraptions.BarelyFunctionalContraptions;
import java.util.Optional;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/**
 * The Contraptions Manual as a GuideME guide, when GuideME is installed. The guide itself is resources only: its
 * definition in {@code assets/barelyfunctionalcontraptions/guideme_guides/guide.json} and its pages (one per chapter of
 * the manual, made by {@code tools/guideme/build_guide.py}, with a 3D diagram of each machine) under
 * {@code assets/barelyfunctionalcontraptions/guides/barelyfunctionalcontraptions/guide/}. This class only adds its
 * item to the creative tab and opens it from the manual; GuideME's classes are touched only when it's loaded.
 */
public final class GuideMeCompat {
    public static final Identifier GUIDE = BarelyFunctionalContraptions.id("guide");

    private GuideMeCompat() {}

    public static boolean loaded() {
        return ModList.get() != null && ModList.get().isLoaded("guideme");
    }

    /** GuideME's guide item for this guide, if GuideME is installed. */
    public static Optional<ItemStack> guideItem() {
        return loaded() ? Optional.of(Api.item()) : Optional.empty();
    }

    /** Opens the guide (at {@code page}, a page path such as {@code power/blaze_furnace.md}, or its start page). */
    public static void open(Player player, String page) {
        if (loaded()) Api.open(player, page);
    }

    /** Kept apart so nothing loads GuideME's classes unless it's installed. */
    private static final class Api {
        static ItemStack item() {
            return guideme.Guides.createGuideItem(GUIDE);
        }

        static void open(Player player, String page) {
            if (page == null || page.isEmpty()) guideme.GuidesCommon.openGuide(player, GUIDE);
            else guideme.GuidesCommon.openGuide(player, GUIDE, guideme.PageAnchor.page(BarelyFunctionalContraptions.id(page)));
        }
    }
}
