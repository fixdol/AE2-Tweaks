package fixdol.ae2tweaks.client;

import fixdol.ae2tweaks.config.AE2TweaksConfig;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public class AE2TweaksConfigScreen extends Screen {
    private final Screen parent;
    private final Map<String, ForgeConfigSpec.IntValue> slotValues = new LinkedHashMap<>();
    private final Map<ForgeConfigSpec.IntValue, Integer> slots = new LinkedHashMap<>();
    private double bonus;

    public AE2TweaksConfigScreen(Screen parent) {
        super(Component.translatable("ae2tweaks.configuration.title"));
        this.parent = parent;
        slotValues.put("color_applicator", AE2TweaksConfig.COLOR_APPLICATOR_MAX_UPGRADES);
        slotValues.put("formation_plane", AE2TweaksConfig.FORMATION_PLANE_MAX_UPGRADES);
        slotValues.put("inscriber", AE2TweaksConfig.INSCRIBER_MAX_UPGRADES);
        slotValues.put("io_bus_port", AE2TweaksConfig.IO_BUS_MAX_UPGRADES);
        slotValues.put("io_port", AE2TweaksConfig.IO_PORT_MAX_UPGRADES);
        slotValues.put("matter_cannon", AE2TweaksConfig.MATTER_CANNON_MAX_UPGRADES);
        slotValues.put("molecular_assembler", AE2TweaksConfig.MOLECULAR_ASSEMBLER_MAX_UPGRADES);
        slotValues.put("portable_cell", AE2TweaksConfig.PORTABLE_CELL_MAX_UPGRADES);
        slotValues.put("storage_bus", AE2TweaksConfig.STORAGE_BUS_MAX_UPGRADES);
        slotValues.put("vibration_chamber", AE2TweaksConfig.VIBRATION_CHAMBER_MAX_UPGRADES);
        slotValues.put("wireless_terminal_chamber", AE2TweaksConfig.WIRELESS_TERMINAL_MAX_UPGRADES);
        slotValues.put("condenser", AE2TweaksConfig.CONDENSER_MAX_UPGRADES);
        slotValues.values().forEach(value -> slots.put(value, value.get()));
        bonus = AE2TweaksConfig.CONDENSER_BONUS_PER_CARD.get();
    }

    @Override
    protected void init() {
        int width = Math.min(200, (this.width - 30) / 2);
        int left = this.width / 2 - width - 4;
        int right = this.width / 2 + 4;
        int index = 0;

        for (var entry : slotValues.entrySet()) {
            var value = entry.getValue();
            addRenderableWidget(CycleButton.<Integer>builder(number -> Component.literal(String.valueOf(number)))
                    .withValues(IntStream.rangeClosed(1, 8).boxed().toList())
                    .withInitialValue(slots.get(value))
                    .create(index % 2 == 0 ? left : right, 40 + index / 2 * 22, width, 20,
                            Component.translatable("ae2tweaks.configuration." + entry.getKey()),
                            (button, number) -> slots.put(value, number)));
            index++;
        }

        List<Double> bonuses = new ArrayList<>(List.of(0.0, 0.25, 0.5, 1.0, 1.5, 2.0, 3.0, 5.0, 10.0, 100.0, 1000.0));
        if (!bonuses.contains(bonus)) {
            bonuses.add(bonus);
            bonuses.sort(null);
        }
        addRenderableWidget(CycleButton.<Double>builder(number -> Component.literal(String.valueOf(number)))
                .withValues(bonuses)
                .withInitialValue(bonus)
                .create(left, 40 + index / 2 * 22, width * 2 + 8, 20,
                        Component.translatable("ae2tweaks.configuration.bonus_per_speed_card"),
                        (button, number) -> bonus = number));

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> save())
                .bounds(left, this.height - 28, width, 20)
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(right, this.height - 28, width, 20)
                .build());
    }

    private void save() {
        slots.forEach(ForgeConfigSpec.IntValue::set);
        AE2TweaksConfig.CONDENSER_BONUS_PER_CARD.set(bonus);
        AE2TweaksConfig.CONFIG.save();
        onClose();
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 10, 0xFFFFFF);
        graphics.drawCenteredString(this.font, Component.translatable("ae2tweaks.configuration.max_upgrades"),
                this.width / 2, 26, 0xAAAAAA);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
