package net.mcreator.toamod;

import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;

import net.minecraft.world.level.Level;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;

import net.mcreator.toamod.world.inventory.RngMeterMenu;
import net.mcreator.toamod.init.ToamodModItems;

import javax.annotation.Nullable;

import java.util.Map;
import java.util.HashMap;
import net.minecraft.world.item.Item;
import net.minecraftforge.items.ItemHandlerHelper;

public abstract class BossRngDropGUI extends ToaAbstractContainerRemovable {
	protected final Map<Integer, Slot> customSlots = new HashMap<>();
	protected IItemHandler internal;
	protected ContainerLevelAccess access = ContainerLevelAccess.NULL;
	public int x, y, z;
	public final Level world;
	public final Player entity;
	private final RngDrop[] drops;
	private final int maxSlotsPerRow;
	private static final int MAX_SLOTS = 19;

	public BossRngDropGUI(@Nullable MenuType<?> menuType, Inventory inv, int id, FriendlyByteBuf extraData, RngDrop... drops) {
		super(menuType, id, (drops.length + 1 <= MAX_SLOTS) ? drops.length + 1 : MAX_SLOTS);
		System.out.println("drops-size: " + drops.length + " | slotCount: " + slotCount);
		for (int i = 0; i < drops.length; i++) {
			System.out.println("drop[" + i + "]: " + drops[i].getItem().getItem());
		}
		this.drops = drops;
		this.entity = inv.player;
		this.world = inv.player.level();
		this.internal = new ItemStackHandler(slotCount);
		if (slotCount > 14) {
			maxSlotsPerRow = 9;
		} else if (slotCount > 10) {
			maxSlotsPerRow = 7;
		} else {
			maxSlotsPerRow = 5;
		}
		System.out.println("maxSlotPerRow: " + maxSlotsPerRow);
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
		int row = 0;
		for (int i = slotCount - 1; i > 0; i -= maxSlotsPerRow) {
			createSlotRow(inv, (i > maxSlotsPerRow) ? maxSlotsPerRow : i, 79, 9 + 18 * row, row * maxSlotsPerRow);
			row++;
		}
		//Back Slot
		this.customSlots.put(slotCount - 1, this.addSlot(new SlotItemHandler(internal, slotCount - 1, 79, 53) {
			private final int slot = slotCount - 1;

			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public void onTake(Player entity, ItemStack stack) {
				super.onTake(entity, stack);
				slotChanged(slot);
			}

		}));
		//player slots
		for (int si = 0; si < 3; ++si)
			for (int sj = 0; sj < 9; ++sj)
				this.addSlot(new Slot(inv, sj + (si + 1) * 9, 8 + sj * 18, 84 + si * 18));
		for (int si = 0; si < 9; ++si)
			this.addSlot(new Slot(inv, si, 8 + si * 18, 142));
		refreshVisualItems();
	}

