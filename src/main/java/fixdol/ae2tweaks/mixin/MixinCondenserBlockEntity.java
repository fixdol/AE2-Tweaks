package fixdol.ae2tweaks.mixin;

import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.blockentity.AEBaseInvBlockEntity;
import appeng.blockentity.misc.CondenserBlockEntity;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import fixdol.ae2tweaks.config.AE2TweaksConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(CondenserBlockEntity.class)
public abstract class MixinCondenserBlockEntity extends AEBaseInvBlockEntity implements IUpgradeableObject {
    @Unique
    private IUpgradeInventory ae2tweaks$upgrades;

    private MixinCondenserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ae2tweaks$createUpgrades(CallbackInfo ci) {
        this.ae2tweaks$upgrades = UpgradeInventories.forMachine(AEBlocks.CONDENSER, 8, this::saveChanges);
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return this.ae2tweaks$upgrades;
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void ae2tweaks$saveUpgrades(CompoundTag data, HolderLookup.Provider registries, CallbackInfo ci) {
        this.ae2tweaks$upgrades.writeToNBT(data, "upgrades", registries);
    }

    @Inject(method = "loadTag", at = @At("TAIL"))
    private void ae2tweaks$loadUpgrades(CompoundTag data, HolderLookup.Provider registries, CallbackInfo ci) {
        this.ae2tweaks$upgrades.readFromNBT(data, "upgrades", registries);
    }

    @ModifyVariable(method = "addPower", at = @At("HEAD"), argsOnly = true)
    private double ae2tweaks$moreValue(double rawPower) {
        int cards = this.ae2tweaks$upgrades.getInstalledUpgrades(AEItems.SPEED_CARD);
        return rawPower * (1 + cards * AE2TweaksConfig.CONDENSER_BONUS_PER_CARD.get());
    }

    @Override
    public InternalInventory getSubInventory(ResourceLocation id) {
        return id.equals(ISegmentedInventory.UPGRADES) ? this.ae2tweaks$upgrades : super.getSubInventory(id);
    }

    @Override
    public void addAdditionalDrops(Level level, BlockPos pos, List<ItemStack> drops) {
        super.addAdditionalDrops(level, pos, drops);
        for (var upgrade : this.ae2tweaks$upgrades) {
            drops.add(upgrade);
        }
    }

    @Override
    public void clearContent() {
        super.clearContent();
        this.ae2tweaks$upgrades.clear();
    }
}
