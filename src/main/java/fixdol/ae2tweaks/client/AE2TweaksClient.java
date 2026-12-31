package fixdol.ae2tweaks.client;

import appeng.api.stacks.GenericStack;
import appeng.client.gui.me.items.PatternEncodingTermScreen;
import appeng.menu.me.items.PatternEncodingTermMenu;
import com.mojang.blaze3d.platform.InputConstants;
import fixdol.ae2tweaks.AE2Tweaks;
import fixdol.ae2tweaks.network.PatternTagPackets;
import fixdol.ae2tweaks.pattern.PatternTags;
import fixdol.ae2tweaks.pattern.PatternTagsHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;
import java.util.Optional;

@Mod(value = AE2Tweaks.MODID, dist = Dist.CLIENT)
public class AE2TweaksClient {
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(AE2Tweaks.MODID, "general"));
    private static final KeyMapping CHOOSE_TAG = new KeyMapping("key.ae2tweaks.choose_tag", KeyConflictContext.GUI,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_T, CATEGORY);

    public AE2TweaksClient(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        modEventBus.addListener((RegisterKeyMappingsEvent event) -> {
            event.registerCategory(CATEGORY);
            event.register(CHOOSE_TAG);
        });
        NeoForge.EVENT_BUS.addListener(AE2TweaksClient::onKey);
        NeoForge.EVENT_BUS.addListener(AE2TweaksClient::onForeground);
        NeoForge.EVENT_BUS.addListener(AE2TweaksClient::onTooltip);
    }

    private static int inputIndex(PatternEncodingTermMenu menu, Slot slot) {
        if (slot == null || !slot.isActive() || slot.getItem().isEmpty()) {
            return -1;
        }
        return Arrays.asList(menu.getProcessingInputSlots()).indexOf(slot);
    }

    private static void onKey(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof PatternEncodingTermScreen<?> screen)
                || !CHOOSE_TAG.matches(event.getKeyEvent())) {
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
        int step = event.getKeyEvent().hasShiftDown() ? -1 : 1;
        int next = Math.floorMod((current == null ? 0 : tags.indexOf(current) + 1) + step, choices) - 1;
        if (next < 0 && substituted && !tags.isEmpty()) {
            next = step > 0 ? 0 : tags.size() - 1;
        }
        ClientPacketDistributor.sendToServer(new PatternTagPackets.Choose(menu.containerId, index,
                next < 0 ? Optional.empty() : Optional.of(tags.get(next))));
    }

    private static void onForeground(ScreenEvent.Render.Foreground event) {
        if (!(event.getScreen() instanceof PatternEncodingTermScreen<?> screen)) {
            return;
        }
        var menu = screen.getMenu();
        var slots = menu.getProcessingInputSlots();
        var graphics = event.getGuiGraphics();
        for (var index : ((PatternTagsHolder) menu).ae2tweaks$getTags().keySet()) {
            if (index < slots.length && slots[index].isActive()) {
                graphics.text(Minecraft.getInstance().font, "#", screen.getLeftPos() + slots[index].x,
                        screen.getTopPos() + slots[index].y, 0xFF55FF55);
            }
        }
    }

    private static void onTooltip(ItemTooltipEvent event) {
        var encoded = event.getItemStack().get(PatternTags.INGREDIENT_TAGS.get());
        if (encoded != null) {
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
