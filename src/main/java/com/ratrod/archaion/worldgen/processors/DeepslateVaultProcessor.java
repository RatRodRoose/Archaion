package com.ratrod.archaion.worldgen.processors;

import com.mojang.serialization.MapCodec;
import com.ratrod.archaion.datagen.loot.ACLootTables;
import com.ratrod.archaion.registry.ACTrialVariants;
import com.ratrod.archaion.registry.ACStructureProcessorTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class DeepslateVaultProcessor extends StructureProcessor {
    public static final MapCodec<DeepslateVaultProcessor> CODEC = MapCodec.unit(DeepslateVaultProcessor::new);

    private static final Map<Block, SpawnerMarker> SPAWNER_MARKERS = Map.of(
            Blocks.WHITE_CONCRETE, new SpawnerMarker("archaion:slated", ACLootTables.EQUIPMENT_DEEPSLATE_SPAWNER_MELEE),
            Blocks.LIGHT_GRAY_CONCRETE, new SpawnerMarker("archaion:wight", ACLootTables.EQUIPMENT_DEEPSLATE_SPAWNER_RANGED),
            Blocks.GRAY_CONCRETE, new SpawnerMarker("archaion:brave", ACLootTables.EQUIPMENT_DEEPSLATE_SPAWNER_MELEE),
            Blocks.BLACK_CONCRETE, new SpawnerMarker("archaion:deepslate_sentinel", ACLootTables.EQUIPMENT_DEEPSLATE_SPAWNER_MELEE),
            Blocks.YELLOW_CONCRETE, new SpawnerMarker("archaion:grimoray", ACLootTables.EQUIPMENT_DEEPSLATE_SPAWNER_RANGED),
            Blocks.CYAN_CONCRETE, new SpawnerMarker("archaion:haunter", ACLootTables.EQUIPMENT_DEEPSLATE_SPAWNER_MELEE)
    );

    @Override
    public StructureTemplate.@Nullable StructureBlockInfo process(LevelReader level, BlockPos targetPosition, BlockPos referencePos, StructureTemplate.StructureBlockInfo originalBlockInfo, StructureTemplate.StructureBlockInfo processedBlockInfo, StructurePlaceSettings settings, @Nullable StructureTemplate template) {
        BlockState state = processedBlockInfo.state();
        SpawnerMarker marker = SPAWNER_MARKERS.get(state.getBlock());
        if (marker != null) {
            CompoundTag nbt = new CompoundTag();
            CompoundTag spawnData = new CompoundTag();
            CompoundTag entityTag = new CompoundTag();
            entityTag.putString("id", marker.entity().toString());
            spawnData.put("entity", entityTag);
            CompoundTag equipmentTag = new CompoundTag();
            equipmentTag.putString("loot_table", marker.equipment().location().toString());
            equipmentTag.putFloat("slot_drop_chances", 0.0F);
            spawnData.put("equipment", equipmentTag);
            nbt.put("spawn_data", spawnData);
            return new StructureTemplate.StructureBlockInfo(processedBlockInfo.pos(), ACTrialVariants.DEEPSLATE_SPAWNER.block().get().defaultBlockState(), nbt);
        }
        if (processedBlockInfo.nbt() != null && (state.is(Blocks.VAULT) || ACTrialVariants.isVaultBlock(state.getBlock()))) {
            CompoundTag nbt = processedBlockInfo.nbt().copy();
            nbt.remove("server_data");
            nbt.remove("shared_data");
            return new StructureTemplate.StructureBlockInfo(processedBlockInfo.pos(), state, nbt);
        }
        return processedBlockInfo;
    }

    private record SpawnerMarker(ResourceLocation entity, ResourceKey<LootTable> equipment) {
        private SpawnerMarker(String entity, ResourceKey<LootTable> equipment) {
            this(ResourceLocation.parse(entity), equipment);
        }
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return ACStructureProcessorTypes.DEEPSLATE_VAULT.get();
    }
}
