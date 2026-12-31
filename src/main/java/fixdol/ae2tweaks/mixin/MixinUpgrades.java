package fixdol.ae2tweaks.mixin;

import appeng.api.upgrades.Upgrades;
import fixdol.ae2tweaks.upgrade.UpgradeRules;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = Upgrades.class, remap = false)
public class MixinUpgrades {
    @ModifyVariable(method = "add(Lnet/minecraft/world/level/ItemLike;Lnet/minecraft/world/level/ItemLike;ILjava/lang/String;)V",
            at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private static int ae2tweaks$moreCards(int maxSupported, ItemLike card, ItemLike upgradable) {
        return UpgradeRules.maxCards(card, upgradable, maxSupported);
    }
}
