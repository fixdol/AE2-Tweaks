package fixdol.ae2tweaks;

import appeng.api.upgrades.Upgrades;
import appeng.core.definitions.AEBlocks;
import appeng.core.definitions.AEItems;
import fixdol.ae2tweaks.client.AE2TweaksClient;
import fixdol.ae2tweaks.config.AE2TweaksConfig;
import fixdol.ae2tweaks.datagen.AE2TweaksDatagen;
import fixdol.ae2tweaks.network.PatternTagPackets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(AE2Tweaks.MODID)
public class AE2Tweaks {
    public static final String MODID = "ae2tweaks";

    public AE2Tweaks(FMLJavaModLoadingContext context) {
        var modEventBus = context.getModEventBus();
        context.registerConfig(ModConfig.Type.COMMON, AE2TweaksConfig.CONFIG);
        PatternTagPackets.register();
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(AE2TweaksDatagen::gatherData);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            AE2TweaksClient.init(context);
        }
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> Upgrades.add(AEItems.SPEED_CARD, AEBlocks.CONDENSER, 8));
    }
}
