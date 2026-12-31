package fixdol.ae2tweaks.network;

import fixdol.ae2tweaks.AE2Tweaks;
import fixdol.ae2tweaks.pattern.PatternTags;
import fixdol.ae2tweaks.pattern.PatternTagsHolder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;
import java.util.Optional;

public final class PatternTagPackets {
    private PatternTagPackets() {
    }

    public record Sync(int containerId, Map<Integer, ResourceLocation> tags) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(AE2Tweaks.MODID, "sync_pattern_tags"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Sync::containerId,
                PatternTags.STREAM_CODEC, Sync::tags,
                Sync::new);

        @Override
        public Type<Sync> type() {
            return TYPE;
        }
    }

    public record Choose(int containerId, int slot, Optional<ResourceLocation> tag) implements CustomPacketPayload {
        public static final Type<Choose> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(AE2Tweaks.MODID, "choose_pattern_tag"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Choose> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Choose::containerId,
                ByteBufCodecs.VAR_INT, Choose::slot,
                ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), Choose::tag,
                Choose::new);

        @Override
        public Type<Choose> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(Sync.TYPE, Sync.CODEC, PatternTagPackets::sync);
        registrar.playToServer(Choose.TYPE, Choose.CODEC, PatternTagPackets::choose);
    }

    private static void sync(Sync packet, IPayloadContext context) {
        var menu = context.player().containerMenu;
        if (menu.containerId == packet.containerId() && menu instanceof PatternTagsHolder holder) {
            holder.ae2tweaks$setTags(packet.tags());
        }
    }

    private static void choose(Choose packet, IPayloadContext context) {
        var menu = context.player().containerMenu;
        if (menu.containerId == packet.containerId() && menu.stillValid(context.player())
                && menu instanceof PatternTagsHolder holder) {
            holder.ae2tweaks$setTag(packet.slot(), packet.tag().orElse(null));
            menu.broadcastChanges();
        }
    }
}
