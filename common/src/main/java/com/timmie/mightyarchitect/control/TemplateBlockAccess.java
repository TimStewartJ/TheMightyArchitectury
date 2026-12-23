package com.timmie.mightyarchitect.control;

import com.timmie.mightyarchitect.control.compose.Cuboid;
import com.timmie.mightyarchitect.foundation.WrappedWorld;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
//? if >=1.21.6 {
//?} else {
/*import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
*///?}
import net.minecraft.util.RandomSource;
//? if =26.3 {
/*import net.minecraft.util.Continuation;
import net.minecraft.world.level.blockscan.BlockMatcher;
import net.minecraft.world.level.blockscan.BlockStateConsumer;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
*///?}
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.material.Fluid;
//? if >=1.21.4 {
//?} else {
/*import net.minecraft.world.level.redstone.NeighborUpdater;
*///?}
import net.minecraft.world.phys.AABB;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.LevelTickAccess;

import java.util.*;
import java.util.function.Predicate;

public class TemplateBlockAccess extends WrappedWorld {

	private Map<BlockPos, BlockState> blocks;
	private Cuboid bounds;
	private BlockPos anchor;
	private boolean localMode;

	/**
	 * One source for the whole template rather than one per query.
	 * <p>
	 * {@code getRandom()} is called six times per block per pass by the neighbour-shape update, so
	 * a fresh {@code RandomSource} per call was twelve allocations per block and made materializing
	 * the same sketch twice give different results. Seeded, because a template that renders
	 * differently every time it is rebuilt cannot be compared against itself - and vanilla does the
	 * same thing, {@code Level} owns exactly one {@code RandomSource}.
	 */
	private final RandomSource random = RandomSource.create(SHAPE_UPDATE_SEED);

	private static final long SHAPE_UPDATE_SEED = 0x4D49474854594100L;

	/** Resolved once: the lookup behind it is a registry query, and the answer never changes. */
	private Holder<Biome> biome;

	public TemplateBlockAccess(Map<BlockPos, BlockState> blocks, Cuboid bounds, BlockPos anchor) {
		super(Minecraft.getInstance().level);
		this.blocks = blocks;
		this.bounds = bounds;
		this.anchor = anchor;
		updateBlockstates();
	}

	public void localMode(boolean local) {
		this.localMode = local;
	}

	//*
	 //* Updates block states to reflect their neighbors (e.g., fence connections, wall alignment).
	 //* Uses direct updateShape() calls instead of updateNeighbourShapes() to avoid cascading
	 //* neighbor update notifications that trigger "Too many chained neighbor updates" errors.
	 //
	private void updateBlockstates() {
		//? if >=1.21.4 {
		Direction[] directions = Direction.values();

		// Multiple passes - blocks may depend on neighbors that haven't been updated yet
		for (int pass = 0; pass < 2; pass++) {
			Map<BlockPos, BlockState> updates = new HashMap<>();

			for (BlockPos pos : blocks.keySet()) {
				BlockState state = blocks.get(pos);
				if (state == null || state.isAir())
					continue;

				BlockPos worldPos = pos.offset(anchor);
				BlockState newState = state;

				// For each direction, compute what this block should look like based on its neighbor
				for (Direction direction : directions) {
					BlockPos neighborWorldPos = worldPos.relative(direction);
					BlockState neighborState = getBlockState(neighborWorldPos);

					// updateShape returns the potentially modified state based on the neighbor
					// This does NOT trigger cascading notifications
					// updateShape signature: (LevelReader, ScheduledTickAccess, BlockPos, Direction, BlockPos, BlockState, RandomSource)
					newState = newState.updateShape(this, this, worldPos, direction, neighborWorldPos, neighborState, this.getRandom());
				}

				if (newState != state) {
					updates.put(pos, newState);
				}
			}

			// Apply all updates at once (batch)
			blocks.putAll(updates);
		}
		//?} else {
		/*Set<BlockPos> keySet = new HashSet<>(blocks.keySet());
		keySet.forEach(pos -> {
			BlockState blockState = blocks.get(pos);
			if (blockState == null)
				return;
			blockState.updateNeighbourShapes(this, pos.offset(anchor), 16);
		});
		*///?}
	}

	//? if >=1.21.4 {
	//?} else {
	/*@Override
	// revert to original neighbor shape behavior
	public void neighborShapeChanged(Direction direction, BlockState blockState, BlockPos blockPos, BlockPos blockPos2, int i, int j) {
		NeighborUpdater.executeShapeUpdate(this, direction, blockState, blockPos, blockPos2, i, j - 1);
	}
	*///?}

	public Set<BlockPos> getAllPositions() {
		return blocks.keySet();
	}

	@Override
	public BlockEntity getBlockEntity(BlockPos pos) {
		return null;
	}

	@Override
	public BlockState getBlockState(BlockPos globalPos) {
		BlockPos pos = localMode ? globalPos : globalPos.subtract(anchor);
		if (getBounds().contains(pos) && blocks.containsKey(pos)) {
			return blocks.get(pos);
		} else {
			return Blocks.AIR.defaultBlockState();
		}
	}

	public Map<BlockPos, BlockState> getBlockMap() {
		return blocks;
	}

