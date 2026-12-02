package workbuddy.aspectall;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import thaumcraft.api.ThaumcraftApi;
import thaumcraft.api.aspects.Aspect;
import thaumcraft.api.aspects.AspectList;

/**
 * Builds the "items containing aspect" list from Thaumcraft's global aspect registry
 * instead of the player's scanned-object list, so items the player never scanned show up too.
 *
 * The registry (ThaumcraftApi.objectTags) is keyed by [Item, Integer meta]; every value is the
 * registered AspectList for that item/meta pair, which is exactly the data the Thaumonometer
 * would give you after scanning.
 */
public final class AllItems {

    /** Wildcard meta used by mods that register one AspectList for every damage value. */
    private static final int WILDCARD = 32767;

    private static Aspect cachedAspect;
    private static List<ItemStack> cachedResult;
    private static int cachedRegistrySize = -1;
    private static boolean logged;

    private AllItems() {}

    public static List<ItemStack> findAllOf(Aspect aspect) {
        if (aspect == null) return new ArrayList<ItemStack>();

        int registrySize = ThaumcraftApi.objectTags.size();
        if (aspect == cachedAspect && cachedResult != null && registrySize == cachedRegistrySize) {
            return new ArrayList<ItemStack>(cachedResult);
        }

        List<ItemStack> out = new ArrayList<ItemStack>();
        for (Map.Entry<List, AspectList> entry : ThaumcraftApi.objectTags.entrySet()) {
            AspectList tags = entry.getValue();
            if (tags == null) continue;
            int amount = tags.getAmount(aspect);
            if (amount <= 0) continue;
            ItemStack stack = toStack(entry.getKey());
            if (stack == null) continue;
            stack.field_77994_a = amount;
            out.add(stack);
        }

        // Same ordering as Aspect Recipe Index: most of the aspect first.
        Collections.sort(out, new Comparator<ItemStack>() {

            @Override
            public int compare(ItemStack a, ItemStack b) {
                return Integer.compare(b.field_77994_a, a.field_77994_a);
            }
        });

        if (!logged) {
            logged = true;
            log("built list for " + aspect.getTag() + " from " + registrySize
                + " registered aspect tags (" + out.size() + " items)");
        }

        cachedAspect = aspect;
        cachedResult = out;
        cachedRegistrySize = registrySize;
        return new ArrayList<ItemStack>(out);
    }

    private static ItemStack toStack(List key) {
        if (key == null || key.size() < 2) return null;
        Object itemObj = key.get(0);
        Object metaObj = key.get(1);
        if (!(itemObj instanceof Item) || !(metaObj instanceof Integer)) return null;
        Item item = (Item) itemObj;
        int meta = ((Integer) metaObj).intValue();
        if (meta < 0) meta = 0;
        if (meta == WILDCARD) meta = 0; // show a representative variant instead of the wildcard icon
        try {
            return new ItemStack(item, 1, meta);
        } catch (Throwable t) {
            return null;
        }
    }

    private static void log(String msg) {
        try {
            cpw.mods.fml.common.FMLLog.info("[AspectAll] " + msg);
        } catch (Throwable ignored) {}
    }
}
