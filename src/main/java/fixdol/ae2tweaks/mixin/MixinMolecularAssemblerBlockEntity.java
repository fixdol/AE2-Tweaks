package fixdol.ae2tweaks.mixin;

import appeng.api.networking.IGridNode;
import appeng.blockentity.crafting.MolecularAssemblerBlockEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = MolecularAssemblerBlockEntity.class, remap = false)
public abstract class MixinMolecularAssemblerBlockEntity {
    @Shadow
    private double progress;

    @Shadow
    private int userPower(int ticksPassed, int bonusValue, double acceleratorTax) {
        throw new AssertionError();
    }

    @ModifyExpressionValue(method = "tickingRequest", at = @At(value = "INVOKE",
            target = "Lappeng/api/upgrades/IUpgradeInventory;getInstalledUpgrades(Lnet/minecraft/world/level/ItemLike;)I"))
    private int ae2tweaks$moreSpeed(int cards, IGridNode node, int ticksSinceLastCall) {
        int speed = switch (cards) {
            case 6 -> 60;
            case 7 -> 75;
            case 8 -> 100;
            default -> 0;
        };
        if (speed > 0) {
            this.progress += this.userPower(ticksSinceLastCall, speed, speed / 10.0);
        }
        return cards;
    }
}
