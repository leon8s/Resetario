package com.primera.cocinafacil.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.primera.cocinafacil.R;
import com.primera.cocinafacil.models.Receta;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class RecetaAdapter extends RecyclerView.Adapter<RecetaAdapter.RecetaViewHolder> {

    private List<Receta> recetas;
    private List<Receta> recetasFiltradas;
    private Context context;
    private OnRecetaClickListener listener;
    private int lastPosition = -1;

    public interface OnRecetaClickListener {
        void onRecetaClick(Receta receta);
        void onFavoritoClick(Receta receta, int position);
    }

    public RecetaAdapter(Context context, List<Receta> recetas) {
        this.context = context;
        this.recetas = recetas;
        this.recetasFiltradas = new ArrayList<>(recetas);
    }

    public void setOnRecetaClickListener(OnRecetaClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public RecetaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_receta, parent, false);
        return new RecetaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecetaViewHolder holder, int position) {
        Receta receta = recetasFiltradas.get(position);
        
        holder.tvNombre.setText(receta.getNombre());
        holder.tvCategoria.setText(receta.getCategoria());
        
        // Mostrar preview de ingredientes
        String ingredientes = receta.getIngredientes();
        if (ingredientes != null && ingredientes.length() > 80) {
            ingredientes = ingredientes.substring(0, 80) + "...";
        }
        holder.tvIngredientes.setText(ingredientes);

        // Cargar imagen
        if (receta.getImagenPath() != null && !receta.getImagenPath().isEmpty()) {
            File imageFile = new File(receta.getImagenPath());
            if (imageFile.exists()) {
                Glide.with(context)
                        .load(imageFile)
                        .transform(new CenterCrop(), new RoundedCorners(24))
                        .placeholder(R.drawable.placeholder_receta)
                        .error(R.drawable.placeholder_receta)
                        .into(holder.ivReceta);
            } else {
                holder.ivReceta.setImageResource(R.drawable.placeholder_receta);
            }
        } else {
            // Cargar imagen placeholder según categoría
            holder.ivReceta.setImageResource(getPlaceholderPorCategoria(receta.getCategoria()));
        }

        // Estado de favorito
        holder.btnFavorito.setImageResource(
                receta.isFavorito() ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border
        );

        // Click en el item
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRecetaClick(receta);
            }
        });

        // Click en favorito con animación
        holder.btnFavorito.setOnClickListener(v -> {
            // Animación de escala
            Animation scaleAnim = AnimationUtils.loadAnimation(context, R.anim.scale_bounce);
            holder.btnFavorito.startAnimation(scaleAnim);
            
            if (listener != null) {
                listener.onFavoritoClick(receta, holder.getAdapterPosition());
            }
        });

        // Animación de entrada
        setAnimation(holder.itemView, position);
    }

    @Override
    public int getItemCount() {
        return recetasFiltradas.size();
    }

    // Actualizar la lista completa
    public void actualizarLista(List<Receta> nuevasRecetas) {
        this.recetas = nuevasRecetas;
        this.recetasFiltradas = new ArrayList<>(nuevasRecetas);
        lastPosition = -1;
        notifyDataSetChanged();
    }

    // Filtrar por texto
    public void filtrar(String texto) {
        recetasFiltradas.clear();
        if (texto.isEmpty()) {
            recetasFiltradas.addAll(recetas);
        } else {
            String textoLower = texto.toLowerCase();
            for (Receta receta : recetas) {
                if (receta.getNombre().toLowerCase().contains(textoLower) ||
                    receta.getCategoria().toLowerCase().contains(textoLower) ||
                    (receta.getIngredientes() != null && 
                     receta.getIngredientes().toLowerCase().contains(textoLower))) {
                    recetasFiltradas.add(receta);
                }
            }
        }
        notifyDataSetChanged();
    }

    // Filtrar por categoría
    public void filtrarPorCategoria(String categoria) {
        recetasFiltradas.clear();
        if (categoria == null || categoria.isEmpty() || categoria.equals("Todas")) {
            recetasFiltradas.addAll(recetas);
        } else {
            for (Receta receta : recetas) {
                if (receta.getCategoria().equals(categoria)) {
                    recetasFiltradas.add(receta);
                }
            }
        }
        notifyDataSetChanged();
    }

    // Actualizar un item específico
    public void actualizarItem(int position, Receta receta) {
        if (position >= 0 && position < recetasFiltradas.size()) {
            recetasFiltradas.set(position, receta);
            notifyItemChanged(position);
        }
    }

    // Animación de entrada
    private void setAnimation(View viewToAnimate, int position) {
        if (position > lastPosition) {
            Animation animation = AnimationUtils.loadAnimation(context, R.anim.item_slide_in);
            viewToAnimate.startAnimation(animation);
            lastPosition = position;
        }
    }

    // Obtener placeholder según categoría
    private int getPlaceholderPorCategoria(String categoria) {
        if (categoria == null) return R.drawable.placeholder_receta;
        
        switch (categoria) {
            case "Carnes":
                return R.drawable.placeholder_carnes;
            case "Postres":
                return R.drawable.placeholder_postres;
            case "Bebidas":
                return R.drawable.placeholder_bebidas;
            case "Ensaladas":
                return R.drawable.placeholder_ensaladas;
            case "Sopas":
                return R.drawable.placeholder_sopas;
            case "Pastas":
                return R.drawable.placeholder_pastas;
            case "Desayunos":
                return R.drawable.placeholder_desayunos;
            default:
                return R.drawable.placeholder_receta;
        }
    }

    @Override
    public void onViewDetachedFromWindow(@NonNull RecetaViewHolder holder) {
        super.onViewDetachedFromWindow(holder);
        holder.itemView.clearAnimation();
    }

    // ViewHolder
    public static class RecetaViewHolder extends RecyclerView.ViewHolder {
        ImageView ivReceta;
        TextView tvNombre;
        TextView tvCategoria;
        TextView tvIngredientes;
        ImageButton btnFavorito;

        public RecetaViewHolder(@NonNull View itemView) {
            super(itemView);
            ivReceta = itemView.findViewById(R.id.iv_receta);
            tvNombre = itemView.findViewById(R.id.tv_nombre);
            tvCategoria = itemView.findViewById(R.id.tv_categoria);
            tvIngredientes = itemView.findViewById(R.id.tv_ingredientes);
            btnFavorito = itemView.findViewById(R.id.btn_favorito);
        }
    }
}
