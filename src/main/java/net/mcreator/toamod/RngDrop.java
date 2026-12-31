package net.mcreator.toamod;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.ImmutablePair;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;

import net.mcreator.toamod.init.ToamodModItems;

public enum RngDrop {
	ILLFANG_GOBLIN_SPICES(		ToamodModItems.GOBLIN_EGG_SPICES.get(), 	BossType.ILLFANG, 	DropTier.TIER_1, 	100_000), 
		ILLFANG_CUTLASS(		ToamodModItems.ILLFANGS_CUTLASS.get(), 		BossType.ILLFANG, 	DropTier.TIER_1, 	32_500), 
	ILLFANG_RARE_RUNE(			ToamodModItems.RUNE.get(), 					BossType.ILLFANG, 	DropTier.TIER_2, 	12_500, 	new ImmutablePair(ToaRarity.NbtKey, ToaRarity.RARE.ID), 	ToaRarity.RARE.Prefix + ToaRarity.RARE.Name+" Rune"), 
	ILLFANG_UNCOMMON_RUNE(		ToamodModItems.RUNE.get(), 					BossType.ILLFANG, 	DropTier.TIER_1, 	7_500, 		new ImmutablePair(ToaRarity.NbtKey, ToaRarity.UNCOMMON.ID), ToaRarity.UNCOMMON.Prefix + ToaRarity.UNCOMMON.Name+" Rune"), 
	ILLFANG_RED_GOBLIN_SCALE(	ToamodModItems.RED_GOBLIN_SCALE.get(), 		BossType.ILLFANG, 	DropTier.TIER_1, 	6_666), 
	ILLFANG_TIER_1_KEY(			ToamodModItems.BOSS_KEY_TIER_1.get(), 		BossType.ILLFANG, 	DropTier.TIER_1, 	35_000), 
	ILLFANG_TIER_2_KEY(			ToamodModItems.BOSS_KEY_TIER_2.get(), 		BossType.ILLFANG, 	DropTier.TIER_2, 	70_000), 
	ILLFANG_TIER_3_KEY(			ToamodModItems.BOSS_KEY_TIER_3.get(), 		BossType.ILLFANG, 	DropTier.TIER_3, 	200_000);

	//VOIDGLOOM_EYE_OF_THE_VOID()

	RngDrop(Item item, BossType fromBoss, DropTier tier, int rngMeterNeeded) {
		this(item, fromBoss, tier, rngMeterNeeded, null, null);
	}

	RngDrop(Item item, BossType fromBoss, DropTier tier, int rngMeterNeeded, String displayName) {
		this(item, fromBoss, tier, rngMeterNeeded, null, displayName);
	}


	RngDrop(Item item, BossType fromBoss, DropTier tier, int rngMeterNeeded, Pair<String, Integer> extraNbt, String displayName) {
		DropItem = item;
		FromBoss = fromBoss;
		MinTier = tier;
		RngMeterNeeded = rngMeterNeeded;
		ExtraNbt = extraNbt;
		DisplayName = displayName;
	}

	public enum BossType {
		ILLFANG, VOIDGLOOM;
	}

	private final Item DropItem;
	private final Pair<String, Integer> ExtraNbt;
	private final String DisplayName;

	public final BossType FromBoss;
	public final DropTier MinTier;
	public final int RngMeterNeeded;

	public static RngDrop getByItemId(int itemId, BossType fromBoss) {
		RngDrop[] drops = switch (fromBoss) {
			case ILLFANG -> getIllfangDrops();
			case VOIDGLOOM -> getVoidgloomDrops();
			default -> null;
		};
		if (drops == null)
			return null;
		for (RngDrop drop : drops) {
			if (Item.getId(drop.DropItem) == itemId)
				return drop;
		}

		return null;
	}

	public static RngDrop[] getIllfangDrops() {
		return new RngDrop[]{ILLFANG_GOBLIN_SPICES, ILLFANG_CUTLASS, ILLFANG_RARE_RUNE, ILLFANG_UNCOMMON_RUNE, ILLFANG_RED_GOBLIN_SCALE, ILLFANG_TIER_1_KEY, ILLFANG_TIER_2_KEY, ILLFANG_TIER_3_KEY};
	}

	public static RngDrop[] getVoidgloomDrops() {
		return new RngDrop[]{};
	}

	public int getItemId() {
		return Item.getId(DropItem);
	}

	public boolean hasExtraNbt() {
		return ExtraNbt != null;
	}

	public ItemStack getItem() {
		ItemStack result = new ItemStack(DropItem);

		if (ExtraNbt != null)
			result.getOrCreateTag().putInt(ExtraNbt.getKey(), ExtraNbt.getValue());

		if (DisplayName != null){
			result.setHoverName(Component.literal(DisplayName));
		}

		//System.out.println("rarity-"+result.getItem()+": " + result.getOrCreateTag().getDouble("rarity"));

		return result;
	}

	public boolean isSameDropItem(ItemStack item) {
		boolean isSame = Item.getId(item.getItem()) == getItemId();

		if (ExtraNbt != null && isSame) {
			return item.getOrCreateTag().contains(ExtraNbt.getKey()) && item.getOrCreateTag().getInt(ExtraNbt.getKey()) == ExtraNbt.getValue();
		}

		return isSame;
	}

}
