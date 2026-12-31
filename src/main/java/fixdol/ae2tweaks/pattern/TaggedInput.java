package fixdol.ae2tweaks.pattern;

import appeng.api.crafting.IPatternDetails;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public record TaggedInput(AEKey key, long amount, @Nullable ResourceLocation tag) implements IPatternDetails.IInput {
    public record Ingredient(AEKey key, @Nullable ResourceLocation tag) {
    }

    @Override
    public GenericStack[] getPossibleInputs() {
        return tag == null ? new GenericStack[] { new GenericStack(key, 1) } : PatternTags.possibleInputs(key, tag);
    }

    @Override
    public long getMultiplier() {
        return amount;
    }

    @Override
    public boolean isValid(AEKey input, Level level) {
        return input.equals(key) || tag != null && PatternTags.matches(input, tag);
    }

    @Nullable
    @Override
    public AEKey getRemainingKey(AEKey template) {
        return null;
    }
}