	private void createSlotRow(Inventory inv, int slotsInRow, int middleX, int upperY, int startSlotIndex) {
		if (slotsInRow < 1)
			return;
		System.out.println("createSlotRow called with: [slotsInRow=" + slotsInRow + " | middleX=" + middleX + " | upperY=" + upperY + " | startSlotIndex=" + startSlotIndex + "]");

		final int slotsPerSide = slotsInRow / 2;
		//important if slotsInRow doesn't have a middle Slot (is even)
		int rightSlotShift = -1;

		if (slotsInRow % 2 == 1) {
			rightSlotShift = 0;
			final int slotIndex = startSlotIndex + slotsPerSide;
			this.customSlots.put(slotIndex, this.addSlot(new SlotItemHandler(internal, slotIndex, middleX, upperY) {
				private final int slot = slotIndex;

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}

				@Override
				public void onTake(Player entity, ItemStack stack) {
					super.onTake(entity, stack);
					slotChanged(slot);
				}
			}));
		}
		for (int i = 1; i <= slotsPerSide; i++) {
			final int leftSlot = startSlotIndex + slotsPerSide - i;
			final int rightSlot = startSlotIndex + slotsPerSide + i - rightSlotShift;
			System.out.println("placing slots at X[" + (middleX - 18 * i) + " | " + (middleX + 18 * i) + "] with ids=[" + leftSlot + " | " + rightSlot + "]");
			this.customSlots.put(leftSlot, this.addSlot(new SlotItemHandler(internal, leftSlot, middleX - 18 * i, upperY) {
				private final int slot = leftSlot;

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}

				@Override
				public void onTake(Player entity, ItemStack stack) {
					super.onTake(entity, stack);
					slotChanged(slot);
				}
			}));
			this.customSlots.put(rightSlot, this.addSlot(new SlotItemHandler(internal, rightSlot, middleX + 18 * i, upperY) {
				private final int slot = rightSlot;

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}

				@Override
				public void onTake(Player entity, ItemStack stack) {
					super.onTake(entity, stack);
					slotChanged(slot);
				}
			}));
		}
	}

	private void slotChanged(int slot) {
		if (world.isClientSide())
			return;
		clearIllegalVItems(entity);
		//select item
		if (slot == slotCount - 1) {
			BlockPos _bpos = BlockPos.containing(x, y, z);

			MenuProvider menu = createMenuToOpen("RngMeterMenu", _bpos, RngMeterMenu.class);
			NetworkHooks.openScreen((ServerPlayer) entity, menu, _bpos);
		} else {
			setSelectedItem(drops[slot].getItem());
		}
		refreshVisualItems();
	}

	private void refreshVisualItems() {
		if (world.isClientSide())
			return;
		ItemStack setItem = null;
		ListTag lore = null;
		boolean isSelected = false;
		final int BASE_RNG_METER_XP_GAIN = DropTier.TIER_1.RngXpGain;
		
		for (int i = 0; i < slotCount - 1; i++) {
			setItem = drops[i].getItem();
			lore = new ListTag();
			isSelected = drops[i].isSameDropItem(getSelectedItem());
			
			if (setItem.getItem() == ToamodModItems.RUNE.get()){
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§8Stat: ???")));
			}

			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));

			String tierString = "§7Tier: " + drops[i].MinTier.TierColor + ToaFormats.RomanNumbers[drops[i].MinTier.Tier] + ((drops[i].MinTier.Tier < DropTier.MAX_TIER) ? "+" : "");
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(tierString)));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));

			float baseDropChance = BASE_RNG_METER_XP_GAIN / (float) drops[i].RngMeterNeeded;
			float dropFactor = (isSelected? 1 + getRngXp() / (float) drops[i].RngMeterNeeded : 1);
			if (dropFactor > 2) {
				dropFactor = 2;
			}
			
			float dropChance = baseDropChance * dropFactor;
			
			String oddsString = "§7Odds: " + getDropRarityForDrop(dropChance) + " " + (isSelected ? getDropChanceString(baseDropChance, dropChance) : getDropChanceString(dropChance));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(oddsString)));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));

			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(getRngMeterString(drops[i], isSelected))));
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));

			if (isSelected && getRngXp() > drops[i].RngMeterNeeded){
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§eThe Rng-Meter is full. The selected item WILL drop the next time you kill the boss!")));
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));
			}
			
			lore.add(StringTag.valueOf(StringTag.quoteAndEscape(isSelected ? "§aAlready selected§r" : "§eClick to select§r")));

			setItem.getOrCreateTag().putBoolean("delete", true);
			if(!setItem.getOrCreateTag().contains("display"))
				setItem.getOrCreateTag().put("display", new CompoundTag());
			setItem.getOrCreateTag().getCompound("display").put("Lore", lore);

			((Slot) customSlots.get(i)).set(setItem);

			//BackSlot
			((Slot) customSlots.get(slotCount - 1)).set(getBackVItem());
		}
	}

	private String getDropRarityForDrop(float dropChance) {
		double e = 5e-7;
		if (dropChance < 0.01 + e)
			return DropRarity.RNGESUS.Name;
		if (dropChance < 0.05 + e)
			return DropRarity.EXTRAORDINARY.Name;
		if (dropChance < 0.1 + e)
			return DropRarity.VERY_RARE.Name;
		return DropRarity.RARE.Name;
	}

	private String getDropChanceString(float dropChance) {
		return "§7(" + ToaFormats.floatToString(dropChance*100) + "%)";
	}

	private String getDropChanceString(float baseDropChance, float dropChance) {
		return "§7(§8§m" + ToaFormats.floatToString(baseDropChance*100) + "%§r §7" + ToaFormats.floatToString(dropChance*100) + "%)";
	}

	private String getRngMeterString(RngDrop drop, boolean isSelected) {
		return "§dRNG-Meter§7: §d" + (isSelected ? getRngXp() + " §7/ " : "") + "§d" +drop.RngMeterNeeded + " §7XP";
	}

	private boolean isSelectedDrop(RngDrop drop) {
		return drop.getItemId() == Item.getId(getSelectedItem().getItem());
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

	protected abstract int getRngXp();

	protected abstract ItemStack getSelectedItem();

	protected abstract void setSelectedItem(ItemStack item);
}
