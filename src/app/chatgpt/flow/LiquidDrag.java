package app.chatgpt.flow;

/** Small bounded spring integrated in fixed-size steps; no Android dependency. */
final class LiquidDrag {
    float x,y,scale=1f,vx,vy,vs;
    private float tx,ty,ts=1f;
    private long last=-1;
    void press(long now){reset();last=now;ts=.94f;}
    void move(float dx,float dy,float density,long now){
        step(now);
        float limit=24f*density;
        float length=(float)Math.hypot(dx,dy);
        float factor=length>0?Math.min(.55f,limit/length):0f;
        tx=dx*factor;ty=dy*factor;
        ts=1.04f;
    }
    void release(long now){step(now);tx=ty=0;ts=1;}
    void step(long now){
        if(last<0){last=now;return;}
        float dt=Math.min(.08f,Math.max(0,(now-last)*.001f));last=now;
        while(dt>0){
            float t=Math.min(dt,.008f);
            vx+=(320f*(tx-x)-19f*vx)*t;
            vy+=(320f*(ty-y)-19f*vy)*t;
            vs+=(320f*(ts-scale)-19f*vs)*t;
            x+=vx*t;y+=vy*t;scale+=vs*t;dt-=t;
        }
        if(Math.abs(tx-x)<.03f && Math.abs(vx)<.05f){x=tx;vx=0;}
        if(Math.abs(ty-y)<.03f && Math.abs(vy)<.05f){y=ty;vy=0;}
        if(Math.abs(ts-scale)<.0005f && Math.abs(vs)<.001f){scale=ts;vs=0;}
    }
    boolean active(){return x!=0 || y!=0 || scale!=1 || vx!=0 || vy!=0 || vs!=0 || tx!=0 || ty!=0 || ts!=1;}
    void reset(){x=y=vx=vy=vs=tx=ty=0;scale=ts=1;last=-1;}
}
