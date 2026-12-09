package io.github.hadron13.petrochem.data.recipe;

import com.simibubi.create.api.data.recipe.CrushingRecipeGen;
import io.github.hadron13.petrochem.Petrochem;
import io.github.hadron13.petrochem.register.PetrochemItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class PetrochemCrushingRecipeGen extends CrushingRecipeGen {

    GeneratedRecipe COAL_GRINDING = create("coal_grinding", b -> b
            .require(Items.COAL)
            .output(PetrochemItems.CARBON_DUST)
    );

    public PetrochemCrushingRecipeGen(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, Petrochem.MODID);
    }
}
