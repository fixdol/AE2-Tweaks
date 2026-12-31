package fixdol.ae2tweaks.upgrade;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.core.definitions.AEParts;
import appeng.items.tools.powered.AbstractPortableCell;
import appeng.items.tools.powered.ColorApplicatorItem;
import appeng.items.tools.powered.MatterCannonItem;
import appeng.items.tools.powered.WirelessTerminalItem;
import fixdol.ae2tweaks.config.AE2TweaksConfig;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class UpgradeRules {
    private UpgradeRules() {
    }

    public static int slots(ItemLike upgradable, int original) {
        Item item = upgradable.asItem();

        if (item instanceof WirelessTerminalItem) {
            return Math.max(original, AE2TweaksConfig.WIRELESS_TERMINAL_MAX_UPGRADES.get());
        }

        ModConfigSpec.IntValue value = null;
        if (item instanceof AbstractPortableCell) {
            value = AE2TweaksConfig.PORTABLE_CELL_MAX_UPGRADES;
        } else if (item instanceof ColorApplicatorItem) {
            value = AE2TweaksConfig.COLOR_APPLICATOR_MAX_UPGRADES;
        } else if (item instanceof MatterCannonItem) {
            value = AE2TweaksConfig.MATTER_CANNON_MAX_UPGRADES;
        } else if (item == AEBlocks.INSCRIBER.asItem()) {
            value = AE2TweaksConfig.INSCRIBER_MAX_UPGRADES;
        } else if (item == AEBlocks.VIBRATION_CHAMBER.asItem()) {
            value = AE2TweaksConfig.VIBRATION_CHAMBER_MAX_UPGRADES;
        } else if (item == AEBlocks.IO_PORT.asItem()) {
            value = AE2TweaksConfig.IO_PORT_MAX_UPGRADES;
        } else if (item == AEBlocks.MOLECULAR_ASSEMBLER.asItem()) {
            value = AE2TweaksConfig.MOLECULAR_ASSEMBLER_MAX_UPGRADES;
        } else if (item == AEBlocks.CONDENSER.asItem()) {
            value = AE2TweaksConfig.CONDENSER_MAX_UPGRADES;
        } else if (item == AEParts.IMPORT_BUS.asItem() || item == AEParts.EXPORT_BUS.asItem()) {
            value = AE2TweaksConfig.IO_BUS_MAX_UPGRADES;
        } else if (item == AEParts.STORAGE_BUS.asItem()) {
            value = AE2TweaksConfig.STORAGE_BUS_MAX_UPGRADES;
        } else if (item == AEParts.FORMATION_PLANE.asItem()) {
            value = AE2TweaksConfig.FORMATION_PLANE_MAX_UPGRADES;
        }
        return value == null ? original : value.get();
    }

    public static int maxCards(ItemLike card, ItemLike upgradable, int original) {
        boolean speed = card.asItem() == AEItems.SPEED_CARD.asItem();
        boolean energy = card.asItem() == AEItems.ENERGY_CARD.asItem();
        boolean stacks = (speed || energy) && original > 1;
        boolean terminal = energy && upgradable.asItem() instanceof WirelessTerminalItem;
        return stacks || terminal ? slots(upgradable, original) : original;
    }
}
