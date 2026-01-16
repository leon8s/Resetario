package com.primera.cocinafacil.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;

import com.primera.cocinafacil.MainActivity;
import com.primera.cocinafacil.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

import static android.content.Context.MODE_PRIVATE;

public class AjustesFragment extends Fragment {

    private SwitchMaterial switchAnimaciones;
    private SwitchMaterial switchNotificaciones;
    private SwitchMaterial switchModoOscuro;
    private MaterialButton btnLimpiarCache;
    private MaterialButton btnRestaurar;

    private SharedPreferences preferences;
    private static final String PREFS_NAME = "CocinaFacilPrefs";

    public AjustesFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_ajustes, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        preferences = requireActivity().getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        
        inicializarVistas(view);
        cargarPreferencias();
        configurarListeners();
    }

    private void inicializarVistas(View view) {
        switchAnimaciones = view.findViewById(R.id.switch_animaciones);
        switchNotificaciones = view.findViewById(R.id.switch_notificaciones);
        switchModoOscuro = view.findViewById(R.id.switch_tema_oscuro);
        btnLimpiarCache = view.findViewById(R.id.btn_limpiar_cache);
        btnRestaurar = view.findViewById(R.id.btn_restaurar);
    }

    private void cargarPreferencias() {
        switchAnimaciones.setChecked(preferences.getBoolean("animaciones", true));
        switchNotificaciones.setChecked(preferences.getBoolean("notificaciones", true));
        switchModoOscuro.setChecked(preferences.getBoolean("modo_oscuro", false));
    }

    private void configurarListeners() {
        switchAnimaciones.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("animaciones", isChecked).apply();
            Toast.makeText(requireContext(), 
                    isChecked ? "Animaciones activadas" : "Animaciones desactivadas", 
                    Toast.LENGTH_SHORT).show();
        });

        switchNotificaciones.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("notificaciones", isChecked).apply();
            Toast.makeText(requireContext(), 
                    isChecked ? "Notificaciones activadas" : "Notificaciones desactivadas", 
                    Toast.LENGTH_SHORT).show();
        });

        switchModoOscuro.setOnCheckedChangeListener((buttonView, isChecked) -> {
            preferences.edit().putBoolean("modo_oscuro", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        btnLimpiarCache.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext(), R.style.AlertDialogCustom)
                    .setTitle("Limpiar caché")
                    .setMessage("¿Deseas limpiar la caché de la aplicación?\n\nEsto no eliminará tus recetas.")
                    .setPositiveButton("Limpiar", (dialog, which) -> {
                        // Simular limpieza de caché
                        Toast.makeText(requireContext(), "Caché limpiada", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        btnRestaurar.setOnClickListener(v -> {
            new AlertDialog.Builder(requireContext(), R.style.AlertDialogCustom)
                    .setTitle("Restaurar valores")
                    .setMessage("¿Deseas restaurar todos los ajustes a sus valores predeterminados?")
                    .setPositiveButton("Restaurar", (dialog, which) -> {
                        restaurarValores();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    private void restaurarValores() {
        SharedPreferences.Editor editor = preferences.edit();
        editor.putBoolean("animaciones", true);
        editor.putBoolean("notificaciones", true);
        editor.putBoolean("modo_oscuro", false);
        editor.apply();

        cargarPreferencias();
        Toast.makeText(requireContext(), "Ajustes restaurados", Toast.LENGTH_SHORT).show();
    }
}
