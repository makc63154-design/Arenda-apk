package com.arenda.game;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.view.MotionEvent;

public class HorrorSurface extends GLSurfaceView {
    private final HorrorRenderer renderer;
    private float leftX, leftY, rightX, rightY;
    private int leftPointer = -1, rightPointer = -1;
    private float moveX, moveY;

    public HorrorSurface(Context context) {
        super(context);
        setEGLContextClientVersion(2);
        renderer = new HorrorRenderer();
        setRenderer(renderer);
        setRenderMode(RENDERMODE_CONTINUOUSLY);
    }

    public void toggleFlashlight() { renderer.flashlight = !renderer.flashlight; }
    public void interact() { renderer.interact(); }
    public String getEventMessage() { return renderer.getEventMessage(); }

    @Override public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        int index = e.getActionIndex();
        int id = e.getPointerId(index);
        float x = e.getX(index), y = e.getY(index);
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            if (x < getWidth() * 0.48f && leftPointer == -1) {
                leftPointer = id; leftX = x; leftY = y;
            } else if (rightPointer == -1) {
                rightPointer = id; rightX = x; rightY = y;
            }
            return true;
        }
        if (action == MotionEvent.ACTION_MOVE) {
            for (int i = 0; i < e.getPointerCount(); i++) {
                int pid = e.getPointerId(i);
                float px = e.getX(i), py = e.getY(i);
                if (pid == leftPointer) {
                    float dx = (px - leftX) / 95f, dy = (py - leftY) / 95f;
                    float len = (float)Math.sqrt(dx*dx + dy*dy);
                    if (len > 1) { dx /= len; dy /= len; }
                    moveX = dx; moveY = dy;
                    renderer.moveX = moveX; renderer.moveY = moveY;
                } else if (pid == rightPointer) {
                    float dx = px - rightX, dy = py - rightY;
                    renderer.yaw += dx * 0.22f;
                    renderer.pitch = Math.max(-35, Math.min(35, renderer.pitch - dy * 0.12f));
                    rightX = px; rightY = py;
                }
            }
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP || action == MotionEvent.ACTION_CANCEL) {
            if (id == leftPointer) { leftPointer = -1; moveX = moveY = 0; renderer.moveX = renderer.moveY = 0; }
            if (id == rightPointer) rightPointer = -1;
            return true;
        }
        return true;
    }
}