package app.chatgpt.flow;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Path;
import android.view.View;
import android.view.ViewParent;
import android.widget.PopupWindow;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ColorDrawable;
import android.os.SystemClock;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

/** Adapter for the supported ChatGPT drawing bridges. */
final class GlassHooks {
    private final FlowModule module;
    private final ClassLoader loader;
    private final ComposeSymbols symbols;
    private final ThreadLocal<Context> current=new ThreadLocal<>();
    private final ThreadLocal<Boolean> buildingModeRow=new ThreadLocal<>();
    private final ThreadLocal<Boolean> buildingConversationFooter=new ThreadLocal<>();
    private final ThreadLocal<Boolean> buildingDotComposer=new ThreadLocal<>();
    private final ThreadLocal<Boolean> buildingTopBar=new ThreadLocal<>();
    private final ThreadLocal<Boolean> buildingSettingsHeader=new ThreadLocal<>();
    private final ThreadLocal<Boolean> buildingSettingsSearch=new ThreadLocal<>();
    private final ThreadLocal<Integer> buildingSidebarEdge=new ThreadLocal<>();
    private final FooterGradientRegistry navigationGradients=new FooterGradientRegistry();
    private final ThreadLocal<Boolean> buildingNavigationHost=new ThreadLocal<>();
    private final FooterGradientRegistry footerGradients=new FooterGradientRegistry();
    private final FooterGradientRegistry topGradients=new FooterGradientRegistry();
    private final FooterGradientRegistry settingsGradients=new FooterGradientRegistry();
    private final FooterGradientRegistry sidebarGradients=new FooterGradientRegistry();
    private final Map<Object,FooterFrostedRenderer> footerMaterials=new WeakHashMap<>();
    private final Map<Object,Integer> kinds=new WeakHashMap<>();
    private final GlassRenderer controlMaterial=new GlassRenderer();
    private final Map<Object,RectF> liquidTargets=new WeakHashMap<>();
    private final LiquidDrag liquidDrag=new LiquidDrag();
    private WeakReference<Object> liquidNode=new WeakReference<>(null);
    private float liquidDownX,liquidDownY;
    private boolean liquidHeld;
    private boolean liquidTransform;
    private LiquidDragOverlay liquidOverlay;
    private final GpuLiquidScene gpuScene=new GpuLiquidScene();
    private final Map<Object,GpuLiquidScene.Lens> gpuTargets=new WeakHashMap<>();
    private final Map<Object,Long> gpuSeen=new WeakHashMap<>();
    private final Map<Object,Object> tagCallbacks=new WeakHashMap<>();
    private final ArrayList<WeakReference<Object>> live=new ArrayList<>();
    private final Field nativeCanvas,nativePaint,layout,layoutOwner,modifiers,scopeDraw,scopeNode,drawParams,paramsCanvas,paramsSize;
    private final Method parent,position,nodeCoordinator,fold,invalidate,paintBlendMode;
    private final Object inspectTags,inspectChatRoot,inspectBottomScrim,inspectTabEdge,inspectSettingsScope,inspectComposerContainer,unit;
    private final Class<?> function1;
    private Field tagField;
    private FlowRenderer backdrop;
    private float viewportWidth,viewportHeight,originX,originY;
    private int base=0xff212121;
    private long frameTime,homeSceneFrame=Long.MIN_VALUE;
    private boolean homeSceneAttached;
    private final Map<PopupWindow,NativePopup> popups=new WeakHashMap<>();

    private static final class NativePopup {
        final WeakReference<PopupWindow> window;
        final WeakReference<View> content;
        final Drawable original;
        PopupGlassDrawable material;
        Drawable rootOriginal,clearMarker;
        int left,top,right,bottom;
        boolean rootCleared;
        boolean applied;
        NativePopup(PopupWindow w){window=new WeakReference<>(w);content=new WeakReference<>(w.getContentView());original=w.getBackground();}
    }

