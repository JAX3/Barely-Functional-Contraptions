package com.jax3.barelyfunctionalcontraptions.sheep.integration.jei;

import java.util.List;
import mezz.jei.api.runtime.IJeiRuntime;

/**
 * Opens JEI pages from the mod's windows. Only call it when JEI is installed (check {@code ModList}), so this class
 * and JEI's are never loaded without it.
 */
public final class JeiShortcuts {
    private JeiShortcuts() {}

    /** Opens every infusion: the Infusion Altar's rituals, then the Resource Infusion (by hand) page. */
    public static void showInfusions() {
        IJeiRuntime rt = JeiDevHook.runtime;
        if (rt != null) rt.getRecipesGui().showTypes(List.of(AltarCategory.TYPE, InfusionCategory.TYPE));
    }
}
