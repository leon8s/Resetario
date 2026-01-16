package com.primera.cocinafacil.fragments;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.primera.cocinafacil.R;
import com.primera.cocinafacil.database.DatabaseHelper;
import com.google.android.material.button.MaterialButton;

public class AcercaDeFragment extends Fragment {

    private ImageView ivLogo;
    private TextView tvDescripcion, tvEstadisticas;
    private MaterialButton btnContacto;
    
    private DatabaseHelper dbHelper;

    public AcercaDeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_acerca_de, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        dbHelper = DatabaseHelper.getInstance(requireContext());
        
        inicializarVistas(view);
        cargarDatos();
        configurarListeners();
        animarEntrada();
    }

    private void inicializarVistas(View view) {
        ivLogo = view.findViewById(R.id.iv_logo);
        tvDescripcion = view.findViewById(R.id.tv_descripcion);
        tvEstadisticas = view.findViewById(R.id.tv_estadisticas);
        btnContacto = view.findViewById(R.id.btn_contacto);
    }

    private void cargarDatos() {

        tvDescripcion.setText("Cocina Fácil es tu compañero perfecto en la cocina. " +
                "Registra, organiza y comparte tus recetas favoritas de manera simple y rápida.\n\n" +
                "Características principales:\n" +
                "• Registro de recetas con voz\n" +
                "• Organización por categorías\n" +
                "• Sistema de favoritos\n" +
                "• Compartir por correo electrónico\n" +
                "• Interfaz intuitiva y moderna");
        
        int totalRecetas = dbHelper.contarRecetas();
        int totalFavoritos = dbHelper.contarFavoritos();
        int totalCategorias = dbHelper.obtenerCategorias().size();
        
        tvEstadisticas.setText(
                totalRecetas + " recetas guardadas\n" +
                totalFavoritos + " favoritos\n" +
                totalCategorias + " categorías");
    }

    private void configurarListeners() {
        btnContacto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:+52 1 55 1980 2943"));
            startActivity(intent);
        });

        ivLogo.setOnClickListener(v -> {
            Animation rotate = AnimationUtils.loadAnimation(requireContext(), R.anim.scale_bounce);
            ivLogo.startAnimation(rotate);
        });
    }

    private void animarEntrada() {
        ivLogo.setAlpha(0f);
        ivLogo.setScaleX(0.5f);
        ivLogo.setScaleY(0.5f);
        ivLogo.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(500)
                .start();

        tvDescripcion.setAlpha(0f);
        tvDescripcion.setTranslationY(30f);
        tvDescripcion.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setStartDelay(200)
                .start();

        tvEstadisticas.setAlpha(0f);
        tvEstadisticas.setTranslationY(30f);
        tvEstadisticas.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setStartDelay(400)
                .start();
    }
}
