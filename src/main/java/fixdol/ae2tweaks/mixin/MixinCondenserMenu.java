package fixdol.ae2tweaks.mixin;

import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.Upgrades;
import appeng.blockentity.misc.CondenserBlockEntity;
import appeng.menu.AEBaseMenu;
import appeng.menu.SlotSemantics;
import appeng.menu.implementations.CondenserMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CondenserMenu.class, remap = false)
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
    public ItemStack quickMoveStack(Player player, int index) {
        var clicked = this.getSlot(index);
        if (this.isServerSide() && clicked.container == this.getPlayerInventory()
                && Upgrades.isUpgradeCardItem(clicked.getItem())) {
            var remaining = clicked.getItem().copy();
            for (var slot : this.getSlots(SlotSemantics.UPGRADE)) {
                remaining = slot.safeInsert(remaining);
            }
            clicked.set(remaining);
            this.broadcastChanges();
            return ItemStack.EMPTY;
        }
        return super.quickMoveStack(player, index);
    }
}
