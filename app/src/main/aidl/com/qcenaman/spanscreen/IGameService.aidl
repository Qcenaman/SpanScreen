package com.qcenaman.spanscreen;

import android.view.Surface;

interface IGameService {
    void destroy() = 16777114;

    // Returns "" on success, otherwise an error message.
    String start(int vdWidth, int vdHeight, int dpi, int fps, String component,
                 in Surface local, in float[] localRect,
                 in String[] hosts, in int[] tileSizes, in String[] mimes, in float[] rects, in float[] colors) = 1;

    oneway void touch(int kind, int key, float u, float v) = 2;

    void stop() = 3;
    // Swaps this device's own piece onto a new surface; false when no game is running.
    boolean setLocal(in Surface local) = 4;
    // For a few seconds: if the game opens a screen over SpanScreen, brings SpanScreen's task back.
    oneway void keepInFront(int taskId) = 5;
}
