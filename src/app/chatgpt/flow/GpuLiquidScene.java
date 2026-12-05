package app.chatgpt.flow;

import android.app.Activity;
import android.graphics.RectF;
import android.os.Build;
import android.view.View;
import android.view.ViewParent;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;

/** GPU-only scene refraction. The content View's RenderNode is the input shader.
 * The decor overlay (dragged foreground) is deliberately outside this content View.
 */
final class GpuLiquidScene {
    static final int MAX_LENSES=12;
    private View root;
    private Object shader;
    private boolean failed, installed;
    private float[] previousBoxes, previousParams;
    private final int[] screen=new int[2];

    static final class Lens {
        final RectF box;
        final float corner,pivotX,pivotY,density,tint;
        final boolean moving;
        Lens(RectF rect,float radius,float px,float py,float density,float tint,boolean moving){
            box=new RectF(rect);corner=radius;pivotX=px;pivotY=py;
            this.density=density;this.tint=tint;this.moving=moving;
        }
        Lens moved(LiquidDrag drag){
            RectF b=new RectF(
                pivotX+(box.left-pivotX)*drag.scale+drag.x,
                pivotY+(box.top-pivotY)*drag.scale+drag.y,
                pivotX+(box.right-pivotX)*drag.scale+drag.x,
                pivotY+(box.bottom-pivotY)*drag.scale+drag.y);
            return new Lens(b,corner*drag.scale,pivotX,pivotY,density,tint,true);
        }
    }
    private static String source(){
        StringBuilder s=new StringBuilder(
            "uniform shader scene;\n"+
            "uniform float4 boxes["+MAX_LENSES+"];\n"+
            "uniform float4 params["+MAX_LENSES+"];\n"+
            "float sd(float2 p,float2 h,float r){float2 q=abs(p)-h+r;return length(max(q,0.0))+min(max(q.x,q.y),0.0)-r;}\n"+
            "half4 glass(float2 p,float4 b,float4 a,half4 original){\n"+
            " float2 c=(b.xy+b.zw)*0.5;float2 h=(b.zw-b.xy)*0.5;float2 q=p-c;\n"+
            " float r=clamp(a.x,0.0,min(h.x,h.y));float d=sd(q,h,r);float px=max(1.0,a.y*0.55);\n"+
            " float2 n=float2(sd(q+float2(px,0),h,r)-sd(q-float2(px,0),h,r),sd(q+float2(0,px),h,r)-sd(q-float2(0,px),h,r));\n"+
            " n=n/max(length(n),0.001);float band=max(px,min(min(h.x,h.y)*0.85,16.0*a.y));\n"+
            " float edge=1.0-smoothstep(0.0,band,max(-d,0.0));\n"+
            " float2 bend=-n*edge*edge*a.y*28.0;\n"+
            " float2 at=p-(p-c)*0.07*a.z+bend;\n"+
            " half4 middle=scene.eval(at);half4 red=scene.eval(at+bend*0.14);half4 blue=scene.eval(at-bend*0.14);\n"+
            " half3 rgb=half3(red.r,middle.g,blue.b);\n"+
            " float upper=clamp(dot(n,float2(-0.707,-0.707)),0.0,1.0);\n"+
            " float lower=clamp(dot(n,float2(0.707,0.707)),0.0,1.0);\n"+
            " float rim=1.0-smoothstep(px*0.45,px*2.3,abs(d+px));\n"+
            " float shine=rim*(0.08+0.40*upper+0.16*lower)+edge*edge*0.08*upper;\n"+
            " half mixAmount=half(clamp(edge*0.98+a.z*0.17+a.w,0.0,1.0));\n"+
            " half3 col=mix(original.rgb,rgb,mixAmount);\n"+
            " col=mix(col,half3(original.a),half(clamp(shine+a.w,0.0,0.65)));\n"+
            " half coverage=half(1.0-smoothstep(-px,px,d));\n"+
            " return mix(original,half4(clamp(col,half3(0.0),half3(original.a)),original.a),coverage);\n"+
            "}\n"+
            "half4 main(float2 p){half4 o=scene.eval(p);\n");
        // Constant uniform indices keep AGSL's restricted loop/indexing rules simple.
        for(int i=0;i<MAX_LENSES;i++){
            String b="boxes["+i+"]",a="params["+i+"]";
            s.append("if(").append(a).append(".y>0.0 && p.x>=").append(b).append(".x-2.0 && p.y>=").append(b).append(".y-2.0 && p.x<=").append(b).append(".z+2.0 && p.y<=").append(b).append(".w+2.0){");
            s.append("float2 c=(").append(b).append(".xy+").append(b).append(".zw)*0.5;");
            s.append("float2 h=(").append(b).append(".zw-").append(b).append(".xy)*0.5;");
            s.append("if(sd(p-c,h,min(").append(a).append(".x,min(h.x,h.y)))<2.0)return glass(p,").append(b).append(",").append(a).append(",o);}\n");
        }
        return s.append("return o;}\n").toString();
    }

