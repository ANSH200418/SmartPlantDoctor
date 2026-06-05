package com.amansonkar.smartplantdoctor

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AnticipateOvershootInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val ivLogo = findViewById<ImageView>(R.id.ivSplashLogo)
        val tvAppName = findViewById<TextView>(R.id.tvSplashAppName)
        val tvWelcomeMsg = findViewById<TextView>(R.id.tvWelcomeMsg)
        val tvFooterWelcome = findViewById<TextView>(R.id.tvFooterWelcome)
        val viewLine = findViewById<View>(R.id.viewLine)

        // 1. Logo Animation: Pop up with Overshoot
        ivLogo.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(1200)
            .setInterpolator(OvershootInterpolator(1.5f))
            .withEndAction {
                // Start floating effect after entrance
                startFloatingAnimation(ivLogo)
            }
            .start()

        // 2. App Name: Slide up + Fade in
        tvAppName.translationY = 50f
        tvAppName.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(1000)
            .setStartDelay(600)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // 3. Welcome Message: Slide up + Fade in
        tvWelcomeMsg.translationY = 30f
        tvWelcomeMsg.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(1000)
            .setStartDelay(1000)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // 4. Footer Welcome: Tracking entrance
        tvFooterWelcome.animate()
            .alpha(1f)
            .setDuration(1500)
            .setStartDelay(1500)
            .start()

        viewLine.scaleX = 0f
        viewLine.animate()
            .alpha(1f)
            .scaleX(1f)
            .setDuration(1000)
            .setStartDelay(1800)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // Transition to MainActivity after 3.5 seconds
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, android.R.anim.fade_in, android.R.anim.fade_out)
        }, 3500)
    }

    private fun startFloatingAnimation(view: View) {
        view.animate()
            .translationY(-20f)
            .setDuration(1500)
            .setInterpolator(AccelerateDecelerateInterpolator())
            .withEndAction {
                view.animate()
                    .translationY(20f)
                    .setDuration(1500)
                    .setInterpolator(AccelerateDecelerateInterpolator())
                    .withEndAction { startFloatingAnimation(view) }
                    .start()
            }
            .start()
    }
}
