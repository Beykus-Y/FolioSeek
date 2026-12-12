package io.github.beykusy.folioseek;

import java.util.ArrayList;
import java.util.List;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.beykusy.folioseek.mixin.BookViewAccessor;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.client.input.InputQuirks;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.WrittenBookContent;

@SuppressWarnings("UnstableApiUsage")
public final class ReaderClientTest implements FabricClientGameTest {
    // Access only on the Minecraft client thread, including from the probe.
    private static final List<Component> findDispatches = new ArrayList<>();
    private static boolean observeFind;

    public static void observeFindDispatch(Component message) {
        if (observeFind && message.getContents() instanceof TranslatableContents contents
            && List.of("folioseek.result", "folioseek.empty").contains(contents.getKey())) {
            findDispatches.add(message.copy());
        }
    }

    @Override public void runTest(ClientGameTestContext test) {
        boolean combined = Boolean.getBoolean("folioseek.combinedAcceptance");
        var builder = test.worldBuilder();
        // The proven wall fixture uses creative's longer entity reach for the raycast.
        try (var world = (combined
            ? builder.adjustSettings(settings -> settings.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE))
            : builder).create()) {
            world.getConnection().waitForChunksRender();
            signedReader(test);
            lecternReader(test);
            narratorDispatch(test);
            test.runOnClient(client -> client.gui.setScreen(null));
            if (combined) {
                CombinedClientCheck.run(test, world);
            }
        }
        System.out.println("FOLIOSEEK_CLIENT_ACCEPTANCE_PASSED");
    }

    private static void signedReader(ClientGameTestContext test) {
        test.setScreen(() -> new BookViewScreen(new BookViewScreen.BookAccess(List.of(
            Component.literal("Preface"), Component.literal("Снег and cafe\u0301"), Component.literal("снег")))));
        find(test);
        test.runOnClient(client -> require(client.gui.screen().getFocused() == query(client.gui.screen()),
            "Search must focus its text input immediately"));
        test.getInput().typeChars("СНЕГ");
        checkPage(test, 1);
        test.getInput().pressKey(InputConstants.KEY_RETURN);
        checkPage(test, 2);
        modifiedKey(test, InputConstants.KEY_RETURN, '\r', 0x0001); // SDL KMOD_LSHIFT
        checkPage(test, 1);
        test.getInput().pressKey(InputConstants.KEY_TAB);
        test.getInput().pressKey(InputConstants.KEY_TAB);
        test.runOnClient(client -> require(client.gui.screen().getFocused() instanceof AbstractWidget button
            && button.getMessage().getString().equals(">"), "Tab must reach the next matching page button"));
        test.getInput().pressKey(InputConstants.KEY_SPACE);
        checkPage(test, 2);
        find(test);
        test.runOnClient(client -> verifyGeometry(client.gui.screen()));
        test.takeScreenshot("folioseek-signed-reader");
        test.runOnClient(client -> ((BookViewScreen) client.gui.screen()).setBookAccess(
            new BookViewScreen.BookAccess(List.of(Component.literal("Different book")))));
        test.waitFor(client -> !query(client.gui.screen()).isVisible());
        find(test);
        test.runOnClient(client -> require(query(client.gui.screen()).getValue().isEmpty(),
            "Replacement must not inherit previous book query"));
        test.getInput().pressKey(InputConstants.KEY_ESCAPE);
        test.runOnClient(client -> require(client.gui.screen() instanceof BookViewScreen
            && !query(client.gui.screen()).isVisible(), "First Escape closes find, not the book"));
        test.getInput().resizeWindow(480, 360);
        test.waitTick();
        find(test);
        test.runOnClient(client -> verifyGeometry(client.gui.screen()));
        test.takeScreenshot("folioseek-narrow-reader");
        test.getInput().pressKey(InputConstants.KEY_ESCAPE);
        // 640×480 physical at Auto 2× is the smallest Auto GUI viewport,
        // 320×240 effective. There is no room for a row plus status below Done;
        // Find must use the compact rail right of the book instead of floating
        // over the lower page (the old y=153 layout at this size).
        test.getInput().resizeWindow(640, 480);
        test.waitTick();
        test.runOnClient(client -> require(client.gui.screen().width == 320
                && client.gui.screen().height == 240,
            "640x480 at Auto GUI scale must give a 320x240 effective viewport, got "
                + client.gui.screen().width + "x" + client.gui.screen().height));
        find(test);
        test.runOnClient(client -> verifyGeometry(client.gui.screen()));
        test.getInput().typeChars("different");
        checkPage(test, 0);
        test.runOnClient(client -> verifyGeometry(client.gui.screen()));
        test.takeScreenshot("folioseek-small-reader");
        test.getInput().pressKey(InputConstants.KEY_ESCAPE);
        test.runOnClient(client -> require(client.gui.screen() instanceof BookViewScreen
            && !query(client.gui.screen()).isVisible(), "Escape closes find at the smallest viewport"));
    }

    private static void narratorDispatch(ClientGameTestContext test) {
        test.setScreen(() -> new BookViewScreen(new BookViewScreen.BookAccess(List.of(
            Component.literal("Preface"), Component.literal("needle"), Component.literal("needle again")))));
        find(test);
        Component pageTwo = Component.translatable("folioseek.result", 1, 2, 2);
        Component pageThree = Component.translatable("folioseek.result", 2, 2, 3);

        test.runOnClient(client -> {
            findDispatches.clear();
            observeFind = true;
            EditBox input = query(client.gui.screen());
            // Both responders run in one client tick; only the last query may dispatch.
            input.setValue("no matches");
            input.setValue("needle");
        });
        waitForNarrationTicks(test);
        expectDispatches(test, List.of(pageTwo));
        test.getInput().pressKey(InputConstants.KEY_RETURN);
        waitForNarrationTicks(test);
        expectDispatches(test, List.of(pageTwo, pageThree));

        test.runOnClient(client -> {
            EditBox input = query(client.gui.screen());
            input.setValue("no matches");
            client.keyboardHandler.keyPress(client.getWindow().handle(), 1,
                new KeyEvent(InputConstants.KEY_ESCAPE, 27, 0, false));
            require(!input.isVisible(), "Escape should close Find while a new narration is pending");
        });
        waitForNarrationTicks(test);
        expectDispatches(test, List.of(pageTwo, pageThree));
        find(test);
        test.runOnClient(client -> query(client.gui.screen()).setValue("needle"));
        waitForNarrationTicks(test);
        expectDispatches(test, List.of(pageTwo, pageThree, pageThree));

        test.runOnClient(client -> {
            query(client.gui.screen()).setValue("no matches");
            client.gui.setScreen(null);
        });
        waitForNarrationTicks(test);
        expectDispatches(test, List.of(pageTwo, pageThree, pageThree));
        test.runOnClient(client -> {
            observeFind = false;
            findDispatches.clear();
        });
        System.out.println("FOLIOSEEK_NARRATOR_DISPATCH_PASSED (not native speech)");
    }

    private static void waitForNarrationTicks(ClientGameTestContext test) {
        for (int i = 0; i < 20; i++) test.waitTick();
    }

    private static void expectDispatches(ClientGameTestContext test, List<Component> expected) {
        test.runOnClient(client -> require(findDispatches.equals(expected),
            "Expected Find narrator dispatches " + expected + ", got " + findDispatches));
    }

    private static void verifyGeometry(Screen reader) {
        var visible = Screens.getWidgets(reader).stream().filter(AbstractWidget::isVisible).toList();
        var done = visible.stream().filter(widget -> widget.getMessage().equals(CommonComponents.GUI_DONE))
            .findFirst().orElseThrow(() -> new AssertionError("Vanilla Done must remain visible"));
        var find = visible.stream().filter(widget -> widget instanceof EditBox
            || List.of("<", ">", "X").contains(widget.getMessage().getString())).toList();
        require(find.size() == 4, "Expected Find text field and three visible buttons");
        // Vanilla single-page book measured from packaged-client captures at 1×
        // and 2×: centre-74 .. centre+69 horizontally, ending at y=181.
        int bookLeft = reader.width / 2 - 74;
        int bookRight = reader.width / 2 + 69;
        for (AbstractWidget control : find) {
            require(control.getX() >= 0 && control.getY() >= 0
                && control.getX() + control.getWidth() <= reader.width
                && control.getY() + control.getHeight() <= reader.height,
                "Find controls must fit both default and narrow windows");
            require(control.getX() + control.getWidth() <= done.getX()
                || control.getY() + control.getHeight() <= done.getY()
                || done.getX() + done.getWidth() <= control.getX()
                || done.getY() + done.getHeight() <= control.getY(),
                "Find must not cover the vanilla Done control");
            require(control.getX() + control.getWidth() <= bookLeft
                || control.getY() >= 181
                || bookRight <= control.getX()
                || control.getY() + control.getHeight() <= 0,
                "Find must not cover the book at any tested window size");
        }
        for (int i = 0; i < find.size(); i++) {
            for (int j = i + 1; j < find.size(); j++) {
                AbstractWidget a = find.get(i);
                AbstractWidget b = find.get(j);
                require(a.getX() + a.getWidth() <= b.getX()
                    || a.getY() + a.getHeight() <= b.getY()
                    || b.getX() + b.getWidth() <= a.getX()
                    || b.getY() + b.getHeight() <= a.getY(),
                    "Find controls must not overlap each other");
            }
        }
    }

    private static void lecternReader(ClientGameTestContext test) {
        final var data = new SimpleContainerData(1);
        final var signed = new ItemStack(Items.WRITTEN_BOOK);
        signed.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(
            Filterable.passThrough("FolioSeek fixture"), "Fixture", 0,
            List.of(Filterable.passThrough(Component.literal("intro")),
                    Filterable.passThrough(Component.literal("findable"))), true));
        test.setScreen(() -> new LecternScreen(
            new LecternMenu(203, new SimpleContainer(signed), data), null, Component.empty()));
        find(test);
        test.getInput().typeChars("findable");
        checkPage(test, 1);
        test.runOnClient(client -> require(((LecternScreen) client.gui.screen()).getMenu().getPage() == 0,
            "Preview must not change the authoritative lectern page"));
        test.getInput().pressKey(InputConstants.KEY_ESCAPE);
        checkPage(test, 0);
        test.runOnClient(client -> require(!query(client.gui.screen()).isVisible(), "Escape closes lectern search"));
    }

    private static void find(ClientGameTestContext test) {
        modifiedKey(test, InputConstants.KEY_F, 'f', InputQuirks.EDIT_SHORTCUT_KEY_MODIFIER);
        test.waitFor(client -> query(client.gui.screen()).isVisible());
    }

    // 26.4's Fabric TestInput constructs press events with a zero modifier mask,
    // even while its key-state simulation holds modifiers. Use the actual Minecraft
    // input handler with an explicit chord, not a call into the FolioSeek listener.
    private static void modifiedKey(ClientGameTestContext test, int scancode, int keycode, int modifiers) {
        test.runOnClient(client -> client.keyboardHandler.keyPress(client.getWindow().handle(), 1,
            new KeyEvent(scancode, keycode, modifiers, false)));
    }

    private static EditBox query(Screen screen) {
        return Screens.getWidgets(screen).stream().filter(EditBox.class::isInstance)
            .map(EditBox.class::cast).findFirst().orElseThrow();
    }

    private static void checkPage(ClientGameTestContext test, int page) {
        test.runOnClient(client -> require(((BookViewAccessor) client.gui.screen()).folioseek$getCurrentPage() == page,
            "Expected displayed page index " + page));
    }

    private static void require(boolean condition, String text) {
        if (!condition) throw new AssertionError(text);
    }
}
