package com.sandevistanmod.tool;

import com.sandevistanmod.SandevistanMod;
import com.sandevistanmod.registry.ModRegistries;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

/** Ferramentas de Aco (nivel entre ferro e diamante, mais perto do ferro) e Ciber (nivel de diamante, 4 modulos, sem encantar). */
public final class ModTools {
    private ModTools() {}

    /** Marca as ferramentas Ciber: aceitam 4 modulos na Mesa de Upgrades e nao podem ser encantadas. */
    public interface Cyber {}

    public static final TagKey<Item> STEEL_REPAIR =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "repair/steel"));
    public static final TagKey<Item> CYBER_REPAIR =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "repair/steel"));

    public static final TagKey<Item> TITANIUM_REPAIR =
            TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SandevistanMod.MODID, "repair/titanium"));

    /** Titanio: nivel do diamante. */
    public static final ToolMaterial TITANIUM = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 1561, 8.0f, 3.0f, 10, TITANIUM_REPAIR);
    // aco nao quebra obsidiana (como o ferro); Ciber tem o nivel da netherite
    public static final ToolMaterial STEEL = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 450, 6.5f, 2.5f, 12, STEEL_REPAIR);
    public static final ToolMaterial STEEL_MACE = new ToolMaterial(BlockTags.INCORRECT_FOR_IRON_TOOL, 600, 6.5f, 2.5f, 12, STEEL_REPAIR);
    // valor de encantamento 1 (a Ciber nao pode ser encantada: supportsEnchantment devolve false)
    public static final ToolMaterial CYBER = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0f, 4.0f, 1, CYBER_REPAIR);
    public static final ToolMaterial CYBER_MACE = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2031, 9.0f, 4.0f, 1, CYBER_REPAIR);

    private static Item.Properties trident(Item.Properties p, int uses, double dmg) {
        return p.durability(uses).rarity(net.minecraft.world.item.Rarity.UNCOMMON)
                .attributes(net.minecraft.world.item.component.ItemAttributeModifiers.builder()
                        .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE,
                                new net.minecraft.world.entity.ai.attributes.AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID, dmg,
                                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                                net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                        .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED,
                                new net.minecraft.world.entity.ai.attributes.AttributeModifier(Item.BASE_ATTACK_SPEED_ID, -2.9,
                                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE),
                                net.minecraft.world.entity.EquipmentSlotGroup.MAINHAND)
                        .build())
                .component(DataComponents.TOOL, TridentItem.createToolProperties());
    }

    // ---------------- Titanio ----------------
    public static Item titaniumSword(Item.Properties p) { return new Item(p.sword(TITANIUM, 3, -2.4f)); }
    public static Item titaniumPick(Item.Properties p) { return new Item(p.pickaxe(TITANIUM, 1.0f, -2.8f)); }
    public static Item titaniumAxe(Item.Properties p) { return new AxeItem(TITANIUM, 6.0f, -3.1f, p); }
    public static Item titaniumShovel(Item.Properties p) { return new ShovelItem(TITANIUM, 1.5f, -3.0f, p); }
    public static Item titaniumHoe(Item.Properties p) { return new HoeItem(TITANIUM, -2.0f, -1.0f, p); }

    // ---------------- Aco ----------------
    public static Item steelSword(Item.Properties p) { return new Item(p.sword(STEEL, 3, -2.4f)); }
    public static Item steelPick(Item.Properties p) { return new Item(p.pickaxe(STEEL, 1.0f, -2.8f)); }
    public static Item steelAxe(Item.Properties p) { return new AxeItem(STEEL, 6.0f, -3.1f, p); }
    public static Item steelShovel(Item.Properties p) { return new ShovelItem(STEEL, 1.5f, -3.0f, p); }
    public static Item steelHoe(Item.Properties p) { return new HoeItem(STEEL, -2.0f, -1.0f, p); }
    public static Item steelBow(Item.Properties p) { return new BowItem(p.durability(440)); }
    public static Item steelCrossbow(Item.Properties p) { return new CrossbowItem(p.durability(540)); }
    // vanilla: arco 384, besta 465, tridente 250 (maca/tridente ~10% mais dano base)
    public static Item steelTrident(Item.Properties p) { return new TridentItem(trident(p, 400, 7.8)); }
    public static Item steelMace(Item.Properties p) { return new Mace(STEEL_MACE, p); }

    /** Flecha de aco: +25% de dano, atravessa 1 mob e serve em qualquer arco/besta. */
    public static class SteelArrow extends ArrowItem {
        public SteelArrow(Item.Properties p) {
            super(p);
        }

        @Override
        public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, ItemStack weapon) {
            AbstractArrow a = super.createArrow(level, ammo, shooter, weapon);
            a.setBaseDamage(2.0 * 1.25);
            try {
                java.lang.reflect.Method m = AbstractArrow.class.getDeclaredMethod("setPierceLevel", byte.class);
                m.setAccessible(true);
                m.invoke(a, (byte) 1);
            } catch (ReflectiveOperationException | RuntimeException ex) {
                // sem perfuracao se o metodo nao existir
            }
            return a;
        }
    }

    public static class Mace extends AxeItem {
        // a maca age como um machado (sem o golpe esmagador) e quebra escudos
        public Mace(ToolMaterial t, Item.Properties p) {
            super(t, 7.0f, -3.2f, p);
        }
    }

    private static boolean no(Holder<Enchantment> e) {
        return false;
    }

    // ---------------- Ciber (nao encantaveis, 4 modulos) ----------------
    public static class CySword extends Item implements Cyber {
        public CySword(Item.Properties p) { super(p.sword(CYBER, 3, -2.4f)); }
        public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return no(e); }
    }

    public static class CyPick extends Item implements Cyber {
        public CyPick(Item.Properties p) { super(p.pickaxe(CYBER, 1.0f, -2.8f)); }
        public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return no(e); }
    }

    public static class CyAxe extends AxeItem implements Cyber {
        public CyAxe(Item.Properties p) { super(CYBER, 6.0f, -3.1f, p); }
        public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return no(e); }
    }

    public static class CyShovel extends ShovelItem implements Cyber {
        public CyShovel(Item.Properties p) { super(CYBER, 1.5f, -3.0f, p); }
        public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return no(e); }
    }

    public static class CyHoe extends HoeItem implements Cyber {
        public CyHoe(Item.Properties p) { super(CYBER, -2.0f, -1.0f, p); }
        public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return no(e); }
    }

    public static class CyBow extends BowItem implements Cyber {
        public CyBow(Item.Properties p) { super(p.durability(900)); }
        public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return no(e); }
    }

    public static class CyCrossbow extends CrossbowItem implements Cyber {
        public CyCrossbow(Item.Properties p) { super(p.durability(900)); }
        public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return no(e); }
    }

    public static class CyTrident extends TridentItem implements Cyber {
        public CyTrident(Item.Properties p) { super(trident(p, 900, 8.4)); }
        public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return no(e); }
    }

    public static class CyMace extends Mace implements Cyber {
        public CyMace(Item.Properties p) { super(CYBER_MACE, p); }
        public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return no(e); }
    }
}
