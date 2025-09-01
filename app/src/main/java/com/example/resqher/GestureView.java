package com.example.resqher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class GestureView extends View {

    private Path gesturePath;
    private Paint paint;
    private OnGestureListener gestureListener;
    private float startX, startY;

    public interface OnGestureListener {
        void onGestureDetected(String gesture);
    }

    public GestureView(Context context, AttributeSet attrs) {
        super(context, attrs);
        gesturePath = new Path();
        paint = new Paint();
        paint.setColor(0xFFFFFFFF);  // White color for drawing the gesture
        paint.setStrokeWidth(5);
        paint.setStyle(Paint.Style.STROKE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawPath(gesturePath, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                gesturePath.moveTo(x, y);
                startX = x;
                startY = y;
                break;
            case MotionEvent.ACTION_MOVE:
                gesturePath.lineTo(x, y);
                break;
            case MotionEvent.ACTION_UP:
                detectGesture(gesturePath, startX, startY, x, y);
                gesturePath.reset();
                break;
        }
        invalidate();
        return true;
    }

    private void detectGesture(Path path, float startX, float startY, float endX, float endY) {
        // For circle detection: check if the start and end points are close (i.e., a closed shape)
        if (isCircle(startX, startY, endX, endY)) {
            if (gestureListener != null) {
                gestureListener.onGestureDetected("circle");
            }
        }
        // For triangle detection: check if there are 3 sharp angles
        else if (isTriangle(path)) {
            if (gestureListener != null) {
                gestureListener.onGestureDetected("triangle");
            }
        }
    }

    private boolean isCircle(float startX, float startY, float endX, float endY) {
        // Detect if the gesture is a closed shape (e.g., circle)
        return Math.abs(startX - endX) < 50 && Math.abs(startY - endY) < 50;
    }

    private boolean isTriangle(Path path) {
        // For triangle detection, you would need to analyze the number of points and their angles
        // Simplified approach: you can check if the path consists of 3 sharp points
        return path.isEmpty(); // Example placeholder; implement your own logic
    }

    public void setOnGestureListener(OnGestureListener listener) {
        this.gestureListener = listener;
    }
}
