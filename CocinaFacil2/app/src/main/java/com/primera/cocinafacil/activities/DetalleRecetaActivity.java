package com.primera.cocinafacil.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.bumptech.glide.Glide;
import com.primera.cocinafacil.MainActivity;
import com.primera.cocinafacil.R;
import com.primera.cocinafacil.database.DatabaseHelper;
import com.primera.cocinafacil.models.Receta;
import com.google.android.material.appbar.CollapsingToolbarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.File;

public class DetalleRecetaActivity extends AppCompatActivity {

    private ImageView ivReceta;
    private TextView tvNombre, tvCategoria, tvIngredientes, tvPasos;
    private FloatingActionButton fabFavorito;
    private CollapsingToolbarLayout collapsingToolbar;
    
    private DatabaseHelper dbHelper;
    private Receta receta;
    private int recetaId;
    private boolean cambiosRealizados = false;

    public static final int REQUEST_EDITAR = 2001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_receta);

        dbHelper = DatabaseHelper.getInstance(this);

        // Obtener ID de la receta
        recetaId = getIntent().getIntExtra("receta_id", -1);
        if (recetaId == -1) {
            Toast.makeText(this, "Error al cargar la receta", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        inicializarVistas();
        configurarToolbar();
        cargarReceta();
        configurarListeners();
        animarEntrada();
    }

    private void inicializarVistas() {
        ivReceta = findViewById(R.id.iv_receta_detalle);
        tvNombre = findViewById(R.id.tv_nombre_detalle);
        tvCategoria = findViewById(R.id.tv_categoria_detalle);
        tvIngredientes = findViewById(R.id.tv_ingredientes_detalle);
        tvPasos = findViewById(R.id.tv_pasos_detalle);
        fabFavorito = findViewById(R.id.fab_favorito);
        collapsingToolbar = findViewById(R.id.collapsing_toolbar);
    }

    private void configurarToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }

    private void cargarReceta() {
        receta = dbHelper.obtenerRecetaPorId(recetaId);
        
        if (receta == null) {
            Toast.makeText(this, "Receta no encontrada", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Mostrar datos
        tvNombre.setText(receta.getNombre());
        tvCategoria.setText(receta.getCategoria());
        tvIngredientes.setText(receta.getIngredientes());
        tvPasos.setText(receta.getPasos());
        
        collapsingToolbar.setTitle(receta.getNombre());

        // Cargar imagen
        if (receta.getImagenPath() != null && !receta.getImagenPath().isEmpty()) {
            File imageFile = new File(receta.getImagenPath());
            if (imageFile.exists()) {
                Glide.with(this)
                        .load(imageFile)
                        .centerCrop()
                        .placeholder(R.drawable.placeholder_receta)
                        .into(ivReceta);
            } else {
                ivReceta.setImageResource(R.drawable.placeholder_receta);
            }
        } else {
            ivReceta.setImageResource(getPlaceholderPorCategoria(receta.getCategoria()));
        }

        // Estado de favorito
        actualizarIconoFavorito();
    }

    private void configurarListeners() {
        fabFavorito.setOnClickListener(v -> {
            // Animación
            Animation scaleAnim = AnimationUtils.loadAnimation(this, R.anim.scale_bounce);
            fabFavorito.startAnimation(scaleAnim);

            // Cambiar estado
            receta.setFavorito(!receta.isFavorito());
            dbHelper.actualizarFavorito(receta.getId(), receta.isFavorito());
            actualizarIconoFavorito();
            cambiosRealizados = true;

            String mensaje = receta.isFavorito() ? 
                    "Agregado a favoritos" : "Eliminado de favoritos";
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
        });
    }

    private void actualizarIconoFavorito() {
        fabFavorito.setImageResource(
                receta.isFavorito() ? 
                        R.drawable.ic_favorite_filled : 
                        R.drawable.ic_favorite_border
        );
    }

    private void animarEntrada() {
        View contenido = findViewById(R.id.content_scroll);
        contenido.setAlpha(0f);
        contenido.setTranslationY(30f);
        contenido.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(400)
                .setStartDelay(200)
                .start();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detalle, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        
        if (id == android.R.id.home) {
            onBackPressed();
            return true;
        } else if (id == R.id.action_editar) {
            editarReceta();
            return true;
        } else if (id == R.id.action_compartir) {
            compartirReceta();
            return true;
        } else if (id == R.id.action_eliminar) {
            confirmarEliminar();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }

    private void editarReceta() {
        Intent intent = new Intent(this, AgregarRecetaActivity.class);
        intent.putExtra("receta", receta);
        startActivityForResult(intent, REQUEST_EDITAR);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void compartirReceta() {
        String textoCompartir = receta.getTextoParaCompartir();
        
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, "Receta: " + receta.getNombre());
        intent.putExtra(Intent.EXTRA_TEXT, textoCompartir);

        // Intentar abrir específicamente el correo
        Intent chooser = Intent.createChooser(intent, "Compartir receta vía...");
        
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivity(chooser);
        } else {
            Toast.makeText(this, "No hay aplicaciones para compartir", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmarEliminar() {
        new AlertDialog.Builder(this, R.style.AlertDialogCustom)
                .setTitle("Eliminar receta")
                .setMessage("¿Estás seguro de que deseas eliminar \"" + receta.getNombre() + "\"?\n\nEsta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarReceta())
                .setNegativeButton("Cancelar", null)
                .setIcon(R.drawable.ic_delete)
                .show();
    }

    private void eliminarReceta() {
        int resultado = dbHelper.eliminarReceta(receta.getId());
        
        if (resultado > 0) {
            Toast.makeText(this, "Receta eliminada", Toast.LENGTH_SHORT).show();
            
            // Eliminar imagen si existe
            if (receta.getImagenPath() != null) {
                File imageFile = new File(receta.getImagenPath());
                if (imageFile.exists()) {
                    imageFile.delete();
                }
            }
            
            setResult(RESULT_OK);
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        } else {
            Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (requestCode == REQUEST_EDITAR && resultCode == RESULT_OK) {
            // Recargar los datos de la receta
            cargarReceta();
            cambiosRealizados = true;
        }
    }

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
    public void onBackPressed() {
        if (cambiosRealizados) {
            setResult(RESULT_OK);
        }
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
