// Ported from Terra Incognita by Azmalent (GPL-3.0), https://github.com/Azmalent/terra-incognita
package com.skd.wildreaches.client.renderer.entity;

import com.skd.wildreaches.WildReaches;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class WRBoatRenderer extends BoatRenderer {
    public WRBoatRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer) {
        super(context, layer);
    }

    public static ModelLayerLocation createBoatModelLayer(String name) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(WildReaches.MOD_ID, "boat/" + name), "main");
    }
}
