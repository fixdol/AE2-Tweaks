package fixdol.ae2tweaks.pattern;

import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.mojang.serialization.Codec;
import fixdol.ae2tweaks.AE2Tweaks;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PatternTags {
    private PatternTags() {
    }

    public static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister
            .createDataComponents(Registries.DATA_COMPONENT_TYPE, AE2Tweaks.MODID);

    private static final Codec<Map<Integer, ResourceLocation>> CODEC = Codec.unboundedMap(
            Codec.STRING.xmap(Integer::parseInt, String::valueOf), ResourceLocation.CODEC);

    public static final StreamCodec<RegistryFriendlyByteBuf, Map<Integer, ResourceLocation>> STREAM_CODEC = ByteBufCodecs
            .<RegistryFriendlyByteBuf, Integer, ResourceLocation, Map<Integer, ResourceLocation>>map(
                    HashMap::new, ByteBufCodecs.VAR_INT, ResourceLocation.STREAM_CODEC);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Map<Integer, ResourceLocation>>> INGREDIENT_TAGS = COMPONENTS
            .registerComponentType("ingredient_tags",
                    builder -> builder.persistent(CODEC).networkSynchronized(STREAM_CODEC));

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
        if (!key.equals(inputs.getFirst().what())) {
            inputs.add(new GenericStack(key, 1));
        }
    }

    private static final Set<String> MATERIAL_FAMILIES = Set.of("ingots", "nuggets", "dusts", "gems",
            "raw_materials", "storage_blocks", "ores", "plates", "rods", "gears", "wires", "cobblestones", "stones",
            "gravels", "sands", "sandstone", "glass_blocks", "glass_panes");

    public static ResourceLocation substituteTag(AEKey key, boolean items, boolean fluids) {
        if (items && key instanceof AEItemKey) {
            for (var tag : tagsOf(key)) {
                var path = tag.getPath();
                int slash = path.indexOf('/');
                if (tag.getNamespace().equals("c") && slash > 0
                        && MATERIAL_FAMILIES.contains(path.substring(0, slash))) {
                    return tag;
                }
                if (tag.getNamespace().equals("minecraft") && (path.equals("planks") || path.equals("logs"))) {
                    return tag;
                }
            }
        } else if (fluids && key instanceof AEFluidKey) {
            for (var tag : tagsOf(key)) {
                if (tag.getNamespace().equals("c") && !tag.getPath().equals("gaseous")
                        && !tag.getPath().startsWith("hidden")) {
                    return tag;
                }
            }
        }
        return null;
    }
}
