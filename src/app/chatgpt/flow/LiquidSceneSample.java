package app.chatgpt.flow;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Matrix;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.Window;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.WeakHashMap;

/** Short-lived, local-only samples of pixels around controls. Never writes or transmits pixels. */
final class LiquidSceneSample {
    private static final long INTERVAL=260,MAX_AGE=2600;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final WeakHashMap<Object,Sample> samples=new WeakHashMap<>();
    private long last=-INTERVAL,generation;
    private boolean busy,unavailable;
    private static final class Sample {
        final RectF box; final Shader shader; final long time;
        Sample(RectF b,Shader s,long t){box=new RectF(b);shader=s;time=t;}
    }
    private static boolean close(RectF a,RectF b){
        return Math.abs(a.left-b.left)<3 && Math.abs(a.top-b.top)<3
            && Math.abs(a.right-b.right)<3 && Math.abs(a.bottom-b.bottom)<3;
    }
    Shader shader(Object key,RectF box){
        Sample s=samples.get(key);
        if(s==null || !close(s.box,box) || SystemClock.uptimeMillis()-s.time>MAX_AGE)return null;
        return s.shader;
    }
    void clear(){generation++;samples.clear();last=-INTERVAL;}
    void request(Activity activity,Object key,RectF box,float originX,float originY,float density){
        long now=SystemClock.uptimeMillis();
        if(unavailable || busy || now-last<INTERVAL || activity==null || key==null)return;
        Window window=activity.getWindow();
        if((window.getAttributes().flags&0x2000)!=0){clear();return;}
        Sample old=samples.get(key);
        if(old!=null && close(old.box,box) && now-old.time<900)return;
        View decor=window.getDecorView();
        if(!decor.isShown() || decor.getWidth()<=0 || decor.getHeight()<=0)return;
        int[] screen=new int[2],local=new int[2];
        decor.getLocationOnScreen(screen);decor.getLocationInWindow(local);
        float ox=originX-screen[0]+local[0],oy=originY-screen[1]+local[1];
        int padding=(int)Math.ceil(44*density);
        Rect crop=new Rect(Math.max(local[0],(int)Math.floor(box.left+ox)-padding),
                           Math.max(local[1],(int)Math.floor(box.top+oy)-padding),
                           Math.min(local[0]+decor.getWidth(),(int)Math.ceil(box.right+ox)+padding),
                           Math.min(local[1]+decor.getHeight(),(int)Math.ceil(box.bottom+oy)+padding));
        if(crop.width()<2 || crop.height()<2 || crop.width()>1800 || crop.height()>1200)return;
        Bitmap bitmap;
        try{bitmap=Bitmap.createBitmap(Math.max(2,crop.width()/2),Math.max(2,crop.height()/2),Bitmap.Config.ARGB_8888);}
        catch(RuntimeException error){return;}
        final RectF target=new RectF(box);
        final long ticket=generation;
        try{
            Object listener=Proxy.newProxyInstance(Api.LISTENER.getClassLoader(),new Class<?>[]{Api.LISTENER},(proxy,method,args)->{
                if(method.getDeclaringClass()==Object.class){
                    if(method.getName().equals("hashCode"))return System.identityHashCode(proxy);
                    if(method.getName().equals("equals"))return proxy==args[0];
                    return "FlowLiquidSample";
                }
                busy=false;
                if(ticket!=generation || ((Integer)args[0])!=0
                        || (window.getAttributes().flags&0x2000)!=0){bitmap.recycle();return null;}
                Matrix matrix=new Matrix();
                matrix.setScale(crop.width()/(float)bitmap.getWidth(),crop.height()/(float)bitmap.getHeight());
                matrix.postTranslate(crop.left-ox,crop.top-oy);
                BitmapShader shader=new BitmapShader(bitmap,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
                shader.setLocalMatrix(matrix);
                if(samples.size()>=12 && !samples.containsKey(key))samples.clear();
                samples.put(key,new Sample(target,shader,SystemClock.uptimeMillis()));
                return null;
            });
            busy=true;last=now;
            Api.REQUEST.invoke(null,window,crop,bitmap,listener,main);
        }catch(ReflectiveOperationException | LinkageError | RuntimeException e){busy=false;unavailable=true;bitmap.recycle();}
    }
    private static final class Api{
        static final Class<?> LISTENER;static final Method REQUEST;
        static{
            try{
                Class<?> pixel=Class.forName("android.view.PixelCopy");
                LISTENER=Class.forName("android.view.PixelCopy$OnPixelCopyFinishedListener");
                REQUEST=pixel.getMethod("request",Window.class,Rect.class,Bitmap.class,LISTENER,Handler.class);
            }catch(Exception e){throw new ExceptionInInitializerError(e);}
        }
    }
}
