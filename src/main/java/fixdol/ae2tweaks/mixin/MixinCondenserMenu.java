package fixdol.ae2tweaks.mixin;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.blockentity.misc.CondenserBlockEntity;
import appeng.api.upgrades.Upgrades;
import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.implementations.CondenserMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(CondenserMenu.class)
public abstract class MixinCondenserMenu extends AEBaseMenu {
    private MixinCondenserMenu(MenuType<?> menuType, int id, Inventory playerInventory, Object host) {
        super(menuType, id, playerInventory, host);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ae2tweaks$addUpgradeSlots(int id, Inventory inventory, CondenserBlockEntity condenser,
            CallbackInfo ci) {
        this.setupUpgrades(((IUpgradeableObject) condenser).getUpgrades());
    }

    @Override
    protected List<Slot> getQuickMoveDestinationSlots(ItemStack stack, boolean fromPlayerSide) {
        var destinations = super.getQuickMoveDestinationSlots(stack, fromPlayerSide);
        if (fromPlayerSide && Upgrades.isUpgradeCardItem(stack)) {
            destinations.removeIf(slot -> this.getSlotSemantic(slot) != SlotSemantics.UPGRADE);
        }
        return destinations;
    }
}
