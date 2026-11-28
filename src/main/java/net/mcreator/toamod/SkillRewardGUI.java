package net.mcreator.toamod;

import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.BlockPos;

import net.mcreator.toamod.world.inventory.SkillsMenuMenu;
import net.mcreator.toamod.network.ToamodModVariables;
import net.mcreator.toamod.init.ToamodModItems;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.HashMap;
import net.minecraft.world.MenuProvider;

public abstract class SkillRewardGUI extends ToaAbstractContainerRemovable {
	private final ToaSkillHandler.SkillType skillType;
	protected final Map<Integer, Slot> customSlots = new HashMap<>();
	protected IItemHandler internal;
	protected ContainerLevelAccess access = ContainerLevelAccess.NULL;

	public int x, y, z;
	public final Level world;
	public final Player entity;

	public SkillRewardGUI(@Nullable MenuType<?> menuType, Inventory inv, int id, FriendlyByteBuf extraData, ToaSkillHandler.SkillType _skillType) {
		super(menuType, id, 27);
		this.skillType = _skillType;
		this.entity = inv.player;
		this.world = inv.player.level();
		this.internal = new ItemStackHandler(slotCount);
		BlockPos pos = null;
		if (extraData != null) {
			pos = extraData.readBlockPos();
			this.x = pos.getX();
			this.y = pos.getY();
			this.z = pos.getZ();
			access = ContainerLevelAccess.create(world, pos);
		}

		initSlots(inv);
	}

