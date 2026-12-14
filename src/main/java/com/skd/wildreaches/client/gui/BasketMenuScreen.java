// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.gui;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.menu.BasketMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class BasketMenuScreen extends AbstractContainerScreen<BasketMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "textures/gui/basket.png");

    public BasketMenuScreen(BasketMenu container, Inventory playerInventory, Component title) {
        super(container, playerInventory, title);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTicks) {
        super.extractRenderState(extractor, mouseX, mouseY, partialTicks);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(extractor, mouseX, mouseY, partialTicks);
        int i = (this.width - this.imageWidth) / 2;
        int j = (this.height - this.imageHeight) / 2;
        extractor.blit(TEXTURE, i, j, this.imageWidth, this.imageHeight, 0.0F, 0.0F, 1.0F, 1.0F);
    }
}
