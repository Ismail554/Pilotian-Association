package com.ismail.fulgazipilotassociation;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import com.airbnb.lottie.LottieAnimationView;


import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.ismail.fulgazipilotassociation.activity.LoginActivity;
import com.ismail.fulgazipilotassociation.activity.MainActivity;

public class SplashScreen extends AppCompatActivity {

    public static final String MyPreferences = "MyPrefs";
    private SharedPreferences sharedPreferences;
    ImageView imageView;
    TextView textView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash_screen);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        ImageView logo = findViewById(R.id.app_logo);
        TextView name = findViewById(R.id.assosiationTV);
        TextView title = findViewById(R.id.bioTV);

        Animation textAnim = AnimationUtils.loadAnimation(this, R.anim.text_animation);
        Animation logoAnim = AnimationUtils.loadAnimation(this, R.anim.logo_animation);
        logo.startAnimation(logoAnim);
        name.startAnimation(logoAnim);
        title.startAnimation(textAnim);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
        colorChangeStatusBar();



    }

    private void colorChangeStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(getResources().getColor(R.color.white));
        }
    }
    @Override
    protected void onResume() {
        super.onResume();

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {

                sharedPreferences = getSharedPreferences(MyPreferences, Context.MODE_PRIVATE);
                boolean login = sharedPreferences.getBoolean("login", false);
                boolean signIn = sharedPreferences.getBoolean("signIn", false);

                if(login) {
                    startActivity(new Intent(SplashScreen.this, MainActivity.class));
                    finish();
                } else {
                    startActivity(new Intent(SplashScreen.this, LoginActivity.class));
                    finish();
                }


            }
        }, 5000);

    }

}