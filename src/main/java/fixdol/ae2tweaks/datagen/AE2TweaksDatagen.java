package fixdol.ae2tweaks.datagen;

import fixdol.ae2tweaks.datagen.providers.lang.AE2TweaksLanguageProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class AE2TweaksDatagen {
    private AE2TweaksDatagen() {
    }

    public static void gatherData(GatherDataEvent event) {
        var generator = event.getGenerator();
        generator.addProvider(event.includeClient(), new AE2TweaksLanguageProvider(generator.getPackOutput()));
    }
}
