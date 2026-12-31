package fixdol.ae2tweaks.mixin;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.blockentity.misc.InscriberBlockEntity;
import appeng.core.definitions.AEItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = InscriberBlockEntity.class, remap = false)
public class MixinInscriberBlockEntity {
    @ModifyVariable(method = "lambda$tickingRequest$0", at = @At("STORE"), ordinal = 0)
    private int ae2tweaks$moreSpeed(int speedFactor) {
        int cards = ((IUpgradeableObject) this).getUpgrades().getInstalledUpgrades(AEItems.SPEED_CARD);
        return switch (cards) {
            case 5 -> 70;
            case 6 -> 100;
            case 7 -> 130;
            case 8 -> 160;
            default -> speedFactor;
        };
    }
}
