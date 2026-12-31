package fixdol.ae2tweaks.mixin;

import appeng.menu.me.items.PatternEncodingTermMenu;
import appeng.parts.encoding.PatternEncodingLogic;
import appeng.util.ConfigInventory;
import fixdol.ae2tweaks.network.PatternTagPackets;
import fixdol.ae2tweaks.pattern.PatternTags;
import fixdol.ae2tweaks.pattern.PatternTagsHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.HashMap;
import java.util.Map;

@Mixin(PatternEncodingTermMenu.class)
public abstract class MixinPatternEncodingTermMenu implements PatternTagsHolder {
    @Shadow
    @Final
    private PatternEncodingLogic encodingLogic;
    @Shadow
    @Final
    private ConfigInventory encodedInputsInv;

    @Unique
    private Map<Integer, ResourceLocation> ae2tweaks$synced;

    @Override
    public Map<Integer, ResourceLocation> ae2tweaks$getTags() {
        return this.ae2tweaks$synced == null ? Map.of() : this.ae2tweaks$synced;
    }

    @Override
    public void ae2tweaks$setTags(Map<Integer, ResourceLocation> tags) {
        this.ae2tweaks$synced = Map.copyOf(tags);
    }

    @Override
    public void ae2tweaks$setTag(int slot, ResourceLocation tag) {
        if (slot < 0 || slot >= this.encodedInputsInv.size()) {
            return;
        }
        var tags = new HashMap<>(ae2tweaks$validTags());
        var key = this.encodedInputsInv.getKey(slot);
        if (tag == null) {
            tags.remove(slot);
        } else if (key != null && PatternTags.matches(key, tag)) {
            tags.put(slot, tag);
        }
        ((PatternTagsHolder) this.encodingLogic).ae2tweaks$setTags(tags);
    }

    @Unique
    private Map<Integer, ResourceLocation> ae2tweaks$validTags() {
        var tags = new HashMap<>(((PatternTagsHolder) this.encodingLogic).ae2tweaks$getTags());
        tags.entrySet().removeIf(entry -> {
            var key = entry.getKey() < this.encodedInputsInv.size() ? this.encodedInputsInv.getKey(entry.getKey()) : null;
            return key == null || !PatternTags.matches(key, entry.getValue());
        });
        return tags;
    }

    @Unique
    private Map<Integer, ResourceLocation> ae2tweaks$effectiveTags() {
        var tags = ae2tweaks$validTags();
        for (int slot = 0; slot < this.encodedInputsInv.size(); slot++) {
            var key = this.encodedInputsInv.getKey(slot);
            if (key != null && !tags.containsKey(slot)) {
                var tag = PatternTags.substituteTag(key, this.encodingLogic.isSubstitution(),
                        this.encodingLogic.isFluidSubstitution());
                if (tag != null) {
                    tags.put(slot, tag);
                }
            }
        }
        return tags;
    }

    @Inject(method = "broadcastChanges", at = @At("TAIL"))
    private void ae2tweaks$syncTags(CallbackInfo ci) {
        var menu = (PatternEncodingTermMenu) (Object) this;
        if (menu.getPlayer() instanceof ServerPlayer player) {
            ((PatternTagsHolder) this.encodingLogic).ae2tweaks$setTags(ae2tweaks$validTags());
            var tags = ae2tweaks$effectiveTags();
            if (!tags.equals(this.ae2tweaks$synced)) {
                this.ae2tweaks$setTags(tags);
                PacketDistributor.sendToPlayer(player,
                        new PatternTagPackets.Sync(((AbstractContainerMenu) menu).containerId, tags));
            }
        }
    }

    @Inject(method = "encodeProcessingPattern", at = @At("RETURN"))
    private void ae2tweaks$encodeTags(CallbackInfoReturnable<ItemStack> cir) {
        var stack = cir.getReturnValue();
        var tags = ae2tweaks$effectiveTags();
        if (stack != null && !tags.isEmpty()) {
            stack.set(PatternTags.INGREDIENT_TAGS.get(), Map.copyOf(tags));
        }
    }
}
