package io.github.beykusy.folioseek;

import java.util.List;
import io.github.beykusy.folioseek.mixin.BookViewAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.MutableComponent;

public final class FolioSeekClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            // Different book reader implementations have different page and input contracts.
            if (screen.getClass() == BookViewScreen.class || screen.getClass() == LecternScreen.class) {
                BookViewScreen reader = (BookViewScreen) screen;
                // Fabric recreates per-screen events and widgets on resize. A local lectern
                // preview must not become the page from which vanilla controls next operate.
                restoreLecternPage(reader);
                new SearchBar(client, reader, width, height).install();
            }
        });
    }

    private static void restoreLecternPage(BookViewScreen reader) {
        if (reader instanceof LecternScreen lectern) reader.setPage(lectern.getMenu().getPage());
    }

    private static final class SearchBar {
        private final Minecraft client;
        private final BookViewScreen reader;
        private final BookViewAccessor book;
        private final EditBox input;
        private final Button previous;
        private final Button next;
        private final Button close;
        private final List<AbstractWidget> widgets;
        private final FindLayout layout;
        private final FindNarration<Component> narration = new FindNarration<>();
        private BookViewScreen.BookAccess activeBook;
        private List<Integer> matches = List.of();
        private int selected = -1;
        private boolean open;

        private SearchBar(Minecraft client, BookViewScreen reader, int width, int height) {
            this.client = client;
            this.reader = reader;
            this.book = (BookViewAccessor) reader;
            List<AbstractWidget> vanilla = Screens.getWidgets(reader);
            int nativeBottom = vanilla.stream().filter(AbstractWidget::isVisible)
                .mapToInt(widget -> widget.getY() + widget.getHeight()).max().orElse(0);
            int footerTop = vanilla.stream().filter(AbstractWidget::isVisible)
                .mapToInt(AbstractWidget::getY).max().orElse(height);
            layout = FindLayout.fit(width, height, nativeBottom, footerTop);
            input = new EditBox(reader.getFont(), layout.inputX(), layout.inputY(), layout.inputWidth(), 20, tr("find"));
            input.setMaxLength(128);
            input.setHint(tr("find"));
            input.setResponder(this::refresh);
            int buttons = layout.buttonsX();
            previous = button("previous", "<", buttons, () -> move(-1));
            next = button("next", ">", buttons + 22, () -> move(1));
            close = button("close", "X", buttons + 44, this::hide);
            widgets = List.of(input, previous, next, close);
        }

        private Button button(String key, String symbol, int x, Runnable run) {
            return Button.builder(Component.literal(symbol), button -> run.run())
                .bounds(x, layout.buttonsY(), 20, 20)
                .createNarration(message -> tr(key))
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(tr(key)))
                .build();
        }

        private void install() {
            for (AbstractWidget widget : widgets) {
                widget.setVisible(false);
                Screens.getWidgets(reader).add(widget);
            }
            ScreenKeyboardEvents.allowKeyPress(reader).register((screen, key) -> key(key));
            ScreenMouseEvents.allowMouseClick(reader).register((screen, mouse) -> mouse(mouse));
            ScreenEvents.afterTick(reader).register(screen -> {
                if (!open) return;
                if (!sameBook()) hide();
                else narration.tick(client.getNarrator()::saySystemQueued);
            });
            ScreenEvents.afterExtract(reader).register((screen, graphics) -> drawStatus(graphics));
            ScreenEvents.remove(reader).register(screen -> hide());
        }

        private boolean supported() {
            return !(reader instanceof LecternScreen lectern) || lectern.getMenu().getBook().is(Items.WRITTEN_BOOK);
        }

        private boolean key(KeyEvent key) {
            if (key.key() == InputConstants.KEY_F && key.hasControlDownWithQuirk()) {
                if (key.repeat()) return !open;
                if (!supported()) return true;
                if (open) showFocus(); else show();
                return false;
            }
            if (!open) return true;
            if (!sameBook()) { hide(); return true; }
            switch (key.key()) {
                case InputConstants.KEY_ESCAPE -> hide();
                case InputConstants.KEY_RETURN, InputConstants.KEY_NUMPADENTER -> move(key.hasShiftDown() ? -1 : 1);
                case InputConstants.KEY_TAB -> cycleFocus(key.hasShiftDown() ? -1 : 1);
                default -> {
                    var focused = reader.getFocused();
                    if (focused != null && widgets.contains(focused)) focused.keyPressed(key);
                }
            }
            return false; // Do not invoke vanilla page keys or active book links during preview.
        }

        private boolean mouse(MouseButtonEvent event) {
            if (!open) return true;
            if (!sameBook()) { hide(); return true; }
            for (AbstractWidget widget : widgets) {
                if (widget.isMouseOver(event.x(), event.y()) && widget.mouseClicked(event, false)) {
                    if (open) focus(widget);
                    break;
                }
            }
            return false;
        }

        private void show() {
            activeBook = book.folioseek$getBookAccess();
            open = true;
            for (AbstractWidget widget : widgets) widget.setVisible(true);
            refresh(input.getValue());
            showFocus();
        }

        private void showFocus() {
            focus(input);
        }

        private void focus(AbstractWidget widget) {
            reader.setFocused(widget);
        }

        private void cycleFocus(int delta) {
            var focusable = widgets.stream().filter(widget -> widget.active).toList();
            int prior = focusable.indexOf(reader.getFocused());
            if (prior < 0) prior = delta > 0 ? -1 : 0;
            focus(focusable.get(Math.floorMod(prior + delta, focusable.size())));
        }

        private boolean sameBook() {
            return open && supported() && activeBook == book.folioseek$getBookAccess();
        }

        private void hide() {
            if (!open) return;
            open = false;
            activeBook = null;
            matches = List.of();
            selected = -1;
            narration.clear();
            input.setValue("");
            // Vanilla may clear the focus before Fabric fires ScreenEvents.remove.
            var focused = reader.getFocused();
            if (focused != null && widgets.contains(focused)) reader.clearFocus();
            for (AbstractWidget widget : widgets) widget.setVisible(false);
            restoreLecternPage(reader);
        }

        private void refresh(String query) {
            if (!sameBook()) return;
            matches = query.isBlank() ? List.of() : BookSearch.findPages(
                activeBook.pages().stream().map(Component::getString).toList(), query);
            selected = BookSearch.fromPage(matches, book.folioseek$getCurrentPage());
            previous.active = next.active = matches.size() > 1;
            jump();
            if (query.isBlank()) narration.clear();
            else narration.update(resultStatus());
        }

        private void move(int delta) {
            if (!sameBook()) return;
            selected = BookSearch.step(matches, selected, delta);
            jump();
            if (!input.getValue().isBlank()) narration.update(resultStatus());
        }

        private void jump() {
            if (selected >= 0) {
                // In 26.4 setPage updates local state only. Lectern.forcePage is the
                // packet-producing path and is deliberately never called by FolioSeek.
                reader.setPage(matches.get(selected));
            }
        }

        private Component resultStatus() {
            return selected < 0 ? tr("empty")
                : Component.translatable("folioseek.result", selected + 1, matches.size(), matches.get(selected) + 1);
        }

        private void drawStatus(GuiGraphicsExtractor graphics) {
            if (!sameBook()) return;
            Component status = input.getValue().isBlank() ? tr("hint") : resultStatus();
            var lines = reader.getFont().split(status, layout.statusWidth() - 6);
            int count = Math.min(layout.statusLines(), lines.size());
            if (count == 0) return;
            graphics.fill(layout.statusX(), layout.statusY(), layout.statusX() + layout.statusWidth(),
                layout.statusY() + count * 9 + 2, 0xD91B2028);
            for (int line = 0; line < count; line++) {
                graphics.text(reader.getFont(), lines.get(line), layout.statusX() + 3,
                    layout.statusY() + 1 + line * 9, 0xFFFFFFFF);
            }
        }
    }

    private static MutableComponent tr(String key) {
        return Component.translatable("folioseek." + key);
    }
}
