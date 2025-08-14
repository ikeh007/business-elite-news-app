package com.businesselitesafrica;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

public class SplashActivity extends Activity {

    private static final int SPLASH_DURATION = 4000; // Duration in milliseconds (4 seconds)

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Make the activity full-screen by hiding the status bar and navigation bar
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN); // Hides status bar
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN | // Hide status bar
                        View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | // Keep the system UI hidden
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION); // Hide navigation bar

        // Initialize ImageView and TextView
        ImageView logo = findViewById(R.id.logo);
        TextView developerText = findViewById(R.id.developedBy);

        // Load the animations
        Animation logoAnim = AnimationUtils.loadAnimation(this, R.anim.splash_animation);
        Animation devTextAnim = AnimationUtils.loadAnimation(this, R.anim.developed_by_animator);

        // Start animations
        logo.startAnimation(logoAnim);
        developerText.startAnimation(devTextAnim);

        // Handler to start MainActivity after SPLASH_DURATION
        new Handler().postDelayed(() -> {
            startActivity(new Intent(SplashActivity.this, MainActivity.class));
            finish();
        }, SPLASH_DURATION);
    }
}
