package example.tntmarker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.TntEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;

import java.util.HashSet;
import java.util.Set;

public final class TntMarkerClient implements ClientModInitializer {
    private static final int SCAN_RADIUS = 32;
    private static Set<BlockPos> highlighted = Set.of();

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> refreshMarkers(client));
        WorldRenderEvents.AFTER_ENTITIES.register(context -> renderOutlines(
                context.matrixStack(),
                context.consumers(),
                context.camera().getPos()
        ));
    }

    private static void refreshMarkers(MinecraftClient client) {
        World world = client.world;
        if (world == null || client.player == null) {
            highlighted = Set.of();
            return;
        }

        Set<BlockPos> next = new HashSet<>();
        BlockPos playerPos = client.player.getBlockPos();
        int r = SCAN_RADIUS;

        BlockPos min = playerPos.add(-r, -r, -r);
        BlockPos max = playerPos.add(r, r, r);

        for (BlockPos pos : BlockPos.iterate(min, max)) {
            if (world.getBlockState(pos).isOf(Blocks.TNT)) {
                addNeighbours(next, pos.toImmutable());
            }
        }

        Box searchBox = client.player.getBoundingBox().expand(SCAN_RADIUS);
        for (TntEntity tnt : world.getEntitiesByClass(TntEntity.class, searchBox, entity -> true)) {
            addNeighbours(next, BlockPos.ofFloored(tnt.getX(), tnt.getY(), tnt.getZ()));
        }

        highlighted = Set.copyOf(next);
    }

    private static void addNeighbours(Set<BlockPos> output, BlockPos center) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    output.add(center.add(x, y, z));
                }
            }
        }
    }

    private static void renderOutlines(MatrixStack matrices, net.minecraft.client.render.VertexConsumerProvider consumers, Vec3d cameraPos) {
        if (highlighted.isEmpty()) return;

        VertexConsumer lines = consumers.getBuffer(RenderLayer.getLines());
        matrices.push();
        matrices.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

        for (BlockPos pos : highlighted) {
            Box box = new Box(pos).expand(0.002);
            net.minecraft.client.render.WorldRenderer.drawBox(
                    matrices, lines, box,
                    1.0f, 0.0f, 0.0f, 1.0f
            );
        }

        matrices.pop();
    }
}
