package mythicbotany.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import mythicbotany.tile.TileManaCollector;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import vazkii.botania.api.BotaniaAPI;
import vazkii.botania.api.mana.TileSignature;
import vazkii.botania.api.subtile.SubTileEntity;
import vazkii.botania.api.subtile.SubTileGenerating;

@Mixin(value = SubTileGenerating.class, remap = false)
public abstract class SubTileGeneratingMixin extends SubTileEntity {
    @Shadow protected TileEntity linkedCollector;
    @Shadow BlockPos cachedCollectorCoordinates;

    @Inject(method = "linkCollector", at = @At("HEAD"))
    private void mythicbotany$keepUnloadedBinding(CallbackInfo callbackInfo) {
        World world = getWorld();
        if (world != null && !world.isRemote && linkedCollector != null
                && !world.isBlockLoaded(linkedCollector.getPos())) {
            cachedCollectorCoordinates = linkedCollector.getPos();
            linkedCollector = null;
        }
    }

    @Inject(method = "linkCollector", at = @At("TAIL"))
    private void mythicbotany$bindCollector(CallbackInfo callbackInfo) {
        SubTileGenerating flower = (SubTileGenerating) (Object) this;
        World world = getWorld();
        if (world == null || world.isRemote || ticksExisted % 20 != 1
                || cachedCollectorCoordinates != null || flower.isValidBinding()) {
            return;
        }

        BlockPos origin = getPos();
        int range = SubTileGenerating.LINK_RANGE;
        TileEntity closest = null;
        double distance = Double.POSITIVE_INFINITY;
        for (TileSignature signature : BotaniaAPI.internalHandler.getManaNetworkInstance()
                .getAllCollectorsInWorld(world)) {
            TileEntity tile = signature.getTile();
            if (!(tile instanceof TileManaCollector) || tile.isInvalid()) {
                continue;
            }
            BlockPos pos = tile.getPos();
            if (Math.abs(pos.getX() - origin.getX()) > range || Math.abs(pos.getY() - origin.getY()) > range
                    || Math.abs(pos.getZ() - origin.getZ()) > range || !world.isBlockLoaded(pos)
                    || world.getTileEntity(pos) != tile) {
                continue;
            }
            double candidateDistance = origin.distanceSq(pos);
            if (candidateDistance < distance) {
                distance = candidateDistance;
                closest = tile;
            }
        }
        if (closest != null) {
            flower.linkToForcefully(closest);
            supertile.markDirty();
            flower.sync();
        }
    }
}
