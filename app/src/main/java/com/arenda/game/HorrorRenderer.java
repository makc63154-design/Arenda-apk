package com.arenda.game;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class HorrorRenderer implements GLSurfaceView.Renderer {
    volatile float moveX, moveY, yaw = 0, pitch = 0;
    volatile boolean flashlight = true;
    volatile String eventMessage = "Осмотритесь. В квартире тихо...";
    private int program, aPosition, uMvp, uColor;
    private FloatBuffer cube;
    private final float[] projection = new float[16], view = new float[16], model = new float[16], mvp = new float[16];
    private float px = 0, pz = 3.2f;
    private long lastTime = System.nanoTime(), nextEventAt = System.currentTimeMillis() + 9000;
    private final Random random = new Random();
    private int activeEvent = 0;
    private boolean tvOn = true, lightsOn = true, doorOpen = false;
    private long eventEndsAt = 0;
    private float staticFlicker = 0f;
    private long nextFootstepAt = 0;
    private boolean monsterActive = false;
    private float monsterX = 0f, monsterZ = 4.25f;
    private long scareUntil = 0;

    private static final String VERT =
        "uniform mat4 uMVP; attribute vec3 aPosition; void main(){ gl_Position=uMVP*vec4(aPosition,1.0); }";
    private static final String FRAG =
        "precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor=uColor; }";

    @Override public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES20.glClearColor(0.018f, 0.02f, 0.025f, 1f);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        int vs = shader(GLES20.GL_VERTEX_SHADER, VERT), fs = shader(GLES20.GL_FRAGMENT_SHADER, FRAG);
        program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, vs); GLES20.glAttachShader(program, fs); GLES20.glLinkProgram(program);
        aPosition = GLES20.glGetAttribLocation(program, "aPosition");
        uMvp = GLES20.glGetUniformLocation(program, "uMVP");
        uColor = GLES20.glGetUniformLocation(program, "uColor");
        float[] t = {
            -0.5f,-0.5f,0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,0.5f,0.5f,
            0.5f,-0.5f,-0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,-0.5f,-0.5f, -0.5f,0.5f,-0.5f, 0.5f,0.5f,-0.5f,
            -0.5f,-0.5f,-0.5f, -0.5f,-0.5f,0.5f, -0.5f,0.5f,0.5f, -0.5f,-0.5f,-0.5f, -0.5f,0.5f,0.5f, -0.5f,0.5f,-0.5f,
            0.5f,-0.5f,0.5f, 0.5f,-0.5f,-0.5f, 0.5f,0.5f,-0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,-0.5f, 0.5f,0.5f,0.5f,
            -0.5f,0.5f,0.5f, 0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,-0.5f,
            -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,0.5f, -0.5f,-0.5f,0.5f
        };
        cube = ByteBuffer.allocateDirect(t.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        cube.put(t).position(0);
    }

    private int shader(int type, String src) {
        int s = GLES20.glCreateShader(type); GLES20.glShaderSource(s, src); GLES20.glCompileShader(s); return s;
    }

    @Override public void onSurfaceChanged(GL10 gl, int w, int h) {
        GLES20.glViewport(0,0,w,h);
        Matrix.perspectiveM(projection,0,68f,(float)w/(float)h,0.1f,60f);
    }

    @Override public void onDrawFrame(GL10 gl) {
        long nowNanos = System.nanoTime();
        float dt = Math.min(0.05f, (nowNanos-lastTime)/1_000_000_000f); lastTime = nowNanos;
        updateMovement(dt);
        updateEvents();

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(program);
        float eyeY = 1.62f;
        float lookYaw = (float)Math.toRadians(yaw);
        float lookPitch = (float)Math.toRadians(pitch);
        float fx = (float)Math.sin(lookYaw)*(float)Math.cos(lookPitch);
        float fy = (float)Math.sin(lookPitch);
        float fz = (float)-Math.cos(lookYaw)*(float)Math.cos(lookPitch);
        Matrix.setLookAtM(view,0,px,eyeY,pz,px+fx,eyeY+fy,pz+fz,0,1,0);

        float roomDim = lightsOn ? 1f : 0.35f;
        draw(0,-0.12f,0,8,0.22f,10,0.19f*roomDim,0.18f*roomDim,0.16f*roomDim);
        draw(0,3.05f,0,8,0.18f,10,0.12f*roomDim,0.12f*roomDim,0.13f*roomDim);
        draw(-4,1.5f,0,0.18f,3,10,0.22f*roomDim,0.20f*roomDim,0.19f*roomDim);
        draw(4,1.5f,0,0.18f,3,10,0.22f*roomDim,0.20f*roomDim,0.19f*roomDim);
        draw(0,1.5f,-5,8,3,0.18f,0.24f*roomDim,0.22f*roomDim,0.20f*roomDim);
        draw(-2.8f,1.5f,4.95f,2.4f,3,0.12f,0.22f*roomDim,0.20f*roomDim,0.19f*roomDim);
        draw(2.8f,1.5f,4.95f,2.4f,3,0.12f,0.22f*roomDim,0.20f*roomDim,0.19f*roomDim);

        // Door, bed, wardrobe and nightstand; no ghost character.
        draw(0,1.1f,4.88f,1.35f,2.2f,0.08f,0.12f,0.10f,0.09f);
        draw(-2.4f,0.45f,-1.7f,2.2f,0.7f,2.4f,0.20f,0.17f,0.15f);
        draw(2.85f,1.2f,-1.5f,1.25f,2.4f,1.0f,0.16f,0.12f,0.10f);
        draw(2.5f,0.4f,-3.0f,0.7f,0.8f,0.65f,0.18f,0.11f,0.07f);
        // Window and TV.
        draw(0,1.9f,-4.88f,1.65f,1.15f,0.05f,0.12f,0.18f,0.22f);
        draw(-3.55f,1.0f,1.0f,0.12f,1.1f,1.55f,0.12f,0.10f,0.08f);
        draw(-3.43f,1.05f,1.0f,0.06f,0.72f,1.1f,tvOn?0.48f:0.025f,tvOn?0.48f:0.025f,tvOn?0.50f:0.025f);
        // Fuse box on the right wall.
        draw(3.82f,1.45f,2.1f,0.12f,0.75f,0.55f,0.28f,0.25f,0.20f);
        if (activeEvent == 2 && tvOn) {
            staticFlicker = random.nextFloat()*0.55f + 0.35f;
            draw(-3.39f,1.05f,1.0f,0.035f,0.64f,0.98f,staticFlicker,staticFlicker,staticFlicker);
        }
        if (doorOpen) draw(0.72f,1.1f,4.65f,1.35f,2.2f,0.08f,0.10f,0.08f,0.07f);
        if (monsterActive) drawMonster();
    }

    private void updateMovement(float dt) {
        float rad = (float)Math.toRadians(yaw);
        float forwardX = (float)Math.sin(rad), forwardZ = (float)-Math.cos(rad);
        float rightX = (float)Math.cos(rad), rightZ = (float)Math.sin(rad);
        float dx = (rightX*moveX + forwardX*(-moveY))*2.1f*dt;
        float dz = (rightZ*moveX + forwardZ*(-moveY))*2.1f*dt;
        float nx = px + dx;
        if (!blocked(nx, pz)) px = nx;
        float nz = pz + dz;
        if (!blocked(px, nz)) pz = nz;
        px = Math.max(-3.55f, Math.min(3.55f, px));
        pz = Math.max(-4.48f, Math.min(4.48f, pz));
    }

    private boolean blocked(float x, float z) {
        if (x < -3.55f || x > 3.55f || z < -4.48f || z > 4.48f) return true;
        return inside(x,z,-3.62f,-1.18f,-2.95f,-0.45f) ||
               inside(x,z,2.18f,3.52f,-2.12f,-0.88f) ||
               inside(x,z,2.05f,2.95f,-3.42f,-2.58f) ||
               inside(x,z,-3.82f,-3.05f,0.35f,1.65f) ||
               inside(x,z,3.58f,3.98f,1.72f,2.48f);
    }

    private boolean inside(float x,float z,float minX,float maxX,float minZ,float maxZ) {
        return x > minX-0.28f && x < maxX+0.28f && z > minZ-0.28f && z < maxZ+0.28f;
    }

    private void updateEvents() {
        long now = System.currentTimeMillis();
        if (activeEvent == 1) {
            float tx=-px, tz=-4.8f-pz, len=(float)Math.sqrt(tx*tx+tz*tz);
            float fx=(float)Math.sin(Math.toRadians(yaw)), fz=(float)-Math.cos(Math.toRadians(yaw));
            float facing=len>0?(fx*tx+fz*tz)/len:1f;
            if (facing < 0.05f) finishEvent("Вы отвернулись от окна. Опасность миновала.");
            else if (now >= eventEndsAt) startScare("Вы не отвернулись от окна!");
        } else if (activeEvent == 3 && now >= eventEndsAt) {
            startScare("Вы не включили щиток вовремя!");
        } else if (activeEvent == 4 && now >= eventEndsAt) {
            activeEvent=6; monsterActive=true; monsterX=0f; monsterZ=4.25f;
            eventMessage="ДВЕРЬ РАСПАХНУЛАСЬ! НЕЧТО ИДЁТ К ВАМ!";
            SoundManager.playMonsterSteps();
        } else if (activeEvent == 6) {
            float dx=px-monsterX, dz=pz-monsterZ, distance=(float)Math.sqrt(dx*dx+dz*dz);
            if (distance > 0.95f) {
                float step=1.35f*0.016f;
                monsterX += dx/Math.max(distance,0.001f)*step;
                monsterZ += dz/Math.max(distance,0.001f)*step;
            } else startScare("ОНО ДОБРАЛОСЬ ДО ВАС!");
        } else if (activeEvent == 5 && now >= scareUntil) {
            monsterActive=false; finishEvent("Вы пришли в себя...");
        } else if (activeEvent == 2 && now >= eventEndsAt) finishEvent("Помехи прекратились.");

        if (activeEvent == 0 && now >= nextEventAt) {
            activeEvent=1+random.nextInt(4);
            eventEndsAt=now+(activeEvent==2?18000:7000);
            if(activeEvent==1){eventMessage="СТУК В ОКНО! ОТВЕРНИТЕСЬ ЗА 7 СЕКУНД!";SoundManager.playKnock();}
            if(activeEvent==2){eventMessage="БЕЛЫЙ ШУМ! Выключите телевизор кнопкой ДЕЙСТВИЕ.";SoundManager.playStatic();}
            if(activeEvent==3){lightsOn=false;eventMessage="СВЕТ ПОГАС! ВКЛЮЧИТЕ ЩИТОК ЗА 7 СЕКУНД!";}
            if(activeEvent==4){doorOpen=true;eventMessage="ДВЕРЬ ОТКРЫЛАСЬ! ЗАКРОЙТЕ ЕЁ ЗА 7 СЕКУНД!";SoundManager.playDoorOpen();}
        }
    }

    private void startScare(String message) {
        activeEvent=5; scareUntil=System.currentTimeMillis()+1700;
        monsterActive=true; eventMessage=message+" БЕГИТЕ!";
        SoundManager.playScare();
    }

    private void drawMonster() {
        float mx, mz;
        if(activeEvent==5){float a=(float)Math.toRadians(yaw);mx=px+(float)Math.sin(a)*0.95f;mz=pz-(float)Math.cos(a)*0.95f;}
        else {mx=monsterX;mz=monsterZ;}
        draw(mx,1.0f,mz,0.62f,1.65f,0.34f,0.025f,0.018f,0.022f);
        draw(mx,2.02f,mz,0.52f,0.55f,0.48f,0.012f,0.008f,0.012f);
        draw(mx-0.42f,1.12f,mz,0.20f,1.10f,0.22f,0.018f,0.012f,0.016f);
        draw(mx+0.42f,1.12f,mz,0.20f,1.10f,0.22f,0.018f,0.012f,0.016f);
        draw(mx-0.18f,0.20f,mz,0.20f,0.55f,0.22f,0.012f,0.010f,0.012f);
        draw(mx+0.18f,0.20f,mz,0.20f,0.55f,0.22f,0.012f,0.010f,0.012f);
        if(activeEvent==5){float a=(float)Math.toRadians(yaw);float ex=mx-(float)Math.cos(a)*0.27f;float ez=mz-(float)Math.sin(a)*0.27f;
            draw(ex-0.12f,2.08f,ez,0.10f,0.07f,0.035f,0.95f,0.92f,0.82f);
            draw(ex+0.12f,2.08f,ez,0.10f,0.07f,0.035f,0.95f,0.92f,0.82f);}
    }

    public void interact() {
        if (activeEvent == 2 && near(-3.45f,1.0f,1.0f,1.25f)) {
            tvOn = false; SoundManager.playSwitch(); finishEvent("Телевизор выключен.");
        } else if (activeEvent == 3 && near(3.82f,1.45f,2.1f,1.15f)) {
            lightsOn = true; SoundManager.playSwitch(); finishEvent("Электричество восстановлено.");
        } else if (activeEvent == 4 && near(0f,1.1f,4.7f,1.35f)) {
            doorOpen = false; SoundManager.playDoorClose(); finishEvent("Дверь закрыта.");
        } else if (activeEvent != 0) {
            eventMessage = "Подойдите ближе к нужному объекту.";
        }
    }

    private boolean near(float x,float y,float z,float distance) {
        float dx=px-x, dz=pz-z;
        return dx*dx+dz*dz < distance*distance;
    }

    private void finishEvent(String message) {
        activeEvent = 0;
        eventMessage = message;
        nextEventAt = System.currentTimeMillis() + 5000 + random.nextInt(7000);
    }

    public String getEventMessage() { return eventMessage; }

    private void draw(float x,float y,float z,float sx,float sy,float sz,float r,float g,float b) {
        Matrix.setIdentityM(model,0);
        Matrix.translateM(model,0,x,y,z);
        Matrix.scaleM(model,0,sx,sy,sz);
        Matrix.multiplyMM(mvp,0,view,0,model,0);
        float[] out = new float[16];
        Matrix.multiplyMM(out,0,projection,0,mvp,0);
        GLES20.glUniformMatrix4fv(uMvp,1,false,out,0);
        float dim = flashlight ? 1f : 0.55f;
        if (!lightsOn) dim *= 0.45f;
        GLES20.glUniform4f(uColor,r*dim,g*dim,b*dim,1f);
        cube.position(0);
        GLES20.glEnableVertexAttribArray(aPosition);
        GLES20.glVertexAttribPointer(aPosition,3,GLES20.GL_FLOAT,false,0,cube);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36);
        GLES20.glDisableVertexAttribArray(aPosition);
    }
}