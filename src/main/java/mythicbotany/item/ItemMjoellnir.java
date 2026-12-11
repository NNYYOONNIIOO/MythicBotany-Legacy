package mythicbotany.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import mythicbotany.entity.EntityMjoellnir;
import mythicbotany.config.MythicBotanyConfig;
import mythicbotany.registry.ModBlocks;
import net.minecraft.block.SoundType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import vazkii.botania.common.item.equipment.tool.ToolCommons;

public class ItemMjoellnir extends ItemSword {
    public ItemMjoellnir(Item.ToolMaterial material) {
        super(material);
        setMaxStackSize(1);
    }

    @Override
    public int getMetadata(int damage) {
        // Durability is not an item-model variant.
        return 0;
    }

    @Override
    public int getMetadata(ItemStack stack) {
        return 0;
    }

    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(EntityEquipmentSlot slot,
                                                                      ItemStack stack) {
        if (slot == EntityEquipmentSlot.MAINHAND) {
            ImmutableMultimap.Builder<String, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.put(SharedMonsterAttributes.ATTACK_DAMAGE.getName(),
                    new AttributeModifier(Item.ATTACK_DAMAGE_MODIFIER, "Weapon modifier", 24.0D, 0));
            builder.put(SharedMonsterAttributes.ATTACK_SPEED.getName(),
                    new AttributeModifier(Item.ATTACK_SPEED_MODIFIER, "Weapon modifier", -3.5D, 0));
            return builder.build();
        }
        return super.getAttributeModifiers(slot, stack);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World worldIn, EntityPlayer playerIn, EnumHand handIn) {
        ItemStack stack = playerIn.getHeldItem(handIn);
        if (playerIn.isSneaking()) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }
        if (worldIn.isRemote) {
            // The golden apple timer is server-side. Let the server update the held stack and cooldown.
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
        if (!MjoellnirHandler.canHold(playerIn)) {
            ItemStack dropped = stack.copy();
            stack.setCount(0);
            playerIn.dropItem(dropped, false);
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }
        if (playerIn.getCooldownTracker().hasCooldown(this)) {
            return new ActionResult<>(EnumActionResult.PASS, stack);
        }
        ItemStack thrownStack = stack.copy();
        ToolCommons.damageItem(thrownStack, 4, playerIn, AlfsteelRepairHelper.MANA_PER_DURABILITY);
        EntityMjoellnir thrown = new EntityMjoellnir(worldIn, playerIn, thrownStack);
        thrown.setCreativeThrow(playerIn.capabilities.isCreativeMode);
        thrown.shoot(playerIn, playerIn.rotationPitch, playerIn.rotationYaw, 0.0F,
                MythicBotanyConfig.mjoellnirFlightSpeed, 1.0F);
        if (!worldIn.spawnEntity(thrown)) {
            return new ActionResult<>(EnumActionResult.FAIL, stack);
        }
        worldIn.playSound(null, playerIn.posX, playerIn.posY, playerIn.posZ,
                SoundEvents.ENTITY_ARROW_SHOOT, SoundCategory.PLAYERS, 0.8F, 0.8F);
        // The projectile returns that exact stack to the owner when it reaches them.
        if (!playerIn.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        playerIn.getCooldownTracker().setCooldown(this, MythicBotanyConfig.mjoellnirLaunchCooldown);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos,
                                      EnumHand hand, EnumFacing face, float hitX, float hitY, float hitZ) {
        if (!player.isSneaking()) {
            return EnumActionResult.PASS;
        }
        if (!world.getBlockState(pos).getBlock().isReplaceable(world, pos)) {
            pos = pos.offset(face);
        }
        ItemStack stack = player.getHeldItem(hand);
        if (stack.isEmpty() || !player.canPlayerEdit(pos, face, stack)
                || !world.mayPlace(ModBlocks.mjoellnir, pos, false, face, player)) {
            return EnumActionResult.FAIL;
        }
        if (world.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        if (!MjoellnirHandler.canHold(player)) {
            MjoellnirHandler.sendCannotHoldMessage(player);
            return EnumActionResult.FAIL;
        }
        if (!MjoellnirHandler.placeHammer(world, pos, stack)) {
            return EnumActionResult.FAIL;
        }
        SoundType sound = ModBlocks.mjoellnir.getSoundType(world.getBlockState(pos), world, pos, player);
        world.playSound(null, pos, sound.getPlaceSound(), SoundCategory.BLOCKS,
                (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        if (!player.capabilities.isCreativeMode) {
            stack.shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    public boolean hitEntity(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
        if (!attacker.world.isRemote) {
            strike(attacker.world, target.posX, target.posY, target.posZ);
        }
        ToolCommons.damageItem(stack, 1, attacker, AlfsteelRepairHelper.MANA_PER_DURABILITY);
        return true;
    }

    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.onUpdate(stack, world, entity, slot, selected);
        if (!world.isRemote && entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (!MjoellnirHandler.canHold(player)) {
                ItemStack dropped = stack.copy();
                stack.setCount(0);
                player.dropItem(dropped, false);
                return;
            }
            AlfsteelRepairHelper.repair(stack, player, world.getTotalWorldTime());
        }
    }

    @Override
    public boolean onEntityItemUpdate(EntityItem entityItem) {
        return MjoellnirHandler.convertLandedDrop(entityItem);
    }

    private void strike(World world, double x, double y, double z) {
        world.addWeatherEffect(new EntityLightningBolt(world, x, y, z, true));
    }
}
