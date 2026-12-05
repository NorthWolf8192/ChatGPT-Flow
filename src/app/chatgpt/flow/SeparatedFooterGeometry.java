package app.chatgpt.flow;

/** Insets only the visual navigation material, leaving Compose layout and touch targets intact. */
public final class SeparatedFooterGeometry {
    private SeparatedFooterGeometry(){}
    public static float[] navigation(float left,float top,float right,float bottom,float density){
        float w=right-left,h=bottom-top;
        if(!Float.isFinite(w) || !Float.isFinite(h) || !Float.isFinite(density)
                || density<=0 || w<180*density || h<density || h>180*density)return null;
        // A full-width visual band, with 8 dp extra above and below. Keep the original touch geometry.
        float newTop=Math.min(top-8*density,bottom+8*density-64*density);
        return new float[]{left,newTop,right,bottom+8*density};
    }
    public static float[] host(float width,float height,float nodeX,float viewportWidth,float density){
        if(!Float.isFinite(nodeX) || !Float.isFinite(viewportWidth) || !Float.isFinite(width)
                || density<=0 || viewportWidth<180*density || width<viewportWidth*.85f)return null;
        // Align to the backdrop, not the centered tab indicator.
        return navigation(-nodeX,0,viewportWidth-nodeX,height,density);
    }
    public static boolean flatBacking(int role,boolean shaped,float width,float height,float density){
        return !shaped && density>0 && width>=180*density && height>0
                && (role==GlassPolicy.COMPOSER_BACKING || role==GlassPolicy.NAVIGATION_HOST
                    || role==GlassPolicy.INPUT);
    }
}
