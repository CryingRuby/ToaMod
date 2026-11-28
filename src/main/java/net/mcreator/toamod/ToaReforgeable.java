package net.mcreator.toamod;

import net.minecraft.world.item.Item;
import net.minecraft.nbt.Tag;

public abstract class ToaReforgeable extends Item {
	public static final int FLAG_REFORGE = 			0b000000001;
	public static final int FLAG_RUNES =			0b000000010;
	public static final int FLAG_ENCHANTABLE =		0b000000100;
	public static final int FLAG_SUP_ENCHANTABLE =	0b000001000;
	public static final int FLAG_STACKABLE = 		0b000010000;
	public static final int FLAG_STARS = 			0b000100000;
	public static final int FLAG_PRESTIGE = 		0b0010000000;
	//public static final int FLAG_ATTRIBUTES = 	0b0100000000;
	//public static final int FLAG_ATTRIBUTES = 	0b1000000000;

	public static final int FLAG_ALL = 				0b111111111;

	protected ToaProperties toaProperties;
	public RuneSlot[] runeSlots;
	public ReforgeType reforge;
	public String stackableType;
	public int stackableEnhancement; //Grindstones for weapons, Refinement for pickaxes, Hardened Scale for Armor, etc..
	public int stars;

	public int prestige;     //--  prestige like kuudra armor (burning, fiery, infernal, etc..)
	//public Attribute[] attributes = new Attribute[2];    -- or something like this
	//public List<Integer> augmentations; //idk yet
	
	public final int reforgeFlag;

	public ToaReforgeable(Item.Properties props){
		this(props, 0);
	}
	
	public ToaReforgeable(Item.Properties props, int reforgeFlag) {
		super(props);
		this.reforgeFlag = reforgeFlag;
	}

	@Override
	public int getEnchantmentValue() {
		return 0;
	}

	public ToaProperties getProperties(){
		return this.toaProperties;
	}
}
