package workbuddy.aspectall;

import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;

/**
 * Tiny client-side helper mod: makes Aspect Recipe Index's "Items Containing Aspect" page list
 * every item registered with aspects, not just the ones the player has scanned.
 *
 * All the work is done by {@link workbuddy.aspectall.mixin.ItemsContainingAspectHandlerMixin}.
 */
@Mod(modid = "aspectall", name = "Aspect Index: Show All", version = "1.0.0", acceptableRemoteVersions = "*")
public class AspectAllMod {

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        FMLLog.info("[AspectAll] loaded; aspect index will ignore scan progress");
    }
}
