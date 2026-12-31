package fixdol.ae2tweaks.pattern;

import net.minecraft.resources.Identifier;

import java.util.Map;

public interface PatternTagsHolder {
    Map<Integer, Identifier> ae2tweaks$getTags();

    void ae2tweaks$setTags(Map<Integer, Identifier> tags);

    default void ae2tweaks$setTag(int slot, Identifier tag) {
    }
}
