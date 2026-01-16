package com.primera.cocinafacil.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.primera.cocinafacil.MainActivity;
import com.primera.cocinafacil.R;
import com.primera.cocinafacil.activities.DetalleRecetaActivity;
import com.primera.cocinafacil.adapters.RecetaAdapter;
import com.primera.cocinafacil.database.DatabaseHelper;
import com.primera.cocinafacil.models.Receta;

import java.util.ArrayList;
import java.util.List;

public class CategoriasFragment extends Fragment implements RecetaAdapter.OnRecetaClickListener {

    private Spinner spinnerCategorias;
    private RecyclerView rvRecetas;
    private View emptyView;
    private TextView tvEmptyMessage;
    private TextView tvContadorCategoria;
    
    private DatabaseHelper dbHelper;
    private RecetaAdapter adapter;
    private List<String> categorias;
    private String categoriaSeleccionada = "Todas";

    public CategoriasFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_categorias, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        dbHelper = DatabaseHelper.getInstance(requireContext());
        
        inicializarVistas(view);
        configurarRecyclerView();
        cargarCategorias();
        configurarSpinner();
        cargarRecetasPorCategoria("Todas");
    }

    private void inicializarVistas(View view) {
        spinnerCategorias = view.findViewById(R.id.spinner_categorias);
        rvRecetas = view.findViewById(R.id.rv_recetas_categoria);
        emptyView = view.findViewById(R.id.empty_view);
        tvEmptyMessage = view.findViewById(R.id.tv_empty_message);
        tvContadorCategoria = view.findViewById(R.id.tv_contador_categoria);
    }

    private void configurarRecyclerView() {
        rvRecetas.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void cargarCategorias() {
        categorias = new ArrayList<>();
        categorias.add("Todas");
        categorias.addAll(dbHelper.obtenerCategorias());
    }

    private void configurarSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.item_spinner,
                categorias
        );
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerCategorias.setAdapter(adapter);

        spinnerCategorias.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                categoriaSeleccionada = categorias.get(position);
                cargarRecetasPorCategoria(categoriaSeleccionada);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void cargarRecetasPorCategoria(String categoria) {
        List<Receta> recetas;
        
        if (categoria.equals("Todas")) {
            recetas = dbHelper.obtenerTodasLasRecetas();
        } else {
            recetas = dbHelper.obtenerRecetasPorCategoria(categoria);
        }

        tvContadorCategoria.setText(recetas.size() + " recetas");
        
        if (recetas.isEmpty()) {
            rvRecetas.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            tvEmptyMessage.setText("No hay recetas en esta categoría");
        } else {
            rvRecetas.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            
            adapter = new RecetaAdapter(requireContext(), recetas);
            adapter.setOnRecetaClickListener(this);
            rvRecetas.setAdapter(adapter);
        }
    }

    @Override
    public void onRecetaClick(Receta receta) {
        Intent intent = new Intent(requireContext(), DetalleRecetaActivity.class);
        intent.putExtra("receta_id", receta.getId());
        startActivityForResult(intent, MainActivity.REQUEST_DETALLE_RECETA);
        requireActivity().overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    @Override
    public void onFavoritoClick(Receta receta, int position) {
        receta.setFavorito(!receta.isFavorito());
        dbHelper.actualizarFavorito(receta.getId(), receta.isFavorito());
        adapter.actualizarItem(position, receta);
        
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refrescarTodo();
        }
    }

    public void refrescarLista() {
        cargarCategorias();
        configurarSpinner();
        cargarRecetasPorCategoria(categoriaSeleccionada);
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarCategorias();
        cargarRecetasPorCategoria(categoriaSeleccionada);
    }
}
