package net.claustra01.tfaura.datagen;

import net.claustra01.tfaura.TerraFirmaAura;
import net.claustra01.tfaura.metal.InfusedIronPart;
import net.claustra01.tfaura.metal.MetalForm;
import net.claustra01.tfaura.metal.TFAuraMetal;
import net.claustra01.tfaura.plant.AuraPlant;
import net.claustra01.tfaura.registry.TFAuraBlocks;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.minecraft.data.PackOutput;

public class TFAuraLang extends LanguageProvider {
    private final String language;

    public TFAuraLang(PackOutput output, String language) {
        super(output, TerraFirmaAura.MOD_ID, language);
        this.language = language;
    }

    @Override
    protected void addTranslations() {
        final boolean japanese = language.equals("ja_jp");
        for (TFAuraMetal metal : TFAuraMetal.VALUES) {
            final String metalName = japanese ? japaneseMetalName(metal) : englishMetalName(metal);
            for (MetalForm form : MetalForm.values()) {
                final String key = "item.tfaura.metal." + form.path() + "." + metal.getSerializedName();
                add(key, metalName + (japanese ? japaneseFormName(form) : " " + englishFormName(form)));
            }
            add("fluid.tfc.metal." + metal.getSerializedName(), (japanese ? "溶融" : "Molten ") + metalName);
        }
        for (AuraPlant plant : AuraPlant.VALUES) {
            add(TFAuraBlocks.plant(plant).get(), japanese ? japanesePlantName(plant) : englishPlantName(plant));
        }
        for (InfusedIronPart part : InfusedIronPart.values()) {
            add("item.tfaura.metal." + part.path() + ".infused_iron",
                japanese ? japanesePartName(part) : englishPartName(part));
        }
    }

    private static String englishMetalName(TFAuraMetal metal) {
        return switch (metal) {
            case INFUSED_IRON -> "Infused Iron";
            case TAINTED_GOLD -> "Tainted Gold";
            case SKY -> "Sky";
            case DEPTH -> "Depth";
        };
    }

    private static String japaneseMetalName(TFAuraMetal metal) {
        return switch (metal) {
            case INFUSED_IRON -> "魔力を帯びた鉄";
            case TAINTED_GOLD -> "穢れた金";
            case SKY -> "天空";
            case DEPTH -> "深淵";
        };
    }

    private static String englishFormName(MetalForm form) {
        return switch (form) {
            case INGOT -> "Ingot";
            case DOUBLE_INGOT -> "Double Ingot";
            case SHEET -> "Sheet";
            case DOUBLE_SHEET -> "Double Sheet";
            case ROD -> "Rod";
        };
    }

    private static String japaneseFormName(MetalForm form) {
        return switch (form) {
            case INGOT -> "インゴット";
            case DOUBLE_INGOT -> "二重インゴット";
            case SHEET -> "板";
            case DOUBLE_SHEET -> "二重板";
            case ROD -> "棒";
        };
    }

    private static String englishPlantName(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> "Aura Bloom";
            case AURA_CACTUS -> "Aura Cactus";
            case AURA_MUSHROOM -> "Aura Mushroom";
            case CRIMSON_AURA_MUSHROOM -> "Crimson Aura Fungus";
            case WARPED_AURA_MUSHROOM -> "Warped Aura Fungus";
        };
    }

    private static String japanesePlantName(AuraPlant plant) {
        return switch (plant) {
            case AURA_BLOOM -> "オーラブルーム";
            case AURA_CACTUS -> "オーラサボテン";
            case AURA_MUSHROOM -> "オーラキノコ";
            case CRIMSON_AURA_MUSHROOM -> "真紅のオーラキノコ";
            case WARPED_AURA_MUSHROOM -> "歪んだオーラキノコ";
        };
    }

    private static String englishPartName(InfusedIronPart part) {
        return switch (part) {
            case PICKAXE_HEAD -> "Infused Iron Pickaxe Head";
            case AXE_HEAD -> "Infused Iron Axe Head";
            case SHOVEL_HEAD -> "Infused Iron Shovel Head";
            case HOE_HEAD -> "Infused Iron Hoe Head";
            case SWORD_BLADE -> "Infused Iron Sword Blade";
            case UNFINISHED_HELMET -> "Unfinished Infused Iron Helmet";
            case UNFINISHED_CHESTPLATE -> "Unfinished Infused Iron Chestplate";
            case UNFINISHED_GREAVES -> "Unfinished Infused Iron Greaves";
            case UNFINISHED_BOOTS -> "Unfinished Infused Iron Boots";
        };
    }

    private static String japanesePartName(InfusedIronPart part) {
        return switch (part) {
            case PICKAXE_HEAD -> "魔力を帯びた鉄のツルハシ頭";
            case AXE_HEAD -> "魔力を帯びた鉄の斧頭";
            case SHOVEL_HEAD -> "魔力を帯びた鉄のシャベル頭";
            case HOE_HEAD -> "魔力を帯びた鉄のクワ頭";
            case SWORD_BLADE -> "魔力を帯びた鉄の剣の刃";
            case UNFINISHED_HELMET -> "未完成の魔力を帯びた鉄の兜";
            case UNFINISHED_CHESTPLATE -> "未完成の魔力を帯びた鉄の胸甲";
            case UNFINISHED_GREAVES -> "未完成の魔力を帯びた鉄の脚甲";
            case UNFINISHED_BOOTS -> "未完成の魔力を帯びた鉄の靴";
        };
    }
}
