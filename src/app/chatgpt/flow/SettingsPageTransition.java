package app.chatgpt.flow;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;

/** Keeps the outgoing page in place until its navigation transition completes. */
final class SettingsPageTransition extends FrameLayout {
    private static final int HIDE_DESCENDANTS = 4;
    private View current;
    private View outgoing;
    private ValueAnimator transition;

    SettingsPageTransition(Context context) {
        super(context);
    }

    void show(View next, int direction) {
        finish();
        View previous = current;
        current = next;
        if (previous == null || direction == 0 || getWidth() == 0 || !animationsEnabled()) {
            removeAllViews();
            addView(next, new LayoutParams(-1, -1));
            return;
        }

        outgoing = previous;
        previous.setImportantForAccessibility(HIDE_DESCENDANTS);
        float distance = getWidth() * direction;
        next.setTranslationX(distance * .26f);
        next.setAlpha(0f);
        addView(next, new LayoutParams(-1, -1));

        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        transition = animator;
        animator.setDuration(280);
        animator.setInterpolator(new DecelerateInterpolator(1.45f));
        animator.addUpdateListener(value -> {
            float fraction = (Float) value.getAnimatedValue();
            next.setTranslationX(distance * .26f * (1f - fraction));
            next.setAlpha(fraction);
            previous.setTranslationX(-distance * .13f * fraction);
            previous.setAlpha(1f - fraction);
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator unused) {
                if (transition == animator) finish();
            }
        });
        animator.start();
    }

    void finish() {
        if (transition != null) {
            ValueAnimator animation = transition;
            transition = null;
            animation.removeAllListeners();
            animation.cancel();
        }
        if (outgoing != null) {
            removeView(outgoing);
            outgoing = null;
        }
        if (current != null) {
            current.setAlpha(1f);
            current.setTranslationX(0f);
        }
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        return transition != null || super.onInterceptTouchEvent(event);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        return transition != null || super.onTouchEvent(event);
    }

    private static boolean animationsEnabled() {
        try {
            return Boolean.TRUE.equals(ValueAnimator.class.getMethod("areAnimatorsEnabled").invoke(null));
        } catch (ReflectiveOperationException ignored) {
            return true;
        }
    }
}