    boolean prepare(Activity activity){
        if(failed || Build.VERSION.SDK_INT<33 || activity==null)return false;
        View next=activity.findViewById(android.R.id.content);
        if(next==null || !next.isHardwareAccelerated())return false;
        if(root!=next){clear();root=next;}
        if(shader==null)try{
            shader=Api.SHADER.getConstructor(String.class).newInstance(source());
        }catch(ReflectiveOperationException | LinkageError | RuntimeException error){
            failed=true;clear();return false;
        }
        return true;
    }
    boolean owns(View view){
        if(failed || root==null || shader==null || view==null)return false;
        if(view==root)return true;
        ViewParent p=view.getParent();
        for(int i=0;i<32 && p!=null;i++,p=p.getParent())if(p==root)return true;
        return false;
    }

    boolean update(List<Lens> lenses,float originX,float originY){
        if(failed || root==null || shader==null)return false;
        if(lenses.isEmpty()){removeEffect();return true;}
        root.getLocationOnScreen(screen);
        float dx=originX-screen[0],dy=originY-screen[1];
        float[] boxes=new float[MAX_LENSES*4],params=new float[MAX_LENSES*4];
        int count=0;
        for(Lens l:lenses){
            if(count>=MAX_LENSES)break;
            RectF b=l.box;
            if(b.right+dx<0 || b.bottom+dy<0 || b.left+dx>root.getWidth() || b.top+dy>root.getHeight())continue;
            boolean duplicate=false;
            for(int j=0;j<count;j++){
                int k=j*4;
                if(Math.abs(boxes[k]-b.left-dx)<2 && Math.abs(boxes[k+1]-b.top-dy)<2
                    && Math.abs(boxes[k+2]-b.right-dx)<2 && Math.abs(boxes[k+3]-b.bottom-dy)<2){duplicate=true;break;}
            }
            if(duplicate)continue;
            int k=count++*4;
            boxes[k]=b.left+dx;boxes[k+1]=b.top+dy;boxes[k+2]=b.right+dx;boxes[k+3]=b.bottom+dy;
            params[k]=l.corner;params[k+1]=l.density;params[k+2]=l.moving?1f:0f;params[k+3]=l.tint;
        }
        if(count==0){removeEffect();return true;}
        if(installed && Arrays.equals(boxes,previousBoxes) && Arrays.equals(params,previousParams))return true;
        try{
            Api.FLOAT.invoke(shader,"boxes",boxes);
            Api.FLOAT.invoke(shader,"params",params);
            Object effect=Api.CREATE.invoke(null,shader,"scene");
            Api.SET.invoke(root,effect);
            installed=true;previousBoxes=boxes;previousParams=params;
            return true;
        }catch(ReflectiveOperationException | LinkageError | RuntimeException error){
            failed=true;clear();return false;
        }
    }
    private void removeEffect(){
        if(root!=null && installed)try{Api.SET.invoke(root,new Object[]{null});}catch(Throwable ignored){}
        installed=false;previousBoxes=previousParams=null;
    }
    void clear(){removeEffect();root=null;shader=null;}
    private static final class Api{
        static final Class<?> SHADER;
        static final Method FLOAT,CREATE,SET;
        static{
            try{
                SHADER=Class.forName("android.graphics.RuntimeShader");
                Class<?> effect=Class.forName("android.graphics.RenderEffect");
                FLOAT=SHADER.getMethod("setFloatUniform",String.class,float[].class);
                CREATE=effect.getMethod("createRuntimeShaderEffect",SHADER,String.class);
                SET=View.class.getMethod("setRenderEffect",effect);
            }catch(Exception e){throw new ExceptionInInitializerError(e);}
        }
    }
}
