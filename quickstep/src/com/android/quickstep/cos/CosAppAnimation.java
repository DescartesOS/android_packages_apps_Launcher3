/*
 * SPDX-FileCopyrightText: 2026 The DescartesOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.quickstep.cos;

import android.content.Context;
import android.view.animation.Interpolator;

import com.android.launcher3.LauncherPrefs;

public final class CosAppAnimation {

    public static final long LAUNCH_DURATION = 490;
    public static final long ICON_FADE_DURATION = 50;

    public static final Interpolator OPEN = spring(340f, 1.07f, LAUNCH_DURATION);
    public static final Interpolator OPEN_WIDTH = spring(340f, 1.07f, LAUNCH_DURATION);
    public static final Interpolator OPEN_HEIGHT = spring(300f, 1.12f, LAUNCH_DURATION);
    public static final Interpolator OPEN_X = spring(340f, 1.1f, LAUNCH_DURATION);
    public static final Interpolator OPEN_Y = spring(265f, 1f, LAUNCH_DURATION);

    public static final float CLOSE_SCALE_STIFFNESS = 400f;
    public static final float CLOSE_SCALE_DAMPING = 0.82f;
    public static final float CLOSE_MAX_SCALE_PROGRESS = 1.2f;
    public static final float CLOSE_X_STIFFNESS = 340f;
    public static final float CLOSE_X_DAMPING = 1f;
    public static final float CLOSE_Y_STIFFNESS = 260f;
    public static final float CLOSE_Y_DAMPING = 0.9f;

    private CosAppAnimation() { }

    public static boolean isEnabled(Context context) {
        return LauncherPrefs.COS_APP_ANIMATIONS.get(context);
    }

    public static Interpolator spring(float stiffness, float dampingRatio, long durationMs) {
        final double omega = Math.sqrt(stiffness);
        final double seconds = durationMs / 1000.0;
        final double end = position(omega, dampingRatio, seconds);
        return input -> {
            if (input <= 0f) return 0f;
            if (input >= 1f) return 1f;
            return (float) (position(omega, dampingRatio, input * seconds) / end);
        };
    }

    private static double position(double omega, double zeta, double t) {
        if (zeta < 1.0) {
            double wd = omega * Math.sqrt(1.0 - zeta * zeta);
            return 1.0 - Math.exp(-zeta * omega * t)
                    * (Math.cos(wd * t) + zeta * omega / wd * Math.sin(wd * t));
        }
        if (zeta == 1.0) {
            return 1.0 - Math.exp(-omega * t) * (1.0 + omega * t);
        }
        double s = omega * Math.sqrt(zeta * zeta - 1.0);
        double r1 = -zeta * omega + s;
        double r2 = -zeta * omega - s;
        return 1.0 - (r2 * Math.exp(r1 * t) - r1 * Math.exp(r2 * t)) / (r2 - r1);
    }
}
