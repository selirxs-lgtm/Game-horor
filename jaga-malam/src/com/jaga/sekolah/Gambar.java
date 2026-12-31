package com.jaga.sekolah;

import android.opengl.*;
import java.nio.*;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class Gambar implements GLSurfaceView.Renderer {
    private final Game game;
    private final Scene diam=new Scene(), gerak=new Scene();
    private FloatBuffer bDiam, bGerak=buat(1<<17);
    private int prog, nDiam, versi=-1; private float aspek=1.7f;
    private final float[] proj=new float[16], view=new float[16], mvp=new float[16];
    Gambar(Game g){ game=g; }
    private static FloatBuffer buat(int n){ return ByteBuffer.allocateDirect(n*4).order(ByteOrder.nativeOrder()).asFloatBuffer(); }
    private static int shader(int t,String s){
        int h=GLES20.glCreateShader(t); GLES20.glShaderSource(h,s); GLES20.glCompileShader(h);
        int[] ok=new int[1]; GLES20.glGetShaderiv(h,GLES20.GL_COMPILE_STATUS,ok,0);
        if(ok[0]==0) throw new RuntimeException(GLES20.glGetShaderInfoLog(h));
        return h;
    }
    @Override public void onSurfaceCreated(GL10 g,EGLConfig c){
        String vs="uniform mat4 uM; attribute vec3 aP; attribute vec3 aN; attribute vec4 aC; varying vec3 vP; varying vec3 vN; varying vec4 vC;"
            +"void main(){ vP=aP; vN=aN; vC=aC; gl_Position=uM*vec4(aP,1.0); }";
        String fs="#ifdef GL_FRAGMENT_PRECISION_HIGH\nprecision highp float;\n#else\nprecision mediump float;\n#endif\n"
            +"varying vec3 vP; varying vec3 vN; varying vec4 vC; uniform vec3 uL; uniform vec3 uD; uniform vec3 uE; uniform float uA; uniform vec3 uT;"
            +"void main(){ vec3 to=vP-uL; float d=length(to); vec3 dir=to/max(d,0.001);"
            +" float spot=smoothstep(0.72,0.95,dot(dir,uD))*clamp(1.0-d/11.0,0.0,1.0);"
            +" float dekat=clamp(1.0-d/4.0,0.0,1.0)*0.25;"
            +" float sisi=0.75+0.25*abs(dot(vN,vec3(0.4,0.8,0.45)));"
            +" vec3 col=vC.rgb*(uA*sisi+spot*0.8+dekat)*uT + vC.rgb*vC.a;"
            +" float f=clamp((distance(vP,uE)-7.0)/14.0,0.0,0.9);"
            +" gl_FragColor=vec4(mix(col,vec3(0.02,0.02,0.04),f),1.0); }";
        prog=GLES20.glCreateProgram();
        GLES20.glAttachShader(prog,shader(GLES20.GL_VERTEX_SHADER,vs));
        GLES20.glAttachShader(prog,shader(GLES20.GL_FRAGMENT_SHADER,fs));
        GLES20.glLinkProgram(prog);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        GLES20.glClearColor(.02f,.02f,.04f,1);
    }
    @Override public void onSurfaceChanged(GL10 g,int w,int h){ GLES20.glViewport(0,0,w,h); aspek=w/(float)Math.max(1,h); }
    private void gambar(FloatBuffer b,int n){
        String[] nama={"aP","aN","aC"}; int[] ukuran={3,3,4}; int off=0;
        for(int i=0;i<3;i++){
            int a=GLES20.glGetAttribLocation(prog,nama[i]);
            b.position(off); GLES20.glEnableVertexAttribArray(a);
            GLES20.glVertexAttribPointer(a,ukuran[i],GLES20.GL_FLOAT,false,40,b);
            off+=ukuran[i];
        }
        b.position(0);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,n/10);
    }
    @Override public void onDrawFrame(GL10 g){
        float[] k; float lx,lz,dx,dz,amb; float[] tint={1,1,1};
        synchronized(game){
            if(versi!=game.versi){
                versi=game.versi; diam.sekolah(game);
                nDiam=diam.n; bDiam=buat(nDiam); bDiam.put(diam.v,0,nDiam).position(0);
            }
            gerak.gerak(game);
            if(bGerak.capacity()<gerak.n) bGerak=buat(gerak.n);
            bGerak.clear(); bGerak.put(gerak.v,0,gerak.n).position(0);
            k=game.kamera();
            dx=(float)Math.sin(game.yaw); dz=(float)Math.cos(game.yaw);
            lx=game.px+dx*.3f; lz=game.pz+dz*.3f;
            amb=.62f-game.malam*.04f;
            if(game.state==Game.KAGET){ amb=((int)(game.kaget*14)%2==0)?.3f:.08f; tint=new float[]{1.3f,.6f,.6f}; if(game.kaget>1.1f){ dx=-dx; dz=-dz; lx=game.px+dx*-.2f; lz=game.pz+dz*-.2f; amb=.5f; } }
        }
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(prog);
        Matrix.perspectiveM(proj,0,62,aspek,.08f,60);
        Matrix.setLookAtM(view,0,k[0],k[1],k[2],k[3],k[4],k[5],0,1,0);
        Matrix.multiplyMM(mvp,0,proj,0,view,0);
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(prog,"uM"),1,false,mvp,0);
        float len=(float)Math.sqrt(1+.04f);
        GLES20.glUniform3f(GLES20.glGetUniformLocation(prog,"uL"),lx,1.5f,lz);
        GLES20.glUniform3f(GLES20.glGetUniformLocation(prog,"uD"),dx/len,-.2f/len,dz/len);
        GLES20.glUniform3f(GLES20.glGetUniformLocation(prog,"uE"),k[0],k[1],k[2]);
        GLES20.glUniform1f(GLES20.glGetUniformLocation(prog,"uA"),amb);
        GLES20.glUniform3f(GLES20.glGetUniformLocation(prog,"uT"),tint[0],tint[1],tint[2]);
        if(nDiam>0) gambar(bDiam,nDiam);
        gambar(bGerak,gerak.n);
    }
}
