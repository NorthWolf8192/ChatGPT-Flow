import app.chatgpt.flow.SeparatedFooterGeometry;
import app.chatgpt.flow.GlassPolicy;

class SeparatedFooterGeometryTest {
    static void ok(boolean v,String why){if(!v)throw new AssertionError(why);}
    static void near(float a,float b,String why){ok(Math.abs(a-b)<.001f,why);}
    public static void main(String[] args){
        float[] b=SeparatedFooterGeometry.navigation(0,0,780,120,2);
        ok(b!=null,"normal navigation");
        near(b[0],20,"horizontal inset");near(b[1],10,"top gap");
        near(b[2],760,"right inset");near(b[3],110,"bottom gap");
        ok(b.length==4,"rectangular navigation bounds without corner radius");
        ok(SeparatedFooterGeometry.navigation(0,0,40,100,2)==null,"reject small controls");
        ok(SeparatedFooterGeometry.navigation(0,0,780,400,2)==null,"reject full-height host");
        ok(SeparatedFooterGeometry.flatBacking(GlassPolicy.COMPOSER_BACKING,false,780,120,2),"remove shared backing");
        ok(!SeparatedFooterGeometry.flatBacking(GlassPolicy.INPUT,true,780,120,2),"preserve actual input outline");
        ok(!SeparatedFooterGeometry.flatBacking(GlassPolicy.MENU,false,780,120,2),"preserve menu");
        System.out.println("PASS: separate footer geometry");
    }
}
