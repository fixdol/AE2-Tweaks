package fixdol.ae2tweaks.client;

import appeng.api.stacks.GenericStack;
import appeng.client.gui.me.items.PatternEncodingTermScreen;
import appeng.menu.me.items.PatternEncodingTermMenu;
import com.mojang.blaze3d.platform.InputConstants;
import fixdol.ae2tweaks.network.PatternTagPackets;
import fixdol.ae2tweaks.pattern.PatternTags;
import fixdol.ae2tweaks.pattern.PatternTagsHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.Optional;

public class AE2TweaksClient {
    private static final KeyMapping CHOOSE_TAG = new KeyMapping("key.ae2tweaks.choose_tag", KeyConflictContext.GUI,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_T, "key.categories.ae2tweaks");

    public static void init(FMLJavaModLoadingContext context) {
        context.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory(
                        (minecraft, parent) -> new AE2TweaksConfigScreen(parent)));
        context.getModEventBus().addListener((RegisterKeyMappingsEvent event) -> event.register(CHOOSE_TAG));
        MinecraftForge.EVENT_BUS.addListener(AE2TweaksClient::onKey);
        MinecraftForge.EVENT_BUS.addListener(AE2TweaksClient::onForeground);
        MinecraftForge.EVENT_BUS.addListener(AE2TweaksClient::onTooltip);
    }

    public static void syncTags(PatternTagPackets.Sync packet) {
        var player = Minecraft.getInstance().player;
        if (player != null && player.containerMenu.containerId == packet.containerId()
                && player.containerMenu instanceof PatternTagsHolder holder) {
            holder.ae2tweaks$setTags(packet.tags());
        }
    }

    private static int inputIndex(PatternEncodingTermMenu menu, Slot slot) {
        if (slot == null || !slot.isActive() || slot.getItem().isEmpty()) {
            return -1;
        }
        return Arrays.asList(menu.getProcessingInputSlots()).indexOf(slot);
    }

    private static void onKey(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof PatternEncodingTermScreen<?> screen)
                || !CHOOSE_TAG.matches(event.getKeyCode(), event.getScanCode())) {
            return;
        }
        var menu = screen.getMenu();
        var slot = screen.getSlotUnderMouse();
        int index = inputIndex(menu, slot);
        if (index < 0) {
            return;
        }
        event.setCanceled(true);

        var stack = GenericStack.fromItemStack(slot.getItem());
        if (stack == null) {
            return;
        }
        var tags = PatternTags.tagsOf(stack.what());
        var current = ((PatternTagsHolder) menu).ae2tweaks$getTags().get(index);
        boolean substituted = PatternTags.substituteTag(stack.what(), menu.substitute, menu.substituteFluids) != null;
        int choices = tags.size() + 1;
        int step = Screen.hasShiftDown() ? -1 : 1;
        int next = Math.floorMod((current == null ? 0 : tags.indexOf(current) + 1) + step, choices) - 1;
        if (next < 0 && substituted && !tags.isEmpty()) {
            next = step > 0 ? 0 : tags.size() - 1;
        }
        PatternTagPackets.sendToServer(new PatternTagPackets.Choose(menu.containerId, index,
                next < 0 ? Optional.empty() : Optional.of(tags.get(next))));
    }

    private static void onForeground(ContainerScreenEvent.Render.Foreground event) {
        if (!(event.getContainerScreen() instanceof PatternEncodingTermScreen<?> screen)) {
            return;
        }
        var menu = screen.getMenu();
        var slots = menu.getProcessingInputSlots();
        var graphics = event.getGuiGraphics();
        for (var index : ((PatternTagsHolder) menu).ae2tweaks$getTags().keySet()) {
            if (index < slots.length && slots[index].isActive()) {
                graphics.pose().pushPose();
                graphics.pose().translate(0, 0, 300);
                graphics.drawString(Minecraft.getInstance().font, "#", slots[index].x, slots[index].y, 0x55FF55);
                graphics.pose().popPose();
            }
        }
    }

    private static void onTooltip(ItemTooltipEvent event) {
        var encoded = PatternTags.read(event.getItemStack().getTag());
        if (!encoded.isEmpty()) {
            encoded.values().stream().distinct().sorted().forEach(tag -> event.getToolTip()
                    .add(Component.literal("#" + tag).withStyle(ChatFormatting.GREEN)));
        }

        if (!(Minecraft.getInstance().screen instanceof PatternEncodingTermScreen<?> screen)) {
            return;
        }
        var menu = screen.getMenu();
        var slot = screen.getSlotUnderMouse();
        int index = inputIndex(menu, slot);
        if (index < 0 || !ItemStack.matches(slot.getItem(), event.getItemStack())) {
            return;
        }
        var tag = ((PatternTagsHolder) menu).ae2tweaks$getTags().get(index);
        if (tag != null) {
            event.getToolTip().add(Component.translatable("gui.ae2tweaks.tag", "#" + tag)
                    .withStyle(ChatFormatting.GREEN));
        }
        event.getToolTip().add(Component.translatable("gui.ae2tweaks.choose_tag",
                CHOOSE_TAG.getTranslatedKeyMessage()).withStyle(ChatFormatting.GRAY));
    }
}
