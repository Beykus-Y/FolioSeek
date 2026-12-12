package io.github.beykusy.folioseek;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Test-only fixture, borrowing the proven input and chat seam from MapWallProof's MIT-licensed client smoke. */
@SuppressWarnings("UnstableApiUsage")
final class CombinedClientCheck {
    private CombinedClientCheck() {
    }

    static void run(ClientGameTestContext test, TestSingleplayerContext world) {
        expectVersion("minecraft", "26.4");
        expectVersion("fabricloader", "0.20.1");
        expectVersion("fabric-api", "0.169.3+26.4");
        expectVersion("folioseek", "0.1.0-alpha.4");
        expectVersion("hopperwright", "0.1.0-alpha.2");
        expectVersion("mapwallproof", "0.1.0+26.4");

        BlockPos player = test.computeOnClient(client -> client.player.blockPosition().immutable());
        BlockPos first = player.offset(-3, 2, 0);
        BlockPos second = player.offset(-3, 1, -1);
        BlockPos station = player.offset(2, 1, 0);
        for (BlockPos frame : List.of(first, second)) {
            BlockPos support = frame.west();
            world.getServer().runCommand("setblock " + coordinates(support) + " minecraft:stone");
            test.waitFor(client -> client.level.getBlockState(support).is(Blocks.STONE), 400);
        }
        world.getServer().runOnServer(server -> {
            var level = world.getConnection().getServerLevel();
            for (BlockPos frame : List.of(first, second)) {
                level.addFreshEntity(new ItemFrame(level, frame, Direction.EAST));
            }
        });
        var frameBounds = new AABB(first.getX(), second.getY(), second.getZ(),
            first.getX() + 1.0, first.getY() + 1.0, first.getZ() + 1.0);
        world.getConnection().waitForChunksRender();
        test.waitFor(client -> {
            var frames = client.level.getEntitiesOfClass(ItemFrame.class, frameBounds);
            return frames.size() == 2 && frames.stream().allMatch(frame -> frame.getDirection() == Direction.EAST)
                && frames.stream().anyMatch(frame -> frame.blockPosition().equals(first))
                && frames.stream().anyMatch(frame -> frame.blockPosition().equals(second));
        }, 400);
        world.getServer().runCommand("setblock " + coordinates(station) + " hopperwright:automatic_stonecutter");
        test.waitFor(client -> "hopperwright:automatic_stonecutter".equals(BuiltInRegistries.BLOCK
            .getKey(client.level.getBlockState(station).getBlock()).toString()), 400);

        auditPress(test, first, "corner 1 marked at");
        auditPress(test, second, "MapWallProof audit: 2×2 facing EAST");
        test.waitFor(client -> {
            List<String> chat = chatTexts(client);
            return chat.contains("Row 1 (top first): . ?") && chat.contains("Row 2 (top first): ? .");
        }, 400);
        System.out.println("FOLIOSEEK_COMBINED_MAP_AND_HOPPER_PASSED: real map audit and tracked automatic stonecutter");
    }

    private static String coordinates(BlockPos position) {
        return position.getX() + " " + position.getY() + " " + position.getZ();
    }

    private static void expectVersion(String id, String expected) {
        String actual = FabricLoader.getInstance().getModContainer(id)
            .orElseThrow(() -> new AssertionError("Missing runtime mod " + id))
            .getMetadata().getVersion().getFriendlyString();
        if (!expected.equals(actual)) {
            throw new AssertionError(id + " runtime version " + actual + "; expected " + expected);
        }
    }

    private static void auditPress(ClientGameTestContext test, BlockPos target, String expected) {
        test.getInput().lookAt(target);
        test.waitFor(client -> client.crosshairPickEntity instanceof ItemFrame frame
            && frame.blockPosition().equals(target), 400);
        KeyMapping key = test.computeOnClient(client -> KeyMapping.get("key.mapwallproof.audit"));
        if (key == null) throw new AssertionError("MapWallProof audit mapping is not registered");
        test.getInput().pressKey(key);
        for (int tick = 0; tick < 20; tick++) {
            if (test.computeOnClient(client -> hasChat(client, expected))) return;
            test.waitTick();
        }
        if (test.computeOnClient(client -> hasChat(client, expected))) return;
        // The published map fixture uses this fallback when software/Xvfb native
        // key injection does not reach the binding. Product logic still handles it.
        test.runOnClient(client -> {
            InputConstants.Key bound = KeyMappingHelper.getBoundKeyOf(key);
            KeyMapping.set(bound, true);
            KeyMapping.click(bound);
            KeyMapping.set(bound, false);
        });
        test.waitFor(client -> hasChat(client, expected), 400);
    }

    private static boolean hasChat(Minecraft client, String expected) {
        return chatTexts(client).stream().anyMatch(line -> line.contains(expected));
    }

    private static List<String> chatTexts(Minecraft client) {
        try {
            Field field = ChatComponent.class.getDeclaredField("allMessages");
            field.setAccessible(true);
            List<String> lines = new ArrayList<>();
            for (Object message : (List<?>) field.get(client.gui.hud.getChat())) {
                if (message instanceof GuiMessage guiMessage) lines.add(guiMessage.content().getString());
            }
            return lines;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Cannot observe MapWallProof chat output in the hosted test client", e);
        }
    }
}
