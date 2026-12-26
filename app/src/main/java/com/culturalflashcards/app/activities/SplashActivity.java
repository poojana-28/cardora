package com.culturalflashcards.app.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.culturalflashcards.app.R;
import com.culturalflashcards.app.databinding.ActivitySplashBinding;

/**
 * Animated launch splash screen showcasing the cultural globe emblem,
 * app name, and tagline before transitioning smoothly into MainActivity.
 */
@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private static final long SPLASH_DURATION_MS = 1900L;

    private ActivitySplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean navigated;

    private final Runnable navigateRunnable = this::openMainActivity;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        configureSystemBars();

        ViewCompat.setOnApplyWindowInsetsListener(binding.splashRoot, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        runEntryAnimations();
        handler.postDelayed(navigateRunnable, SPLASH_DURATION_MS);
    }

    private void configureSystemBars() {
        WindowInsetsControllerCompat controller =
                new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        controller.setAppearanceLightStatusBars(false);
        controller.setAppearanceLightNavigationBars(false);
    }

    private void runEntryAnimations() {
        float slideDistance = 24f * getResources().getDisplayMetrics().density;

        binding.containerLogo.setScaleX(0.72f);
        binding.containerLogo.setScaleY(0.72f);
        binding.containerLogo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(680L)
                .setInterpolator(new OvershootInterpolator(1.1f))
                .start();

        binding.tvSplashTitle.setTranslationY(slideDistance);
        binding.tvSplashTitle.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(200L)
                .setDuration(520L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        binding.tvSplashTagline.setTranslationY(slideDistance * 0.75f);
        binding.tvSplashTagline.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(360L)
                .setDuration(500L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        binding.layoutFooter.animate()
                .alpha(1f)
                .setStartDelay(480L)
                .setDuration(420L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private void openMainActivity() {
        if (navigated || isFinishing() || isDestroyed()) {
            return;
        }
        navigated = true;

        Intent intent = new Intent(SplashActivity.this, MainActivity.class);
        startActivity(intent);
        applyCrossfadeTransition();
        finish();
    }

    @SuppressWarnings("deprecation")
    private void applyCrossfadeTransition() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN,
                    R.anim.splash_fade_in, R.anim.splash_fade_out);
        } else {
            overridePendingTransition(R.anim.splash_fade_in, R.anim.splash_fade_out);
        }
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navigateRunnable);
        super.onDestroy();
    }
}
