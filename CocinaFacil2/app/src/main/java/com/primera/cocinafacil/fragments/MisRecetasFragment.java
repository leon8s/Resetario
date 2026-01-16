package com.primera.cocinafacil.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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

import java.util.List;

public class MisRecetasFragment extends Fragment implements RecetaAdapter.OnRecetaClickListener {

    private RecyclerView rvRecetas;
    private EditText etBuscar;
    private View emptyView;
    private TextView tvEmptyMessage;
    
    private DatabaseHelper dbHelper;
    private RecetaAdapter adapter;
    private List<Receta> recetas;

    public MisRecetasFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mis_recetas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        dbHelper = DatabaseHelper.getInstance(requireContext());
        
        inicializarVistas(view);
        configurarRecyclerView();
        configurarBusqueda();
        cargarRecetas();

        // Verificar si se debe mostrar búsqueda
        Bundle args = getArguments();
        if (args != null && args.getBoolean("mostrar_busqueda", false)) {
            etBuscar.requestFocus();
        }
    }

    private void inicializarVistas(View view) {
        rvRecetas = view.findViewById(R.id.rv_recetas);
        etBuscar = view.findViewById(R.id.et_buscar);
        emptyView = view.findViewById(R.id.empty_view);
        tvEmptyMessage = view.findViewById(R.id.tv_empty_message);
    }

    private void configurarRecyclerView() {
        rvRecetas.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void configurarBusqueda() {
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.filtrar(s.toString());
                    actualizarVistaVacia(adapter.getItemCount() == 0, 
                            s.length() > 0 ? "No se encontraron recetas" : "No tienes recetas aún");
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void cargarRecetas() {
        recetas = dbHelper.obtenerTodasLasRecetas();
        
        if (recetas.isEmpty()) {
            actualizarVistaVacia(true, "No tienes recetas aún\n¡Agrega tu primera receta!");
        } else {
            actualizarVistaVacia(false, "");
            adapter = new RecetaAdapter(requireContext(), recetas);
            adapter.setOnRecetaClickListener(this);
            rvRecetas.setAdapter(adapter);
        }
    }

    private void actualizarVistaVacia(boolean mostrar, String mensaje) {
        if (mostrar) {
            rvRecetas.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            tvEmptyMessage.setText(mensaje);
        } else {
            rvRecetas.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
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
        cargarRecetas();
        etBuscar.setText("");
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarRecetas();
    }
}
