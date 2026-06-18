package com.sampmobile.game.launcher.util;

import android.content.Context;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.viewpager.widget.ViewPager;

public final class ViewPagerWithoutSwipe extends ViewPager {

    public ViewPagerWithoutSwipe(Context context) {
        super(context);
    }

    public ViewPagerWithoutSwipe(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        // Impede que o gesto de swipe seja interpretado
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        // Impede que o swipe seja executado
        return false;
    }
}