    private static final class Context {
        Object node,coordinator;
        float width,height,x,y;
        int kind=-1;
        Context previous;
        RectF injected;
        String composerContainer;
    }
    GlassHooks(FlowModule module,ClassLoader loader,ComposeSymbols symbols) throws Exception {
        this.module=module;this.loader=loader;this.symbols=symbols;
        Class<?> modifier=symbols.type("g5i0");
        Class<?> bridge=symbols.type("pib0");
        Class<?> wrapper=symbols.type("ol2");
        Class<?> paint=symbols.type("ew2");
        Class<?> coordinator=symbols.type("qwj0");
        Class<?> layoutNode=symbols.type("androidx.compose.ui.node.LayoutNode");
        function1=symbols.type("kotlin.jvm.functions.Function1");
        Class<?> function2=symbols.type("kotlin.jvm.functions.Function2");
        unit=symbols.type("k771").getField("a").get(null);
        nativeCanvas=field(wrapper,"a"); nativePaint=field(paint,"a");
        paintBlendMode=Paint.class.getMethod("getBlendMode");
        layout=field(coordinator,"u"); modifiers=symbols.field("androidx.compose.ui.node.LayoutNode","N1");
        layoutOwner=symbols.field("androidx.compose.ui.node.LayoutNode","o");
        parent=layoutNode.getDeclaredMethod("F"); parent.setAccessible(true);
        position=symbols.method("qwj0","R",long.class);position.setAccessible(true);
        nodeCoordinator=symbols.method("kha0","a0",symbols.type("y6x"),int.class);
        nodeCoordinator.setAccessible(true);
        fold=modifier.getMethod("a",Object.class,function2);
        invalidate=symbols.method("bl7","F",symbols.type("b600"));invalidate.setAccessible(true);
        scopeDraw=field(bridge,"a");scopeNode=field(bridge,"b");
        drawParams=field(symbols.type("akf"),"a");paramsSize=field(symbols.type("yjf"),"d");
        paramsCanvas=field(symbols.type("yjf"),"c");
        inspectTags=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            int result=(Integer)args[0];Object element=args[1];
            if(element.getClass().getName().equals("io.sentry.compose.SentryModifier$SentryTagModifierNodeElement")){
                if(tagField==null)tagField=field(element.getClass(),"tag");
                int role=GlassPolicy.kind((String)tagField.get(element));
                if((role==GlassPolicy.NAVIGATION_BAR || role==GlassPolicy.COMPOSER_BACKING) && !symbols.uses328Signatures())role=GlassPolicy.NONE;
                result=GlassPolicy.combine(result,role);
            }
            return result;
        });
        inspectChatRoot=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            if(Boolean.TRUE.equals(args[0]))return true;
            Object element=args[1];
            if(!element.getClass().getName().equals("io.sentry.compose.SentryModifier$SentryTagModifierNodeElement"))return false;
            if(tagField==null)tagField=field(element.getClass(),"tag");
            return GlassPolicy.chatRootTag((String)tagField.get(element));
        });
        inspectBottomScrim=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            if(Boolean.TRUE.equals(args[0]))return true;
            Object element=args[1];
            if(!element.getClass().getName().equals("io.sentry.compose.SentryModifier$SentryTagModifierNodeElement"))return false;
            if(tagField==null)tagField=field(element.getClass(),"tag");
            return GlassPolicy.bottomScrimTag((String)tagField.get(element));
        });
        inspectTabEdge=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            int edge=(Integer)args[0];
            if(edge==0)return 0;
            Object element=args[1];
            if(!element.getClass().getName().equals("io.sentry.compose.SentryModifier$SentryTagModifierNodeElement"))return edge;
            if(tagField==null)tagField=field(element.getClass(),"tag");
            return GlassPolicy.tabEdgeTag((String)tagField.get(element),edge)?0:edge;
        });
        inspectSettingsScope=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            if(Boolean.TRUE.equals(args[0]))return true;
            Object element=args[1];
            if(!element.getClass().getName().equals("io.sentry.compose.SentryModifier$SentryTagModifierNodeElement"))return false;
            if(tagField==null)tagField=field(element.getClass(),"tag");
            return GlassPolicy.settingsTag((String)tagField.get(element));
        });

        inspectComposerContainer=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            if(!"".equals(args[0]))return args[0];
            Object e=args[1];
            if(!e.getClass().getName().equals("io.sentry.compose.SentryModifier$SentryTagModifierNodeElement"))return "";
            if(tagField==null)tagField=field(e.getClass(),"tag");
            String tag=(String)tagField.get(e);
            return GlassPolicy.composerContainerTag(tag)?tag:"";
        });
        Method draw=bridge.getDeclaredMethod("b",symbols.type("wjf"),long.class,coordinator,
                symbols.type("b600"),symbols.type("ec60"));draw.setAccessible(true);
        module.glassHook(draw,chain->{
            if(!module.glassCollecting())return chain.proceed();
            Context c=new Context();c.previous=current.get();c.node=chain.getArg(3);c.coordinator=chain.getArg(2);
            long size=(Long)chain.getArg(1);c.width=hi(size);c.height=lo(size);
            current.set(c);
            Canvas originalCanvas=null;
            Object motionWrapper=null;
            LiquidDragOverlay recordingOverlay=null;
            boolean recorded=false;
            if(!liquidTransform && c.node==liquidNode.get() && module.glassConfigured() && liquidOverlay!=null){
                try{
                    Object wrapperArg=chain.getArg(0);
                    if(nativeCanvas.getDeclaringClass().isInstance(wrapperArg)){
                        originalCanvas=(Canvas)nativeCanvas.get(wrapperArg);
                        if(originalCanvas!=null && originalCanvas.isHardwareAccelerated()){
                            float[] screen=screenPosition(c.coordinator);
                            Canvas recording=liquidOverlay.begin(screen[0],screen[1],c.width,c.height);
                            recordingOverlay=liquidOverlay;
                            nativeCanvas.set(wrapperArg,recording);
                            motionWrapper=wrapperArg;
                            liquidTransform=true;
                        }
                    }
                }catch(Throwable error){
                    if(recordingOverlay!=null)try{recordingOverlay.end(false);}catch(Throwable ignored){}
                    recordingOverlay=null;motionWrapper=null;
                    resetLiquidDrag();
                    module.glassError("Liquid overlay recording unavailable",error);
                }
            }
            try{
                Object result=chain.proceed();recorded=true;return result;
            }finally{
                if(motionWrapper!=null){
                    try{nativeCanvas.set(motionWrapper,originalCanvas);recordingOverlay.end(recorded);}
                    catch(Throwable error){resetLiquidDrag();module.glassError("Liquid overlay restore failed",error);}
                    finally{liquidTransform=false;}
                }
                if(c.previous==null)current.remove();else current.set(c.previous);
            }
        });
        Method round=wrapper.getDeclaredMethod("e",float.class,float.class,float.class,float.class,float.class,float.class,paint);
        Method circle=wrapper.getDeclaredMethod("b",float.class,long.class,paint);
        // Rectangle, circle and round-rectangle fills; vector paths are intentionally retained.
        Method rectangle=symbols.method("ol2","s",float.class,float.class,float.class,float.class,paint);
        for(Method m:new Method[]{round,circle,rectangle}){
            m.setAccessible(true);
            module.glassHook(m,chain->{
                boolean handled=false;
                try{
                    Context c=current.get();
                    if(c!=null && module.glassConfigured()){
                        RectF rect;float rx,ry;Object paintObject;
                        if(m.equals(circle)){
                            float radius=(Float)chain.getArg(0);long center=(Long)chain.getArg(1);
                            rect=new RectF(hi(center)-radius,lo(center)-radius,hi(center)+radius,lo(center)+radius);
                            rx=ry=radius;paintObject=chain.getArg(2);
                        }else{
                            rect=new RectF((Float)chain.getArg(0),(Float)chain.getArg(1),(Float)chain.getArg(2),(Float)chain.getArg(3));
                            rx=m.equals(round)?(Float)chain.getArg(4):0;
                            ry=m.equals(round)?(Float)chain.getArg(5):0;
                            paintObject=chain.getArg(m.equals(round)?6:4);
                        }
                        Paint p=(Paint)nativePaint.get(paintObject);
                        int kind=kind(c);
                        boolean eligible=GlassPolicy.eligible(kind,rect.width(),rect.height(),c.width,c.height,module.glassDensity(),p.getColor(),Palette.isDark(base));
                        if(kind==GlassPolicy.PLAIN_BUTTON && android.os.Build.VERSION.SDK_INT>=33 && (rx>0 || ry>0)
                                && GlassPolicy.neutralBacking(p.getColor())){
                            eligible=GlassPolicy.eligible(GlassPolicy.BUTTON,rect.width(),rect.height(),c.width,c.height,module.glassDensity(),p.getColor(),Palette.isDark(base));
                        }
                        boolean container=!eligible && composerContainerFill(c,rect,p);
                        boolean shader=p.getShader()!=null && symbols.uses328Signatures()
                                && (container || GlassPolicy.shaderPanel(kind,rect.width(),rect.height(),c.width,c.height,module.glassDensity()));
                        if(isSurfaceFill(p,shader)){
                            if(eligible || container){
                                track(c.node);
                                ensureBackdrop(c);
                                if(ready(kind)){
                                    locate(c);
                                    int color=p.getColor();
                                    int r=(color>>>16)&255,g=(color>>>8)&255,b=color&255;
                                    boolean colored=Math.max(r,Math.max(g,b))-Math.min(r,Math.min(g,b))>65;
                                    if(!colored && alreadyInjected(c,rect))handled=true;
                                    else handled=drawSurface(c,(Canvas)nativeCanvas.get(chain.getThisObject()),rect,rx,ry,p.getColor(),false);
                                }
                            }
                        }
                    }
                }catch(Throwable error){module.glassError("Cannot draw glass control fill",error);}
                return handled?null:chain.proceed();
            });
        }
        Method sentry=symbols.method("io.sentry.compose.e","a",modifier,String.class);
        sentry.setAccessible(true);
        module.glassHook(sentry,chain->{
            Object original=chain.proceed();String tag=(String)chain.getArg(1);

            if(GlassPolicy.kind(tag)==GlassPolicy.NONE || GlassPolicy.kind(tag)==GlassPolicy.EXCLUDE
                    || ("MainTabBar".equals(tag) || GlassPolicy.kind(tag)==GlassPolicy.COMPOSER_BACKING) && !symbols.uses328Signatures())return original;
            Object callback=tagCallbacks.get(original);
            if(callback==null){
            callback=Proxy.newProxyInstance(loader,new Class<?>[]{function1},(proxy,method,args)->{
                if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
                try{
                    Object scope=args[0],node=scopeNode.get(scope);
                    track(node);
                    if(module.glassConfigured() && GlassPolicy.inject(tag)){
                        Context c=current.get();
                        if(c!=null)ensureBackdrop(c);
                        if(c!=null && ready(kind(c)) && kind(c)!=GlassPolicy.VOICE){
                            Object params=drawParams.get(scopeDraw.get(scope));long size=paramsSize.getLong(params);
                            float w=hi(size),h=lo(size),d=module.glassDensity();
                            boolean bar="MainTabBar".equals(tag) && symbols.uses328Signatures()
                                    && GlassPolicy.navigationBarSurface(w,h,w,h,d);
                            boolean composer="ConversationBottomArea".equals(tag) && symbols.uses328Signatures() && kind(c)==GlassPolicy.COMPOSER_BACKING
                                    && GlassPolicy.composerBacking(w,h,w,h,d);
                            if(bar || composer || "FlowSidebarMaterialSurface".equals(tag) && GlassPolicy.sidebarSurface(w,h,d)){
                                locate(c);RectF rect=new RectF(0,0,w,h);
                                Canvas canvas=canvas(scope);
                                if(!alreadyInjected(c,rect) && drawSurface(c,canvas,rect,0,0,Palette.isDark(base)?0xff212121:0xffffffff,false)){
                                    c.injected=new RectF(c.x+rect.left,c.y+rect.top,c.x+rect.right,c.y+rect.bottom);
                                }
                            }
                        }
                    }
                }catch(Throwable error){module.glassError("Cannot draw glass composer button",error);}
                return unit;
            });
            tagCallbacks.put(original,callback);
            }
            try{return module.appendDrawBehind(original,callback);}
            catch(Throwable error){module.glassError("Cannot attach glass composer button",error);return original;}
        });
        for(Method m:symbols.type("akf").getDeclaredMethods())module.glassDeopt(m);
        for(Method m:bridge.getDeclaredMethods())if(m.getName().equals("a"))module.glassDeopt(m);
        for(Method m:coordinator.getDeclaredMethods())if(m.getName().equals(symbols.methodName("qwj0","e1")))module.glassDeopt(m);
        String[][] legacyTagCallers={
                {"nje","d"},{"z9q","invoke"},{"a181","H"},{"sz2","l"},
                {"kff0","c"},{"yau","d"},{"aq00","h"},{"fy91","f"},
                {"nt51","invoke"},{"ot51","invoke"},{"pt51","invoke"},{"h3w0","a"},
                {"xa01","e"},{"xa01","f"},{"tzt","invoke"},
                {"t0u","a"},{"t0u","b"},{"t0u","c"},{"t0u","h"},{"t0u","l"},
                {"au00","W0"},{"nbf1","c"},{"kfi0","a"},{"nei0","a"},{"umt0","m"},{"umt0","n"},
                {"nst","invoke"},{"bl7","q"},{"bu00","create"},{"bu00","update"},
                {"dt51","invoke"},{"lqf0","J"},{"ppe","invoke"},{"grf1","e"},{"nqe1","a"},
                {"vof1","b"},{"p5y0","invoke"},{"r5y0","invoke"}};
        String[][] tagCallers=symbols.usesSharedGradient()
                ? new String[][]{
                    {"kfi0","a"},{"nei0","a"},{"aq00","h"},{"fy91","f"},{"xa01","f"},{"t0u","a"},
                    {"t0u","b"},{"t0u","c"},{"t0u","i"},{"t0u","l"},{"au00","W0"},
                    {"nst","invoke"},{"dt51","invoke"},{"lqf0","J"},{"grf1","e"},{"nbf1","c"},
                    {"nqe1","a"},{"vof1","b"},{"p5y0","invoke"},{"r5y0","invoke"},
                    {"g780","invoke"},{"yz6","invoke"},{"m60","I"},{"wnd0","invoke"},{"v0v","invoke"}}
                : legacyTagCallers;
        boolean updatedSymbols = symbols.usesSharedGradient()
                && symbols.build != ComposeSymbols.BUILD_WITH_SHARED_GRADIENT;
        for(String[] caller:tagCallers){
            if (updatedSymbols && !symbols.hasAlias(caller[0], caller[1])) continue;
            try{
                String name=symbols.methodName(caller[0],caller[1]);
                for(Method m:symbols.methodOwner(caller[0],caller[1]).getDeclaredMethods())
                    if(m.getName().equals(name))module.glassDeopt(m);
            }catch(ClassNotFoundException ignored){
                // Deoptimization is an aid for the tag hooks, not required to install them.
            }
        }
        installNavigationHostHooks(modifier);
        installExactSurfaceHooks(modifier,sentry);
        installPanelPathHook(wrapper,paint);
        installFooterGradientOwnership(modifier,function2);
        installComposerFadeHook(bridge);
        if(symbols.uses328Signatures()){
            installInsetFadeHook(bridge);
        }
        installPopupHooks();
    }

    private void installNavigationHostHooks(Class<?> modifier)throws Exception{
        if(!symbols.hasAlias("flowNavigationHost","invoke"))return;
        scope(symbols.method("flowNavigationHost","invoke",Object.class,Object.class,Object.class),
                buildingNavigationHost,true);
        Method fade=symbols.method("flowNavigationFade","apply",modifier,long.class,symbols.type("p550"));
        fade.setAccessible(true);
        Class<?> element=symbols.type("flowNavigationFadeElement"),node=symbols.type("flowNavigationFadeNode");
        Object collect=Proxy.newProxyInstance(loader,new Class<?>[]{symbols.type("kotlin.jvm.functions.Function2")},(proxy,m,args)->{
            if(m.getDeclaringClass()==Object.class)return objectMethod(proxy,m,args);
            if(args[1].getClass()==element)((java.util.Set<Object>)args[0]).add(args[1]);
            return args[0];
        });
        module.glassHook(fade,chain->{
            Object result=chain.proceed();
            if(Boolean.TRUE.equals(buildingNavigationHost.get())){
                java.util.Set<Object> before=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                java.util.Set<Object> after=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                fold.invoke(chain.getArg(0),before,collect);fold.invoke(result,after,collect);
                for(Object e:after)if(!before.contains(e))navigationGradients.rememberElement(e);
            }
            return result;
        });
        module.glassHook(element.getDeclaredMethod("create"),chain->{
            Object result=chain.proceed();navigationGradients.bind(chain.getThisObject(),result);return result;
        });
        module.glassHook(element.getDeclaredMethod("update",symbols.type("f5i0")),chain->{
            navigationGradients.bind(chain.getThisObject(),chain.getArg(0));return chain.proceed();
        });
        Class<?> builder=symbols.type("flowNavigationFadeBuilder");
        Field callback=field(node,"r"),variant=field(builder,"a");
        Object inspectHost=Proxy.newProxyInstance(loader,new Class<?>[]{symbols.type("kotlin.jvm.functions.Function2")},(proxy,m,args)->{
            if(m.getDeclaringClass()==Object.class)return objectMethod(proxy,m,args);
            Object e=args[1];
            if(!e.getClass().getName().equals("io.sentry.compose.SentryModifier$SentryTagModifierNodeElement"))return args[0];
            if(tagField==null)tagField=field(e.getClass(),"tag");
            return Boolean.TRUE.equals(args[0]) || "MainTabBarHost".equals(tagField.get(e));
        });
        Method draw=node.getDeclaredMethod("W0",symbols.type("pib0"));draw.setAccessible(true);
        Method content=symbols.type("pib0").getDeclaredMethod("a");content.setAccessible(true);
        module.glassHook(draw,chain->{
            Object drawNode=chain.getThisObject();
            boolean registered=navigationGradients.owns(drawNode),exact=false;
            if(module.glassCollecting()){
                Object originalCallback=callback.get(drawNode);
                boolean nativeBand=originalCallback!=null && originalCallback.getClass()==builder
                        && variant.getByte(originalCallback)==0;
                if(nativeBand){
                    Object cursor=layout.get(nodeCoordinator.invoke(null,drawNode,4));
                    for(int i=0;i<32 && cursor!=null;i++){
                        if(Boolean.TRUE.equals(fold.invoke(modifiers.get(cursor),false,inspectHost))){exact=true;break;}
                        cursor=parent.invoke(cursor);
                    }
                }
                if(registered || exact){
                    Object scope=chain.getArg(0);
                    if(nativeBand && module.footerFrostedConfigured()){
                        try{
                            Context c=drawContext(drawNode,scope);
                            if(inLayoutScope(c,inspectChatRoot)){
                                FooterFrostedGeometry geometry=FooterFrostedGeometry.navigationBand(c.height,module.glassDensity());
                                drawFrostedEdge(c,scope,c.width,geometry);
                            }
                        }catch(Throwable error){module.glassError("Cannot draw frosted navigation band",error);}
                    }
                    track(drawNode);content.invoke(scope);return null;
                }
            }
            return chain.proceed();
        });
        for(String[] entry:new String[][]{{"flowHomeContent","compose"},{"flowHomeKeyboard","invoke"},
                {"flowInputPanelHost","compose"},{"flowInputPanel","compose"},{"flowNavigationBar","compose"},{"flowConversationBottom","compose"}}){
            for(Method m:symbols.methodOwner(entry[0],entry[1]).getDeclaredMethods())
                if(m.getName().equals(symbols.methodName(entry[0],entry[1])))module.glassDeopt(m);
        }
        for(Method m:symbols.methodOwner("flowNavigationHost","invoke").getDeclaredMethods())
            if(m.getName().equals("invoke"))module.glassDeopt(m);
        for(Method m:symbols.methodOwner("flowNavigationBackground","compose").getDeclaredMethods())
            if(m.getName().equals(symbols.methodName("flowNavigationBackground","compose")))module.glassDeopt(m);
    }

    private void installFooterGradientOwnership(Class<?> modifier,Class<?> function2)throws Exception{
        Class<?> gradientElement=symbols.type("bu00");
        Object collect=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            Object element=args[1];
            if(element.getClass()==gradientElement)footerGradients.rememberElement(element);
            return args[0];
        });
        Object collectSettings=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            Object element=args[1];
            if(element.getClass()==gradientElement)settingsGradients.rememberElement(element);
            return args[0];
        });
        Object collectSidebar=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            Object element=args[1];
            if(element.getClass()==gradientElement)sidebarGradients.rememberElement(element);
            return args[0];
        });
        Object collectTop=Proxy.newProxyInstance(loader,new Class<?>[]{function2},(proxy,method,args)->{
            if(method.getDeclaringClass()==Object.class)return objectMethod(proxy,method,args);
            Object element=args[1];
            if(element.getClass()==gradientElement)topGradients.rememberElement(element);
            return args[0];
        });
        if(symbols.usesSharedGradient()){
            installSharedGradientOwnership(modifier,collect,collectTop,collectSettings,collectSidebar);
        }else{
            installLegacyGradientOwnership(modifier,collect,collectTop,collectSettings,collectSidebar);
        }
        Method create=gradientElement.getDeclaredMethod("create");create.setAccessible(true);
        module.glassHook(create,chain->{
            Object node=chain.proceed();footerGradients.bind(chain.getThisObject(),node);
            topGradients.bind(chain.getThisObject(),node);settingsGradients.bind(chain.getThisObject(),node);sidebarGradients.bind(chain.getThisObject(),node);return node;
        });
        Method update=gradientElement.getDeclaredMethod("update",symbols.type("f5i0"));update.setAccessible(true);
        module.glassHook(update,chain->{
            Object result=chain.proceed();footerGradients.bind(chain.getThisObject(),chain.getArg(0));
            topGradients.bind(chain.getThisObject(),chain.getArg(0));settingsGradients.bind(chain.getThisObject(),chain.getArg(0));sidebarGradients.bind(chain.getThisObject(),chain.getArg(0));return result;
        });
    }

    private void installLegacyGradientOwnership(Class<?> modifier,Object collect,Object collectTop,
                                                Object collectSettings,Object collectSidebar)throws Exception{
        // The sidebar footer wrapper builds J(2,8,...) outside its SidebarFooter children.
        // Scope the exact construction rather than treating every MENU/Scrim as an edge.
        Method sidebarFooter=symbols.method("tzt","invoke",Object.class,Object.class);
        sidebarFooter.setAccessible(true);
        module.glassHook(sidebarFooter,chain->{
            Integer previous=buildingSidebarEdge.get();buildingSidebarEdge.set(2);
            try{return chain.proceed();}
            finally{if(previous==null)buildingSidebarEdge.remove();else buildingSidebarEdge.set(previous);}
        });
        Method sidebarHeader=symbols.method("t0u","l",symbols.type("yd01"),
                symbols.type("tpb0"),function1,symbols.type("ijn0"),symbols.type("j3c1"),
                modifier,symbols.type("a1q"),int.class);
        sidebarHeader.setAccessible(true);
        module.glassHook(sidebarHeader,chain->{
            Integer previous=buildingSidebarEdge.get();buildingSidebarEdge.set(1);
            try{return chain.proceed();}
            finally{if(previous==null)buildingSidebarEdge.remove();else buildingSidebarEdge.set(previous);}
        });
        // nst creates the wrapper around mut.a (the composer). Its scroll gradient is a
        // sibling of the input layout, so input tags and IME visibility cannot identify it.
        Method footer=symbols.method("nst","invoke",Object.class,Object.class);
        footer.setAccessible(true);
        module.glassHook(footer,chain->{
            Boolean previous=buildingConversationFooter.get();buildingConversationFooter.set(true);
            try{return chain.proceed();}
            finally{if(previous==null)buildingConversationFooter.remove();else buildingConversationFooter.set(previous);}
        });
        Method gradient=symbols.method("bl7","q",int.class,int.class,long.class,
                symbols.type("a1q"),modifier,symbols.type("vox0"),boolean.class);
        gradient.setAccessible(true);
        module.glassHook(gradient,chain->{
            Object result=chain.proceed();
            if(Boolean.TRUE.equals(buildingConversationFooter.get())
                    && Integer.valueOf(6).equals(chain.getArg(0)) && Integer.valueOf(0).equals(chain.getArg(1)))
                fold.invoke(result,0,collect);
            if(Boolean.TRUE.equals(buildingSettingsSearch.get()) && Integer.valueOf(4).equals(chain.getArg(1))){
                fold.invoke(result,0,collectSettings);
                try{base=module.glassTheme(chain.getArg(3));}catch(Throwable error){module.glassError("Cannot read settings search theme",error);}
            }
            return result;
        });
        Method settingsSearch=symbols.method("grf1","e",symbols.type("x6z0"),
                symbols.type("vox0"),function1,symbols.type("kotlin.jvm.functions.Function0"),
                modifier,symbols.type("a1q"),int.class);
        settingsSearch.setAccessible(true);
        module.glassHook(settingsSearch,chain->{
            Boolean previous=buildingSettingsSearch.get();buildingSettingsSearch.set(true);
            try{return chain.proceed();}
            finally{if(previous==null)buildingSettingsSearch.remove();else buildingSettingsSearch.set(previous);}
        });
        Method settingsHeader=symbols.method("ppe","invoke",Object.class,Object.class,Object.class,Object.class);
        settingsHeader.setAccessible(true);
        module.glassHook(settingsHeader,chain->{
            Boolean previous=buildingSettingsHeader.get();buildingSettingsHeader.set(true);
            try{return chain.proceed();}
            finally{if(previous==null)buildingSettingsHeader.remove();else buildingSettingsHeader.set(previous);}
        });
        Method topBar=symbols.method("dt51","invoke",Object.class,Object.class);
        topBar.setAccessible(true);
        module.glassHook(topBar,chain->{
            Boolean previous=buildingTopBar.get();buildingTopBar.set(true);
            try{return chain.proceed();}
            finally{if(previous==null)buildingTopBar.remove();else buildingTopBar.set(previous);}
        });
        Method topGradient=symbols.method("lqf0","J",int.class,int.class,long.class,
                symbols.type("a1q"),modifier,symbols.type("vox0"),boolean.class);
        topGradient.setAccessible(true);
        module.glassHook(topGradient,chain->{
            Object result=chain.proceed();
            if(Boolean.TRUE.equals(buildingTopBar.get())
                    && Integer.valueOf(1).equals(chain.getArg(0)) && Integer.valueOf(0).equals(chain.getArg(1)))
                fold.invoke(result,0,collectTop);
            Integer sidebarEdge=buildingSidebarEdge.get();
            if(sidebarEdge!=null && sidebarEdge.equals(chain.getArg(0))
                    && Integer.valueOf(sidebarEdge==2?8:0).equals(chain.getArg(1))){
                fold.invoke(result,0,collectSidebar);
                try{base=module.glassTheme(chain.getArg(3));}catch(Throwable error){module.glassError("Cannot read sidebar edge theme",error);}
            }
            if(Boolean.TRUE.equals(buildingSettingsHeader.get()) && Integer.valueOf(1).equals(chain.getArg(0))){
                fold.invoke(result,0,collectSettings);
                try{base=module.glassTheme(chain.getArg(3));}catch(Throwable error){module.glassError("Cannot read settings header theme",error);}
            }
            return result;
        });
    }

    private void installSharedGradientOwnership(Class<?> modifier,Object collect,Object collectTop,
                                                Object collectSettings,Object collectSidebar)throws Exception{
        Class<?> composer=symbols.type("a1q");
        Class<?> scroll=symbols.type("vox0");
        if(symbols.uses328Signatures()){
            // The navigation scrim can be composed outside the conversation scaffold,
            // including on the new home page and while the keyboard is transitioning.
            scope(symbols.method("nbf1","c",int.class,composer,modifier,scroll),buildingConversationFooter,true);
            // These callers compose their own bottom surfaces outside the chat scaffold.
            Method dot=symbols.method("flowDotConversation","invoke",Object.class,Object.class);
            scope(dot,buildingDotComposer,true);
            module.glassDeopt(dot);
            Method searchGradient=symbols.method("flowDirectorySearchGradient","apply",
                    modifier,scroll,long.class,composer,int.class,int.class);
            searchGradient.setAccessible(true);
            module.glassHook(searchGradient,chain->{
                Object result=chain.proceed();
                if(Boolean.TRUE.equals(buildingSettingsHeader.get())){
                    try{
                        fold.invoke(result,0,collectSettings);
                        return markTabBacking(modifier,result,"FlowToolsSearchBacking");
                    }
                    catch(Throwable error){module.glassError("Cannot inspect directory search gradient",error);}
                }
                return result;
            });
            module.glassDeopt(searchGradient);
            Method search=symbols.method("flowDirectorySearch","compose",String.class,String.class,
                    symbols.type("kotlin.jvm.functions.Function0"),scroll,modifier,modifier,modifier,
                    symbols.type("flowElevatedStyle"),boolean.class,composer,int.class,int.class);
            module.glassDeopt(search);
        }
        Class<?> function0=symbols.type("kotlin.jvm.functions.Function0");
        scope(symbols.method("nst","invoke",Object.class,Object.class),buildingConversationFooter,true);
        scope(symbols.method("dt51","invoke",Object.class,Object.class),buildingTopBar,true);
        Method sidebarHeader = symbols.uses321Signatures()
                ? symbols.method("t0u","l",symbols.type("yd01"),symbols.type("tpb0"),function1,
                        symbols.type("ijn0"),symbols.type("j3c1"),modifier,modifier,composer,int.class)
                : symbols.method("t0u","l",symbols.type("yd01"),symbols.type("tpb0"),function1,
                        symbols.type("ijn0"),symbols.type("j3c1"),modifier,composer,int.class);
        scope(sidebarHeader,buildingSidebarEdge,1);
        scope(symbols.method("v0v","invoke",Object.class,Object.class),buildingSidebarEdge,2);
        Method settingsSearch = symbols.uses321Signatures()
                ? symbols.method("grf1","e",symbols.type("x6z0"),symbols.type("xx91"),scroll,
                        symbols.type("zsa0"),symbols.type("om50"),function1,function0,modifier,composer,int.class)
                : symbols.method("grf1","e",symbols.type("x6z0"),scroll,symbols.type("zsa0"),
                        symbols.type("om50"),function1,function0,modifier,composer,int.class);
        scope(settingsSearch,buildingSettingsSearch,true);
        scope(symbols.method("wnd0","invoke",Object.class,Object.class),buildingSettingsSearch,true);
        if (symbols.uses328Signatures()) {
            // 328 moved the YouScreen header into a Function2 and its root into a
            // static composable; the old Function4/Function5 wrappers no longer own it.
            scope(symbols.method("g780","invoke",Object.class,Object.class),buildingSettingsHeader,true);
            scope(symbols.method("yz6","invoke",modifier,composer,int.class),buildingSettingsHeader,true);
        } else {
            scope(symbols.method("g780","invoke",Object.class,Object.class,Object.class,Object.class),buildingSettingsHeader,true);
            if (symbols.build == 2631428 || symbols.build == 2631431 || symbols.build == 2631432 || symbols.uses321Signatures()) {
                scope(symbols.method("yz6","invoke",Object.class,Object.class,Object.class,Object.class,
                        Object.class),buildingSettingsHeader,true);
            } else {
                scope(symbols.method("yz6","invoke",Object.class,Object.class,Object.class,Object.class),
                        buildingSettingsHeader,true);
            }
        }
        Method gradient=symbols.method("lqf0","J",modifier,scroll,int.class,long.class,boolean.class,composer,int.class);
        gradient.setAccessible(true);
        module.glassHook(gradient,chain->{
            Object result=chain.proceed();
            int edge=(Integer)chain.getArg(2);
            Object collector=null;
            if(edge==2 && (Boolean.TRUE.equals(buildingConversationFooter.get())
                    || Boolean.TRUE.equals(buildingDotComposer.get())))collector=collect;
            else if(edge==1 && Boolean.TRUE.equals(buildingTopBar.get()))collector=collectTop;
            else if(Integer.valueOf(edge).equals(buildingSidebarEdge.get()))collector=collectSidebar;
            else if(Boolean.TRUE.equals(buildingSettingsSearch.get()) || Boolean.TRUE.equals(buildingSettingsHeader.get()))
                collector=collectSettings;
            if(collector!=null){
                try{
                    fold.invoke(result,0,collector);
                    if(collector==collectSidebar || collector==collectSettings)base=module.glassTheme(chain.getArg(5));
                }catch(Throwable error){module.glassError("Cannot track shared edge material",error);}
            }
            return result;
        });
        Method bottom=symbols.method("c1c0","o",modifier,scroll,long.class,boolean.class,boolean.class,
                composer,int.class,int.class);
        if(symbols.uses328Signatures()){
            bottom.setAccessible(true);
            module.glassHook(bottom,chain->{
                Object result=chain.proceed();
                // Also inspect the wrapper result. This does not depend on txg.y being
                // observed as a separate call after ART optimization.
                boolean dot=Boolean.TRUE.equals(buildingDotComposer.get());
                if(dot || Boolean.TRUE.equals(buildingConversationFooter.get())){
                    try{
                        fold.invoke(result,0,collect);
                        if(dot)return markTabBacking(modifier,result,"FlowDotComposerBacking");
                    }
                    catch(Throwable error){module.glassError("Cannot inspect composer bottom gradient",error);}
                }
                return result;
            });
        }
        module.glassDeopt(bottom);
        if(symbols.uses328Signatures()){
            Method backing=symbols.method("flowComposerFooterTag","apply",symbols.type("p550"),boolean.class,
                    symbols.type("flowEmptyModifier"),String.class,modifier);
            backing.setAccessible(true);
            module.glassHook(backing,chain->{
                Object result=chain.proceed();
                String tag=(String)chain.getArg(3);
                String scoped=GlassPolicy.composerTag(tag,Boolean.TRUE.equals(buildingConversationFooter.get()),true);
                if(java.util.Objects.equals(tag,scoped))return result;
                // Match the verified native backing wrapper itself, even when its
                // internal Sentry-tag helper has been inlined. Keep the original tag.
                Method tagger=symbols.method("io.sentry.compose.e","a",modifier,String.class);
                tagger.setAccessible(true);
                return tagger.invoke(null,result,scoped);
            });
        }
    }

    private Object markTabBacking(Class<?> modifier,Object result,String tag)throws Exception{
        Method tagger=symbols.method("io.sentry.compose.e","a",modifier,String.class);
        tagger.setAccessible(true);
        Object tagged=tagger.invoke(null,result,tag);
        return tagged;
    }

    private <T> void scope(Method method,ThreadLocal<T> state,T value){
        method.setAccessible(true);
        module.glassHook(method,chain->{
            T previous=state.get();
            state.set(value);
            try{return chain.proceed();}
            finally{if(previous==null)state.remove();else state.set(previous);}
        });
    }

    /** Target the sidebar's own content modifier, including its independent shaped background. */
    private void installExactSurfaceHooks(Class<?> modifier,Method sentry)throws Exception{
        Method sidebar=null;
        boolean sharedGradient=symbols.usesSharedGradient();
        int modifierIndex=sharedGradient?10:8;
        int composerIndex=modifierIndex+1;
        int flagsIndex=sharedGradient?13:10;
        for(Method m:symbols.methodOwner("t0u","c").getDeclaredMethods()){
            Class<?>[] p=m.getParameterTypes();
            if(m.getName().equals(symbols.methodName("t0u","c")) && p.length==flagsIndex+1 && p[modifierIndex]==modifier)sidebar=m;
        }
        if(sidebar==null)throw new NoSuchMethodException("Sidebar content background");
        sidebar.setAccessible(true);
        module.glassHook(sidebar,chain->{
            try{base=module.glassTheme(chain.getArg(composerIndex));}catch(Throwable error){module.glassError("Cannot read sidebar theme",error);}
            Object[] args=chain.getArgs().toArray();
            args[modifierIndex]=sentry.invoke(null,args[modifierIndex],"FlowSidebarMaterialSurface");
            int shift=sharedGradient?0:24;
            args[flagsIndex]=((Integer)args[flagsIndex]&~(7<<shift))|(4<<shift);
            return chain.proceed(args);
        });
        // Style the actual animated indicator created inside p5y0, preserving its Animatable
        // offset and animated width. A static background on the selected tab causes a jump.
        Method row=symbols.method("p5y0","invoke",Object.class,Object.class,Object.class);
        row.setAccessible(true);
        module.glassHook(row,chain->{
            Boolean previous=buildingModeRow.get();buildingModeRow.set(true);
            try{return chain.proceed();}
            finally{if(previous==null)buildingModeRow.remove();else buildingModeRow.set(previous);}
        });
        boolean reorderedIndicator = symbols.uses321Signatures() && !symbols.uses328Signatures();
        int rowModifier = reorderedIndicator ? 0 : 2;
        int selectionModifier = reorderedIndicator ? 1 : 3;
        int composerArgument = reorderedIndicator ? 2 : 1;
        Method indicator = reorderedIndicator
                ? symbols.method("vb6","z",modifier,modifier,symbols.type("p550"),int.class,boolean.class)
                : symbols.method("vb6","z",int.class,symbols.type("p550"),modifier,modifier,boolean.class);
        indicator.setAccessible(true);
        module.glassHook(indicator,chain->{
            if(!Boolean.TRUE.equals(buildingModeRow.get())
                    || ((Integer)fold.invoke(chain.getArg(rowModifier),0,inspectTags))!=GlassPolicy.SWITCH)return chain.proceed();
            try{base=module.glassTheme(chain.getArg(composerArgument));}catch(Throwable error){module.glassError("Cannot read mode indicator theme",error);}
            Object[] args=chain.getArgs().toArray();
            args[selectionModifier]=sentry.invoke(null,args[selectionModifier],"FlowModeSelectionIndicator");
            kinds.clear();
            return chain.proceed(args);
        });
    }

    private void installComposerFadeHook(Class<?> bridge)throws Exception{
        Method content=bridge.getDeclaredMethod("a");content.setAccessible(true);
        Class<?> fadeType=symbols.type("au00");
        Method fade=symbols.method("au00","W0",bridge);fade.setAccessible(true);
        Field direction=field(fadeType,"o"),extended=field(fadeType,"q");
        Method metrics=symbols.method("au00","w1");metrics.setAccessible(true);
        Class<?> metricType=symbols.type("vox0");
        Method reverse=metricType.getMethod("a"),startDistance=metricType.getMethod("c"),endDistance=metricType.getMethod("d");
        reverse.setAccessible(true);startDistance.setAccessible(true);endDistance.setAccessible(true);
        module.glassHook(fade,chain->{
            Context c=current.get();
            Object node=chain.getThisObject();
            boolean collecting=module.glassCollecting();
            boolean modern=symbols.uses328Signatures();
            if(modern && collecting && (c==null || c.node!=node)){
                try{
                    // drawContent can nest while a parent context remains current. Resolve
                    // ownership on the actual gradient node rather than that parent.
                    c=drawContext(node,chain.getArg(0));
                }catch(Throwable error){module.glassError("Cannot resolve composer gradient node",error);return chain.proceed();}
            }
            boolean footer=footerGradients.owns(node),topOwner=topGradients.owns(node);
            boolean settings=settingsGradients.owns(node) || c!=null && inSettingsScope(c);
            boolean sidebar=sidebarGradients.owns(node);
            boolean top=topOwner && (settings || module.glassBottomScrimActive());
            int edge=direction.getInt(node);
            boolean tabEdge=false;
            if(modern && collecting && c!=null && (edge==1 || edge==2)){
                try{
                    tabEdge=(Integer)fold.invoke(modifiers.get(layout.get(c.coordinator)),edge,inspectTabEdge)==0;
                }catch(Throwable error){module.glassError("Cannot inspect tab edge layout",error);}
            }
            boolean owned=footer || top || settings || sidebar || tabEdge;
            boolean chatRoot=collecting && !owned && c!=null && inLayoutScope(c,inspectChatRoot);
            boolean boundary=collecting && !owned && c!=null && isChatBoundaryFade(c,chatRoot);
            boolean mainEdge=modern && chatRoot && (edge==1 || edge==2)
                    && GlassPolicy.suppressBoundaryFade(kind(c),true);
            if(footer || topOwner || settings || sidebar || tabEdge)track(node);
            if(collecting && (owned || boundary)){
                if(c!=null)track(c.node);
                if((owned || mainEdge) && module.footerFrostedConfigured()){
                    try{
                        Object scope=chain.getArg(0);
                        if(c==null || c.node!=node)c=drawContext(node,scope);
                        Object params=drawParams.get(scopeDraw.get(scope));long size=paramsSize.getLong(params);
                        Object scroll=metrics.invoke(node);
                        boolean reversed=(Boolean)reverse.invoke(scroll);
                        float distance=((Number)((edge==1)!=reversed?startDistance:endDistance).invoke(scroll)).floatValue();
                        FooterFrostedGeometry geometry=FooterFrostedGeometry.create(lo(size),module.glassDensity(),edge,extended.getBoolean(node),distance);
                        if(geometry!=null && geometry.alpha>0){
                            drawFrostedEdge(c,scope,hi(size),geometry);
                        }
                    }catch(Throwable error){module.glassError("Cannot draw frosted scroll edge region",error);}
                }
                // This node adds an elevatedContentGradient outside its content bounds.
                // Scrolling changes the gradient's alpha even while the IME is hidden.
                // Keep foreground content above the optional glass; never restore the black gradient.
                content.invoke(chain.getArg(0));return null;
            }
            return chain.proceed();
        });
    }

    private Context drawContext(Object node,Object scope)throws Exception{
        Context c=new Context();
        c.node=node;
        c.coordinator=nodeCoordinator.invoke(null,node,4);
        long size=paramsSize.getLong(drawParams.get(scopeDraw.get(scope)));
        c.width=hi(size);c.height=lo(size);
        return c;
    }

    private void drawFrostedEdge(Context c,Object scope,float width,FooterFrostedGeometry geometry)throws Exception{
        if(geometry==null || geometry.alpha<=0 || width<=0)return;
        ensureBackdrop(c);locate(c);track(c.node);
        FooterFrostedRenderer material=footerMaterials.get(c.node);
        if(material==null){material=new FooterFrostedRenderer();footerMaterials.put(c.node,material);}
        material.draw(canvas(scope),geometry,width,c.x,c.y,backdrop,viewportWidth,viewportHeight,base,
                module.glassSpeed(),module.glassStrength(),frameTime,module.glassDensity(),module.glassBlur(),module.glassTint());
    }

    /** j8b draws the inset band only. Its caller draws the original content. */
    private void installInsetFadeHook(Class<?> bridge){
        try{
            Class<?> painter=symbols.type("j8b"),insets=symbols.type("aoj1");
            Field window=field(painter,"a"),navigation=field(painter,"b"),applied=field(painter,"c"),band=field(painter,"d");
            Method bottom=insets.getMethod("c",symbols.type("t200"));
            bottom.setAccessible(true);
            Method draw=painter.getDeclaredMethod("invoke",Object.class);
            draw.setAccessible(true);
            module.glassHook(draw,chain->{
                Object scope=chain.getArg(0);
                if(!module.glassCollecting() || !bridge.isInstance(scope))return chain.proceed();
                try{
                    Object brush=chain.getThisObject();
                    Context c=drawContext(scopeNode.get(scope),scope);
                    int offset=(Integer)bottom.invoke(applied.get(brush),scope)
                            -(Integer)bottom.invoke(window.get(brush),scope)
                            -(Integer)bottom.invoke(navigation.get(brush),scope);
                    FooterFrostedGeometry geometry=FooterFrostedGeometry.insetBand(c.height,band.getFloat(brush),
                            module.glassDensity(),offset);
                    if(module.footerFrostedConfigured())drawFrostedEdge(c,scope,c.width,geometry);
                }catch(Throwable error){module.glassError("Cannot draw frosted inset band",error);}
                return unit;
            });
            // Deoptimize the onDrawBehind dispatcher so cached callbacks still reach the hook.
            module.glassDeopt(symbols.method("ud","invoke",Object.class));
        }catch(Throwable error){module.glassError("Scaffold inset band adapter unavailable",error);}
    }

    private boolean inSettingsScope(Context c)throws Exception{
        return inLayoutScope(c,inspectSettingsScope);
    }

    private boolean inLayoutScope(Context c,Object inspector)throws Exception{
        Object cursor=layout.get(c.coordinator);
        for(int i=0;i<32 && cursor!=null;i++){
            if(Boolean.TRUE.equals(fold.invoke(modifiers.get(cursor),false,inspector)))return true;
            cursor=parent.invoke(cursor);
        }
        return false;
    }

    private boolean isChatBoundaryFade(Context c,boolean chatRoot)throws Exception{
        int role=kind(c);
        // OrbitNavigationBarScrim lives outside the conversation scaffold and deliberately
        // has EXCLUDE role. Match only this bottom gradient, not arbitrary Scrim-tagged UI.
        if(role==GlassPolicy.EXCLUDE && inLayoutScope(c,inspectBottomScrim))return true;
        return GlassPolicy.suppressBoundaryFade(role,chatRoot);
    }

    private void installPanelPathHook(Class<?> wrapper,Class<?> paint)throws Exception{
        Class<?> pathType=symbols.type("sw2");
        Field nativePath=field(pathType,"a");
        Method convex=Path.class.getMethod("isConvex");
        Method draw=symbols.method("ol2","o",pathType,paint);
        draw.setAccessible(true);
        module.glassHook(draw,chain->{
            boolean handled=false;
            try{
                Context c=current.get();
                if(c!=null && module.glassConfigured() && (symbols.uses328Signatures() || kind(c)==GlassPolicy.MENU || kind(c)==GlassPolicy.INPUT)){
                    int role=kind(c);
                    Path path=(Path)nativePath.get(chain.getArg(0));
                    Paint p=(Paint)nativePaint.get(chain.getArg(1));
                    RectF rect=new RectF();path.computeBounds(rect,true);
                    float density=module.glassDensity();
                    // Handle resized composer outlines as well as drawer panels; keep icon and text paths intact.
                    boolean eligible=GlassPolicy.panelPathEligible(role,rect.width(),rect.height(),c.width,c.height,density,p.getColor(),Palette.isDark(base));
                    boolean container=!eligible && composerContainerFill(c,rect,p);
                    boolean shader=symbols.uses328Signatures() && p.getShader()!=null
                            && (container || GlassPolicy.shaderPanel(role,rect.width(),rect.height(),c.width,c.height,density));
                    if((eligible || container) && isSurfaceFill(p,shader) && !path.isInverseFillType()
                            && Boolean.TRUE.equals(convex.invoke(path))){
                        track(c.node);ensureBackdrop(c);
                        if(ready(c.kind)){
                            locate(c);
                            handled=drawSurface(c,(Canvas)nativeCanvas.get(chain.getThisObject()),rect,0,0,p.getColor(),false,path);
                        }
                    }
                }
            }catch(Throwable error){module.glassError("Cannot draw shaped sidebar material",error);}
            return handled?null:chain.proceed();
        });
    }

    private boolean composerContainerFill(Context c,RectF rect,Paint paint)throws Exception{
        if(!symbols.uses328Signatures() || !GlassPolicy.composerPaintRole(kind(c))
                || !isSurfaceFill(paint,true)
                || (paint.getShader()!=null && !(paint.getShader() instanceof android.graphics.LinearGradient)))return false;
        boolean opaque=GlassPolicy.neutralBacking(paint.getColor());
        if(!opaque && (paint.getAlpha()==0 || paint.getShader()==null
                || !GlassPolicy.neutralBacking(paint.getColor()|0xff000000)))return false;
        float d=module.glassDensity();
        // Reject tiny controls before reflecting over any layout ancestry.
        if(rect.width()<180*d || rect.height()<d || rect.height()>220*d)return false;
        ensureBackdrop(c);if(!ready(c.kind))return false;locate(c);
        if(!GlassPolicy.bottomPanel(c.x+rect.left,c.y+rect.top,c.x+rect.right,c.y+rect.bottom,viewportWidth,viewportHeight,d))return false;
        if(c.composerContainer==null){
            c.composerContainer="";Object cursor=layout.get(c.coordinator);
            for(int i=0;i<32 && cursor!=null;i++){
                String tag=(String)fold.invoke(modifiers.get(cursor),"",inspectComposerContainer);
                if(!tag.isEmpty()){c.composerContainer=tag;break;}
                cursor=parent.invoke(cursor);
            }
        }
        if(!c.composerContainer.isEmpty())return opaque || GlassPolicy.tabBackingTag(c.composerContainer);
        return false;
    }

    private boolean isSurfaceFill(Paint paint,boolean allowShader)throws Exception{
        if(paint.getStyle()!=Paint.Style.FILL || (!allowShader && paint.getShader()!=null) || paint.getColorFilter()!=null)return false;
        // Blend passes can erase, mask or reveal content even when their paint color looks like a background.
        if(paint.getXfermode()==null)return true;
        Object mode=paintBlendMode.invoke(paint);
        return mode instanceof Enum<?> && ((Enum<?>)mode).name().equals("SRC_OVER");
    }

    private static Field field(Class<?> type,String name)throws Exception{Field f=type.getDeclaredField(name);f.setAccessible(true);return f;}
    private static Object objectMethod(Object proxy,Method method,Object[] args){
        if(method.getName().equals("equals"))return proxy==args[0];
        if(method.getName().equals("hashCode"))return System.identityHashCode(proxy);
        return "ChatGPTFlowGlass";
    }
    private static float hi(long packed){return Float.intBitsToFloat((int)(packed>>>32));}
    private static float lo(long packed){return Float.intBitsToFloat((int)packed);}
    private Canvas canvas(Object scope)throws Exception{
        Object params=drawParams.get(scopeDraw.get(scope));
        return (Canvas)nativeCanvas.get(paramsCanvas.get(params));
    }
    private int kind(Context c)throws Exception{
        if(c.kind>=0)return c.kind;
        Object node=layout.get(c.coordinator);Integer cached=kinds.get(node);
        if(cached!=null){c.kind=cached;return cached;}
        Object cursor=node;int kind=GlassPolicy.NONE;
        for(int i=0;i<14 && cursor!=null;i++){
            int local=(Integer)fold.invoke(modifiers.get(cursor),0,inspectTags);
            local=GlassPolicy.ancestorRole(local,cursor==node);
            if(local==GlassPolicy.EXCLUDE){kind=local;break;}
            // Child controls and a resized composer keep their own role instead of inheriting a broad ancestor role.
            kind=GlassPolicy.inherit(kind,local);
            cursor=parent.invoke(cursor);
        }
        if(kind==GlassPolicy.NONE && popupOwner(node))kind=GlassPolicy.MENU;
        kinds.put(node,kind);c.kind=kind;return kind;
    }
    private float[] screenPosition(Object coordinator)throws Exception{
        long p=(Long)position.invoke(coordinator,0L);
        Object owner=layoutOwner.get(layout.get(coordinator));int[] screen={0,0};
        if(owner instanceof View)((View)owner).getLocationOnScreen(screen);
        return new float[]{hi(p)+screen[0],lo(p)+screen[1]};
    }
    private void locate(Context c)throws Exception{float[] p=screenPosition(c.coordinator);c.x=p[0]-originX;c.y=p[1]-originY;}
    private boolean popupOwner(Object node)throws Exception{
        Object owner=layoutOwner.get(node);
        if(!(owner instanceof View))return false;
        View cursor=(View)owner;
        for(int i=0;i<14 && cursor!=null;i++){
            String name=cursor.getClass().getName().toLowerCase(java.util.Locale.ROOT);
            if(name.contains("popuplayout") || name.contains("popupdecorview") || name.contains("dialoglayout"))return true;
            for(NativePopup popup:popups.values())if(popup.content.get()==cursor)return true;
            ViewParent parent=cursor.getParent();cursor=parent instanceof View?(View)parent:null;
        }
        return false;
    }
    private boolean alreadyInjected(Context c,RectF r){
        for(Context p=c.previous;p!=null;p=p.previous){
            RectF a=p.injected;
            if(a!=null && Math.abs(a.left-c.x-r.left)<2 && Math.abs(a.top-c.y-r.top)<2
                    && Math.abs(a.width()-r.width())<2 && Math.abs(a.height()-r.height())<2)return true;
        }
        return false;
    }
    private boolean drawSurface(Context c,Canvas canvas,RectF rect,float rx,float ry,int color,boolean selected)throws Exception{
        return drawSurface(c,canvas,rect,rx,ry,color,selected,null);
    }
    private boolean drawSurface(Context c,Canvas canvas,RectF rect,float rx,float ry,int color,boolean selected,Path outline)throws Exception{
        float density=module.glassDensity();
        boolean gpuLens=false;
        if(android.os.Build.VERSION.SDK_INT>=33 && (c.kind==GlassPolicy.BUTTON || c.kind==GlassPolicy.PLAIN_BUTTON
                || c.kind==GlassPolicy.VOICE || c.kind==GlassPolicy.SWITCH || c.kind==GlassPolicy.SELECTED_TAB)
                && rect.width()>=28*density && rect.height()>=28*density
                && rect.width()<=280*density && rect.height()<=88*density
                && (rx>0 || ry>0 || outline!=null)){
            RectF hit=new RectF(rect);hit.offset(c.x,c.y);
            liquidTargets.put(c.node,hit);
            Object owner=layoutOwner.get(layout.get(c.coordinator));
            if(module.glassStrength()>0 && owner instanceof View && gpuScene.prepare(module.glassActivity())
                    && gpuScene.owns((View)owner)
                    && (gpuTargets.containsKey(c.node) || gpuTargets.size()<GpuLiquidScene.MAX_LENSES)){
                float corner=outline==null?Math.min(rx,ry):Math.min(hit.width(),hit.height())*.30f;
                if(corner>0){
                    gpuTargets.put(c.node,new GpuLiquidScene.Lens(hit,corner,c.x+c.width*.5f,c.y+c.height*.5f,
                            density,Math.min(.10f,module.glassTint()*.001f),false));
                    gpuSeen.put(c.node,SystemClock.uptimeMillis());
                    gpuLens=true;
                }
            }
        }
        if(gpuLens)return true;
        return controlMaterial.draw(canvas,rect,rx,ry,c.x,c.y,backdrop,viewportWidth,viewportHeight,base,color,
                module.glassSpeed(),module.glassStrength(),frameTime,density,module.glassBlur(),module.glassTint(),
                selected || GlassPolicy.selected(c.kind,rect.width(),rect.height(),density,color,Palette.isDark(base)),outline);
    }
    private boolean ready(int kind){return backdrop!=null && viewportWidth>0 && viewportHeight>0 && module.glassConfigured();}
    // Work mode and a cold-start drawer may be drawn before a conversation scaffold exists.
    // Use the actual Compose owner and the composer's theme until the chat supplies its backdrop.
    private void ensureBackdrop(Context c)throws Exception{
        if(backdrop!=null && viewportWidth>0 && viewportHeight>0)return;
        Object owner=layoutOwner.get(layout.get(c.coordinator));
        if(!(owner instanceof View))return;
        View view=(View)owner;
        if(view.getWidth()<=0 || view.getHeight()<=0)return;
        int[] screen={0,0};view.getLocationOnScreen(screen);
        backdrop=new FlowRenderer();backdrop.setTheme(module.backgroundTheme());
        viewportWidth=view.getWidth();viewportHeight=view.getHeight();
        originX=screen[0];originY=screen[1];frameTime=SystemClock.uptimeMillis();
        module.glassWake();
    }
    private void track(Object node){
        if(node==null)return;
        for(WeakReference<Object> ref:live)if(ref.get()==node)return;
        live.add(new WeakReference<>(node));
        module.glassWake();
    }
    void backdrop(FlowRenderer renderer,float w,float h,int base,Object node,long time){
        this.backdrop=renderer;viewportWidth=w;viewportHeight=h;this.base=base;frameTime=time;
        try{Object coordinator=nodeCoordinator.invoke(null,node,4);float[] p=screenPosition(coordinator);originX=p[0];originY=p[1];}
        catch(Throwable error){module.glassError("Cannot locate glass backdrop",error);}
    }
    void invalidateAll(){
        Iterator<WeakReference<Object>> it=live.iterator();
        while(it.hasNext()){
            Object node=it.next().get();
            if(node==null || !module.glassNodeAttached(node)){it.remove();continue;}
            try{invalidate.invoke(null,node);}catch(Throwable error){it.remove();}
        }
    }
    boolean hasHomeSurface(){
        if(!symbols.uses328Signatures())return false;
        if(homeSceneFrame==frameTime)return homeSceneAttached;
        homeSceneFrame=frameTime;homeSceneAttached=false;
        try{
            for(WeakReference<Object> ref:live){
                Object node=ref.get();
                if(node==null || !module.glassNodeAttached(node))continue;
                Object cursor=layout.get(nodeCoordinator.invoke(null,node,4));
                for(int i=0;i<32 && cursor!=null;i++){
                    if(Boolean.TRUE.equals(fold.invoke(modifiers.get(cursor),false,inspectChatRoot))){
                        homeSceneAttached=true;return true;
                    }
                    cursor=parent.invoke(cursor);
                }
            }
        }catch(Throwable error){module.glassError("Cannot inspect home input scene",error);}
        return false;
    }
    boolean hasActiveSurfaces(){
        if(backdrop==null)return false;
        for(NativePopup popup:popups.values()){PopupWindow w=popup.window.get();if(w!=null && w.isShowing())return true;}
        for(WeakReference<Object> ref:live)if(module.glassNodeAttached(ref.get()))return true;
        return false;
    }
    void liquidTouch(float x,float y,int action){
        if(android.os.Build.VERSION.SDK_INT<33)return;
        x-=originX;y-=originY;
        long now=SystemClock.uptimeMillis();
        if(action==0){
            resetLiquidDrag();
            Object chosen=null;float area=Float.MAX_VALUE;
            for(Map.Entry<Object,RectF> entry:liquidTargets.entrySet()){
                RectF box=entry.getValue();
                if(entry.getKey()!=null && box.contains(x,y) && box.width()*box.height()<area
                        && module.glassNodeAttached(entry.getKey())){
                    chosen=entry.getKey();area=box.width()*box.height();
                }
            }
            if(chosen!=null){
                try{
                    android.app.Activity a=module.glassActivity();
                    if(a==null)return;
                    liquidOverlay=new LiquidDragOverlay(a.getWindow().getDecorView(),liquidDrag);
                }catch(Throwable error){module.glassError("Liquid window overlay unavailable",error);return;}
                liquidNode=new WeakReference<>(chosen);
                liquidDownX=x;liquidDownY=y;liquidHeld=true;
                liquidDrag.press(now);LiquidGlassPreview.touch(x,y,true);
            }
        }else if(action==2 && liquidHeld){
            liquidDrag.move(x-liquidDownX,y-liquidDownY,module.glassDensity(),now);
        }else if(action==1 || action==3){
            liquidHeld=false;liquidDrag.release(now);LiquidGlassPreview.touch(x,y,false);
        }
        Object node=liquidNode.get();
        if(node!=null)try{invalidate.invoke(null,node);}catch(Throwable ignored){}
        module.glassWake();
    }
    void pauseLiquid(){resetLiquidDrag();gpuScene.clear();gpuTargets.clear();gpuSeen.clear();}
    void resetLiquidDrag(){
        Object old=liquidNode.get();
        liquidNode.clear();liquidHeld=false;liquidDrag.reset();
        if(liquidOverlay!=null){liquidOverlay.detach();liquidOverlay=null;}
        LiquidGlassPreview.touch(0,0,false);
        if(old!=null)try{invalidate.invoke(null,old);}catch(Throwable ignored){}
    }
    void frame(long time){
        liquidDrag.step(SystemClock.uptimeMillis());
        if(liquidOverlay!=null && (liquidNode.get()==null || !module.glassNodeAttached(liquidNode.get()) || (!liquidHeld && !liquidDrag.active())))resetLiquidDrag();
        if(liquidOverlay!=null)liquidOverlay.refresh();
        updateGpuScene();
        frameTime=time;kinds.clear();invalidateAll();
        for(NativePopup popup:popups.values())if(popup.material!=null)popup.material.invalidateSelf();
    }
    private void updateGpuScene(){
        if(!module.glassConfigured() || module.glassStrength()<=0 || !gpuScene.prepare(module.glassActivity())){
            gpuScene.clear();gpuTargets.clear();gpuSeen.clear();return;
        }
        long now=SystemClock.uptimeMillis();
        ArrayList<GpuLiquidScene.Lens> lenses=new ArrayList<>();
        Object active=liquidNode.get();
        Iterator<Map.Entry<Object,GpuLiquidScene.Lens>> it=gpuTargets.entrySet().iterator();
        while(it.hasNext()){
            Map.Entry<Object,GpuLiquidScene.Lens> entry=it.next();
            Object node=entry.getKey();Long seen=gpuSeen.get(node);
            if(node==null || !module.glassNodeAttached(node) || seen==null || now-seen>1200){
                it.remove();gpuSeen.remove(node);continue;
            }
            GpuLiquidScene.Lens lens=entry.getValue();
            if(node==active && liquidOverlay!=null)lenses.add(0,lens.moved(liquidDrag));
            else lenses.add(lens);
        }
        if(!gpuScene.update(lenses,originX,originY)){
            gpuTargets.clear();gpuSeen.clear();
            module.glassError("GPU liquid scene unavailable",new IllegalStateException("RenderEffect initialization or update failed"));
        }
    }
    boolean liquidAnimating(){return liquidOverlay!=null || liquidHeld || liquidDrag.active();}
    void changed(){
        if(!module.glassConfigured() || module.glassStrength()<=0)pauseLiquid();
        if(backdrop!=null)backdrop.setTheme(module.backgroundTheme());
        homeSceneFrame=Long.MIN_VALUE;
        kinds.clear();invalidateAll();
        for(NativePopup popup:popups.values())applyPopup(popup);
    }
    void foreground(){
        pauseLiquid();
        kinds.clear();footerMaterials.clear();
        for(NativePopup popup:popups.values())if(popup.material!=null)popup.material.reset();
        changed();
    }
    void destroyed(){
        pauseLiquid();liquidTargets.clear();
        homeSceneFrame=Long.MIN_VALUE;homeSceneAttached=false;
        navigationGradients.clear();footerGradients.clear();topGradients.clear();settingsGradients.clear();sidebarGradients.clear();footerMaterials.clear();
        for(NativePopup popup:popups.values())restorePopup(popup);
        popups.clear();kinds.clear();live.clear();backdrop=null;viewportWidth=viewportHeight=0;
    }
    float density(){return module.glassDensity();}
    boolean menuReady(){return ready(GlassPolicy.MENU);}
    void popupError(Throwable error){module.glassError("Cannot draw native popup material",error);}
    boolean drawPopup(GlassRenderer renderer,View content,Canvas canvas,RectF rect)throws Exception{
        int[] screen={0,0};content.getLocationOnScreen(screen);
        float radius=16*module.glassDensity();
        return renderer.draw(canvas,rect,radius,radius,screen[0]-originX,screen[1]-originY,
                backdrop,viewportWidth,viewportHeight,base,Palette.isDark(base)?0xff252530:0xffffffff,
                module.glassSpeed(),module.glassStrength(),frameTime,module.glassDensity(),module.glassBlur(),module.glassTint(),false);
    }
    private void installPopupHooks(){
        for(Method m:PopupWindow.class.getDeclaredMethods()){
            if(!m.getName().equals("showAtLocation") && !m.getName().equals("showAsDropDown"))continue;
            m.setAccessible(true);
            module.glassHook(m,chain->{
                NativePopup state=null;
                try{
                    PopupWindow window=(PopupWindow)chain.getThisObject();
                    if(window.getContentView()!=null){
                        state=popups.get(window);
                        if(state==null || state.content.get()!=window.getContentView()){
                            state=new NativePopup(window);popups.put(window,state);
                        }
                        applyPopup(state);
                    }
                }catch(Throwable error){popupError(error);}
                Object result=chain.proceed();
                module.glassWake();return result;
            });
        }
        try{
            Method dismiss=PopupWindow.class.getDeclaredMethod("dismiss");
            module.glassHook(dismiss,chain->{
                Object result=chain.proceed();
                NativePopup popup=popups.get(chain.getThisObject());
                if(popup!=null)restorePopup(popup);
                return result;
            });
        }catch(NoSuchMethodException missing){module.glassError("Cannot observe popup dismissal",missing);}
    }
    private void applyPopup(NativePopup state){
        PopupWindow w=state.window.get();View content=state.content.get();
        if(w==null || content==null)return;
        if(!module.glassConfigured()){restorePopup(state);return;}
        Drawable root=content.getBackground();
        if(!state.rootCleared && root instanceof ColorDrawable && (((ColorDrawable)root).getColor()>>>24)>32){
            state.rootOriginal=root;
            state.left=content.getPaddingLeft();state.top=content.getPaddingTop();
            state.right=content.getPaddingRight();state.bottom=content.getPaddingBottom();
            state.clearMarker=new ColorDrawable(0);
            content.setBackground(state.clearMarker);
            content.setPadding(state.left,state.top,state.right,state.bottom);
            state.rootCleared=true;
        }
        if(state.material==null)state.material=new PopupGlassDrawable(this,content,state.original);
        state.material.rootFallback(state.rootOriginal);
        if(!state.applied){w.setBackgroundDrawable(state.material);state.applied=true;}
        state.material.invalidateSelf();
    }
    private void restorePopup(NativePopup state){
        PopupWindow w=state.window.get();
        if(w!=null && state.applied){w.setBackgroundDrawable(state.original);state.applied=false;}
        View content=state.content.get();
        if(state.rootCleared && content!=null && content.getBackground()==state.clearMarker){
            content.setBackground(state.rootOriginal);
            content.setPadding(state.left,state.top,state.right,state.bottom);
        }
        state.rootCleared=false;
        if(state.material!=null)state.material.invalidateSelf();
    }
}
