package ru.veylance.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import ru.veylance.client.util.MediaPlaybackService;

/** Reversible island-to-player transition. The original menu remains underneath. */
public final class MusicPopupScreen extends Screen {
    private static final Identifier BLURRED=Identifier.fromNamespaceAndPath("veylance","textures/menu/mainmenu_figma_pink_blur.png");
    private static final float CARD_X=1280, CARD_Y=210, CARD_W=420, CARD_H=620;
    private final Screen parent;
    private final ClickGuiScreen player=new ClickGuiScreen(10);
    private MenuTheme.Layout layout;
    private long previousFrame;
    private float progress;
    private boolean closing;
    private float cardX=CARD_X,cardY=CARD_Y,cardScale=1;
    public MusicPopupScreen(Screen parent) { super(Component.literal("Music"));this.parent=parent; }
    private static float smooth(float p) { return p*p*p*(p*(p*6-15)+10); }
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float pt) {}
    @Override public void extractRenderState(GuiGraphicsExtractor g,int mx,int my,float pt) {
        long now=System.nanoTime();float dt=previousFrame==0?0:Math.min(.05F,(now-previousFrame)/1E9F);previousFrame=now;
        progress=Math.clamp(progress+(closing?-dt/.48F:dt/.62F),0,1);
        parent.extractRenderState(g,mx,my,pt);
        if(closing&&progress<=0) {
            minecraft.gui.setScreen(parent);
            if(parent instanceof MainMenuScreen menu)menu.resumeFromMusic();return;
        }
        var shape=GuiShapeRenderer.INSTANCE;float oldOpacity=shape.opacity();
        layout=MenuTheme.layout(g.guiWidth(),g.guiHeight());MenuTheme.begin(g,layout);
        float p=smooth(progress);
        float x=811.5F+(CARD_X-811.5F)*p,y=40+(CARD_Y-40)*p;
        float w=297+(CARD_W-297)*p,h=42+(CARD_H-42)*p;
        float radius=21+(20-21)*p;
        shape.render190(g,BLURRED,x,y,w,h,radius,x/1920F,(x+w)/1920F,y/1080F,(y+h)/1080F,-1,false);
        shape.render191(g,x,y,w,h,radius,0x9920222C);
        // Assembled pieces settle into the expanding glass outline in either direction.
        float particles=(float)Math.sin(Math.PI*p)*(1-p)*.55F;
        if(particles>.001F)for(int i=0;i<18;i++) {
            float seed=i*2.399963F;
            float ox=(float)Math.cos(seed)*(28+12*(i%3))*(1-p);
            float oy=(float)Math.sin(seed)*(20+8*(i%4))*(1-p);
            float edge=i/17F;
            shape.render191(g,x+edge*w+ox,y+(i%2==0?0:h)+oy,2+2*(i%2),2+2*(i%2),1,Math.round(particles*255)<<24|0xFFB4CF);
        }
        float reveal=Math.clamp((p-.15F)/.65F,0,1);
        cardScale=.84F+.16F*p;
        cardX=x+(w-CARD_W*cardScale)/2;cardY=y;
        var clip=shape.resolveScreenRectangle2();shape.render185(g,x,y,w,h);
        g.pose().pushMatrix();g.pose().translate(cardX,cardY);g.pose().scale(cardScale,cardScale);
        shape.draw41(oldOpacity*reveal);
        player.updateStandaloneMusicPointer((layout.x(mx)-cardX)/cardScale,(layout.y(my)-cardY)/cardScale);
        player.beginStandaloneMusic();player.cls_02281.renderStandaloneMusic(g,0,0,CARD_W);
        g.pose().popMatrix();shape.draw40(clip);
        if(p<.85F) {
            shape.draw41(oldOpacity*(1-Math.clamp(p/.85F,0,1)));
            var track=MediaPlaybackService.INSTANCE.track();
            String title=track==null?"Music":track.title();
            UiDrawing.text(g,FontRenderer.Face.SF_MEDIUM,UiDrawing.resolveLabel5(FontRenderer.Face.SF_MEDIUM,title,14,w-68),x+40,y+21,14,-1);
            var cover=MediaPlaybackService.INSTANCE.cover();
            if(cover!=null)shape.render190(g,cover,x+11,y+11,20,20,10,0,1,0,1,-1,false);
        }
        shape.draw41(oldOpacity);MenuTheme.end(g);
    }
    private void closeAnimated() { closing=true;player.consumer1=null; }
    @Override public void onClose() { closeAnimated(); }
    @Override public boolean keyPressed(KeyEvent e) {
        if(e.key()==256||e.key()==41){closeAnimated();return true;}
        return super.keyPressed(e);
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean repeat) {
        if(e.button()!=1||layout==null||closing)return false;
        float x=(layout.x(e.x())-cardX)/cardScale,y=(layout.y(e.y())-cardY)/cardScale;
        if(progress<.98F)return true;
        if(x<0||x>CARD_W||y<0||y>CARD_H){closeAnimated();return true;}
        player.updateStandaloneMusicPointer(x,y);player.clickStandaloneMusic(x,y);return true;
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy) {
        if(e.button()!=1||layout==null||closing||player.consumer1==null)return false;
        float x=(layout.x(e.x())-cardX)/cardScale,y=(layout.y(e.y())-cardY)/cardScale;
        player.updateStandaloneMusicPointer(x,y);player.consumer1.accept(x);return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent e) {
        if(e.button()!=1)return false;boolean dragging=player.consumer1!=null;player.consumer1=null;return dragging;
    }
}