	// From 26.3, StructureTemplate.fillFromWorld - what "Save" runs - no longer asks getBlockState
	// for each position: it asks findBlocksIn, whose vanilla scan reads the chunk sections of the
	// level this wraps directly. That bypassed the sketch and saved the real world's blocks around
	// the origin instead, which on a client is all unloaded, so every 26.3 schematic came out air.
	// Answering the scan from getBlockState keeps vanilla's saver, its file format and its block
	// order (it sorts what the scan returns).
	// 26.4 removed fillFromWorld entirely; Schematic reads the local block map directly.
	//? if =26.3 {
	/*@Override
	public BlockMatcher findBlocksIn(BlockPos from, BlockPos to) {
		return new BlockMatcher(this) {
			@Override
			public boolean atLeastMatched(int n) {
				int[] count = {0};
				return forEachUntil((pos, state) -> Continuation.abortIf(++count[0] >= n));
			}

			@Override
			protected boolean anyMatched(Predicate<BlockState> predicate) {
				return scan(from, to, predicate, (pos, state) -> Continuation.ABORT);
			}

			// NeoForge patches position filters into BlockMatcher, with this as the abstract scan;
			// vanilla has neither. Without @Override, these two implement NeoForge's and are unused
			// extras on Fabric. Nothing filters the sketch by position, so a filter is refused
			// rather than silently ignored.
			protected boolean anyMatched(Predicate<BlockState> predicate, BiPredicate<BlockState, BlockPos> atPosition) {
				return scan(from, to, predicate, (pos, state) -> Continuation.abortIf(atPosition.test(state, pos)));
			}

			public BlockMatcher filterPosition(BiPredicate<BlockState, BlockPos> atPosition) {
				throw new UnsupportedOperationException("The sketch cannot be scanned with a position filter");
			}

			@Override
			public void forEach(BiConsumer<BlockPos, BlockState> consumer) {
				forEachUntil((pos, state) -> {
					consumer.accept(pos, state);
					return Continuation.CONTINUE;
				});
			}

			@Override
			public boolean forEachUntil(BlockStateConsumer consumer) {
				return scan(from, to, statePredicate, consumer);
			}
		};
	}

	private boolean scan(BlockPos from, BlockPos to, Predicate<BlockState> predicate, BlockStateConsumer consumer) {
		for (BlockPos pos : BlockPos.betweenClosed(from, to)) {
			BlockState state = getBlockState(pos);
			if (predicate.test(state) && consumer.apply(pos.immutable(), state).shouldAbort())
				return true;
		}
		return false;
	}
	*///?}

	@Override
	public Holder<Biome> getBiome(BlockPos pos) {
		if (biome == null) {
			//? if >=1.21.4 {
			biome = Holder.direct(registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.THE_VOID).value());
			//?} else {
			/*biome = Holder.direct(registryAccess().registryOrThrow(Registries.BIOME).get(Biomes.THE_VOID));
			*///?}
		}
		return biome;
	}

	@Override
	public int getMaxLocalRawBrightness(BlockPos p_201696_1_) {
		return 0xF;
	}

	@Override
	public List<Entity> getEntities(Entity arg0, AABB arg1, Predicate<? super Entity> arg2) {
		return Collections.emptyList();
	}

	@Override
	public <T extends Entity> List<T> getEntitiesOfClass(Class<T> arg0, AABB arg1,
		Predicate<? super T> arg2) {
		return Collections.emptyList();
	}

	@Override
	public List<? extends Player> players() {
		return Collections.emptyList();
	}

	@Override
	public int getBrightness(LightLayer lt, BlockPos p_226658_2_) {
		return lt == LightLayer.BLOCK ? 12 : 14;
	}

	@Override
	public int getLightEmission(BlockPos pos) {
		return super.getLightEmission(pos);
	}

	@Override
	public BlockPos getHeightmapPos(Types heightmapType, BlockPos pos) {
		return BlockPos.ZERO;
	}

	@Override
	public int getHeight(Types heightmapType, int x, int z) {
		return 256;
	}

	@Override
	public boolean isStateAtPosition(BlockPos pos, Predicate<BlockState> predicate) {
		return predicate.test(getBlockState(pos));
	}

	@Override
	public boolean destroyBlock(BlockPos arg0, boolean arg1) {
		return setBlock(arg0, Blocks.AIR.defaultBlockState(), 3);
	}

	@Override
	public boolean removeBlock(BlockPos arg0, boolean arg1) {
		return setBlock(arg0, Blocks.AIR.defaultBlockState(), 3);
	}

	@Override
	public boolean setBlock(BlockPos pos, BlockState state, int p_241211_3_, int p_241211_4_) {
		blocks.put(localMode ? pos : pos.subtract(anchor), state);
		return true;
	}

	@Override
	public LevelTickAccess<Block> getBlockTicks() {
		return BlackholeTickAccess.emptyLevelList();
	}

	@Override
	public LevelTickAccess<Fluid> getFluidTicks() {
		return BlackholeTickAccess.emptyLevelList();
	}

	@Override
	public RandomSource getRandom() {
		return random;
	}

	@Override
	public void updateNeighborsAt(BlockPos p_195593_1_, Block p_195593_2_) {}

	@Override
	public void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags) {}

	@Override
	//? if >=1.21.6 {
	//?} else {
	/*public void playSound(Player player, BlockPos pos, SoundEvent soundIn, SoundSource category, float volume,
		float pitch) {}

	@Override
	*///?}
	public void addParticle(ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed,
		double zSpeed) {}

	@Override
	//? if >=1.21.6 {
	public void levelEvent(Entity entity, int type, BlockPos pos, int data) {}
	//?} else {
	/*public void levelEvent(Player player, int type, BlockPos pos, int data) {}
	*///?}

	public Cuboid getBounds() {
		return bounds;
	}

}
