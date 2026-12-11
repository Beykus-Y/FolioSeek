package io.github.beykusy.folioseek.mixin;

import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(BookViewScreen.class)
public interface BookViewAccessor {
    @Accessor("bookAccess") BookViewScreen.BookAccess folioseek$getBookAccess();
    @Accessor("currentPage") int folioseek$getCurrentPage();
}
