package mythicbotany.world;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.ChunkGeneratorOverworld;

/** Overworld terrain with Alfheim biomes and a livingrock underground. */
public final class AlfheimChunkGenerator extends ChunkGeneratorOverworld {
    private static final int TRANSITION_RADIUS = 8;
    private static final int BIOME_SAMPLE_WIDTH = 16 + 2 * TRANSITION_RADIUS;
    private final World alfheimWorld;

    public AlfheimChunkGenerator(World world, long seed, boolean mapFeaturesEnabled,
                                 String generatorOptions) {
        super(world, seed, mapFeaturesEnabled, generatorOptions);
        this.alfheimWorld = world;
    }

    @Override
    public Chunk generateChunk(int chunkX, int chunkZ) {
        Chunk chunk = super.generateChunk(chunkX, chunkZ);
        IBlockState livingrock = vazkii.botania.common.block.ModBlocks.livingrock.getDefaultState();
        int startX = chunkX * 16;
        int startZ = chunkZ * 16;
        int topY = Math.min(254, chunk.getTopFilledSegment() + 15);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BiomeSamples biomes = new BiomeSamples(startX - TRANSITION_RADIUS, startZ - TRANSITION_RADIUS);
        for (int localX = 0; localX < 16; localX++) {
            for (int localZ = 0; localZ < 16; localZ++) {
                int x = startX + localX;
                int z = startZ + localZ;
                int surface = -1;
                for (int y = topY; y > 0; y--) {
                    pos.setPos(x, y, z);
                    IBlockState state = chunk.getBlockState(pos);
                    if (state.getBlock() == vazkii.botania.common.block.ModBlocks.altGrass
                            && state.getBlock().getMetaFromState(state) != 1) {
                        chunk.setBlockState(pos, Blocks.GRASS.getDefaultState());
                        state = Blocks.GRASS.getDefaultState();
                    } else if (state.getBlock() == Blocks.STONE) {
                        chunk.setBlockState(pos, livingrock);
                        state = livingrock;
                    }
                    if (surface < 0 && y > 1 && state.getMaterial().isSolid()) {
                        surface = y;
                    }
                }
                applyBiomeSurface(chunk, x, z, surface, biomes);
            }
        }
        ModWorldGenerator.markCurrentTerrain(chunk);
        return chunk;
    }

    private void applyBiomeSurface(Chunk chunk, int x, int z, int surface, BiomeSamples biomes) {
        if (surface <= 1) {
            return;
        }

        Biome biome = biomes.get(x, z);
        if (biome == AlfheimBiomes.ALFHEIM_LAKES) {
            applyLakeSurface(chunk, x, z, surface, biomes);
            return;
        }

        // Golden grass is reserved for the center of golden fields. Every
        // other biome uses the vanilla grass block, including transition areas.
        // Use a short local transition band. The old 32-block probe made
        // every biome boundary look like a large rounded halo instead of the
        // irregular, local transitions produced by vanilla's biome layers.
        boolean goldenCore = biome == AlfheimBiomes.GOLDEN_FIELDS
                && !isBiomeEdge(x, z, biome, biomes);
        IBlockState top = goldenCore ? biome.topBlock : Blocks.GRASS.getDefaultState();
        setGroundColumn(chunk, x, z, surface, top, biome.fillerBlock);
    }

    private void applyLakeSurface(Chunk chunk, int x, int z, int surface, BiomeSamples biomes) {
        // The overworld generator already gives us a continuous terrain height.
        // Water follows that terrain instead of carving a fixed sand shelf.
        final int seaLevel = 62;
        if (surface >= seaLevel || isBiomeEdge(x, z, AlfheimBiomes.ALFHEIM_LAKES, biomes)) {
            setGroundColumn(chunk, x, z, surface, Blocks.GRASS.getDefaultState(),
                    Blocks.DIRT.getDefaultState());
            return;
        }

        // Use dirt for the bed and its shallow subsoil. No sand layer is
        // generated, so shorelines do not turn into an abrupt horizontal band.
        chunk.setBlockState(new BlockPos(x, surface, z), Blocks.DIRT.getDefaultState());
        for (int y = surface - 1; y >= Math.max(1, surface - 3); y--) {
            IBlockState current = chunk.getBlockState(new BlockPos(x, y, z));
            if (current.getMaterial() == Material.GROUND
                    || current.getBlock() == Blocks.STONE
                    || current.getBlock() == vazkii.botania.common.block.ModBlocks.livingrock) {
                chunk.setBlockState(new BlockPos(x, y, z), Blocks.DIRT.getDefaultState());
            }
        }
        IBlockState water = Blocks.WATER.getDefaultState();
        for (int y = surface + 1; y <= seaLevel; y++) {
            chunk.setBlockState(new BlockPos(x, y, z), water);
        }
    }

    private void setGroundColumn(Chunk chunk, int x, int z, int surface,
                                  IBlockState top, IBlockState filler) {
        chunk.setBlockState(new BlockPos(x, surface, z), top);
        for (int y = surface - 1; y >= Math.max(1, surface - 4); y--) {
            IBlockState current = chunk.getBlockState(new BlockPos(x, y, z));
            if (current.getMaterial() == Material.GROUND
                    || current.getBlock() == Blocks.STONE
                    || current.getBlock() == Blocks.DIRT
                    || current.getBlock() == vazkii.botania.common.block.ModBlocks.livingrock) {
                chunk.setBlockState(new BlockPos(x, y, z), filler);
            }
        }
    }

    private boolean isBiomeEdge(int x, int z, Biome center, BiomeSamples biomes) {
        int radius = TRANSITION_RADIUS;
        int step = radius / 2;
        for (int dx = -radius; dx <= radius; dx += step) {
            for (int dz = -radius; dz <= radius; dz += step) {
                if (dx == 0 && dz == 0) {
                    continue;
                }
                if (biomes.get(x + dx, z + dz) != center) {
                    return true;
                }
            }
        }
        return false;
    }

    private final class BiomeSamples {
        private final int minX;
        private final int minZ;
        private final Biome[] samples = new Biome[BIOME_SAMPLE_WIDTH * BIOME_SAMPLE_WIDTH];

        private BiomeSamples(int minX, int minZ) {
            this.minX = minX;
            this.minZ = minZ;
        }

        private Biome get(int x, int z) {
            int index = x - minX + (z - minZ) * BIOME_SAMPLE_WIDTH;
            Biome biome = samples[index];
            if (biome == null) {
                samples[index] = biome = alfheimWorld.getBiome(new BlockPos(x, 0, z));
            }
            return biome;
        }
    }
}
