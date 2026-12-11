package net.claustra01.tfaura.datagen;

import com.google.gson.JsonObject;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class TFAuraFluidAssets implements DataProvider {
    private final PackOutput.PathProvider blockStates;
    private final PackOutput.PathProvider models;

    public TFAuraFluidAssets(PackOutput output) {
        this.blockStates = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "blockstates/fluid/metal");
        this.models = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "models/block/fluid/metal");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        final List<CompletableFuture<?>> futures = new ArrayList<>();
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            final String name = metal.getSerializedName();
            final ResourceLocation id = ResourceLocation.fromNamespaceAndPath("tfc", name);
            futures.add(DataProvider.saveStable(cache, blockState(name), blockStates.json(id)));
            futures.add(DataProvider.saveStable(cache, model(), models.json(id)));
        }
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "TerraFirmaAura fluid block states and models";
    }

    private static JsonObject blockState(String metal) {
        final JsonObject variant = new JsonObject();
        variant.addProperty("model", "tfc:block/fluid/metal/" + metal);
        final JsonObject variants = new JsonObject();
        variants.add("", variant);
        final JsonObject root = new JsonObject();
        root.add("variants", variants);
        return root;
    }

    private static JsonObject model() {
        final JsonObject textures = new JsonObject();
        textures.addProperty("particle", "block/lava_still");
        final JsonObject root = new JsonObject();
        root.add("textures", textures);
        return root;
    }
}
