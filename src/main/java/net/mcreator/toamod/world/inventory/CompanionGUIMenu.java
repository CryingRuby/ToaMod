
package net.mcreator.toamod.world.inventory;

import org.lwjgl.glfw.GLFW;

import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.items.SlotItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.core.BlockPos;

import net.mcreator.toamod.network.ToamodModVariables;
import net.mcreator.toamod.init.ToamodModMenus;
import net.mcreator.toamod.ToaAbstractContainerRemovable;

import java.util.function.Supplier;
import java.util.Map;
import java.util.HashMap;

public class CompanionGUIMenu extends ToaAbstractContainerRemovable implements Supplier<Map<Integer, Slot>> {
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

	public CompanionGUIMenu(int id, Inventory inv, FriendlyByteBuf extraData) {
		super(ToamodModMenus.COMPANION_GUI.get(), id, 27);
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
		for (int si = 0; si < 3; ++si) {
			for (int sj = 0; sj < 9; ++sj) {
				//companion slots
				final int slotid = si * 9 + sj;
				System.out.println("slotid="+slotid);
				this.customSlots.put(slotid, this.addSlot(new SlotItemHandler(internal, slotid, 8 + 18 * sj, 9 + 18 * si) {
					private final int slot = slotid;

					@Override
					public boolean mayPlace(ItemStack stack) {
						return false;
					}
				}));

			}
		}
		//back slot & maybe other option slots
		
		for (int si = 0; si < 3; ++si) {
			for (int sj = 0; sj < 9; ++sj) {
				//player inv slots
				this.addSlot(new Slot(inv, sj + (si + 1) * 9, 8 + sj * 18, 98 + si * 18));
			}
		}
		
		for (int si = 0; si < 9; ++si)
			this.addSlot(new Slot(inv, si, 0 + 8 + si * 18, 156));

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

	@Override
	public void clicked(int slotId, int button, ClickType clickType, Player player) {
		if (player.level().isClientSide())
			return;
		if (slotId >= 0 && slotId < this.slotCount && slotId != this.nonVItemSlot) {
			//normal clicks, could enhance with ClickType.QUICK_MOVE to get more options
			if (clickType == ClickType.PICKUP) {
				handleClick(slotId, button == GLFW.GLFW_MOUSE_BUTTON_LEFT);

				/*
				 * Later fro scaling ig
				switch (button){
					case GLFW.GLFW_MOUSE_BUTTON_LEFT:
						slotChanged(slotid, true);
						break;
					case GLFW.GLFW_MOUSE_BUTTON_RIGHT:
						slotChanged(slotid, false);
						break;
				}
				*/
			}
			return;
		}
		super.clicked(slotId, button, clickType, player);
	}

	@Override
	protected void handleClick(int slotid, boolean leftClick) {
		if (world.isClientSide())
			return;
		//clearIllegalVItems(entity);
		System.out.println("called SlotChanged with: slotid=" + slotid + " | lefClick=" + leftClick);
		if (slotid == slotCount - 1) {
			BlockPos _bpos = BlockPos.containing(x, y, z);
			NetworkHooks.openScreen((ServerPlayer) entity, createMenuToOpen("PlayerProfileMenu", _bpos, PlayerProfileMenu.class), _bpos);
			return;
		}
		ToamodModVariables.PlayerVariables plyVars = entity.getCapability(ToamodModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(new ToamodModVariables.PlayerVariables());
		LazyOptional<IItemHandler> companionInvItem = plyVars.companionInv.getCapability(ForgeCapabilities.ITEM_HANDLER, null);
		//on select do shit
		/*
		artefactInvItem.ifPresent(inv -> {
			ItemStack removeItem = inv.getStackInSlot(slot);
			if (!(removeItem.getItem() instanceof ToaArtefact))
				return;
			entity.addItem(removeItem.copy());
			if (inv instanceof IItemHandlerModifiable itemHandlerModifiable) {
				itemHandlerModifiable.setStackInSlot(slot, ItemStack.EMPTY);
			}
		});*/
		refreshVisualItems();
	}

	private void refreshVisualItems() {
		for (int i = 0; i < slotCount - 1; i++) {
			ItemStack item = new ItemStack(Items.DIAMOND);
			item.setCount(i + 1);
			((Slot) customSlots.get(i)).set(item);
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

	public Map<Integer, Slot> get() {
		return customSlots;
	}
}
