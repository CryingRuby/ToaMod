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
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.core.BlockPos;

import net.mcreator.toamod.world.inventory.MilestonesMenuMenu;
import net.mcreator.toamod.network.ToamodModVariables;
import net.mcreator.toamod.init.ToamodModItems;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.List;
import java.util.HashMap;

public abstract class MilestoneRewardGUI extends ToaAbstractContainerRemovable {
	private final ToaMilestoneHandler.MilestoneType milestoneType;
	protected final Map<Integer, Slot> customSlots = new HashMap<>();
	protected IItemHandler internal;
	protected ContainerLevelAccess access = ContainerLevelAccess.NULL;
	public int x, y, z;
	public final Level world;
	public final Player entity;

	public MilestoneRewardGUI(@Nullable MenuType<?> menuType, Inventory inv, int id, FriendlyByteBuf extraData, ToaMilestoneHandler.MilestoneType _milestoneType) {
		super(menuType, id, 22);
		this.milestoneType = _milestoneType;
		this.entity = inv.player;
		this.world = inv.player.level();
		this.internal = new ItemStackHandler(slotCount);
		if (extraData != null) {
			BlockPos pos = extraData.readBlockPos();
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
			this.customSlots.put(5 + i, this.addSlot(new SlotItemHandler(internal, 5 + i, 45, 62 - 18 * i) {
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
			this.customSlots.put(10 + i, this.addSlot(new SlotItemHandler(internal, 10 + i, 81, 8 + 18 * i) {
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
		for (int i = 0; i < 2; i++) {
			final int setSlot = 19 + i;
			this.customSlots.put(setSlot, this.addSlot(new SlotItemHandler(internal, setSlot, 135 + 18 * i, 8) {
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
		this.customSlots.put(21, this.addSlot(new SlotItemHandler(internal, 21, 81, 98) {
			private final int slot = 21;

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

	protected ToaMilestoneHandler.MilestoneType getMilestoneType() {
		return this.milestoneType;
	}

	private void refreshVisualItems() {
		System.out.println("refresh VItems, milestone null? " + (this.milestoneType == null) + "world clientside? " + world.isClientSide());
		if (this.milestoneType == null)
			return;

		System.out.println("milestone not null");
		ToamodModVariables.PlayerVariables capability = (entity.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables()));
		int milestoneLvl = 0;
		int milestoneValue = 0;
		ItemStack setItem = null;
		ListTag lore = new ListTag();
		switch (this.milestoneType) {
			case PATH_OF_THE_REAPER :
				milestoneLvl = (int) capability.combatMilestoneLvl;
				milestoneValue = (int) capability.totalMobsKilled;
				setItem = new ItemStack(Items.IRON_SWORD);
				break;
			case DWARFS_WAY :
				milestoneLvl = (int) capability.miningMilestoneLvl;
				milestoneValue = (int) capability.totalOresMined;
				setItem = new ItemStack(Items.IRON_PICKAXE);
				break;
			default :
		};
		//Slot 0
		{
			setItem.setHoverName(Component.literal("§a" + milestoneType.Name));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(milestoneType.Description)));
			setItem.getOrCreateTag().putInt("HideFlags", 3);
			finalizeItem(setItem, 0, lore);
		}
		//Other VItem slots
		for (int i = 1; i < customSlots.size() - 1; i++) {
			String color;
			lore = new ListTag();
			if (i <= milestoneLvl) {
				setItem = new ItemStack(((i % 5 == 0) ? Items.EMERALD_BLOCK : Items.LIME_DYE));
				color = "§a";
			} 
			else if (i == milestoneLvl + 1){
				setItem = new ItemStack(((i % 5 == 0) ? Items.GOLD_BLOCK : Items.YELLOW_DYE));
				color = "§e";
			}
			else {
				setItem = new ItemStack(((i % 5 == 0) ? Items.REDSTONE_BLOCK : ToamodModItems.DARK_RED_DYE.get()));
				color = "§c";
			}
			setItem.setHoverName(Component.literal(color + milestoneType.Name + " Level " + ToaFormats.RomanNumbers[i]));
			setVSkillItemTxt(lore, i);
			addUnlockedStateToLore(lore, i, milestoneLvl, milestoneValue);
			finalizeItem(setItem, i, lore);
		}
		//Go-Back Slot
		((Slot) customSlots.get(slotCount - 1)).set(getBackVItem());
	}

	private void setVSkillItemTxt(ListTag lore, int lvlIndex) {
		List<String> rewards = ToaMilestoneHandler.getMilestoneRewardStrings(lvlIndex, milestoneType);
		if (rewards == null)
			return;
		for (String c : rewards) {
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(c)));
		}
	}

	private void addUnlockedStateToLore(ListTag lore, int lvlIndex, int playerMilestoneLvl, double playerMilestoneStat) {
		double progress = playerMilestoneStat / (double) milestoneType.StatsToLvlUp[lvlIndex - 1];
		
		String unlockedState = (lvlIndex <= playerMilestoneLvl)? 
		"§aUNLOCKED" 
		: ToaFormats.getPercentageLine(Math.min(progress, 1), 16) + " §e" + ToaFormats.doubleToString(playerMilestoneStat) + "§6/§e" + ToaFormats.formatWholeNumber(milestoneType.StatsToLvlUp[lvlIndex - 1]);
		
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
		
		System.out.println("going Back -> open MilestonesMenu");
		BlockPos _bpos = BlockPos.containing(x, y, z);
		MenuProvider menu = createMenuToOpen("MilestonesMenu", _bpos, MilestonesMenuMenu.class);
		if (menu != null) {
			System.out.println("menu not null -> open MilestonessMenu | " + menu.toString() + " | " + entity.getDisplayName().getString());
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
