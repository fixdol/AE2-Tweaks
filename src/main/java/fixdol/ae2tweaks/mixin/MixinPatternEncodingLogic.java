package fixdol.ae2tweaks.mixin;

import appeng.api.ids.AEComponents;
import appeng.api.stacks.AEItemKey;
import appeng.parts.encoding.PatternEncodingLogic;
import fixdol.ae2tweaks.pattern.PatternTags;
import fixdol.ae2tweaks.pattern.PatternTagsHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;

@Mixin(value = PatternEncodingLogic.class, remap = false)
public abstract class MixinPatternEncodingLogic implements PatternTagsHolder {
    @Unique
    private final Map<Integer, ResourceLocation> ae2tweaks$tags = new HashMap<>();

    @Shadow
    public void saveChanges() {
    }

    @Override
    public Map<Integer, ResourceLocation> ae2tweaks$getTags() {
        return this.ae2tweaks$tags;
    }

    @Override
    public void ae2tweaks$setTags(Map<Integer, ResourceLocation> tags) {
        if (!this.ae2tweaks$tags.equals(tags)) {
            var copy = new HashMap<>(tags);
            this.ae2tweaks$tags.clear();
            this.ae2tweaks$tags.putAll(copy);
            this.saveChanges();
        }
    }


    @Inject(method = "loadEncodedPattern", at = @At("TAIL"))
    private void ae2tweaks$loadFromPattern(ItemStack pattern, CallbackInfo ci) {
        var tags = new HashMap<>(pattern.getOrDefault(PatternTags.INGREDIENT_TAGS.get(), Map.of()));
        var encoded = pattern.get(AEComponents.ENCODED_PROCESSING_PATTERN);
        if (encoded != null) {
            boolean hasItems = false;
            boolean hasFluids = false;
            boolean items = false;
            boolean fluids = false;
            var inputs = encoded.sparseInputs();
            for (int slot = 0; slot < inputs.size(); slot++) {
                var stack = inputs.get(slot);
                if (stack == null) {
                    continue;
                }
                boolean item = stack.what() instanceof AEItemKey;
                hasItems |= item;
                hasFluids |= !item;
                var tag = tags.get(slot);
                if (tag != null && tag.equals(PatternTags.substituteTag(stack.what(), true, true))) {
                    tags.remove(slot);
                    items |= item;
                    fluids |= !item;
                }
            }
            var logic = (PatternEncodingLogic) (Object) this;
            if (hasItems) {
                logic.setSubstitution(items);
            }
            if (hasFluids) {
                logic.setFluidSubstitution(fluids);
            }
        }
        this.ae2tweaks$setTags(tags);
    }

    @Inject(method = "writeToNBT", at = @At("TAIL"))
    private void ae2tweaks$save(CompoundTag data, HolderLookup.Provider registries, CallbackInfo ci) {
        var tags = new CompoundTag();
        this.ae2tweaks$tags.forEach((slot, tag) -> tags.putString(String.valueOf(slot), tag.toString()));
        data.put("ae2tweaksTags", tags);
    }

    @Inject(method = "readFromNBT", at = @At("TAIL"))
    private void ae2tweaks$load(CompoundTag data, HolderLookup.Provider registries, CallbackInfo ci) {
        this.ae2tweaks$tags.clear();
        var tags = data.getCompound("ae2tweaksTags");
        for (var slot : tags.getAllKeys()) {
            this.ae2tweaks$tags.put(Integer.parseInt(slot), ResourceLocation.parse(tags.getString(slot)));
        }
    }
}
