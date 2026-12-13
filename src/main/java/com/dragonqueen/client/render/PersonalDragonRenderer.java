package com.dragonqueen.client.render;

import com.dragonqueen.dragon.PersonalDragon;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/** Rendu du dragon personnel. */
public class PersonalDragonRenderer extends MobRenderer<PersonalDragon, PersonalDragonRenderState, PersonalDragonModel> {
    public PersonalDragonRenderer(EntityRendererProvider.Context context) {
        super(context, new PersonalDragonModel(context.bakeLayer(PersonalDragonModel.LAYER)), 1.5f);
    }

    @Override
    public PersonalDragonRenderState createRenderState() {
        return new PersonalDragonRenderState();
    }

    @Override
    public Identifier getTextureLocation(PersonalDragonRenderState state) {
        return PersonalDragonModel.TEXTURE;
    }
}
