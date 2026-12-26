package ru.veylance.client.gui;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Pose;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;
import ru.veylance.client.account.AccountManager;
import ru.veylance.client.module.visuals.TargetESPModule;

/** Settings snapshots travel with the exact GUI avatar, independently of combat module state. */
public final class GuiTargetPreview {
    private static final Map<EntityRenderState,TargetEffectRenderer.Params> REQUESTS=Collections.synchronizedMap(new WeakHashMap<>());
    private static final long START=System.nanoTime();
    private GuiTargetPreview() {}

    public static void draw(GuiGraphicsExtractor graphics,TargetESPModule module,float x,float y,float width,float height) {
        AvatarRenderState avatar=new AvatarRenderState();
        avatar.entityType=EntityTypes.PLAYER;
        var account=AccountManager.INSTANCE.active();
        avatar.skin=account==null?DefaultPlayerSkin.getDefaultSkin():MenuTheme.skin(account.id(),account.name());
        avatar.boundingBoxWidth=.6F;avatar.boundingBoxHeight=1.8F;avatar.eyeHeight=1.62F;
        avatar.ageScale=1;avatar.scale=1;avatar.lightCoords=15728880;avatar.pose=Pose.STANDING;
        avatar.showHat=avatar.showJacket=avatar.showLeftPants=avatar.showRightPants=true;
        avatar.showLeftSleeve=avatar.showRightSleeve=true;
        avatar.bodyRot=195;avatar.yRot=0;avatar.xRot=0;avatar.id=-2;
        REQUESTS.put(avatar,module.previewParams((System.nanoTime()-START)/1e9F));
        Vector2f top=graphics.pose().transformPosition(x,y,new Vector2f());
        Vector2f bottom=graphics.pose().transformPosition(x+width,y+height,new Vector2f());
        float scale=(float)Math.hypot(graphics.pose().m00(),graphics.pose().m01());
        graphics.pose().pushMatrix();
        graphics.pose().identity();
        try {
            graphics.entity(avatar,height/2.6F*scale,new Vector3f(0,.95F,0),
                new Quaternionf().rotateZ((float)Math.PI),null,Math.round(top.x),Math.round(top.y),Math.round(bottom.x),Math.round(bottom.y));
        } finally { graphics.pose().popMatrix(); }
    }

    public static void submit(GuiEntityRenderState state,PoseStack pose,SubmitNodeCollector collector) {
        TargetEffectRenderer.Params settings=REQUESTS.remove(state.renderState());
        if(settings!=null)TargetEffectRenderer.renderPreview(collector,pose,settings);
    }
}
