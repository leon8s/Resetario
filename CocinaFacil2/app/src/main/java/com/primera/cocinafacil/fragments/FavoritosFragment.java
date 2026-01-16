package com.primera.cocinafacil.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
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

public class FavoritosFragment extends Fragment implements RecetaAdapter.OnRecetaClickListener {

    private RecyclerView rvFavoritos;
    private View emptyView;
    private TextView tvEmptyMessage;
    private TextView tvContadorFavoritos;
    
    private DatabaseHelper dbHelper;
    private RecetaAdapter adapter;
    private List<Receta> recetasFavoritas;

    public FavoritosFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favoritos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        dbHelper = DatabaseHelper.getInstance(requireContext());
        
        inicializarVistas(view);
        configurarRecyclerView();
        cargarFavoritos();
    }

    private void inicializarVistas(View view) {
        rvFavoritos = view.findViewById(R.id.rv_favoritos);
        emptyView = view.findViewById(R.id.empty_view);
        tvEmptyMessage = view.findViewById(R.id.tv_empty_message);
        tvContadorFavoritos = view.findViewById(R.id.tv_contador_favoritos);
    }

    private void configurarRecyclerView() {
        rvFavoritos.setLayoutManager(new LinearLayoutManager(requireContext()));
    }

    private void cargarFavoritos() {
        recetasFavoritas = dbHelper.obtenerRecetasFavoritas();
        
        tvContadorFavoritos.setText(recetasFavoritas.size() + " favoritos");
        
        if (recetasFavoritas.isEmpty()) {
            rvFavoritos.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            tvEmptyMessage.setText("No tienes favoritos aún\n¡Marca tus recetas favoritas con el corazón!");
        } else {
            rvFavoritos.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            
            adapter = new RecetaAdapter(requireContext(), recetasFavoritas);
            adapter.setOnRecetaClickListener(this);
            rvFavoritos.setAdapter(adapter);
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
        
        // Recargar la lista ya que se removió de favoritos
        cargarFavoritos();
        
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refrescarTodo();
        }
    }

    public void refrescarLista() {
        cargarFavoritos();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarFavoritos();
    }
}
