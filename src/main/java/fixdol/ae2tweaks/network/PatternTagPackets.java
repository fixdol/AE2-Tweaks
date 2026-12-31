package fixdol.ae2tweaks.network;

import fixdol.ae2tweaks.AE2Tweaks;
import fixdol.ae2tweaks.client.AE2TweaksClient;
import fixdol.ae2tweaks.pattern.PatternTagsHolder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public final class PatternTagPackets {
    private PatternTagPackets() {
    }

    private static final String VERSION = "1";

    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(AE2Tweaks.MODID, "pattern_tags"), () -> VERSION, VERSION::equals, VERSION::equals);

    public record Sync(int containerId, Map<Integer, ResourceLocation> tags) {
        private void write(FriendlyByteBuf buffer) {
            buffer.writeVarInt(containerId);
            buffer.writeMap(tags, FriendlyByteBuf::writeVarInt, FriendlyByteBuf::writeResourceLocation);
        }

        private static Sync read(FriendlyByteBuf buffer) {
            return new Sync(buffer.readVarInt(),
                    buffer.readMap(HashMap::new, FriendlyByteBuf::readVarInt, FriendlyByteBuf::readResourceLocation));
        }
    }

    public record Choose(int containerId, int slot, Optional<ResourceLocation> tag) {
        private void write(FriendlyByteBuf buffer) {
            buffer.writeVarInt(containerId);
            buffer.writeVarInt(slot);
            buffer.writeOptional(tag, FriendlyByteBuf::writeResourceLocation);
        }

        private static Choose read(FriendlyByteBuf buffer) {
            return new Choose(buffer.readVarInt(), buffer.readVarInt(),
                    buffer.readOptional(FriendlyByteBuf::readResourceLocation));
        }
    }

    public static void register() {
        CHANNEL.messageBuilder(Sync.class, 0, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(Sync::write)
                .decoder(Sync::read)
                .consumerMainThread(PatternTagPackets::sync)
                .add();
        CHANNEL.messageBuilder(Choose.class, 1, NetworkDirection.PLAY_TO_SERVER)
                .encoder(Choose::write)
                .decoder(Choose::read)
                .consumerMainThread(PatternTagPackets::choose)
                .add();
    }

    public static void sendToPlayer(ServerPlayer player, Sync packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    public static void sendToServer(Choose packet) {
        CHANNEL.sendToServer(packet);
    }

    private static void sync(Sync packet, Supplier<NetworkEvent.Context> context) {
        AE2TweaksClient.syncTags(packet);
    }

    private static void choose(Choose packet, Supplier<NetworkEvent.Context> context) {
        var player = context.get().getSender();
        if (player == null) {
            return;
        }
        var menu = player.containerMenu;
        if (menu.containerId == packet.containerId() && menu.stillValid(player)
                && menu instanceof PatternTagsHolder holder) {
            holder.ae2tweaks$setTag(packet.slot(), packet.tag().orElse(null));
            menu.broadcastChanges();
        }
    }
}
