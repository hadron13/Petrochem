package io.github.hadron13.petrochem.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.simibubi.create.foundation.utility.FilesHelper;
import com.tterrag.registrate.providers.ProviderType;
import io.github.hadron13.petrochem.Petrochem;
import io.github.hadron13.petrochem.data.recipe.*;
import io.github.hadron13.petrochem.ponder.PetrochemPonderPlugin;
import net.createmod.ponder.foundation.PonderIndex;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

public class PetrochemDatagen {

    public static void gatherDataHighPriority(GatherDataEvent event) {
        if (event.getMods().contains(Petrochem.MODID))
            addExtraRegistrateData();
    }

    public static void gatherData(GatherDataEvent event) {
        if (!event.getMods().contains(Petrochem.MODID))
            return;
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        PetrochemGeneratedEntriesProvider generatedEntriesProvider = new PetrochemGeneratedEntriesProvider(output, lookupProvider);
        lookupProvider = generatedEntriesProvider.getRegistryProvider();
        generator.addProvider(event.includeServer(), generatedEntriesProvider);



        generator.addProvider(event.includeServer(), new PetrochemStandardRecipeGen(output, lookupProvider));
        generator.addProvider(event.includeServer(), new PetrochemMechanicalCraftingRecipeGen(output, lookupProvider));

        generator.addProvider(event.includeServer(), new PetrochemGasolineEngineRecipeGen(output, lookupProvider));
        generator.addProvider(event.includeServer(), new PetrochemDieselEngineRecipeGen(output, lookupProvider));
        generator.addProvider(event.includeServer(), new PetrochemTurbineRecipeGen(output, lookupProvider));

        generator.addProvider(event.includeServer(), new PetrochemPumpjackRecipeGen(output, lookupProvider));
        generator.addProvider(event.includeServer(), new PetrochemElectrolyzingRecipeGen(output, lookupProvider));
        generator.addProvider(event.includeServer(), new PetrochemMixingRecipeGen(output, lookupProvider));
        generator.addProvider(event.includeServer(), new PetrochemCrushingRecipeGen(output, lookupProvider));
        generator.addProvider(event.includeServer(), new PetrochemDistillingRecipeGen(output, lookupProvider));
        generator.addProvider(event.includeServer(), new PetrochemSpoutingRecipeGen(output, lookupProvider));
        generator.addProvider(event.includeServer(), new PetrochemPressingRecipeGen(output, lookupProvider));

        generator.addProvider(event.includeServer(), new PetrochemCompactingRecipeGen(output, lookupProvider));

    }

    private static void addExtraRegistrateData() {

        Petrochem.registrate().addDataGenerator(ProviderType.LANG, provider -> {
            BiConsumer<String, String> langConsumer = provider::add;

            provideDefaultLang("interface", langConsumer);
            provideDefaultLang("tooltips", langConsumer);
            providePonderLang(langConsumer);
        });
    }

    private static void provideDefaultLang(String fileName, BiConsumer<String, String> consumer) {
        String path = "assets/petrochem/lang/default/" + fileName + ".json";
        JsonElement jsonElement = FilesHelper.loadJsonResource(path);
        if (jsonElement == null) {
            throw new IllegalStateException(String.format("Could not find default lang file: %s", path));
        }
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue().getAsString();
            consumer.accept(key, value);
        }
    }

    private static void providePonderLang(BiConsumer<String, String> consumer) {
        // Register this since FMLClientSetupEvent does not run during datagen
        PonderIndex.addPlugin(new PetrochemPonderPlugin());

        PonderIndex.getLangAccess().provideLang(Petrochem.MODID, consumer);
    }
}
