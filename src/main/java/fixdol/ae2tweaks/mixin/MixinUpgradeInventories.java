package fixdol.ae2tweaks.mixin;

import appeng.api.upgrades.ItemUpgradesChanged;
import appeng.api.upgrades.MachineUpgradesChanged;
import appeng.api.upgrades.UpgradeInventories;
import fixdol.ae2tweaks.upgrade.UpgradeRules;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = UpgradeInventories.class, remap = false)
public class MixinUpgradeInventories {
    @ModifyVariable(method = "forMachine", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static int ae2tweaks$machineSlots(int slots, ItemLike machine, int original,
            MachineUpgradesChanged callback) {
        return UpgradeRules.slots(machine, slots);
    }

    @ModifyVariable(method = "forItem(Lnet/minecraft/world/item/ItemStack;I)Lappeng/api/upgrades/IUpgradeInventory;",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static int ae2tweaks$silentItemSlots(int slots, ItemStack stack, int original) {
        return UpgradeRules.slots(stack.getItem(), slots);
    }

    @ModifyVariable(method = "forItem(Lnet/minecraft/world/item/ItemStack;ILappeng/api/upgrades/ItemUpgradesChanged;)Lappeng/api/upgrades/IUpgradeInventory;",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static int ae2tweaks$itemSlots(int slots, ItemStack stack, int original, ItemUpgradesChanged callback) {
        return UpgradeRules.slots(stack.getItem(), slots);
    }
}
