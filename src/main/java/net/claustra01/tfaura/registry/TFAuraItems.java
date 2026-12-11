package net.claustra01.tfaura.registry;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.plant.AuraPlant;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public final class TFAuraItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(TerraFirmaAura.MOD_ID);

    public static final Map<TFAuraMetal, Map<MetalForm, DeferredItem<Item>>> METAL_ITEMS = registerMetalItems();
    public static final Map<InfusedIronPart, DeferredItem<Item>> INFUSED_IRON_PARTS = registerInfusedIronParts();

    static {
        registerPlantItems();
    }

    private TFAuraItems() {
    }

    public static DeferredItem<Item> metal(TFAuraMetal metal, MetalForm form) {
        return METAL_ITEMS.get(metal).get(form);
    }

    public static DeferredItem<Item> infusedIronPart(InfusedIronPart part) {
        return INFUSED_IRON_PARTS.get(part);
    }

    private static Map<TFAuraMetal, Map<MetalForm, DeferredItem<Item>>> registerMetalItems() {
        final Map<TFAuraMetal, Map<MetalForm, DeferredItem<Item>>> items = new EnumMap<>(TFAuraMetal.class);
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            final Map<MetalForm, DeferredItem<Item>> forms = new EnumMap<>(MetalForm.class);
            for (MetalForm form : MetalForm.values()) {
                forms.put(form, ITEMS.register("metal/" + form.path() + "/" + metal.getSerializedName(),
                    () -> form.itemType().create(metal)));
            }
            items.put(metal, Collections.unmodifiableMap(forms));
        }
        return Collections.unmodifiableMap(items);
    }

    private static void registerPlantItems() {
        for (AuraPlant plant : AuraPlant.VALUES) {
            ITEMS.register(plant.path(), () -> new BlockItem(TFAuraBlocks.plant(plant).get(), new Item.Properties()));
        }
    }

    private static Map<InfusedIronPart, DeferredItem<Item>> registerInfusedIronParts() {
        final Map<InfusedIronPart, DeferredItem<Item>> parts = new EnumMap<>(InfusedIronPart.class);
        for (InfusedIronPart part : InfusedIronPart.values()) {
            parts.put(part, ITEMS.register("metal/" + part.path() + "/infused_iron",
                () -> part.itemType().create(TFAuraMetal.INFUSED_IRON)));
        }
        return Collections.unmodifiableMap(parts);
    }
}
