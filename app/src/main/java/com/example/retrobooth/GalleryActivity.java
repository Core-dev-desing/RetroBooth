package com.example.retrobooth;

import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class GalleryActivity extends AppCompatActivity {

    RecyclerView recyclerGaleria;

    ArrayList<Uri> listaImagenes =
            new ArrayList<>();

    GalleryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_gallery);

        recyclerGaleria =
                findViewById(R.id.recyclerGaleria);

        recyclerGaleria.setLayoutManager(
                new LinearLayoutManager(this));

        cargarImagenes();

        adapter = new GalleryAdapter(this,
                listaImagenes);

        recyclerGaleria.setAdapter(adapter);
    }

    private void cargarImagenes(){

        String[] projection = {
                MediaStore.Images.Media._ID
        };

        android.database.Cursor cursor =
                getContentResolver().query(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        projection,
                        MediaStore.Images.Media.DISPLAY_NAME
                                + " LIKE 'RetroBooth_%'",
                        null,
                        MediaStore.Images.Media.DATE_ADDED
                                + " DESC"
                );

        while(cursor.moveToNext()){

            long id = cursor.getLong(
                    cursor.getColumnIndexOrThrow(
                            MediaStore.Images.Media._ID));

            Uri uri = Uri.withAppendedPath(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    "" + id);

            listaImagenes.add(uri);
        }

        cursor.close();
    }
}