	private void initSlots(Inventory inv) {
		//first collumn
		for (int i = 0; i < 4; i++) {
			final int setSlot = i;
			this.customSlots.put(i, this.addSlot(new SlotItemHandler(internal, i, 9, 8 + 18 * i) {
				private final int slot = setSlot;

				@Override
				public boolean mayPickup(Player entity) {
					return false;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}
			}));
		}
		this.customSlots.put(4, this.addSlot(new SlotItemHandler(internal, 4, 27, 62) {
			private final int slot = 4;

			@Override
			public boolean mayPickup(Player entity) {
				return false;
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		}));
		//second collumn
		for (int i = 0; i < 4; i++) {
			final int setSlot = 5 + i;
			this.customSlots.put(5 + i, this.addSlot(new SlotItemHandler(internal, setSlot, 45, 62 - 18 * i) {
				private final int slot = setSlot;

				@Override
				public boolean mayPickup(Player entity) {
					return false;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}
			}));
		}
		this.customSlots.put(9, this.addSlot(new SlotItemHandler(internal, 9, 63, 8) {
			private final int slot = 9;

			@Override
			public boolean mayPickup(Player entity) {
				return false;
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		}));
		//3rd collum
		for (int i = 0; i < 4; i++) {
			final int setSlot = 10 + i;
			this.customSlots.put(10 + i, this.addSlot(new SlotItemHandler(internal, setSlot, 81, 8 + 18 * i) {
				private final int slot = setSlot;

				@Override
				public boolean mayPickup(Player entity) {
					return false;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}
			}));
		}
		this.customSlots.put(14, this.addSlot(new SlotItemHandler(internal, 14, 99, 62) {
			private final int slot = 14;

			@Override
			public boolean mayPickup(Player entity) {
				return false;
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		}));
		//4th collumn
		for (int i = 0; i < 4; i++) {
			final int setSlot = 15 + i;
			this.customSlots.put(15 + i, this.addSlot(new SlotItemHandler(internal, setSlot, 117, 62 - 18 * i) {
				private final int slot = setSlot;

				@Override
				public boolean mayPickup(Player entity) {
					return false;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}
			}));
		}
		this.customSlots.put(19, this.addSlot(new SlotItemHandler(internal, 19, 135, 8) {
			private final int slot = 19;

			@Override
			public boolean mayPickup(Player entity) {
				return false;
			}

			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}
		}));
		//5th collumn (last, +2 slots)
		for (int i = 0; i < 6; i++) {
			final int setSlot = 20 + i;
			this.customSlots.put(20 + i, this.addSlot(new SlotItemHandler(internal, setSlot, 153, 8 + 18 * i) {
				private final int slot = setSlot;

				@Override
				public boolean mayPickup(Player entity) {
					return false;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}
			}));
		}
		//Back slot
		this.customSlots.put(26, this.addSlot(new SlotItemHandler(internal, 26, 81, 98) {
			private final int slot = 26;

			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public void onTake(Player entity, ItemStack stack) {
				super.onTake(entity, stack);
				slotChanged();
			}
		}));
		for (int si = 0; si < 3; ++si)
			for (int sj = 0; sj < 9; ++sj)
				this.addSlot(new Slot(inv, sj + (si + 1) * 9, 1 + 8 + sj * 18, 40 + 84 + si * 18));
		for (int si = 0; si < 9; ++si)
			this.addSlot(new Slot(inv, si, 1 + 8 + si * 18, 40 + 142));
		refreshVisualItems();
	}

	protected ToaSkillHandler.SkillType getSkillType() {
		return this.skillType;
	}

	private void refreshVisualItems() {
		System.out.println("refresh VItems, skill null? " + (this.skillType == null) + "world clientside? " + world.isClientSide());
		if (this.skillType == null)
			return;
	
		System.out.println("skill not null");
		ToamodModVariables.PlayerVariables capability = (entity.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables()));
		int skillLvl = 0;
		double skillXp = 0.0;
		ItemStack setItem = null;
		ListTag lore = new ListTag();
		switch (this.skillType) {
			case COMBAT :
				skillLvl = (int) capability.skillCombatLvl;
				skillXp = capability.skillCombatXp;
				setItem = new ItemStack(Items.GOLDEN_SWORD);
				break;
			case MINING :
				skillLvl = (int) capability.skillMiningLvl;
				skillXp = capability.skillMiningXp;
				setItem = new ItemStack(Items.GOLDEN_PICKAXE);
				break;
			case MAGIC :
				skillLvl = (int) capability.skillMagicLvl;
				skillXp = capability.skillMagicXp;
				setItem = new ItemStack(Items.ENCHANTED_BOOK);
				break;
			case COOKING :
				skillLvl = (int) capability.skillCookingLvl;
				skillXp = capability.skillCookingXp;
				setItem = new ItemStack(Items.GOLDEN_APPLE);
				break;
			default :
		};
		//Slot 0
		{
			setItem.setHoverName(Component.literal("§a" + skillType.Name + " Skill"));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(skillType.Description)));
			setItem.getOrCreateTag().putInt("HideFlags", 3);
			finalizeItem(setItem, 0, lore);
		}
		//Other VItem slots
		for (int i = 1; i < customSlots.size() - 1; i++) {
			String color;
			lore = new ListTag();
			if (i <= skillLvl) {
				setItem = new ItemStack(((i % 5 == 0) ? Items.EMERALD_BLOCK : Items.LIME_DYE));
				color = "§a";
			} else if (i == skillLvl + 1){
				setItem = new ItemStack(((i % 5 == 0) ? Items.GOLD_BLOCK : Items.YELLOW_DYE));
				color = "§e";
			}
			else {
				setItem = new ItemStack(((i % 5 == 0) ? Items.REDSTONE_BLOCK : ToamodModItems.DARK_RED_DYE.get()));
				color = "§c";
			}
			setItem.setHoverName(Component.literal(color + skillType.Name + " Level " + ToaFormats.RomanNumbers[i]));
			setVSkillItemTxt(lore, i);
			addUnlockedStateToLore(lore, i, skillLvl, skillXp);
			finalizeItem(setItem, i, lore);
		}
		//Go-Back Slot
		((Slot) customSlots.get(slotCount - 1)).set(getBackVItem());
	}

	private void setVSkillItemTxt(ListTag lore, int lvlIndex) {
		List<String> rewards = ToaSkillHandler.getSkillRewardStrings(lvlIndex, skillType);
		if (rewards == null)
			return;
		for (String c : rewards) {
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(c)));
		}
	}

	private void addUnlockedStateToLore(ListTag lore, int lvlIndex, int playerSkillLvl, double playerSkillXp) {
		double progress = playerSkillXp / (double) ToaSkillHandler.XpForLevelUp[playerSkillLvl];
		String unlockedState = "";
		
		if (lvlIndex <= playerSkillLvl) {
			unlockedState = "§aUNLOCKED";
		}
		else if(lvlIndex == playerSkillLvl + 1){
			unlockedState = ToaFormats.getPercentageLine(Math.min(progress, 1), 16) + " §e" + ToaFormats.doubleToString(playerSkillXp) + "§6/§e" + ToaFormats.formatWholeNumber(ToaSkillHandler.XpForLevelUp[lvlIndex - 1]);
		}
		else return;
		
		lore.add(StringTag.valueOf(StringTag.quoteAndEscape(unlockedState)));
	}

	private void finalizeItem(ItemStack setItem, int setSlot, ListTag lore) {
		setItem.getOrCreateTag().putBoolean("delete", true);
		setItem.getOrCreateTag().getCompound("display").put("Lore", lore);
		((Slot) customSlots.get(setSlot)).set(setItem);
	}

	private void slotChanged() {
		if (world.isClientSide())
			return;

		clearIllegalVItems(entity);

		System.out.println("going Back -> open SkillsMenu");
		BlockPos _bpos = BlockPos.containing(x, y, z);
		MenuProvider menu = createMenuToOpen("SkillsMenu", _bpos, SkillsMenuMenu.class);

		if (menu != null){	
			System.out.println("menu not null -> open SkillsMenu | "+menu.toString()+" | "+entity.getDisplayName().getString());
			NetworkHooks.openScreen((ServerPlayer) entity, menu, _bpos);
		}
	}

	@Override
	public void removed(Player playerIn) {
		if (world.isClientSide())
			return;
		super.removed(playerIn);
		for (int i = 0; i < slotCount; i++) {
			((Slot) customSlots.get(i)).set(ItemStack.EMPTY);
		}
	}
}
