package ru.sinegubov.breweryluck;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Directional;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.block.data.type.TrapDoor;
import org.bukkit.block.data.type.WallSign;

import java.util.List;

public class StructureValidator {

    private static final List<BlockFace> HORIZONTAL_FACES = List.of(
            BlockFace.NORTH, BlockFace.SOUTH, BlockFace.EAST, BlockFace.WEST
    );

    public static boolean isValidMidKazino(Block signBlock) {
        if (!(signBlock.getBlockData() instanceof WallSign wallSign)) return false;

        BlockFace signFacing = wallSign.getFacing();
        Block baseBlock = signBlock.getRelative(signFacing.getOppositeFace());
        if (baseBlock.getType() != Material.CHISELED_STONE_BRICKS) return false;

        Block topBlock = baseBlock.getRelative(BlockFace.UP);
        if (topBlock.getType() != Material.STONE_BRICK_STAIRS) return false;

        if (topBlock.getBlockData() instanceof Stairs stairs) {
            return stairs.getHalf() == Stairs.Half.BOTTOM && stairs.getFacing() == signFacing;
        }
        return false;
    }

    public static boolean isValidBigLacky(Block signBlock) {
        if (!(signBlock.getBlockData() instanceof WallSign wallSign)) return false;

        BlockFace signFacing = wallSign.getFacing();
        Block brickStairs = signBlock.getRelative(signFacing.getOppositeFace());
        if (brickStairs.getType() != Material.BRICK_STAIRS) return false;

        if (brickStairs.getBlockData() instanceof Stairs stairs) {
            if (stairs.getHalf() != Stairs.Half.BOTTOM) return false;
        }

        Block lamp1 = brickStairs.getRelative(BlockFace.UP);
        Block lamp2 = lamp1.getRelative(BlockFace.UP);
        if (lamp1.getType() != Material.REDSTONE_LAMP || lamp2.getType() != Material.REDSTONE_LAMP) {
            return false;
        }

        for (BlockFace side : HORIZONTAL_FACES) {
            if (side == signFacing) continue;
            Block redstoneBottom = brickStairs.getRelative(side);
            if (checkRedstoneColumn(redstoneBottom)) {
                return true;
            }
        }
        return false;
    }

    private static boolean checkRedstoneColumn(Block bottom) {
        Block mid = bottom.getRelative(BlockFace.UP);
        Block top = mid.getRelative(BlockFace.UP);

        if (bottom.getType() != Material.REDSTONE_BLOCK
                || mid.getType() != Material.REDSTONE_BLOCK
                || top.getType() != Material.REDSTONE_BLOCK) {
            return false;
        }

        boolean nsTrapdoors = hasOpenTrapdoorsOnSides(bottom, BlockFace.NORTH, BlockFace.SOUTH)
                && hasOpenTrapdoorsOnSides(mid, BlockFace.NORTH, BlockFace.SOUTH)
                && hasOpenTrapdoorsOnSides(top, BlockFace.NORTH, BlockFace.SOUTH);

        boolean ewTrapdoors = hasOpenTrapdoorsOnSides(bottom, BlockFace.EAST, BlockFace.WEST)
                && hasOpenTrapdoorsOnSides(mid, BlockFace.EAST, BlockFace.WEST)
                && hasOpenTrapdoorsOnSides(top, BlockFace.EAST, BlockFace.WEST);

        return nsTrapdoors || ewTrapdoors;
    }

    private static boolean hasOpenTrapdoorsOnSides(Block center, BlockFace face1, BlockFace face2) {
        return isAttachedOpenIronTrapdoor(center.getRelative(face1), face1)
                && isAttachedOpenIronTrapdoor(center.getRelative(face2), face2);
    }

    private static boolean isAttachedOpenIronTrapdoor(Block trapBlock, BlockFace expectedFacing) {
        if (trapBlock.getType() != Material.IRON_TRAPDOOR) return false;
        BlockData data = trapBlock.getBlockData();
        if (data instanceof TrapDoor trapDoor && data instanceof Directional dir) {
            return trapDoor.isOpen() && dir.getFacing() == expectedFacing;
        }
        return false;
    }
}
