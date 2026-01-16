package com.primera.cocinafacil.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.bumptech.glide.Glide;
import com.primera.cocinafacil.R;
import com.primera.cocinafacil.database.DatabaseHelper;
import com.primera.cocinafacil.models.Receta;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class AgregarRecetaActivity extends AppCompatActivity {

    private EditText etNombre, etIngredientes, etPasos;
    private Spinner spinnerCategoria;
    private ImageView ivReceta;
    private MaterialCardView cardImagen;
    private ImageButton btnVozNombre, btnVozIngredientes, btnVozPasos;
    private MaterialButton btnGuardar, btnCancelar;
    
    private DatabaseHelper dbHelper;
    private String imagenPath = null;
    private Uri photoUri;
    private int campoVozActual = -1; // 0: nombre, 1: ingredientes, 2: pasos
    
    private Receta recetaEditar = null;
    private boolean modoEdicion = false;

    private static final int REQUEST_CAMERA = 100;
    private static final int REQUEST_GALLERY = 101;
    private static final int REQUEST_SPEECH = 102;
    private static final int PERMISSION_CAMERA = 200;
    private static final int PERMISSION_AUDIO = 201;

    private String[] categorias = {
            "Seleccionar categoría",
            "Carnes",
            "Postres",
            "Bebidas",
            "Ensaladas",
            "Sopas",
            "Pastas",
            "Desayunos",
            "Mariscos",
            "Vegetariano",
            "Snacks",
            "Otros"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_receta);

        dbHelper = DatabaseHelper.getInstance(this);

        // Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        inicializarVistas();
        configurarSpinner();
        configurarListeners();

        // Verificar si es modo edición
        if (getIntent().hasExtra("receta")) {
            recetaEditar = (Receta) getIntent().getSerializableExtra("receta");
            if (recetaEditar != null) {
                modoEdicion = true;
                cargarDatosReceta();
                if (getSupportActionBar() != null) {
                    getSupportActionBar().setTitle("Editar Receta");
                }
            }
        } else {
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Nueva Receta");
            }
        }

        // Animación de entrada
        animarEntrada();
    }

    private void inicializarVistas() {
        etNombre = findViewById(R.id.et_nombre);
        etIngredientes = findViewById(R.id.et_ingredientes);
        etPasos = findViewById(R.id.et_pasos);
        spinnerCategoria = findViewById(R.id.spinner_categoria);
        ivReceta = findViewById(R.id.iv_receta);
        cardImagen = findViewById(R.id.card_imagen);
        btnVozNombre = findViewById(R.id.btn_voz_nombre);
        btnVozIngredientes = findViewById(R.id.btn_voz_ingredientes);
        btnVozPasos = findViewById(R.id.btn_voz_pasos);
        btnGuardar = findViewById(R.id.btn_guardar);
        btnCancelar = findViewById(R.id.btn_cancelar);
    }

    private void configurarSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                R.layout.item_spinner,
                categorias
        );
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerCategoria.setAdapter(adapter);
    }

    private void configurarListeners() {
        // Seleccionar imagen
        cardImagen.setOnClickListener(v -> mostrarDialogoImagen());
        ivReceta.setOnClickListener(v -> mostrarDialogoImagen());

        // Botones de voz
        btnVozNombre.setOnClickListener(v -> {
            campoVozActual = 0;
            iniciarReconocimientoVoz("Diga el nombre de la receta");
        });

        btnVozIngredientes.setOnClickListener(v -> {
            campoVozActual = 1;
            iniciarReconocimientoVoz("Dicte los ingredientes");
        });

        btnVozPasos.setOnClickListener(v -> {
            campoVozActual = 2;
            iniciarReconocimientoVoz("Dicte los pasos de preparación");
        });

        // Botón guardar
        btnGuardar.setOnClickListener(v -> {
            animarBoton(v);
            guardarReceta();
        });

        // Botón cancelar
        btnCancelar.setOnClickListener(v -> {
            animarBoton(v);
            mostrarDialogoCancelar();
        });
    }

    private void cargarDatosReceta() {
        etNombre.setText(recetaEditar.getNombre());
        etIngredientes.setText(recetaEditar.getIngredientes());
        etPasos.setText(recetaEditar.getPasos());

        // Seleccionar categoría en el spinner
        String categoria = recetaEditar.getCategoria();
        for (int i = 0; i < categorias.length; i++) {
            if (categorias[i].equals(categoria)) {
                spinnerCategoria.setSelection(i);
                break;
            }
        }

        // Cargar imagen
        if (recetaEditar.getImagenPath() != null && !recetaEditar.getImagenPath().isEmpty()) {
            imagenPath = recetaEditar.getImagenPath();
            File imageFile = new File(imagenPath);
            if (imageFile.exists()) {
                Glide.with(this)
                        .load(imageFile)
                        .centerCrop()
                        .into(ivReceta);
            }
        }

        btnGuardar.setText("Actualizar");
    }

    private void mostrarDialogoImagen() {
        String[] opciones = {"Tomar foto", "Elegir de galería", "Cancelar"};
        
        new AlertDialog.Builder(this, R.style.AlertDialogCustom)
                .setTitle("Seleccionar imagen")
                .setItems(opciones, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            verificarPermisoCamara();
                            break;
                        case 1:
                            abrirGaleria();
                            break;
                    }
                })
                .show();
    }

    private void verificarPermisoCamara() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.CAMERA}, PERMISSION_CAMERA);
        } else {
            abrirCamara();
        }
    }

    private void abrirCamara() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            File photoFile = crearArchivoImagen();
            if (photoFile != null) {
                photoUri = FileProvider.getUriForFile(this,
                        getPackageName() + ".fileprovider", photoFile);
                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);
                startActivityForResult(intent, REQUEST_CAMERA);
            }
        }
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, REQUEST_GALLERY);
    }

    private File crearArchivoImagen() {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String nombreArchivo = "RECETA_" + timeStamp;
        File directorio = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        
        try {
            File imagen = File.createTempFile(nombreArchivo, ".jpg", directorio);
            imagenPath = imagen.getAbsolutePath();
            return imagen;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void iniciarReconocimientoVoz(String prompt) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) 
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, 
                    new String[]{Manifest.permission.RECORD_AUDIO}, PERMISSION_AUDIO);
            return;
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, 
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX");
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, prompt);

        try {
            startActivityForResult(intent, REQUEST_SPEECH);
        } catch (Exception e) {
            Toast.makeText(this, "El reconocimiento de voz no está disponible", 
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case REQUEST_CAMERA:
                    // La imagen ya está guardada en imagenPath
                    Glide.with(this)
                            .load(new File(imagenPath))
                            .centerCrop()
                            .into(ivReceta);
                    break;

                case REQUEST_GALLERY:
                    if (data != null && data.getData() != null) {
                        Uri selectedImage = data.getData();
                        imagenPath = copiarImagenALocal(selectedImage);
                        if (imagenPath != null) {
                            Glide.with(this)
                                    .load(new File(imagenPath))
                                    .centerCrop()
                                    .into(ivReceta);
                        }
                    }
                    break;

                case REQUEST_SPEECH:
                    if (data != null) {
                        ArrayList<String> resultados = data.getStringArrayListExtra(
                                RecognizerIntent.EXTRA_RESULTS);
                        if (resultados != null && !resultados.isEmpty()) {
                            String textoReconocido = resultados.get(0);
                            insertarTextoVoz(textoReconocido);
                        }
                    }
                    break;
            }
        }
    }

    private String copiarImagenALocal(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            File destino = crearArchivoImagen();
            if (destino != null && inputStream != null) {
                OutputStream outputStream = new FileOutputStream(destino);
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
                outputStream.close();
                inputStream.close();
                return destino.getAbsolutePath();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void insertarTextoVoz(String texto) {
        EditText campoActual;
        switch (campoVozActual) {
            case 0:
                campoActual = etNombre;
                break;
            case 1:
                campoActual = etIngredientes;
                break;
            case 2:
                campoActual = etPasos;
                break;
            default:
                return;
        }

        // Insertar texto al final del contenido actual
        String textoActual = campoActual.getText().toString();
        if (!textoActual.isEmpty() && !textoActual.endsWith("\n")) {
            textoActual += "\n";
        }
        campoActual.setText(textoActual + texto);
        campoActual.setSelection(campoActual.getText().length());

        // Animación de confirmación
        Animation pulse = AnimationUtils.loadAnimation(this, R.anim.pulse);
        campoActual.startAnimation(pulse);
        
        Toast.makeText(this, "Texto agregado", Toast.LENGTH_SHORT).show();
    }

    private void guardarReceta() {
        String nombre = etNombre.getText().toString().trim();
        String ingredientes = etIngredientes.getText().toString().trim();
        String pasos = etPasos.getText().toString().trim();
        int categoriaPos = spinnerCategoria.getSelectedItemPosition();

        // Validaciones
        if (nombre.isEmpty()) {
            etNombre.setError("El nombre es requerido");
            etNombre.requestFocus();
            return;
        }

        if (ingredientes.isEmpty()) {
            etIngredientes.setError("Los ingredientes son requeridos");
            etIngredientes.requestFocus();
            return;
        }

        if (pasos.isEmpty()) {
            etPasos.setError("Los pasos son requeridos");
            etPasos.requestFocus();
            return;
        }

        if (categoriaPos == 0) {
            Toast.makeText(this, "Selecciona una categoría", Toast.LENGTH_SHORT).show();
            return;
        }

        String categoria = categorias[categoriaPos];

        if (modoEdicion && recetaEditar != null) {
            // Actualizar receta existente
            recetaEditar.setNombre(nombre);
            recetaEditar.setIngredientes(ingredientes);
            recetaEditar.setPasos(pasos);
            recetaEditar.setCategoria(categoria);
            recetaEditar.setImagenPath(imagenPath);

            int resultado = dbHelper.actualizarReceta(recetaEditar);
            if (resultado > 0) {
                Toast.makeText(this, "Receta actualizada", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            } else {
                Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Crear nueva receta
            Receta nuevaReceta = new Receta(nombre, ingredientes, pasos, categoria, imagenPath);
            long id = dbHelper.insertarReceta(nuevaReceta);

            if (id > 0) {
                Toast.makeText(this, "Receta guardada", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
                overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
            } else {
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void mostrarDialogoCancelar() {
        new AlertDialog.Builder(this, R.style.AlertDialogCustom)
                .setTitle("¿Cancelar?")
                .setMessage("Se perderán los cambios no guardados")
                .setPositiveButton("Sí, salir", (dialog, which) -> {
                    finish();
                    overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
                })
                .setNegativeButton("Continuar editando", null)
                .show();
    }

    private void animarEntrada() {
        View content = findViewById(R.id.scroll_content);
        content.setAlpha(0f);
        content.setTranslationY(50f);
        content.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(300)
                .start();
    }

    private void animarBoton(View v) {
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

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, 
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            switch (requestCode) {
                case PERMISSION_CAMERA:
                    abrirCamara();
                    break;
                case PERMISSION_AUDIO:
                    // Reintentar reconocimiento de voz
                    Toast.makeText(this, "Permiso concedido. Intenta de nuevo.", 
                            Toast.LENGTH_SHORT).show();
                    break;
            }
        } else {
            Toast.makeText(this, "Permiso denegado", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public void onBackPressed() {
        mostrarDialogoCancelar();
    }
}
