package net.mcreator.toamod;

import net.minecraft.world.item.Item;
import net.minecraft.world.entity.Entity;

import net.mcreator.toamod.ToaProperties;
import net.mcreator.toamod.ToaSkillHandler;
import net.mcreator.toamod.ToaRarity;

public abstract class Companion extends Item{
	private static final float COMPANION_TYPE_XP_FACTOR = 2;
	
	public final ToaProperties Stats;
	public final int MaxLevel;
	public final ToaSkillHandler.SkillType CompanionType;

	protected int Level = 0;
	protected ToaRarity Rarity;
	protected final ToaRarity MaxRarity;
	protected float XP = 0;
	protected float XPNeededForLevelUp = 0;

	protected final Entity EntityModel = null; //for now null until models for spawning while equiped

	protected final ToaProperties StatIncreases;
	protected final CompanionPerk[] Perks;

	protected Item PetItem;
	

	public Companion(ToaSkillHandler.SkillType type, ToaRarity baseRarity, ToaRarity maxRarity, ToaProperties statIncreases, int maxLevel, CompanionPerk[] perks){
		super(new Item.Properties().stacksTo(1).fireResistant());

		this.Stats = new ToaProperties("Companion", baseRarity);
		this.CompanionType = type;
		this.MaxLevel = maxLevel;
		this.StatIncreases = statIncreases;
		levelUp();
		
		this.Rarity = baseRarity;
		this.MaxRarity = maxRarity;
		this.Perks = perks;
	}

	public int getLevel(){
		return this.Level;
	}

	public float getXP(){
		return this.XP;
	}

	public float getXPNeededForLevelUp(){
		return this.XPNeededForLevelUp;
	}

	public void addXP(float xp, ToaSkillHandler.SkillType skillType){
		if (xp < 0 || skillType == null)
			return;

		this.XP += xp * ((skillType == CompanionType)? COMPANION_TYPE_XP_FACTOR : 1);

		if (this.XP >= this.XPNeededForLevelUp)
			levelUp();
	}

	private void levelUp() {
		//To-DO: make some level shit
		for (byte id : this.StatIncreases.getPresentIDs()){
			
		}
	}

	public void increaseRarity(){
		if (this.Rarity.ID >= this.MaxRarity.ID)
			return;
		
		this.Rarity = ToaRarity.getByID(this.Rarity.ID + 1);
		
	}
}
