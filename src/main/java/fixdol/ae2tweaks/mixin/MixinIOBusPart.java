package fixdol.ae2tweaks.mixin;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.core.definitions.AEItems;
import appeng.parts.automation.IOBusPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = IOBusPart.class, remap = false)
public class MixinIOBusPart {
    @Inject(method = "getOperationsPerTick", at = @At("RETURN"), cancellable = true)
    private void ae2tweaks$moreOperations(CallbackInfoReturnable<Integer> cir) {
        int cards = ((IUpgradeableObject) this).getUpgrades().getInstalledUpgrades(AEItems.SPEED_CARD);
        if (cards > 4) {
            cir.setReturnValue(96 + 32 * (cards - 4));
        }
    }
}
