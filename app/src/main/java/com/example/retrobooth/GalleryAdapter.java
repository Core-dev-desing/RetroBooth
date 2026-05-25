package com.example.retrobooth;

import android.content.Context;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class GalleryAdapter extends RecyclerView.Adapter<GalleryAdapter.ViewHolder> {

    final Context       context;
    final ArrayList<Uri> imagenes;
    private int lastAnimatedPosition = -1;

    public GalleryAdapter(Context context, ArrayList<Uri> imagenes) {
        this.context  = context;
        this.imagenes = imagenes;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_foto, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Uri uri = imagenes.get(position);
        holder.imgFoto.setImageURI(uri);

        // Mostrar fecha desde MediaStore
        try (android.database.Cursor cursor = context.getContentResolver().query(
                uri,
                new String[]{MediaStore.Images.Media.DATE_ADDED},
                null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                long dateAdded = cursor.getLong(0);
                String fecha = new SimpleDateFormat("dd · MM · yyyy", Locale.getDefault())
                        .format(new Date(dateAdded * 1000L));
                holder.txtFecha.setText(fecha);
            }
        } catch (Exception ignored) {}

        holder.btnEliminar.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_ID) return;
            context.getContentResolver().delete(imagenes.get(pos), null, null);
            imagenes.remove(pos);
            notifyItemRemoved(pos);
            notifyItemRangeChanged(pos, imagenes.size());
        });

        // Animación al hacer scroll
        if (position > lastAnimatedPosition) {
            Animation anim = AnimationUtils.loadAnimation(context, R.anim.fade_slide_up);
            anim.setStartOffset((long)(position % 3) * 80);
            holder.itemView.startAnimation(anim);
            lastAnimatedPosition = position;
        }
    }

    @Override
    public int getItemCount() { return imagenes.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView      imgFoto;
        MaterialButton btnEliminar;
        TextView       txtFecha;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imgFoto     = itemView.findViewById(R.id.imgFoto);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
            txtFecha    = itemView.findViewById(R.id.txtFecha);
        }
    }
}
