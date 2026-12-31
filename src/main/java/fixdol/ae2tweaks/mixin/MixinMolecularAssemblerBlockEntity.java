package fixdol.ae2tweaks.mixin;

import appeng.api.networking.IGridNode;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.blockentity.crafting.MolecularAssemblerBlockEntity;
import appeng.core.definitions.AEItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MolecularAssemblerBlockEntity.class, remap = false)
public abstract class MixinMolecularAssemblerBlockEntity {
    @Shadow
    private double progress;

    @Shadow
    private int userPower(int ticksPassed, int bonusValue, double acceleratorTax) {
        throw new AssertionError();
    }

    @Inject(method = "tickingRequest", at = @At(value = "INVOKE",
            target = "Lappeng/api/upgrades/IUpgradeInventory;getInstalledUpgrades(Lnet/minecraft/world/level/ItemLike;)I"))
    private void ae2tweaks$moreSpeed(IGridNode node, int ticksSinceLastCall,
            CallbackInfoReturnable<TickRateModulation> cir) {
        int speed = switch (((IUpgradeableObject) this).getUpgrades().getInstalledUpgrades(AEItems.SPEED_CARD)) {
            case 6 -> 60;
            case 7 -> 75;
            case 8 -> 100;
            default -> 0;
        };
        if (speed > 0) {
            this.progress += this.userPower(ticksSinceLastCall, speed, speed / 10.0);
        }
    }
}
