package com.supermartijn642.stickyredstone.content.wire;

import com.supermartijn642.core.ClientUtils;
import com.supermartijn642.stickyredstone.StickyRedstone;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Created 24/07/2026 by SuperMartijn642
 */
public class DenseStickyRedstoneDustBlockStateModel implements BlockStateModel {

    private final BlockStateModel dummyModel;

    public DenseStickyRedstoneDustBlockStateModel(BlockStateModel original){
        this.dummyModel = original;
    }

    private Iterable<BlockStateModel> models(BlockAndTintGetter level, BlockPos pos){
        DenseStickyRedstoneDustBlockEntity entity = DenseStickyRedstoneDust.getEntity(level, pos);
        if(entity == null)
            return List.of(this.dummyModel);
        DustState connectionState = entity.getState();
        BlockState stateCopy = StickyRedstone.singleStickyRedstoneDust.defaultBlockState();
        BlockStateModelSet modelSet = ClientUtils.getMinecraft().getModelManager().getBlockStateModelSet();
        List<BlockStateModel> models = new ArrayList<>(6);
        for(Direction face : Direction.values()){
            FaceState connections = connectionState.getFace(face);
            if(!connections.isPresent())
                continue;
            BlockState correctState = stateCopy.setValue(SingleStickyRedstoneDust.FACE, face).setValue(SingleStickyRedstoneDust.POWER, connections.power());
            for(int i = 0; i < 4; i++)
                correctState = correctState.setValue(SingleStickyRedstoneDust.getSideProperty(i), connections.get(i));
            models.add(modelSet.get(correctState));
        }
        return models;
    }

    @Override
    public void collectParts(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state, RandomSource random, List<BlockStateModelPart> parts){
        for(BlockStateModel model : this.models(level, pos))
            model.collectParts(level, pos, state, random, parts);
    }

    @Override
    public Material.Baked particleMaterial(@NotNull BlockAndTintGetter level, @NotNull BlockPos pos, @NotNull BlockState state){
        for(BlockStateModel model : this.models(level, pos))
            return model.particleMaterial(level, pos, state);
        return this.dummyModel.particleMaterial(level, pos, state);
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output){
        this.dummyModel.collectParts(random, output);
    }

    @Override
    public Material.Baked particleMaterial(){
        return this.dummyModel.particleMaterial();
    }

    @Override
    public @BakedQuad.MaterialFlags int materialFlags(){
        return this.dummyModel.materialFlags();
    }

    @Override
    public boolean hasMaterialFlag(@BakedQuad.MaterialFlags int flag){
        return this.dummyModel.hasMaterialFlag(flag);
    }
}
