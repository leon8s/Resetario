package com.primera.cocinafacil.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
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

public class HomeFragment extends Fragment implements RecetaAdapter.OnRecetaClickListener {

    private TextView tvTotalRecetas, tvTotalFavoritos, tvTotalCategorias;
    private TextView tvMensajeBienvenida;
    private RecyclerView rvRecetasRecientes;
    private CardView cardRecetas, cardFavoritos, cardCategorias;
    private View emptyView;
    
    private DatabaseHelper dbHelper;
    private RecetaAdapter adapter;

    public HomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        dbHelper = DatabaseHelper.getInstance(requireContext());
        
        inicializarVistas(view);
        configurarRecyclerView();
        cargarDatos();
        configurarListeners();
        animarEntrada(view);
    }

    private void inicializarVistas(View view) {
        tvTotalRecetas = view.findViewById(R.id.tv_total_recetas);
        tvTotalFavoritos = view.findViewById(R.id.tv_total_favoritos);
        tvTotalCategorias = view.findViewById(R.id.tv_total_categorias);
        tvMensajeBienvenida = view.findViewById(R.id.tv_mensaje_bienvenida);
        rvRecetasRecientes = view.findViewById(R.id.rv_recetas_recientes);
        cardRecetas = view.findViewById(R.id.card_recetas);
        cardFavoritos = view.findViewById(R.id.card_favoritos);
        cardCategorias = view.findViewById(R.id.card_categorias);
        emptyView = view.findViewById(R.id.empty_view);
    }

    private void configurarRecyclerView() {
        rvRecetasRecientes.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvRecetasRecientes.setNestedScrollingEnabled(false);
    }

    private void cargarDatos() {
        int totalRecetas = dbHelper.contarRecetas();
        int totalFavoritos = dbHelper.contarFavoritos();
        List<String> categorias = dbHelper.obtenerCategorias();
        int totalCategorias = categorias.size();

        tvTotalRecetas.setText(String.valueOf(totalRecetas));
        tvTotalFavoritos.setText(String.valueOf(totalFavoritos));
        tvTotalCategorias.setText(String.valueOf(totalCategorias));

        if (totalRecetas == 0) {
            tvMensajeBienvenida.setText("¡Comienza agregando tu primera receta!");
        } else if (totalRecetas < 5) {
            tvMensajeBienvenida.setText("¡Buen comienzo! Sigue agregando recetas");
        } else if (totalRecetas < 10) {
            tvMensajeBienvenida.setText("Tu recetario está creciendo");
        } else {
            tvMensajeBienvenida.setText("¡Eres todo un chef!");
        }

        List<Receta> recetasRecientes = dbHelper.obtenerTodasLasRecetas();
        
        if (recetasRecientes.isEmpty()) {
            rvRecetasRecientes.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            rvRecetasRecientes.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            
            if (recetasRecientes.size() > 5) {
                recetasRecientes = recetasRecientes.subList(0, 5);
            }
            
            adapter = new RecetaAdapter(requireContext(), recetasRecientes);
            adapter.setOnRecetaClickListener(this);
            rvRecetasRecientes.setAdapter(adapter);
        }
    }

    private void configurarListeners() {
        cardRecetas.setOnClickListener(v -> {
            animarCard(v);
            navegarAFragment(new MisRecetasFragment());
        });

        cardFavoritos.setOnClickListener(v -> {
            animarCard(v);
            navegarAFragment(new FavoritosFragment());
        });

        cardCategorias.setOnClickListener(v -> {
            animarCard(v);
            navegarAFragment(new CategoriasFragment());
        });
    }

    private void navegarAFragment(Fragment fragment) {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(R.anim.fragment_fade_in, R.anim.fragment_fade_out)
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        }
    }

    private void animarCard(View v) {
        v.animate()
                .scaleX(0.95f)
                .scaleY(0.95f)
                .setDuration(100)
                .withEndAction(() -> 
                    v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(100)
                            .start()
                )
                .start();
    }

    private void animarEntrada(View view) {
        View[] cards = {cardRecetas, cardFavoritos, cardCategorias};
        for (int i = 0; i < cards.length; i++) {
            View card = cards[i];
            card.setAlpha(0f);
            card.setTranslationY(50f);
            card.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(400)
                    .setStartDelay(i * 100L)
                    .start();
        }

        rvRecetasRecientes.setAlpha(0f);
        rvRecetasRecientes.animate()
                .alpha(1f)
                .setDuration(500)
                .setStartDelay(300)
                .start();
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
        
        tvTotalFavoritos.setText(String.valueOf(dbHelper.contarFavoritos()));
        
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).refrescarTodo();
        }
    }

    public void refrescarDatos() {
        cargarDatos();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarDatos();
    }
}
