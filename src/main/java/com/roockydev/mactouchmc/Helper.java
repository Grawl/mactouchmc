package com.roockydev.mactouchmc;

import java.util.Locale;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.storage.NbtWriteView;
import net.minecraft.util.ErrorReporter;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class Helper {
  private static MacTouchMC mc;
  private static MinecraftClient mcc;

  public static void init(MacTouchMC mainClass) {
    mc = mainClass;
    mcc = MinecraftClient.getInstance();
  }

  /**
   * Copies the targeted block or entity as a command and returns the action-bar message key, or
   * null when nothing is targeted.
   */
  public static String copyLookAt(boolean hasPermission) {
    HitResult hitResult = mcc.crosshairTarget;
    if (hitResult == null) {
      return null;
    }

    switch (hitResult.getType()) {
      case BLOCK:
        BlockPos blockPos = ((BlockHitResult) hitResult).getBlockPos();
        BlockState blockState = mcc.world.getBlockState(blockPos);
        NbtCompound compound = null;
        if (hasPermission) {
          BlockEntity blockEntity = mcc.world.getBlockEntity(blockPos);
          if (blockEntity != null) {
            compound = blockEntity.createNbtWithIdentifyingData(mcc.world.getRegistryManager());
          }
        }

        copyBlock(blockState, blockPos, compound);
        return "debug.inspect.client.block";
      case ENTITY:
        Entity entity = ((EntityHitResult) hitResult).getEntity();
        Identifier identifier = Registries.ENTITY_TYPE.getId(entity.getType());
        Vec3d pos = entity.getEntityPos();
        NbtCompound entityNbt = null;
        if (hasPermission) {
          NbtWriteView view =
              NbtWriteView.create(ErrorReporter.EMPTY, mcc.world.getRegistryManager());
          entity.writeData(view);
          entityNbt = view.getNbt();
        }

        copyEntity(identifier, pos, entityNbt);
        return "debug.inspect.client.entity";
      default:
        return null;
    }
  }

  public static void copyBlock(BlockState blockState, BlockPos blockPos, NbtCompound compound) {
    if (compound != null) {
      compound.remove("x");
      compound.remove("y");
      compound.remove("z");
      compound.remove("id");
    }

    StringBuilder stringBuilder = new StringBuilder(blockState.toString());
    if (compound != null) {
      stringBuilder.append(compound);
    }

    String command =
        String.format(
            Locale.ROOT,
            "/setblock %d %d %d %s",
            blockPos.getX(),
            blockPos.getY(),
            blockPos.getZ(),
            stringBuilder);
    mcc.keyboard.setClipboard(command);
  }

  public static void copyEntity(Identifier identifier, Vec3d vec3d, NbtCompound compound) {
    String command;
    if (compound != null) {
      compound.remove("UUID");
      compound.remove("Pos");
      compound.remove("Dimension");
      String nbtString = compound.toString();
      command =
          String.format(
              Locale.ROOT,
              "/summon %s %.2f %.2f %.2f %s",
              identifier.toString(),
              vec3d.x,
              vec3d.y,
              vec3d.z,
              nbtString);
    } else {
      command =
          String.format(
              Locale.ROOT,
              "/summon %s %.2f %.2f %.2f",
              identifier.toString(),
              vec3d.x,
              vec3d.y,
              vec3d.z);
    }

    mcc.keyboard.setClipboard(command);
  }
}
