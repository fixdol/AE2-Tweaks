package fixdol.ae2tweaks.mixin;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.blockentity.storage.IOPortBlockEntity;
import appeng.core.definitions.AEItems;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = IOPortBlockEntity.class, remap = false)
public class MixinIOPortBlockEntity {
    @ModifyVariable(method = "tickingRequest", at = @At(value = "INVOKE",
            target = "Lappeng/api/networking/IManagedGridNode;getGrid()Lappeng/api/networking/IGrid;"), ordinal = 0)
    private long ae2tweaks$moreItems(long itemsToMove) {
        int cards = ((IUpgradeableObject) this).getUpgrades().getInstalledUpgrades(AEItems.SPEED_CARD);
        return cards > 3 ? 256L << cards : itemsToMove;
    }
}
