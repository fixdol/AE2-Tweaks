package fixdol.ae2tweaks;

import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import appeng.api.upgrades.Upgrades;
import fixdol.ae2tweaks.config.AE2TweaksConfig;
import fixdol.ae2tweaks.datagen.AE2TweaksDatagen;
import fixdol.ae2tweaks.network.PatternTagPackets;
import fixdol.ae2tweaks.pattern.PatternTags;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(AE2Tweaks.MODID)
public class AE2Tweaks {
    public static final String MODID = "ae2tweaks";

    public AE2Tweaks(IEventBus modEventBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, AE2TweaksConfig.CONFIG);
        PatternTags.COMPONENTS.register(modEventBus);
        modEventBus.addListener(PatternTagPackets::register);
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(AE2TweaksDatagen::gatherData);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> Upgrades.add(AEItems.SPEED_CARD, AEBlocks.CONDENSER, 8));
    }
}
