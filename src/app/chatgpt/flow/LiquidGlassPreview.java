package app.chatgpt.flow;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Build;
import android.os.SystemClock;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Experimental Android optical rim. Inspired by bilalgursen/liquid-glass
 * (MIT, engine.ts, edge-normal refraction / dispersion / rim lighting).
 * AGSL samples a short-lived surrounding window crop or the module backdrop.
 */
final class LiquidGlassPreview {
    private static final String SOURCE =
        "uniform shader scene;\n" +
        "uniform float4 box;\n" +
        "uniform float4 optical;\n" + // corner, density, theme strength, press
        "uniform float3 baseColor;\n" +
        "uniform float sampled;\n" +
        "float sd(float2 p, float2 h, float r) {\n" +
        "  float2 q=abs(p)-h+r;\n" +
        "  return length(max(q,0.0))+min(max(q.x,q.y),0.0)-r;\n" +
        "}\n" +
        "half4 main(float2 p) {\n" +
        "  float2 center=(box.xy+box.zw)*0.5;\n" +
        "  float2 h=(box.zw-box.xy)*0.5;\n" +
        "  float r=clamp(optical.x,0.0,min(h.x,h.y));\n" +
        "  float d=sd(p-center,h,r);\n" +
        "  float px=max(1.0,optical.y*0.55);\n" +
        "  float2 n=float2(sd(p-center+float2(px,0),h,r)-sd(p-center-float2(px,0),h,r),sd(p-center+float2(0,px),h,r)-sd(p-center-float2(0,px),h,r));\n" +
        "  n=n/max(length(n),0.001);\n" +
        "  float band=min(min(h.x,h.y)*0.85,16.0*optical.y);\n" +
        "  float edge=1.0-smoothstep(0.0,max(band,px),max(-d,0.0));\n" +
        "  float2 bend=n*edge*edge*optical.y*(28.0+8.0*optical.w);
\n" +
        "  if(sampled>0.5) bend=n*(max(-d,0.0)+optical.y*(3.0+18.0*edge));\n" +
        "  float2 at=p;\n" +
        "  half3 rgb=half3(scene.eval(at+bend*1.16).r,scene.eval(at+bend).g,scene.eval(at+bend*0.84).b);\n" +
        "  rgb=mix(half3(baseColor),rgb,half(optical.z));\n" +
        "  float light=clamp(dot(n,float2(-0.707,-0.707)),0.0,1.0);\n" +
        "  float echo=clamp(dot(n,float2(0.707,0.707)),0.0,1.0);\n" +
        "  float line=1.0-smoothstep(px*0.45,px*2.0,abs(d+px));\n" +
        "  float shine=line*(0.10+0.38*light+0.18*echo)+edge*edge*0.10*light;\n" +
        "  rgb=mix(rgb,half3(1.0),half(clamp(shine+optical.w*edge*0.10,0.0,0.75)));\n" +
        "  half a=half(clamp((edge*edge*0.90+line*0.22)*(1.0-smoothstep(0.0,px,d)),0.0,0.96));\n" +
        "  return half4(rgb*a,a);\n" +
        "}\n";
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Shader shader;
    private boolean unavailable;
    private static float x,y,amount,velocity,target;
    private static long last;
    static void touch(float sx,float sy,boolean down) {
        step();
        if(down){x=sx;y=sy;}
        target=down?1f:0f;
    }
    private static void step(){
        long now=SystemClock.uptimeMillis();
        float dt=last==0?0f:Math.min(0.10f,Math.max(0f,(now-last)*0.001f));
        last=now;
        while(dt>0f){
            float t=Math.min(dt,0.008f);
            velocity+=(280f*(target-amount)-25f*velocity)*t;
            amount+=velocity*t;
            dt-=t;
        }
        if(Math.abs(target-amount)<0.001f && Math.abs(velocity)<0.01f){amount=target;velocity=0;}
    }
    boolean draw(Canvas canvas,RectF box,float corner,float density,Shader input,int base,float strength,boolean sampled) {
        if(unavailable || Build.VERSION.SDK_INT<33 || input==null || !canvas.isHardwareAccelerated()
            || box.isEmpty() || corner<=0 || strength<=0) return false;
        try {
            if(shader==null)shader=(Shader)Api.CREATE.newInstance(SOURCE);
            Api.INPUT.invoke(shader,"scene",input);
            Api.FLOAT.invoke(shader,"box",new float[]{box.left,box.top,box.right,box.bottom});
            step();
            float press=box.contains(x,y)?Math.max(0f,Math.min(1.2f,amount)):0f;
            Api.FLOAT.invoke(shader,"optical",new float[]{corner,density,strength,press});
            Api.FLOAT.invoke(shader,"sampled",new float[]{sampled?1f:0f});
            Api.FLOAT.invoke(shader,"baseColor",new float[]{((base>>16)&255)/255f,((base>>8)&255)/255f,(base&255)/255f});
            paint.setShader(shader);
            canvas.drawRect(box,paint);
            return true;
        }catch(ReflectiveOperationException | LinkageError | RuntimeException error){
            unavailable=true;shader=null;paint.setShader(null);return false;
        }
    }
    private static final class Api {
        static final Constructor<?> CREATE;
        static final Method INPUT,FLOAT;
        static {
            try {
                Class<?> c=Class.forName("android.graphics.RuntimeShader");
                CREATE=c.getConstructor(String.class);
                INPUT=c.getMethod("setInputShader",String.class,Shader.class);
                FLOAT=c.getMethod("setFloatUniform",String.class,float[].class);
            }catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}
        }
    }
}
