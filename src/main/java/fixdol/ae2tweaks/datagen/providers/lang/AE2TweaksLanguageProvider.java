package fixdol.ae2tweaks.datagen.providers.lang;

import com.google.gson.JsonObject;
import fixdol.ae2tweaks.AE2Tweaks;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;

public final class AE2TweaksLanguageProvider implements DataProvider {
    private static final List<String> SPANISH_LOCALES = List.of("es_es", "es_mx", "es_ar");

    private final PackOutput output;
    private final Map<String, String> english = new TreeMap<>();
    private final Map<String, String> spanish = new TreeMap<>();

    public AE2TweaksLanguageProvider(PackOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        english.clear();
        spanish.clear();
        addTranslations();

        Path folder = output.getOutputFolder(PackOutput.Target.RESOURCE_PACK).resolve(AE2Tweaks.MODID)
                .resolve("lang");
        return CompletableFuture.allOf(
                save(cache, folder.resolve("en_us.json"), english),
                CompletableFuture.allOf(SPANISH_LOCALES.stream()
                        .map(locale -> save(cache, folder.resolve(locale + ".json"), spanish))
                        .toArray(CompletableFuture[]::new)));
    }

    @Override
    public String getName() {
        return "AE2 Tweaks Languages (en_us, es)";
    }

    private static CompletableFuture<?> save(CachedOutput cache, Path path, Map<String, String> entries) {
        JsonObject json = new JsonObject();
        entries.forEach(json::addProperty);
        return DataProvider.saveStable(cache, json, path);
    }

    private void both(String key, String en, String es) {
        put(english, key, en);
        put(spanish, key, es);
    }

    private void same(String key, String value) {
        both(key, value, value);
    }

    private static void put(Map<String, String> target, String key, String value) {
        if (target.put(key, value) != null) {
            throw new IllegalStateException("Duplicate language key " + key);
        }
    }

    private void section(String key, String en, String es) {
        both("ae2tweaks.configuration." + key, en, es);
        both("ae2tweaks.configuration." + key + ".button", "Edit", "Editar");
    }

    private void addTranslations() {
        keys();
        patternTerminal();
        config();
    }

    private void keys() {
        same("key.category.ae2tweaks.general", "AE2 Tweaks");
        both("key.ae2tweaks.choose_tag", "Choose ingredient tag", "Elegir tag del ingrediente");
    }

    private void patternTerminal() {
        both("gui.ae2tweaks.tag", "Any of %s", "Cualquiera de %s");
        both("gui.ae2tweaks.choose_tag", "[%s] to choose a tag (Shift: backwards)",
                "[%s] para elegir un tag (Shift: hacia atrás)");
        both("gui.ae2tweaks.substitutions.on", "Ingredients accept equivalent items and blocks (same material tag)",
                "Los ingredientes aceptan ítems y bloques equivalentes (mismo tag de material)");
        both("gui.ae2tweaks.substitutions.off", "Click to accept equivalent items and blocks",
                "Clic para aceptar ítems y bloques equivalentes");
        both("gui.ae2tweaks.fluid_substitutions.on", "Ingredients accept equivalent fluids (same tag)",
                "Los ingredientes aceptan líquidos equivalentes (mismo tag)");
        both("gui.ae2tweaks.fluid_substitutions.off", "Click to accept equivalent fluids",
                "Clic para aceptar líquidos equivalentes");
    }

    private void config() {
        both("ae2tweaks.configuration.title", "AE2 Tweaks Configuration", "Configuración de AE2 Tweaks");
        both("ae2tweaks.configuration.section.ae2tweaks.common.toml", "General settings", "Ajustes generales");
        both("ae2tweaks.configuration.section.ae2tweaks.common.toml.title", "AE2 Tweaks Configuration",
                "Configuración de AE2 Tweaks");
        section("color_applicator", "Color Applicator", "Aplicador de color");
        section("formation_plane", "Formation Plane", "Plano de formación");
        section("inscriber", "Inscriber", "Grabador");
        section("io_bus_port", "Import/Export Bus", "Bus de importación/exportación");
        section("io_port", "ME IO Port", "Puerto ME de entrada/salida");
        section("matter_cannon", "Matter Cannon", "Cañón de materia");
        section("molecular_assembler", "Molecular Assembler", "Ensamblador molecular");
        section("portable_cell", "Portable Cells", "Celdas portátiles");
        section("storage_bus", "Storage Bus", "Bus de almacenamiento");
        section("vibration_chamber", "Vibration Chamber", "Cámara de vibración");
        section("wireless_terminal_chamber", "Wireless Terminals", "Terminales inalámbricas");
        section("condenser", "Matter Condenser", "Condensador de materia");
        both("ae2tweaks.configuration.max_upgrades", "Upgrade slots", "Ranuras de mejora");
        both("ae2tweaks.configuration.bonus_per_speed_card", "Bonus per speed card",
                "Bonus por mejora de velocidad");
    }
}
