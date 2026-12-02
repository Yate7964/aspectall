package workbuddy.aspectall.mixin;

import java.util.List;

import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import thaumcraft.api.aspects.Aspect;
import workbuddy.aspectall.AllItems;

/**
 * Replaces the data source of Aspect Recipe Index's "Items Containing Aspect" page.
 *
 * Original implementation walks Thaumcraft.proxy.getScannedObjects() (only what the player has
 * scanned with the Thaumometer). We hijack the private helper and answer from the global aspect
 * registry instead, so nothing has to be scanned first.
 */
@Mixin(targets = "com.gtnewhorizons.aspectrecipeindex.nei.ItemsContainingAspectHandler", remap = false)
public class ItemsContainingAspectHandlerMixin {

    @Inject(
        method = "findContainingItemStacks(Lthaumcraft/api/aspects/Aspect;)Ljava/util/List;",
        at = @At("HEAD"),
        cancellable = true,
        remap = false)
    private void aspectall$findAllRegisteredItems(Aspect aspect, CallbackInfoReturnable<List<ItemStack>> cir) {
        cir.setReturnValue(AllItems.findAllOf(aspect));
    }
}
