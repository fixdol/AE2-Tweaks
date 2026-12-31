package fixdol.ae2tweaks.pattern;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;

public interface PatternTagsHolder {
    Map<Integer, ResourceLocation> ae2tweaks$getTags();

    void ae2tweaks$setTags(Map<Integer, ResourceLocation> tags);

    default void ae2tweaks$setTag(int slot, ResourceLocation tag) {
    }
}
