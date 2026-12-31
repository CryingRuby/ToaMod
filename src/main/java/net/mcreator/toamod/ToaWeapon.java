package net.mcreator.toamod;

import net.minecraft.world.item.Item;

public abstract class ToaWeapon extends ToaReforgeable {
	public ToaWeapon() {
		super(
			new Item.Properties().stacksTo(1).fireResistant(), 
			ToaReforgeable.FLAG_REFORGE + ToaReforgeable.FLAG_ENCHANTABLE + ToaReforgeable.FLAG_SUP_ENCHANTABLE
		);
	}

	
}
