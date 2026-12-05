package app.chatgpt.flow;

public final class LiquidDragTest {
    public static void main(String[] args){
        LiquidDrag d=new LiquidDrag();
        d.press(0);d.step(48);
        if(!(d.scale<1f && d.scale>.90f))throw new AssertionError("press");
        d.move(120,0,1,48);
        d.step(112);
        if(!(d.x>0 && d.x<28 && Math.abs(d.y)<.001))throw new AssertionError("drag");
        d.release(112);
        for(int t=128;t<1400;t+=16)d.step(t);
        if(d.active())throw new AssertionError("spring did not settle");
        d.press(1500);d.move(-100,100,2,1516);d.step(1570);
        if(!(d.x<0 && d.y>0))throw new AssertionError("direction");
        d.reset();if(d.active())throw new AssertionError("reset");
        System.out.println("LiquidDragTest passed");
    }
}
