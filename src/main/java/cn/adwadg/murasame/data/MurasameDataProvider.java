package cn.adwadg.murasame.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MurasameDataProvider implements DataProvider {

    private final PackOutput output;

    public MurasameDataProvider(FabricDataOutput output) {
        this.output = output;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Path root = output.getOutputFolder(PackOutput.Target.DATA_PACK);
        List<CompletableFuture<?>> writes = new ArrayList<>();

        writes.add(DataProvider.saveStable(cache, shrineStructure(),
                root.resolve("murasame/worldgen/structure/shrine.json")));
        writes.add(DataProvider.saveStable(cache, shrineStructureSet(),
                root.resolve("murasame/worldgen/structure_set/shrine.json")));
        writes.add(DataProvider.saveStable(cache, shrineTemplatePool(),
                root.resolve("murasame/worldgen/template_pool/shrine/start_pool.json")));
        writes.add(DataProvider.saveStable(cache, murasamemaru(),
                root.resolve("murasame/slashblade/named_blades/murasamemaru.json")));
        writes.add(DataProvider.saveStable(cache, murasamemaruAwakened(),
                root.resolve("murasame/slashblade/named_blades/murasamemaru_awakened.json")));
        writes.add(DataProvider.saveStable(cache, getMurasameAdvancement(),
                root.resolve("murasame/advancement/get_murasame.json")));

        return CompletableFuture.allOf(writes.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Murasame Datapack";
    }

    private static JsonObject shrineStructure() {
        JsonObject json = new JsonObject();
        json.addProperty("type", "minecraft:jigsaw");

        JsonArray biomes = new JsonArray();
        biomes.add("minecraft:cherry_grove");
        json.add("biomes", biomes);

        json.addProperty("step", "surface_structures");
        json.add("spawn_overrides", new JsonObject());
        json.addProperty("terrain_adaptation", "beard_thin");
        json.addProperty("start_pool", "murasame:shrine/start_pool");
        json.addProperty("size", 1);

        JsonObject startHeight = new JsonObject();
        startHeight.addProperty("absolute", 0);
        json.add("start_height", startHeight);

        json.addProperty("project_start_to_heightmap", "WORLD_SURFACE_WG");
        json.addProperty("max_distance_from_center", 80);
        json.addProperty("use_expansion_hack", false);
        return json;
    }

    private static JsonObject shrineStructureSet() {
        JsonObject structure = new JsonObject();
        structure.addProperty("structure", "murasame:shrine");
        structure.addProperty("weight", 5);

        JsonArray structures = new JsonArray();
        structures.add(structure);

        JsonObject placement = new JsonObject();
        placement.addProperty("type", "minecraft:random_spread");
        placement.addProperty("spacing", 16);
        placement.addProperty("separation", 8);
        placement.addProperty("salt", 123456789);

        JsonObject json = new JsonObject();
        json.add("structures", structures);
        json.add("placement", placement);
        return json;
    }

    private static JsonObject shrineTemplatePool() {
        JsonObject element = new JsonObject();
        element.addProperty("location", "murasame:shrine");
        element.addProperty("processors", "minecraft:empty");
        element.addProperty("projection", "rigid");
        element.addProperty("element_type", "minecraft:single_pool_element");

        JsonObject entry = new JsonObject();
        entry.addProperty("weight", 1);
        entry.add("element", element);

        JsonArray elements = new JsonArray();
        elements.add(entry);

        JsonObject json = new JsonObject();
        json.addProperty("name", "murasame:shrine/start_pool");
        json.addProperty("fallback", "minecraft:empty");
        json.add("elements", elements);
        return json;
    }

    private static JsonObject murasamemaru() {
        JsonArray enchantments = new JsonArray();
        enchantments.add(enchantment("minecraft:sharpness", 5));
        enchantments.add(enchantment("minecraft:fire_aspect", 2));

        return namedBlade("murasame:murasamemaru",
                "murasame:models/murasame/murasamemaru.obj",
                "murasame:models/murasame/murasamemaru.png",
                18.0F, 150, "slashblade:wave_edge", 0xFF3333FF, new JsonArray(), enchantments);
    }

    private static JsonObject murasamemaruAwakened() {
        JsonArray enchantments = new JsonArray();
        enchantments.add(enchantment("minecraft:smite", 25));
        enchantments.add(enchantment("minecraft:sharpness", 10));
        enchantments.add(enchantment("minecraft:fire_aspect", 3));
        enchantments.add(enchantment("minecraft:unbreaking", 10));

        JsonArray specialEffects = new JsonArray();
        specialEffects.add("murasame:murasame_blessing");

        return namedBlade("murasame:murasamemaru_awakened",
                "murasame:models/murasame/murasamemaru_awakened.obj",
                "murasame:models/murasame/murasamemaru_awakened.png",
                35.0F, 300, "murasame:spatial_slash", 0xFF3333FF, specialEffects, enchantments);
    }

    private static JsonObject namedBlade(String name, String model, String texture, float attack, int maxDamage,
                                         String slashArt, int summonColor, JsonArray specialEffects,
                                         JsonArray enchantments) {
        JsonArray swordType = new JsonArray();
        swordType.add("bewitched");

        JsonObject properties = new JsonObject();
        properties.addProperty("attack_base", attack);
        properties.addProperty("max_damage", maxDamage);
        properties.addProperty("slash_art", slashArt);
        properties.add("special_effects", specialEffects);
        properties.add("sword_type", swordType);

        JsonObject render = new JsonObject();
        render.addProperty("carry_type", "default");
        render.addProperty("model", model);
        render.addProperty("texture", texture);
        render.addProperty("summon_sword_color", summonColor);

        JsonObject json = new JsonObject();
        json.add("enchantments", enchantments);
        json.addProperty("item", "slashblade:slashblade");
        json.addProperty("name", name);
        json.add("properties", properties);
        json.add("render", render);
        json.addProperty("creativeGroup", "slashblade:slashblade");
        return json;
    }

    private static JsonObject enchantment(String id, int level) {
        JsonObject json = new JsonObject();
        json.addProperty("id", id);
        json.addProperty("lvl", level);
        return json;
    }

    private static JsonObject getMurasameAdvancement() {
        JsonObject criterion = new JsonObject();
        criterion.addProperty("trigger", "minecraft:impossible");

        JsonObject criteria = new JsonObject();
        criteria.add("obtained_from_stone", criterion);

        JsonObject icon = new JsonObject();
        icon.addProperty("id", "slashblade:slashblade");

        JsonObject display = new JsonObject();
        display.addProperty("announce_to_chat", true);
        display.add("description", translatable("advancements.murasame.get_murasame.description"));
        display.addProperty("frame", "challenge");
        display.addProperty("hidden", false);
        display.add("icon", icon);
        display.addProperty("show_toast", true);
        display.add("title", translatable("advancements.murasame.get_murasame.title"));

        JsonArray requirement = new JsonArray();
        requirement.add("obtained_from_stone");
        JsonArray requirements = new JsonArray();
        requirements.add(requirement);

        JsonObject json = new JsonObject();
        json.add("criteria", criteria);
        json.add("display", display);
        json.add("requirements", requirements);
        json.addProperty("sends_telemetry_event", true);
        return json;
    }

    private static JsonObject translatable(String key) {
        JsonObject json = new JsonObject();
        json.addProperty("translate", key);
        return json;
    }
}
