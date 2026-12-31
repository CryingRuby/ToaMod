
package net.mcreator.toamod.world.inventory;

import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.MenuProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;

import net.mcreator.toamod.network.ToamodModVariables;
import net.mcreator.toamod.init.ToamodModMenus;
import net.mcreator.toamod.ToaAbstractContainerRemovable;
import net.mcreator.toamod.RngDrop;
import net.mcreator.toamod.ToaFormats;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;
import net.minecraftforge.items.ItemHandlerHelper;

public class RngMeterMenu extends ToaAbstractContainerRemovable implements Supplier<Map<Integer, Slot>> {
	public final static HashMap<String, Object> guistate = new HashMap<>();
	public final Level world;
	public final Player entity;
	public int x, y, z;
	private ContainerLevelAccess access = ContainerLevelAccess.NULL;
	private IItemHandler internal;
	private final Map<Integer, Slot> customSlots = new HashMap<>();
	private boolean bound = false;
	private Supplier<Boolean> boundItemMatcher = null;
	private Entity boundEntity = null;
	private BlockEntity boundBlockEntity = null;

	public RngMeterMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
		super(ToamodModMenus.RNG_METER.get(), id, 10);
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
		if (pos != null) {
			if (extraData.readableBytes() == 1) { // bound to item
				byte hand = extraData.readByte();
				ItemStack itemstack = hand == 0 ? this.entity.getMainHandItem() : this.entity.getOffhandItem();
				this.boundItemMatcher = () -> itemstack == (hand == 0 ? this.entity.getMainHandItem() : this.entity.getOffhandItem());
				itemstack.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
					this.internal = capability;
					this.bound = true;
				});
			} else if (extraData.readableBytes() > 1) { // bound to entity
				extraData.readByte(); // drop padding
				boundEntity = world.getEntity(extraData.readVarInt());
				if (boundEntity != null)
					boundEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
						this.internal = capability;
						this.bound = true;
					});
			} else { // might be bound to block
				boundBlockEntity = this.world.getBlockEntity(pos);
				if (boundBlockEntity != null)
					boundBlockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, null).ifPresent(capability -> {
						this.internal = capability;
						this.bound = true;
					});
			}
		}
		//Back Slot
		for (int i = 0; i < 9; i++) {
			final int slotid = i;
			this.customSlots.put(slotid, this.addSlot(new SlotItemHandler(internal, slotid, 7 + 18 * i, 14) {
				private final int slot = slotid;

				@Override
				public boolean mayPlace(ItemStack stack) {
					return false;
				}

				@Override
				public void onTake(Player entity, ItemStack stack) {
					super.onTake(entity, stack);
					slotChanged(slot, 1, 0);
				}
			}));
		}
		this.customSlots.put(9, this.addSlot(new SlotItemHandler(internal, 9, 79, 48) {
			private final int slot = 9;

			@Override
			public boolean mayPlace(ItemStack stack) {
				return false;
			}

			@Override
			public void onTake(Player entity, ItemStack stack) {
				super.onTake(entity, stack);
				slotChanged(slot, 1, 0);
			}
		}));
		for (int si = 0; si < 3; ++si)
			for (int sj = 0; sj < 9; ++sj)
				this.addSlot(new Slot(inv, sj + (si + 1) * 9, 0 + 8 + sj * 18, 0 + 84 + si * 18));
		for (int si = 0; si < 9; ++si)
			this.addSlot(new Slot(inv, si, 0 + 8 + si * 18, 0 + 142));
		refreshVisualItems();
	}

	@Override
	public boolean stillValid(Player player) {
		if (this.bound) {
			if (this.boundItemMatcher != null)
				return this.boundItemMatcher.get();
			else if (this.boundBlockEntity != null)
				return AbstractContainerMenu.stillValid(this.access, player, this.boundBlockEntity.getBlockState().getBlock());
			else if (this.boundEntity != null)
				return this.boundEntity.isAlive();
		}
		return true;
	}

	@Override
	protected boolean moveItemStackTo(ItemStack p_38904_, int p_38905_, int p_38906_, boolean p_38907_) {
		boolean flag = false;
		int i = p_38905_;
		if (p_38907_) {
			i = p_38906_ - 1;
		}
		if (p_38904_.isStackable()) {
			while (!p_38904_.isEmpty()) {
				if (p_38907_) {
					if (i < p_38905_) {
						break;
					}
				} else if (i >= p_38906_) {
					break;
				}
				Slot slot = this.slots.get(i);
				ItemStack itemstack = slot.getItem();
				if (slot.mayPlace(itemstack) && !itemstack.isEmpty() && ItemStack.isSameItemSameTags(p_38904_, itemstack)) {
					int j = itemstack.getCount() + p_38904_.getCount();
					int maxSize = Math.min(slot.getMaxStackSize(), p_38904_.getMaxStackSize());
					if (j <= maxSize) {
						p_38904_.setCount(0);
						itemstack.setCount(j);
						slot.set(itemstack);
						flag = true;
					} else if (itemstack.getCount() < maxSize) {
						p_38904_.shrink(maxSize - itemstack.getCount());
						itemstack.setCount(maxSize);
						slot.set(itemstack);
						flag = true;
					}
				}
				if (p_38907_) {
					--i;
				} else {
					++i;
				}
			}
		}
		if (!p_38904_.isEmpty()) {
			if (p_38907_) {
				i = p_38906_ - 1;
			} else {
				i = p_38905_;
			}
			while (true) {
				if (p_38907_) {
					if (i < p_38905_) {
						break;
					}
				} else if (i >= p_38906_) {
					break;
				}
				Slot slot1 = this.slots.get(i);
				ItemStack itemstack1 = slot1.getItem();
				if (itemstack1.isEmpty() && slot1.mayPlace(p_38904_)) {
					if (p_38904_.getCount() > slot1.getMaxStackSize()) {
						slot1.setByPlayer(p_38904_.split(slot1.getMaxStackSize()));
					} else {
						slot1.setByPlayer(p_38904_.split(p_38904_.getCount()));
					}
					slot1.setChanged();
					flag = true;
					break;
				}
				if (p_38907_) {
					--i;
				} else {
					++i;
				}
			}
		}
		return flag;
	}

	private void slotChanged(int slotid, int ctype, int meta) {
		if (world.isClientSide())
			return;
			
		clearIllegalVItems(entity);
		
		ToamodModVariables.PlayerVariables plyVars = entity.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables());
		BlockPos _bpos = BlockPos.containing(x, y, z);
		MenuProvider menu = null;
		switch (slotid) {
			case 0 :
				menu = createMenuToOpen("IllfangRngDropsMenu", _bpos, IllfangRngDropsMenuMenu.class);
				break;
			case 1 :
				//... other bosses later
				break;
			case 9 :
				menu = createMenuToOpen("PlayerProfile", _bpos, PlayerProfileMenu.class);
				break;
			default :
				break;
		}
		if (menu != null && (slotid == 9 || plyVars.bossesDefeated > slotid))
			NetworkHooks.openScreen((ServerPlayer) entity, menu, _bpos);
		else refreshVisualItems();
	}

	private void refreshVisualItems() {
		System.out.println("refreshVisual items called");
		final int RELEASED_BOSSES = 2; //idk just for now

		ItemStack setItem = null;
		ListTag lore = new ListTag();
		ToamodModVariables.PlayerVariables plyVars = entity.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables());
		switch ((int) plyVars.bossesDefeated) {
			case 9 :
			case 8 :
			case 7 :
			case 6 : //Skull Reaper
			case 5 :
			case 4 :
			case 3 :
			case 2 : //Voidgloom
				{
					setItem = new ItemStack(Items.PLAYER_HEAD);
					lore = new ListTag();
					CompoundTag skullOwner = createComponentForHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvY2VlMGFhNWQzYzJkNDMxY2ZmOTQzZmE2ZGE2ZDVkZGRhYWViNzJjM2U2YzZiYzk1MWYyMjgxNDAzZjAzMDA3ZCJ9fX0=",
							new int[]{85451164, -1465888779, -1219899559, 1562970131});
					setItem.getOrCreateTag().put("SkullOwner", skullOwner);
					
					setItem.setHoverName(Component.literal("§5Voidgloom Seraph§r"));
					setItem.getOrCreateTag().putInt("HideFlags", 3);
					lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));
					lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§7A brutal yet mysterious demon terrorizing the §fLands of Knowledge§7. But where did it come from?")));
					lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));

					//other stuff like selected rng item ....

					finalizeVItem(setItem, 1, lore);
				}
				//NO Break!!
			case 1 : //Illfang
				setItem = new ItemStack(Items.PLAYER_HEAD);
				lore = new ListTag();
				CompoundTag skullOwner = createComponentForHead("eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvOTI3NTE3ZWU4MWUxNGQzYmI5ZmQxZmM2YzllYmIyYmIwMmZlODZhYTAwMmMwZDUyNmI0MzM1N2NiMGQ2YWZkMCJ9fX0=",
						new int[]{-1680701883, 822624555, -1428439464, 1567539291});
				setItem.getOrCreateTag().put("SkullOwner", skullOwner);
				setItem.setHoverName(Component.literal("§4Illfang§r"));
				setItem.getOrCreateTag().putInt("HideFlags", 3);
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§7The Goblin King Illfang is a massive red-scaled goblin intimidating his enemies witherh his mighty raor")));
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));

				boolean hasSelectedItem = plyVars.illfangRNGSelectedItem != null && plyVars.illfangRNGSelectedItem != ItemStack.EMPTY;
				RngDrop selectedDrop = RngDrop.getByItemId(Item.getId(plyVars.illfangRNGSelectedItem.getItem()), RngDrop.BossType.ILLFANG);
				
				lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§dRNG-Meter§7: (§d"+(int) plyVars.illfangRNGXp+" §7/ §d"+ (hasSelectedItem? selectedDrop.RngMeterNeeded : 0) +"§7)")));
				if(hasSelectedItem) {
					lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));
					double rngPercent = plyVars.illfangRNGXp / (double) selectedDrop.RngMeterNeeded;
					rngPercent = (rngPercent > 1)? 1 : rngPercent; 
					
					String line = ToaFormats.getPercentageLine(rngPercent, 20, 'd', '7') + " §7(§d"+ToaFormats.doubleToString(rngPercent * 100) + "%§7)";
					lore.add(StringTag.valueOf(StringTag.quoteAndEscape(line)));
				}

				lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§aSelected drop: §r"+ selectedDrop.getItem().getHoverName().getString())));

				
				finalizeVItem(setItem, 0, lore);
			default :
				break;
		}
		for (int i = (int) plyVars.bossesDefeated; i < slotCount - 1; i++) {
			setItem = new ItemStack(Items.BARRIER);
			//For unreleased Bosses
			if (i >= RELEASED_BOSSES)
				setItem.setHoverName(Component.literal("§c§l??? - COMING SOON§r"));
			else
				setItem.setHoverName(Component.literal("§c§l???§r"));
			setItem.getOrCreateTag().putBoolean("delete", true);
			((Slot) customSlots.get(i)).set(setItem);
		}
		//Back
		{
			setItem = getBackVItem();
			setItem.getOrCreateTag().putBoolean("delete", true);
			((Slot) customSlots.get(9)).set(setItem);
		}
		entity.containerMenu.broadcastChanges();
	}

	private void finalizeVItem(ItemStack setItem, int setSlot, ListTag lore) {
		lore.add(StringTag.valueOf(StringTag.quoteAndEscape(" ")));
		lore.add(StringTag.valueOf(StringTag.quoteAndEscape("§eClick to switch")));
		setItem.getOrCreateTag().getCompound("display").put("Lore", lore);
		setItem.getOrCreateTag().putBoolean("delete", true);
		((Slot) customSlots.get(setSlot)).set(setItem);
	}

	private CompoundTag createComponentForHead(String texture, int[] id) {
		CompoundTag skullOwner = new CompoundTag();

		if (id == null || id.length != 4) {
			return skullOwner;
		}

		skullOwner.putIntArray("Id", id);

		CompoundTag textures = new CompoundTag();
		ListTag textureList = new ListTag();
		CompoundTag _texture = new CompoundTag();
		_texture.putString("Value", texture);
		textureList.add(_texture);
		textures.put("textures", textureList);
		skullOwner.put("Properties", textures);

		return skullOwner;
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

	public Map<Integer, Slot> get() {
		return customSlots;
	}
}
