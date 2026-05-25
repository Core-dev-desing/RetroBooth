package com.example.retrobooth;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.provider.MediaStore;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class PhotoBoothActivity extends AppCompatActivity {

    TextView      txtContador, txtEstado;
    ImageView     imgPreview;
    View          imgFlash;
    MaterialButton btnIniciar;

    ArrayList<Bitmap> fotos = new ArrayList<>();
    int contadorFotos = 0;

    Uri photoUri;
    static final int REQUEST_IMAGE_CAPTURE = 1;
    static final int REQUEST_PERMISSION    = 2;

    // ── Ciclo de vida ────────────────────────────────────────────────────────
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photo_booth);

        txtContador = findViewById(R.id.txtContador);
        txtEstado   = findViewById(R.id.txtEstado);
        imgPreview  = findViewById(R.id.imgPreview);
        imgFlash    = findViewById(R.id.imgFlash);
        btnIniciar  = findViewById(R.id.btnIniciar);

        verificarPermisos();

        Animation entrada = AnimationUtils.loadAnimation(this, R.anim.fade_slide_down);
        txtContador.startAnimation(entrada);

        btnIniciar.setOnClickListener(v -> {
            if (contadorFotos == 0) fotos.clear();
            Animation press = AnimationUtils.loadAnimation(this, R.anim.button_press);
            v.startAnimation(press);
            v.postDelayed(this::iniciarSecuencia, 150);
        });
    }

    // ── Permisos ─────────────────────────────────────────────────────────────
    private void verificarPermisos() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, REQUEST_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSION
                && (grantResults.length == 0
                    || grantResults[0] != PackageManager.PERMISSION_GRANTED)) {
            Toast.makeText(this, "Se necesita permiso de cámara", Toast.LENGTH_LONG).show();
            finish();
        }
    }

    // ── Flujo principal ───────────────────────────────────────────────────────
    private void iniciarSecuencia() {
        btnIniciar.setEnabled(false);
        txtEstado.setText("Foto " + (contadorFotos + 1) + " de 4");

        new CountDownTimer(4000, 1000) {
            @Override
            public void onTick(long ms) {
                long seg = ms / 1000;
                if (seg > 0) {
                    txtContador.setText(String.valueOf(seg));
                    Animation pulse = AnimationUtils.loadAnimation(
                            PhotoBoothActivity.this, R.anim.countdown_pulse);
                    txtContador.startAnimation(pulse);
                }
            }

            @Override
            public void onFinish() {
                txtContador.setText("¡FOTO!");
                dispararFlash();
                txtContador.postDelayed(PhotoBoothActivity.this::abrirCamara, 350);
            }
        }.start();
    }

    private void dispararFlash() {
        imgFlash.setVisibility(View.VISIBLE);
        imgFlash.setAlpha(1f);
        imgFlash.animate()
                .alpha(0f)
                .setDuration(600)
                .withEndAction(() -> imgFlash.setVisibility(View.GONE))
                .start();
    }

    private void abrirCamara() {
        try {
            File dir = new File(getCacheDir(), "retrobooth_tmp");
            if (!dir.exists()) dir.mkdirs();
            File tmpFile = File.createTempFile("foto_" + contadorFotos, ".jpg", dir);

            photoUri = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    tmpFile);

            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(intent, REQUEST_IMAGE_CAPTURE);
            } else {
                Toast.makeText(this, "No se encontró app de cámara", Toast.LENGTH_SHORT).show();
                btnIniciar.setEnabled(true);
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al crear archivo temporal", Toast.LENGTH_SHORT).show();
            btnIniciar.setEnabled(true);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {

            Bitmap bitmap = decodificarUriEscalado(photoUri, 1080, 1440);
            if (bitmap == null) {
                Toast.makeText(this, "Error al leer imagen", Toast.LENGTH_SHORT).show();
                btnIniciar.setEnabled(true);
                return;
            }

            Bitmap fotoFiltrada = aplicarFiltroRetro(bitmap);
            fotos.add(fotoFiltrada);

            imgPreview.setAlpha(0f);
            imgPreview.setImageBitmap(fotoFiltrada);
            imgPreview.animate().alpha(1f).setDuration(400).start();

            contadorFotos++;
            txtEstado.setText("Foto " + contadorFotos + " / 4");

            if (contadorFotos < 4) {
                txtContador.setText("Lista...");
                txtContador.postDelayed(this::iniciarSecuencia, 1200);
            } else {
                txtContador.setText("Generando tira…");
                txtEstado.setText("¡Casi listo!");
                imgPreview.postDelayed(this::finalizarSesion, 500);
            }
        } else {
            btnIniciar.setEnabled(true);
            txtContador.setText("●");
            txtEstado.setText("Sesión cancelada");
        }
    }

    private void finalizarSesion() {
        Bitmap tira = generarTiraFotografica();
        imgPreview.setImageBitmap(tira);
        guardarImagen(tira);
        txtContador.setText("✓ Guardada");
        txtContador.setTextSize(28);
        txtEstado.setText("Tira lista en tu galería");
        btnIniciar.setEnabled(true);
        contadorFotos = 0;
    }

    // ── Procesamiento de imagen ───────────────────────────────────────────────

    /** Decodifica desde Uri a resolución completa con muestreo inteligente de memoria. */
    private Bitmap decodificarUriEscalado(Uri uri, int maxW, int maxH) {
        try {
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(
                    getContentResolver().openInputStream(uri), null, opts);

            int sample = 1;
            if (opts.outHeight > maxH || opts.outWidth > maxW) {
                int halfH = opts.outHeight / 2;
                int halfW = opts.outWidth  / 2;
                while (halfH / sample >= maxH && halfW / sample >= maxW) sample *= 2;
            }

            opts.inJustDecodeBounds = false;
            opts.inSampleSize       = sample;
            opts.inPreferredConfig  = Bitmap.Config.ARGB_8888;

            return BitmapFactory.decodeStream(
                    getContentResolver().openInputStream(uri), null, opts);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Blanco y negro + tinte sepia cálido + contraste suave → look analógico. */
    private Bitmap aplicarFiltroRetro(Bitmap original) {
        Bitmap out = Bitmap.createBitmap(
                original.getWidth(), original.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint  paint  = new Paint(Paint.ANTI_ALIAS_FLAG);

        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation(0f);

        ColorMatrix sepia = new ColorMatrix();
        sepia.setScale(1.1f, 0.95f, 0.82f, 1f);
        cm.postConcat(sepia);

        float c = 1.15f, o = 128f * (1f - c);
        ColorMatrix cont = new ColorMatrix(new float[]{
                c, 0, 0, 0, o,
                0, c, 0, 0, o,
                0, 0, c, 0, o,
                0, 0, 0, 1, 0
        });
        cm.postConcat(cont);

        paint.setColorFilter(new ColorMatrixColorFilter(cm));
        canvas.drawBitmap(original, 0, 0, paint);
        return out;
    }

    /** Genera la tira fotográfica vertical clásica con 4 fotos. */
    private Bitmap generarTiraFotografica() {
        final int ANCHO     = 800;
        final int MARGEN    = 30;
        final int SEP       = 18;
        final int ALTO_FOTO = (int)(( ANCHO - MARGEN * 2) * 0.75f);
        final int ANCHO_FOTO = ANCHO - MARGEN * 2;
        final int CABECERA  = 70;
        final int PIE       = 80;

        int altoTotal = CABECERA + (ALTO_FOTO + SEP) * fotos.size() + SEP + PIE;

        Bitmap tira   = Bitmap.createBitmap(ANCHO, altoTotal, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(tira);
        canvas.drawColor(Color.rgb(246, 241, 235));

        Paint pFoto  = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        Paint pBorde = new Paint(Paint.ANTI_ALIAS_FLAG);
        pBorde.setStyle(Paint.Style.STROKE);
        pBorde.setColor(Color.rgb(60, 50, 40));
        pBorde.setStrokeWidth(3f);

        Paint pTxt = new Paint(Paint.ANTI_ALIAS_FLAG);
        pTxt.setColor(Color.rgb(40, 30, 20));
        pTxt.setTextAlign(Paint.Align.CENTER);
        pTxt.setTextSize(36f);
        pTxt.setFakeBoldText(true);
        pTxt.setLetterSpacing(0.15f);
        canvas.drawText("RETROBOOTH", ANCHO / 2f, 52f, pTxt);

        int y = CABECERA;
        for (Bitmap foto : fotos) {
            Bitmap esc = Bitmap.createScaledBitmap(foto, ANCHO_FOTO, ALTO_FOTO, true);
            canvas.drawBitmap(esc, MARGEN, y, pFoto);
            canvas.drawRect(MARGEN, y, MARGEN + ANCHO_FOTO, y + ALTO_FOTO, pBorde);
            y += ALTO_FOTO + SEP;
        }

        pTxt.setTextSize(26f);
        pTxt.setFakeBoldText(false);
        pTxt.setLetterSpacing(0.08f);
        String fecha = new SimpleDateFormat("dd · MM · yyyy", Locale.getDefault())
                .format(new Date());
        canvas.drawText(fecha, ANCHO / 2f, y + 50f, pTxt);

        return tira;
    }

    private void guardarImagen(Bitmap bitmap) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME,
                "RetroBooth_" + System.currentTimeMillis() + ".jpg");
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
        values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/RetroBooth");

        Uri uri = getContentResolver()
                .insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
        if (uri == null) return;

        try (OutputStream os = getContentResolver().openOutputStream(uri)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 95, os);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al guardar la tira", Toast.LENGTH_SHORT).show();
        }
    }
}
