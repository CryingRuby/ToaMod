
package net.mcreator.toamod.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

import net.mcreator.toamod.ToaRarity;
import net.mcreator.toamod.RuneType;

public class RuneItem extends Item {
	public RuneItem() {
		super(new Item.Properties().stacksTo(64).rarity(Rarity.COMMON));
	}

	public RuneType runeType;
	public ToaRarity rarity;

	public static void saveRuneDataToNbt(ItemStack item) {

	}

	public static void readRuneDataFromNbt(ItemStack item) {

	}

	public ItemStack createRuneItem() {
		return ItemStack.EMPTY;
	}
}
