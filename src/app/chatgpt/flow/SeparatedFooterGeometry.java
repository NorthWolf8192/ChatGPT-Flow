package app.chatgpt.flow;

/** Insets only the visual navigation material, leaving Compose layout and touch targets intact. */
public final class SeparatedFooterGeometry {
    private SeparatedFooterGeometry(){}
    public static float[] navigation(float left,float top,float right,float bottom,float density){
        float w=right-left,h=bottom-top;
        if(!Float.isFinite(w) || !Float.isFinite(h) || !Float.isFinite(density)
                || density<=0 || w<180*density || h<28*density || h>180*density)return null;
        float horizontal=Math.min(10*density,w*.08f);
        float vertical=Math.min(5*density,h*.12f);
        // The navigation material is a rectangle; the input retains its own rounded outline.
        return new float[]{left+horizontal,top+vertical,right-horizontal,bottom-vertical};
    }
    public static boolean flatBacking(int role,boolean shaped,float width,float height,float density){
        return !shaped && density>0 && width>=180*density && height>0
                && (role==GlassPolicy.COMPOSER_BACKING || role==GlassPolicy.NAVIGATION_HOST
                    || role==GlassPolicy.INPUT);
    }
}
