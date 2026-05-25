package com.example.retrobooth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    MaterialButton btnCabina, btnGaleria, btnCreditos;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnCabina   = findViewById(R.id.btnCabina);
        btnGaleria  = findViewById(R.id.btnGaleria);
        btnCreditos = findViewById(R.id.btnCreditos);

        // Animaciones de entrada escalonadas
        View txtTitulo    = findViewById(R.id.txtTitulo);
        View txtSubtitulo = findViewById(R.id.txtSubtitulo);

        Animation down = AnimationUtils.loadAnimation(this, R.anim.fade_slide_down);
        txtTitulo.startAnimation(down);
        txtSubtitulo.startAnimation(down);

        Animation up1 = AnimationUtils.loadAnimation(this, R.anim.fade_slide_up);
        Animation up2 = AnimationUtils.loadAnimation(this, R.anim.fade_slide_up);
        Animation up3 = AnimationUtils.loadAnimation(this, R.anim.fade_slide_up);
        up1.setStartOffset(200);
        up2.setStartOffset(350);
        up3.setStartOffset(500);
        btnCabina.startAnimation(up1);
        btnGaleria.startAnimation(up2);
        btnCreditos.startAnimation(up3);

        btnCabina.setOnClickListener(v -> {
            animarBoton(v);
            v.postDelayed(() -> startActivity(
                    new Intent(this, PhotoBoothActivity.class)), 150);
        });

        btnGaleria.setOnClickListener(v -> {
            animarBoton(v);
            v.postDelayed(() -> startActivity(
                    new Intent(this, GalleryActivity.class)), 150);
        });

        btnCreditos.setOnClickListener(v -> {
            animarBoton(v);
            v.postDelayed(() -> startActivity(
                    new Intent(this, CreditsActivity.class)), 150);
        });
    }

    private void animarBoton(View v) {
        Animation press = AnimationUtils.loadAnimation(this, R.anim.button_press);
        v.startAnimation(press);
    }
}
