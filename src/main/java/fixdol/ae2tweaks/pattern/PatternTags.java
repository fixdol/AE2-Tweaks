package fixdol.ae2tweaks.pattern;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PatternTags {
    private PatternTags() {
    }

    public static final String NBT_KEY = "ae2tweaksTags";

    public static CompoundTag write(Map<Integer, ResourceLocation> tags) {
        var compound = new CompoundTag();
        tags.forEach((slot, tag) -> compound.putString(String.valueOf(slot), tag.toString()));
        return compound;
    }

    public static Map<Integer, ResourceLocation> read(@Nullable CompoundTag parent) {
        Map<Integer, ResourceLocation> tags = new HashMap<>();
        if (parent != null) {
            var compound = parent.getCompound(NBT_KEY);
            for (var slot : compound.getAllKeys()) {
                var tag = ResourceLocation.tryParse(compound.getString(slot));
                if (tag != null) {
                    tags.put(Integer.parseInt(slot), tag);
                }
            }
        }
        return tags;
    }

    public static List<ResourceLocation> tagsOf(AEKey key) {
        List<ResourceLocation> tags = new ArrayList<>();
        if (key instanceof AEItemKey item) {
            item.getItem().builtInRegistryHolder().tags().forEach(tag -> tags.add(tag.location()));
        } else if (key instanceof AEFluidKey fluid) {
            fluid.getFluid().builtInRegistryHolder().tags().forEach(tag -> tags.add(tag.location()));
        }
        tags.sort(null);
        return tags;
    }

    public static boolean matches(AEKey key, ResourceLocation tag) {
        if (key instanceof AEItemKey) {
            return key.isTagged(TagKey.create(Registries.ITEM, tag));
        }
        return key instanceof AEFluidKey && key.isTagged(TagKey.create(Registries.FLUID, tag));
    }

    public static GenericStack[] possibleInputs(AEKey primary, ResourceLocation tag) {
        List<GenericStack> inputs = new ArrayList<>();
        inputs.add(new GenericStack(primary, 1));
        if (primary instanceof AEItemKey) {
            for (var holder : BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, tag))) {
                add(inputs, AEItemKey.of(holder.value()));
            }
        } else if (primary instanceof AEFluidKey) {
            for (var holder : BuiltInRegistries.FLUID.getTagOrEmpty(TagKey.create(Registries.FLUID, tag))) {
                var fluid = holder.value();
                if (fluid.isSource(fluid.defaultFluidState())) {
                    add(inputs, AEFluidKey.of(fluid));
                }
            }
        }
        return inputs.toArray(GenericStack[]::new);
    }

    private static void add(List<GenericStack> inputs, AEKey key) {
        if (!key.equals(inputs.get(0).what())) {
            inputs.add(new GenericStack(key, 1));
        }
    }

    private static final Set<String> MATERIAL_FAMILIES = Set.of("ingots", "nuggets", "dusts", "gems",
            "raw_materials", "storage_blocks", "ores", "plates", "rods", "gears", "wires", "cobblestone", "stone",
            "gravel", "sand", "sandstone", "glass", "glass_panes");

    public static ResourceLocation substituteTag(AEKey key, boolean items, boolean fluids) {
        if (items && key instanceof AEItemKey) {
            for (var tag : tagsOf(key)) {
                var path = tag.getPath();
                int slash = path.indexOf('/');
                if (tag.getNamespace().equals("forge") && slash > 0
                        && MATERIAL_FAMILIES.contains(path.substring(0, slash)) && !path.endsWith("/silica")) {
                    return tag;
                }
                if (tag.getNamespace().equals("minecraft") && (path.equals("planks") || path.equals("logs"))) {
                    return tag;
                }
            }
        } else if (fluids && key instanceof AEFluidKey) {
            for (var tag : tagsOf(key)) {
                if (tag.getNamespace().equals("forge") && !tag.getPath().equals("gaseous")
                        && !tag.getPath().startsWith("hidden")) {
                    return tag;
                }
            }
        }
        return null;
    }
}
