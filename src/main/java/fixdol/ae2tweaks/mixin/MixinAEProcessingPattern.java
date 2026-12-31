package fixdol.ae2tweaks.mixin;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.api.stacks.KeyCounter;
import appeng.crafting.pattern.AEProcessingPattern;
import fixdol.ae2tweaks.pattern.PatternTags;
import fixdol.ae2tweaks.pattern.TaggedInput;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Mixin(value = AEProcessingPattern.class, remap = false)
public class MixinAEProcessingPattern {
    @Shadow
    @Final
    private AEItemKey definition;
    @Shadow
    @Final
    private GenericStack[] sparseInputs;

    @Unique
    private Map<Integer, ResourceLocation> ae2tweaks$tags;
    @Unique
    private IPatternDetails.IInput[] ae2tweaks$inputs;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void ae2tweaks$readTags(CallbackInfo ci) {
        var tags = PatternTags.read(this.definition.getTag());
        this.ae2tweaks$tags = tags.isEmpty() ? null : tags;
    }

    @Inject(method = "getInputs", at = @At("HEAD"), cancellable = true)
    private void ae2tweaks$taggedInputs(CallbackInfoReturnable<IPatternDetails.IInput[]> cir) {
        if (this.ae2tweaks$tags == null) {
            return;
        }
        if (this.ae2tweaks$inputs == null) {
            Map<TaggedInput.Ingredient, Long> amounts = new LinkedHashMap<>();
            for (int slot = 0; slot < this.sparseInputs.length; slot++) {
                var stack = this.sparseInputs[slot];
                if (stack != null) {
                    var tag = this.ae2tweaks$tags.get(slot);
                    if (tag != null && !PatternTags.matches(stack.what(), tag)) {
                        tag = null;
                    }
                    amounts.merge(new TaggedInput.Ingredient(stack.what(), tag), stack.amount(), Long::sum);
                }
            }
            this.ae2tweaks$inputs = amounts.entrySet().stream()
                    .map(e -> new TaggedInput(e.getKey().key(), e.getValue(), e.getKey().tag()))
                    .toArray(IPatternDetails.IInput[]::new);
        }
        cir.setReturnValue(this.ae2tweaks$inputs);
    }

    @Inject(method = "pushInputsToExternalInventory", at = @At("HEAD"), cancellable = true)
    private void ae2tweaks$pushTagged(KeyCounter[] inputHolder, IPatternDetails.PatternInputSink sink,
            CallbackInfo ci) {
        if (this.ae2tweaks$tags == null) {
            return;
        }
        var available = new KeyCounter();
        for (var counter : inputHolder) {
            available.addAll(counter);
        }

        List<List<GenericStack>> pushes = new ArrayList<>();
        for (int slot = 0; slot < this.sparseInputs.length; slot++) {
            pushes.add(new ArrayList<>());
        }
        for (boolean tagged : new boolean[] { false, true }) {
            for (int slot = 0; slot < this.sparseInputs.length; slot++) {
                var stack = this.sparseInputs[slot];
                var tag = this.ae2tweaks$tags.get(slot);
                if (stack == null || (tag != null) != tagged) {
                    continue;
                }
                long missing = stack.amount();
                missing -= ae2tweaks$take(available, stack.what(), missing, pushes.get(slot));
                if (missing > 0 && tag != null) {
                    var candidates = new ArrayList<AEKey>();
                    for (var entry : available) {
                        if (PatternTags.matches(entry.getKey(), tag)) {
                            candidates.add(entry.getKey());
                        }
                    }
                    for (var key : candidates) {
                        missing -= ae2tweaks$take(available, key, missing, pushes.get(slot));
                    }
                }
                if (missing > 0) {
                    throw new RuntimeException("Missing %d of %s when pushing pattern".formatted(missing, stack.what()));
                }
            }
        }

        pushes.stream().flatMap(List::stream).filter(Objects::nonNull)
                .forEach(stack -> sink.pushInput(stack.what(), stack.amount()));
        ci.cancel();
    }

    @Unique
    private static long ae2tweaks$take(KeyCounter available, AEKey key, long wanted, List<GenericStack> into) {
        long taken = Math.min(wanted, available.get(key));
        if (taken > 0) {
            available.remove(key, taken);
            into.add(new GenericStack(key, taken));
        }
        return Math.max(0, taken);
    }
}
