package com.primera.cocinafacil;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.primera.cocinafacil.activities.AgregarRecetaActivity;
import com.primera.cocinafacil.database.DatabaseHelper;
import com.primera.cocinafacil.fragments.AcercaDeFragment;
import com.primera.cocinafacil.fragments.AjustesFragment;
import com.primera.cocinafacil.fragments.CategoriasFragment;
import com.primera.cocinafacil.fragments.FavoritosFragment;
import com.primera.cocinafacil.fragments.HomeFragment;
import com.primera.cocinafacil.fragments.MisRecetasFragment;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity implements NavigationView.OnNavigationItemSelectedListener {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private Toolbar toolbar;
    private FloatingActionButton fabAgregar;
    private DatabaseHelper dbHelper;

    public static final int REQUEST_AGREGAR_RECETA = 1001;
    public static final int REQUEST_DETALLE_RECETA = 1002;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar base de datos
        dbHelper = DatabaseHelper.getInstance(this);

        // Configurar Toolbar
        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Configurar Drawer
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(this);

        // Configurar FAB
        fabAgregar = findViewById(R.id.fab_agregar);
        fabAgregar.setOnClickListener(v -> {
            // Animación del FAB
            v.animate()
                    .scaleX(0.8f)
                    .scaleY(0.8f)
                    .setDuration(100)
                    .withEndAction(() -> {
                        v.animate()
                                .scaleX(1f)
                                .scaleY(1f)
                                .setDuration(100)
                                .start();
                        abrirAgregarReceta();
                    })
                    .start();
        });

        // Actualizar header del drawer
        actualizarHeader();

        // Cargar fragmento inicial
        if (savedInstanceState == null) {
            cargarFragmento(new HomeFragment());
            navigationView.setCheckedItem(R.id.nav_inicio);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        Fragment fragment = null;
        String titulo = getString(R.string.app_name);

        int itemId = item.getItemId();
        
        if (itemId == R.id.nav_inicio) {
            fragment = new HomeFragment();
            titulo = "Cocina Fácil";
            fabAgregar.show();
        } else if (itemId == R.id.nav_mis_recetas) {
            fragment = new MisRecetasFragment();
            titulo = "Mis Recetas";
            fabAgregar.show();
        } else if (itemId == R.id.nav_favoritos) {
            fragment = new FavoritosFragment();
            titulo = "Favoritos";
            fabAgregar.show();
        } else if (itemId == R.id.nav_categorias) {
            fragment = new CategoriasFragment();
            titulo = "Categorías";
            fabAgregar.show();
        } else if (itemId == R.id.nav_acerca_de) {
            fragment = new AcercaDeFragment();
            titulo = "Acerca de";
            fabAgregar.hide();
        } else if (itemId == R.id.nav_ajustes) {
            fragment = new AjustesFragment();
            titulo = "Ajustes";
            fabAgregar.hide();
        }

        if (fragment != null) {
            cargarFragmento(fragment);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(titulo);
            }
        }

        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void cargarFragmento(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.setCustomAnimations(
                R.anim.fragment_fade_in,
                R.anim.fragment_fade_out
        );
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    private void abrirAgregarReceta() {
        Intent intent = new Intent(this, AgregarRecetaActivity.class);
        startActivityForResult(intent, REQUEST_AGREGAR_RECETA);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
    }

    private void actualizarHeader() {
        View headerView = navigationView.getHeaderView(0);
        TextView tvRecetasCount = headerView.findViewById(R.id.tv_recetas_count);
        TextView tvFavoritosCount = headerView.findViewById(R.id.tv_favoritos_count);

        int totalRecetas = dbHelper.contarRecetas();
        int totalFavoritos = dbHelper.contarFavoritos();

        tvRecetasCount.setText(totalRecetas + " recetas");
        tvFavoritosCount.setText(totalFavoritos + " favoritos");
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        
        if (resultCode == RESULT_OK) {
            // Actualizar el fragmento actual
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentFragment instanceof MisRecetasFragment) {
                ((MisRecetasFragment) currentFragment).refrescarLista();
            } else if (currentFragment instanceof HomeFragment) {
                ((HomeFragment) currentFragment).refrescarDatos();
            } else if (currentFragment instanceof FavoritosFragment) {
                ((FavoritosFragment) currentFragment).refrescarLista();
            } else if (currentFragment instanceof CategoriasFragment) {
                ((CategoriasFragment) currentFragment).refrescarLista();
            }
            
            // Actualizar contador en el header
            actualizarHeader();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualizarHeader();
    }

    @Override
    public void onBackPressed() {
        if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
            drawerLayout.closeDrawer(GravityCompat.START);
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_search) {
            // Ir a Mis Recetas con búsqueda activa
            MisRecetasFragment fragment = new MisRecetasFragment();
            Bundle args = new Bundle();
            args.putBoolean("mostrar_busqueda", true);
            fragment.setArguments(args);
            cargarFragmento(fragment);
            navigationView.setCheckedItem(R.id.nav_mis_recetas);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // Método público para refrescar datos desde fragmentos
    public void refrescarTodo() {
        actualizarHeader();
    }
}
