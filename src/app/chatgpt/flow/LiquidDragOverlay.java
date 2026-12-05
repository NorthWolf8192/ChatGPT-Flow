package app.chatgpt.flow;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.View;
import java.lang.reflect.Method;
import java.lang.ref.WeakReference;

/** Records the moving control locally and draws it above Compose's clipping layers. */
final class LiquidDragOverlay extends Drawable {
    private final LiquidDrag drag;
    private final Object node;
    private final Object overlay;
    private final WeakReference<View> host;
    private boolean ready,attached;
    private float left,top,width,height;
    private final int[] location=new int[2];

    LiquidDragOverlay(View root,LiquidDrag drag)throws Exception{
        this.drag=drag;host=new WeakReference<>(root);
        node=Api.NODE.getConstructor(String.class).newInstance("FlowLiquidDrag");
        Api.CLIP.invoke(node,false);
        overlay=View.class.getMethod("getOverlay").invoke(root);
        if(overlay==null)throw new IllegalStateException("No window overlay");
        setBounds(0,0,root.getWidth(),root.getHeight());
        Api.ADD.invoke(overlay,this);attached=true;
    }
    Canvas begin(float screenX,float screenY,float w,float h)throws Exception{
        View root=host.get();
        if(!attached || root==null || !root.isShown() || w<=0 || h<=0)throw new IllegalStateException("No active host");
        root.getLocationOnScreen(location);
        left=screenX-location[0];top=screenY-location[1];width=w;height=h;
        int wi=Math.max(1,(int)Math.ceil(w)),he=Math.max(1,(int)Math.ceil(h));
        setBounds(0,0,root.getWidth(),root.getHeight());
        Api.POSITION.invoke(node,0,0,wi,he);
        return (Canvas)Api.BEGIN.invoke(node,wi,he);
    }
    void end(boolean success)throws Exception{
        Api.END.invoke(node);ready=success;
        invalidateSelf();
    }
    void refresh(){if(attached)invalidateSelf();}
    void detach(){
        if(!attached)return;
        attached=false;ready=false;
        try{Api.REMOVE.invoke(overlay,this);}catch(Exception ignored){}
        View root=host.get();if(root!=null)root.invalidate();
    }
    @Override public void draw(Canvas canvas){
        if(!attached || !ready || !canvas.isHardwareAccelerated())return;
        int save=canvas.save();
        try{
            canvas.translate(left+drag.x,top+drag.y);
            canvas.scale(drag.scale,drag.scale,width*.5f,height*.5f);
            Api.DRAW.invoke(canvas,node);
        }catch(Exception ignored){}
        finally{canvas.restoreToCount(save);}
    }
    @Override public void setAlpha(int alpha){}
    @Override public void setColorFilter(ColorFilter filter){}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
    private static final class Api{
        static final Class<?> NODE;
        static final Method CLIP,POSITION,BEGIN,END,DRAW,ADD,REMOVE;
        static{
            try{
                NODE=Class.forName("android.graphics.RenderNode");
                CLIP=NODE.getMethod("setClipToBounds",boolean.class);
                POSITION=NODE.getMethod("setPosition",int.class,int.class,int.class,int.class);
                BEGIN=NODE.getMethod("beginRecording",int.class,int.class);
                END=NODE.getMethod("endRecording");
                DRAW=Canvas.class.getMethod("drawRenderNode",NODE);
                Class<?> type=Class.forName("android.view.ViewOverlay");
                ADD=type.getMethod("add",Drawable.class);
                REMOVE=type.getMethod("remove",Drawable.class);
            }catch(Exception e){throw new ExceptionInInitializerError(e);}
        }
    }
}
