// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.tooltip;

import com.skd.wildreaches.WildReaches;
import com.skd.wildreaches.common.item.block.BasketTooltipComponent;
import com.skd.wildreaches.common.menu.BasketMenu;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public record ClientBasketTooltipComponent(BasketTooltipComponent tooltip) implements ClientTooltipComponent {
    private static final ResourceLocation SLOT_WIDGET =
            ResourceLocation.fromNamespaceAndPath(WildReaches.MOD_ID, "textures/gui/slot_widget.png");

    private static final int CORNER = 5;
    private static final int BUFFER = 1;
    private static final int EDGE = 18;

    @Override
    public void renderImage(@NotNull Font font, int tooltipX, int tooltipY, @NotNull GuiGraphics guiGraphics) {
        int currentX = tooltipX;
        int currentY = tooltipY - 1;

        int texWidth = CORNER * 2 + EDGE * BasketMenu.WIDTH;
        int right = currentX + texWidth;
        int screenWidth = Minecraft.getInstance().getWindow().getGuiScaledWidth();
        if (right > screenWidth) {
            currentX -= right - screenWidth;
        }

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0, 0, 700);

        renderContainerSlots(guiGraphics, currentX, currentY, BasketMenu.WIDTH, BasketMenu.HEIGHT);

        int index = 0;
        for (ItemStack stack : tooltip.contents()) {
            int xp = currentX + 6 + (index % BasketMenu.WIDTH) * EDGE;
            int yp = currentY + 6 + (index / BasketMenu.WIDTH) * EDGE;
            if (!stack.isEmpty()) {
                guiGraphics.renderItem(stack, xp, yp);
                guiGraphics.renderItemDecorations(font, stack, xp, yp);
            }
            index++;
        }

        guiGraphics.pose().popPose();
    }

    private static void renderContainerSlots(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        guiGraphics.blit(SLOT_WIDGET, x, y, 0, 0, CORNER, CORNER);
        guiGraphics.blit(SLOT_WIDGET, x + CORNER + EDGE * width, y + CORNER + EDGE * height,
                CORNER + BUFFER + EDGE + BUFFER, CORNER + BUFFER + EDGE + BUFFER, CORNER, CORNER);
        guiGraphics.blit(SLOT_WIDGET, x + CORNER + EDGE * width, y,
                CORNER + BUFFER + EDGE + BUFFER, 0, CORNER, CORNER);
        guiGraphics.blit(SLOT_WIDGET, x, y + CORNER + EDGE * height,
                0, CORNER + BUFFER + EDGE + BUFFER, CORNER, CORNER);

        for (int row = 0; row < height; row++) {
            guiGraphics.blit(SLOT_WIDGET, x, y + CORNER + EDGE * row,
                    0, CORNER + BUFFER, CORNER, EDGE);
            guiGraphics.blit(SLOT_WIDGET, x + CORNER + EDGE * width, y + CORNER + EDGE * row,
                    CORNER + BUFFER + EDGE + BUFFER, CORNER + BUFFER, CORNER, EDGE);

            for (int col = 0; col < width; col++) {
                if (row == 0) {
                    guiGraphics.blit(SLOT_WIDGET, x + CORNER + EDGE * col, y,
                            CORNER + BUFFER, 0, EDGE, CORNER);
                    guiGraphics.blit(SLOT_WIDGET, x + CORNER + EDGE * col, y + CORNER + EDGE * height,
                            CORNER + BUFFER, CORNER + BUFFER + EDGE + BUFFER, EDGE, CORNER);
                }

                guiGraphics.blit(SLOT_WIDGET, x + CORNER + EDGE * col, y + CORNER + EDGE * row,
                        CORNER + BUFFER, CORNER + BUFFER, EDGE, EDGE);
            }
        }
    }

    @Override
    public int getHeight() {
        return 65;
    }

    @Override
    public int getWidth(@NotNull Font font) {
        return 63;
    }
}
