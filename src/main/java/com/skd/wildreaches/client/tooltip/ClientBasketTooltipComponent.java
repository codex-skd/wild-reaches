// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.tooltip;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.item.block.BasketTooltipComponent;
import com.skd.wildreaches.common.menu.BasketMenu;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public record ClientBasketTooltipComponent(BasketTooltipComponent tooltip) implements ClientTooltipComponent {
    private static final Identifier SLOT_WIDGET =
            Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "textures/gui/slot_widget.png");

    private static final int CORNER = 5;
    private static final int BUFFER = 1;
    private static final int EDGE = 18;

    @Override
    public void extractImage(@NotNull Font font, int tooltipX, int tooltipY, int screenWidth, int screenHeight,
                             @NotNull GuiGraphicsExtractor extractor) {
        int currentX = tooltipX;
        int currentY = tooltipY - 1;

        int texWidth = CORNER * 2 + EDGE * BasketMenu.WIDTH;
        int right = currentX + texWidth;
        if (right > screenWidth) {
            currentX -= right - screenWidth;
        }

        renderContainerSlots(extractor, currentX, currentY, BasketMenu.WIDTH, BasketMenu.HEIGHT);

        int index = 0;
        for (ItemStack stack : tooltip.contents()) {
            int xp = currentX + 6 + (index % BasketMenu.WIDTH) * EDGE;
            int yp = currentY + 6 + (index / BasketMenu.WIDTH) * EDGE;
            if (!stack.isEmpty()) {
                extractor.item(stack, xp, yp);
                extractor.itemDecorations(font, stack, xp, yp);
            }
            index++;
        }
    }

    private static void renderContainerSlots(GuiGraphicsExtractor extractor, int x, int y, int width, int height) {
        blit(extractor, x, y, 0, 0, CORNER, CORNER);
        blit(extractor, x + CORNER + EDGE * width, y + CORNER + EDGE * height,
                CORNER + BUFFER + EDGE + BUFFER, CORNER + BUFFER + EDGE + BUFFER, CORNER, CORNER);
        blit(extractor, x + CORNER + EDGE * width, y,
                CORNER + BUFFER + EDGE + BUFFER, 0, CORNER, CORNER);
        blit(extractor, x, y + CORNER + EDGE * height,
                0, CORNER + BUFFER + EDGE + BUFFER, CORNER, CORNER);

        for (int row = 0; row < height; row++) {
            blit(extractor, x, y + CORNER + EDGE * row,
                    0, CORNER + BUFFER, CORNER, EDGE);
            blit(extractor, x + CORNER + EDGE * width, y + CORNER + EDGE * row,
                    CORNER + BUFFER + EDGE + BUFFER, CORNER + BUFFER, CORNER, EDGE);

            for (int col = 0; col < width; col++) {
                if (row == 0) {
                    blit(extractor, x + CORNER + EDGE * col, y,
                            CORNER + BUFFER, 0, EDGE, CORNER);
                    blit(extractor, x + CORNER + EDGE * col, y + CORNER + EDGE * height,
                            CORNER + BUFFER, CORNER + BUFFER + EDGE + BUFFER, EDGE, CORNER);
                }

                blit(extractor, x + CORNER + EDGE * col, y + CORNER + EDGE * row,
                        CORNER + BUFFER, CORNER + BUFFER, EDGE, EDGE);
            }
        }
    }

    private static void blit(GuiGraphicsExtractor extractor, int x, int y, int u, int v, int width, int height) {
        float s = 1.0F / 64.0F;
        extractor.blit(SLOT_WIDGET, x, y, width, height, u * s, v * s, (u + width) * s, (v + height) * s);
    }

    @Override
    public int getHeight(@NotNull Font font) {
        return 65;
    }

    @Override
    public int getWidth(@NotNull Font font) {
        return 63;
    }
}
