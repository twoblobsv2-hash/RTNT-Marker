package example.tntmarker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.entity.TntEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.world.ClientWorld;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TntMarkerClient implements ClientModInitializer {

    private static final int SCAN_RADIUS = 32;
    private static final int SCAN_INTERVAL = 10;

    private static final Set<BlockPos> TNT_BLOCKS = new HashSet<>();
    private static final List<Vec3d> TNT_ENTITIES = new ArrayList<>();

    private static int tickCounter = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            tickCounter++;

            if (client.world == null || client.player == null) {
                TNT_BLOCKS.clear();
                TNT_ENTITIES.clear();
                return;
            }

            if (tickCounter % SCAN_INTERVAL == 0) {
                scanForTnt(client);
            }
        });

        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(
                TntMarkerClient::renderHighlights
        );
    }

    private static void scanForTnt(MinecraftClient client) {
        ClientWorld world = client.world;

        if (world == null || client.player == null) {
            return;
        }

        TNT_BLOCKS.clear();
        TNT_ENTITIES.clear();

        BlockPos playerPos = client.player.getBlockPos();

        // Find placed TNT blocks within the scan radius.
        for (int x = -SCAN_RADIUS; x <= SCAN_RADIUS; x++) {
            for (int y = -SCAN_RADIUS; y <= SCAN_RADIUS; y++) {
                for (int z = -SCAN_RADIUS; z <= SCAN_RADIUS; z++) {

                    // Skip positions outside the spherical scan radius.
                    if (x * x + y * y + z * z
                            > SCAN_RADIUS * SCAN_RADIUS) {
                        continue;
                    }

                    BlockPos pos = playerPos.add(x, y, z);

                    if (world.getBlockState(pos).isOf(Blocks.TNT)) {
                        TNT_BLOCKS.add(pos.toImmutable());
                    }
                }
            }
        }

        // Find primed TNT entities within the scan radius.
        Box searchBox = client.player
                .getBoundingBox()
                .expand(SCAN_RADIUS);

        for (TntEntity entity : world.getEntitiesByClass(
                TntEntity.class,
                searchBox,
                entity -> true
        )) {
            TNT_ENTITIES.add(entity.getPos());
        }
    }

    private static void renderHighlights(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();

        if (client.world == null || client.player == null) {
            return;
        }

        Vec3d cameraPos = context.gameRenderer()
                .getCamera()
                .getPos();

        VertexConsumer vertexConsumer = context.consumers()
                .getBuffer(RenderLayers.lines());

        // Highlight the 26 neighbouring blocks around each placed TNT block.
        for (BlockPos tntPos : TNT_BLOCKS) {
            drawNeighbours(vertexConsumer, tntPos, cameraPos);
        }

        // Highlight the 26 neighbouring blocks around each primed TNT entity.
        for (Vec3d entityPos : TNT_ENTITIES) {
            BlockPos entityBlockPos = BlockPos.ofFloored(entityPos);
            drawNeighbours(vertexConsumer, entityBlockPos, cameraPos);
        }
    }

    private static void drawNeighbours(
            VertexConsumer consumer,
            BlockPos markerPos,
            Vec3d cameraPos
    ) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {

                    // Don't highlight the TNT marker's own block.
                    if (x == 0 && y == 0 && z == 0) {
                        continue;
                    }

                    BlockPos neighbour = markerPos.add(x, y, z);

                    Box box = new Box(neighbour)
                            .expand(0.002);

                    drawBox(
                            consumer,
                            box,
                            cameraPos
                    );
                }
            }
        }
    }

    private static void drawBox(
            VertexConsumer consumer,
            Box box,
            Vec3d cameraPos
    ) {
        double minX = box.minX - cameraPos.x;
        double minY = box.minY - cameraPos.y;
        double minZ = box.minZ - cameraPos.z;

        double maxX = box.maxX - cameraPos.x;
        double maxY = box.maxY - cameraPos.y;
        double maxZ = box.maxZ - cameraPos.z;

        // Bottom face
        drawLine(consumer, minX, minY, minZ, maxX, minY, minZ);
        drawLine(consumer, maxX, minY, minZ, maxX, minY, maxZ);
        drawLine(consumer, maxX, minY, maxZ, minX, minY, maxZ);
        drawLine(consumer, minX, minY, maxZ, minX, minY, minZ);

        // Top face
        drawLine(consumer, minX, maxY, minZ, maxX, maxY, minZ);
        drawLine(consumer, maxX, maxY, minZ, maxX, maxY, maxZ);
        drawLine(consumer, maxX, maxY, maxZ, minX, maxY, maxZ);
        drawLine(consumer, minX, maxY, maxZ, minX, maxY, minZ);

        // Vertical edges
        drawLine(consumer, minX, minY, minZ, minX, maxY, minZ);
        drawLine(consumer, maxX, minY, minZ, maxX, maxY, minZ);
        drawLine(consumer, maxX, minY, maxZ, maxX, maxY, maxZ);
        drawLine(consumer, minX, minY, maxZ, minX, maxY, maxZ);
    }

    private static void drawLine(
            VertexConsumer consumer,
            double x1, double y1, double z1,
            double x2, double y2, double z2
    ) {
        // Red outline.
        consumer.vertex((float) x1, (float) y1, (float) z1)
                .color(255, 0, 0, 255)
                .normal(0.0f, 1.0f, 0.0f);

        consumer.vertex((float) x2, (float) y2, (float) z2)
                .color(255, 0, 0, 255)
                .normal(0.0f, 1.0f, 0.0f);
    }
}
