package com.arenda.game;

import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class HorrorRenderer implements GLSurfaceView.Renderer {
    volatile float moveX, moveY, yaw = 0, pitch = 0;
    volatile boolean flashlight = true;
    private int program, aPosition, uMvp, uColor;
    private FloatBuffer cube;
    private final float[] projection = new float[16], view = new float[16], model = new float[16], mvp = new float[16];
    private float px = 0, pz = 3.2f, ghostX = 1.8f, ghostZ = -2.8f;
    private long lastTime = System.nanoTime();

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
        float[] v = {
            -0.5f,-0.5f,-0.5f, 0.5f,-0.5f,-0.5f, 0.5f,0.5f,-0.5f, -0.5f,0.5f,-0.5f,
            -0.5f,-0.5f,0.5f, 0.5f,-0.5f,0.5f, 0.5f,0.5f,0.5f, -0.5f,0.5f,0.5f
        };
        // Triangle list for all six cube faces.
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
        long now = System.nanoTime();
        float dt = Math.min(0.05f, (now-lastTime)/1_000_000_000f); lastTime = now;
        float rad = (float)Math.toRadians(yaw);
        float speed = 2.1f * dt;
        px += (float)(Math.cos(rad)*moveX + Math.sin(rad)*(-moveY))*speed;
        pz += (float)(-Math.sin(rad)*moveX + Math.cos(rad)*moveY)*speed;
        px = Math.max(-3.2f, Math.min(3.2f, px));
        pz = Math.max(-4.2f, Math.min(4.2f, pz));
        float dx = px-ghostX, dz = pz-ghostZ;
        float d = (float)Math.sqrt(dx*dx+dz*dz);
        if (d > 0.85f) { ghostX += dx/d*0.42f*dt; ghostZ += dz/d*0.42f*dt; }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(program);
        float eyeY = 1.62f;
        float lookYaw = (float)Math.toRadians(yaw);
        float lookPitch = (float)Math.toRadians(pitch);
        float fx = (float)Math.sin(lookYaw)*(float)Math.cos(lookPitch);
        float fy = (float)Math.sin(lookPitch);
        float fz = (float)-Math.cos(lookYaw)*(float)Math.cos(lookPitch);
        Matrix.setLookAtM(view,0,px,eyeY,pz,px+fx,eyeY+fy,pz+fz,0,1,0);

        // Room shell
        draw(0,-0.12f,0,8,0.22f,10,0.19f,0.18f,0.16f);
        draw(0,3.05f,0,8,0.18f,10,0.12f,0.12f,0.13f);
        draw(-4,1.5f,0,0.18f,3,10,0.22f,0.20f,0.19f);
        draw(4,1.5f,0,0.18f,3,10,0.22f,0.20f,0.19f);
        draw(0,1.5f,-5,8,3,0.18f,0.24f,0.22f,0.20f);
        draw(-2.8f,1.5f,4.95f,2.4f,3,0.12f,0.22f,0.20f,0.19f);
        draw(2.8f,1.5f,4.95f,2.4f,3,0.12f,0.22f,0.20f,0.19f);
        // Door, bed and wardrobe
        draw(0,1.1f,-4.88f,1.35f,2.2f,0.08f,0.12f,0.10f,0.09f);
        draw(-2.4f,0.45f,-1.7f,2.2f,0.7f,2.4f,0.20f,0.17f,0.15f);
        draw(2.85f,1.2f,-1.5f,1.25f,2.4f,1.0f,0.16f,0.12f,0.10f);
        draw(0,0.08f,0,0.6f,0.08f,0.6f,0.34f,0.29f,0.22f);
        // The ghost: pale body and dark eye marks
        draw(ghostX,1.1f,ghostZ,0.62f,1.45f,0.42f,0.62f,0.67f,0.65f);
        draw(ghostX,1.95f,ghostZ,0.62f,0.62f,0.62f,0.72f,0.75f,0.72f);
        draw(ghostX-0.15f,2.02f,ghostZ-0.29f,0.07f,0.10f,0.035f,0.05f,0.04f,0.04f);
        draw(ghostX+0.15f,2.02f,ghostZ-0.29f,0.07f,0.10f,0.035f,0.05f,0.04f,0.04f);
    }

    private void draw(float x,float y,float z,float sx,float sy,float sz,float r,float g,float b) {
        Matrix.setIdentityM(model,0);
        Matrix.translateM(model,0,x,y,z);
        Matrix.scaleM(model,0,sx,sy,sz);
        Matrix.multiplyMM(mvp,0,view,0,model,0);
        float[] out = new float[16];
        Matrix.multiplyMM(out,0,projection,0,mvp,0);
        GLES20.glUniformMatrix4fv(uMvp,1,false,out,0);
        float dim = flashlight ? 1f : 0.55f;
        GLES20.glUniform4f(uColor,r*dim,g*dim,b*dim,1f);
        cube.position(0);
        GLES20.glEnableVertexAttribArray(aPosition);
        GLES20.glVertexAttribPointer(aPosition,3,GLES20.GL_FLOAT,false,0,cube);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,36);
        GLES20.glDisableVertexAttribArray(aPosition);
    }
}
