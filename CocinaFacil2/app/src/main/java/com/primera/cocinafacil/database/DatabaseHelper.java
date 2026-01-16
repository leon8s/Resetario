package com.primera.cocinafacil.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.primera.cocinafacil.models.Receta;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Información de la base de datos
    private static final String DATABASE_NAME = "cocinafacil.db";
    private static final int DATABASE_VERSION = 1;

    // Nombre de la tabla y columnas
    public static final String TABLE_RECETAS = "recetas";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NOMBRE = "nombre";
    public static final String COLUMN_INGREDIENTES = "ingredientes";
    public static final String COLUMN_PASOS = "pasos";
    public static final String COLUMN_CATEGORIA = "categoria";
    public static final String COLUMN_IMAGEN_PATH = "imagen_path";
    public static final String COLUMN_FAVORITO = "favorito";
    public static final String COLUMN_FECHA_CREACION = "fecha_creacion";

    // SQL para crear la tabla
    private static final String SQL_CREATE_TABLE =
            "CREATE TABLE " + TABLE_RECETAS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_NOMBRE + " TEXT NOT NULL, " +
                    COLUMN_INGREDIENTES + " TEXT, " +
                    COLUMN_PASOS + " TEXT, " +
                    COLUMN_CATEGORIA + " TEXT, " +
                    COLUMN_IMAGEN_PATH + " TEXT, " +
                    COLUMN_FAVORITO + " INTEGER DEFAULT 0, " +
                    COLUMN_FECHA_CREACION + " INTEGER" +
                    ")";

    // Singleton instance
    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_TABLE);
        // Insertar recetas de ejemplo
        insertarRecetasEjemplo(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RECETAS);
        onCreate(db);
    }

    // ==================== OPERACIONES CRUD ====================

    // ALTA - Insertar nueva receta
    public long insertarReceta(Receta receta) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_NOMBRE, receta.getNombre());
        values.put(COLUMN_INGREDIENTES, receta.getIngredientes());
        values.put(COLUMN_PASOS, receta.getPasos());
        values.put(COLUMN_CATEGORIA, receta.getCategoria());
        values.put(COLUMN_IMAGEN_PATH, receta.getImagenPath());
        values.put(COLUMN_FAVORITO, receta.isFavorito() ? 1 : 0);
        values.put(COLUMN_FECHA_CREACION, System.currentTimeMillis());

        long id = db.insert(TABLE_RECETAS, null, values);
        db.close();
        return id;
    }

    // CONSULTA - Obtener todas las recetas
    public List<Receta> obtenerTodasLasRecetas() {
        List<Receta> recetas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        String query = "SELECT * FROM " + TABLE_RECETAS + 
                       " ORDER BY " + COLUMN_FECHA_CREACION + " DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Receta receta = cursorToReceta(cursor);
                recetas.add(receta);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return recetas;
    }

    // CONSULTA - Obtener receta por ID
    public Receta obtenerRecetaPorId(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Receta receta = null;

        String query = "SELECT * FROM " + TABLE_RECETAS + 
                       " WHERE " + COLUMN_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(id)});

        if (cursor.moveToFirst()) {
            receta = cursorToReceta(cursor);
        }
        cursor.close();
        db.close();
        return receta;
    }

    // CONSULTA - Buscar recetas por nombre
    public List<Receta> buscarRecetasPorNombre(String nombre) {
        List<Receta> recetas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_RECETAS + 
                       " WHERE " + COLUMN_NOMBRE + " LIKE ? " +
                       " ORDER BY " + COLUMN_FECHA_CREACION + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{"%" + nombre + "%"});

        if (cursor.moveToFirst()) {
            do {
                Receta receta = cursorToReceta(cursor);
                recetas.add(receta);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return recetas;
    }

    // CONSULTA - Obtener recetas por categoría
    public List<Receta> obtenerRecetasPorCategoria(String categoria) {
        List<Receta> recetas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_RECETAS + 
                       " WHERE " + COLUMN_CATEGORIA + " = ? " +
                       " ORDER BY " + COLUMN_FECHA_CREACION + " DESC";
        Cursor cursor = db.rawQuery(query, new String[]{categoria});

        if (cursor.moveToFirst()) {
            do {
                Receta receta = cursorToReceta(cursor);
                recetas.add(receta);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return recetas;
    }

    // CONSULTA - Obtener recetas favoritas
    public List<Receta> obtenerRecetasFavoritas() {
        List<Receta> recetas = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT * FROM " + TABLE_RECETAS + 
                       " WHERE " + COLUMN_FAVORITO + " = 1 " +
                       " ORDER BY " + COLUMN_FECHA_CREACION + " DESC";
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                Receta receta = cursorToReceta(cursor);
                recetas.add(receta);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return recetas;
    }

    // CAMBIO - Actualizar receta
    public int actualizarReceta(Receta receta) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOMBRE, receta.getNombre());
        values.put(COLUMN_INGREDIENTES, receta.getIngredientes());
        values.put(COLUMN_PASOS, receta.getPasos());
        values.put(COLUMN_CATEGORIA, receta.getCategoria());
        values.put(COLUMN_IMAGEN_PATH, receta.getImagenPath());
        values.put(COLUMN_FAVORITO, receta.isFavorito() ? 1 : 0);

        int rowsAffected = db.update(TABLE_RECETAS, values, 
                COLUMN_ID + " = ?", new String[]{String.valueOf(receta.getId())});
        db.close();
        return rowsAffected;
    }

    // CAMBIO - Actualizar estado de favorito
    public int actualizarFavorito(int id, boolean favorito) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_FAVORITO, favorito ? 1 : 0);

        int rowsAffected = db.update(TABLE_RECETAS, values, 
                COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rowsAffected;
    }

    // BAJA - Eliminar receta
    public int eliminarReceta(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rowsDeleted = db.delete(TABLE_RECETAS, 
                COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rowsDeleted;
    }

    // Obtener todas las categorías únicas
    public List<String> obtenerCategorias() {
        List<String> categorias = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String query = "SELECT DISTINCT " + COLUMN_CATEGORIA + 
                       " FROM " + TABLE_RECETAS + 
                       " WHERE " + COLUMN_CATEGORIA + " IS NOT NULL " +
                       " ORDER BY " + COLUMN_CATEGORIA;
        Cursor cursor = db.rawQuery(query, null);

        if (cursor.moveToFirst()) {
            do {
                String categoria = cursor.getString(0);
                if (categoria != null && !categoria.isEmpty()) {
                    categorias.add(categoria);
                }
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return categorias;
    }

    // Contar total de recetas
    public int contarRecetas() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_RECETAS;
        Cursor cursor = db.rawQuery(query, null);
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // Contar favoritos
    public int contarFavoritos() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_RECETAS + 
                       " WHERE " + COLUMN_FAVORITO + " = 1";
        Cursor cursor = db.rawQuery(query, null);
        
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return count;
    }

    // ==================== MÉTODOS AUXILIARES ====================

    // Convertir cursor a objeto Receta
    private Receta cursorToReceta(Cursor cursor) {
        Receta receta = new Receta();
        receta.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
        receta.setNombre(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOMBRE)));
        receta.setIngredientes(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INGREDIENTES)));
        receta.setPasos(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PASOS)));
        receta.setCategoria(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CATEGORIA)));
        receta.setImagenPath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGEN_PATH)));
        receta.setFavorito(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FAVORITO)) == 1);
        receta.setFechaCreacion(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_FECHA_CREACION)));
        return receta;
    }

    // Insertar recetas de ejemplo
    private void insertarRecetasEjemplo(SQLiteDatabase db) {
        // Receta 1: Tacos al Pastor
        ContentValues values1 = new ContentValues();
        values1.put(COLUMN_NOMBRE, "Tacos al Pastor");
        values1.put(COLUMN_INGREDIENTES, "• 500g de carne de cerdo\n• 3 chiles guajillo\n• 2 chiles ancho\n• 1/4 de piña\n• Cebolla\n• Cilantro\n• Tortillas de maíz\n• Sal y pimienta");
        values1.put(COLUMN_PASOS, "1. Remojar los chiles en agua caliente por 20 minutos.\n\n2. Licuar los chiles con un poco de agua, ajo y especias.\n\n3. Marinar la carne en la salsa por al menos 2 horas.\n\n4. Cocinar la carne a fuego medio hasta dorar.\n\n5. Cortar la piña en cubos y dorarla.\n\n6. Servir en tortillas con cebolla, cilantro y piña.");
        values1.put(COLUMN_CATEGORIA, "Carnes");
        values1.put(COLUMN_FAVORITO, 1);
        values1.put(COLUMN_FECHA_CREACION, System.currentTimeMillis());
        db.insert(TABLE_RECETAS, null, values1);

        // Receta 2: Flan Napolitano
        ContentValues values2 = new ContentValues();
        values2.put(COLUMN_NOMBRE, "Flan Napolitano");
        values2.put(COLUMN_INGREDIENTES, "• 1 lata de leche condensada\n• 1 lata de leche evaporada\n• 5 huevos\n• 1 cucharadita de vainilla\n• 1 taza de azúcar para el caramelo\n• 200g de queso crema");
        values2.put(COLUMN_PASOS, "1. Preparar el caramelo derritiendo el azúcar a fuego medio.\n\n2. Verter el caramelo en el molde y dejar enfriar.\n\n3. Licuar todos los ingredientes hasta obtener una mezcla homogénea.\n\n4. Verter la mezcla en el molde con caramelo.\n\n5. Hornear a baño maría a 180°C por 1 hora.\n\n6. Dejar enfriar y refrigerar por 4 horas antes de desmoldar.");
        values2.put(COLUMN_CATEGORIA, "Postres");
        values2.put(COLUMN_FAVORITO, 1);
        values2.put(COLUMN_FECHA_CREACION, System.currentTimeMillis() - 1000);
        db.insert(TABLE_RECETAS, null, values2);

        // Receta 3: Agua de Horchata
        ContentValues values3 = new ContentValues();
        values3.put(COLUMN_NOMBRE, "Agua de Horchata");
        values3.put(COLUMN_INGREDIENTES, "• 1 taza de arroz\n• 1 raja de canela\n• 1 lata de leche evaporada\n• 1 taza de azúcar\n• 2 litros de agua\n• Hielo");
        values3.put(COLUMN_PASOS, "1. Remojar el arroz con la canela en 1 litro de agua durante la noche.\n\n2. Licuar el arroz remojado con su agua hasta obtener una mezcla fina.\n\n3. Colar la mezcla usando un colador fino o manta de cielo.\n\n4. Agregar el resto del agua, la leche evaporada y el azúcar.\n\n5. Mezclar bien y refrigerar.\n\n6. Servir con hielo y una pizca de canela.");
        values3.put(COLUMN_CATEGORIA, "Bebidas");
        values3.put(COLUMN_FAVORITO, 0);
        values3.put(COLUMN_FECHA_CREACION, System.currentTimeMillis() - 2000);
        db.insert(TABLE_RECETAS, null, values3);

        // Receta 4: Ensalada César
        ContentValues values4 = new ContentValues();
        values4.put(COLUMN_NOMBRE, "Ensalada César");
        values4.put(COLUMN_INGREDIENTES, "• 1 lechuga romana\n• 100g de queso parmesano\n• Crutones\n• Pechuga de pollo\n• Aderezo César\n• Sal y pimienta");
        values4.put(COLUMN_PASOS, "1. Lavar y cortar la lechuga en trozos.\n\n2. Cocinar la pechuga de pollo a la plancha y cortarla en tiras.\n\n3. Preparar los crutones dorándolos en mantequilla.\n\n4. Mezclar la lechuga con el aderezo.\n\n5. Agregar el pollo, crutones y queso parmesano rallado.\n\n6. Servir inmediatamente.");
        values4.put(COLUMN_CATEGORIA, "Ensaladas");
        values4.put(COLUMN_FAVORITO, 0);
        values4.put(COLUMN_FECHA_CREACION, System.currentTimeMillis() - 3000);
        db.insert(TABLE_RECETAS, null, values4);

        // Receta 5: Sopa de Tortilla
        ContentValues values5 = new ContentValues();
        values5.put(COLUMN_NOMBRE, "Sopa de Tortilla");
        values5.put(COLUMN_INGREDIENTES, "• 6 tortillas de maíz\n• 4 jitomates\n• 1/4 de cebolla\n• 2 dientes de ajo\n• 1 litro de caldo de pollo\n• Chile pasilla\n• Crema\n• Queso fresco\n• Aguacate");
        values5.put(COLUMN_PASOS, "1. Cortar las tortillas en tiras y freírlas hasta que estén crujientes.\n\n2. Asar los jitomates, cebolla y ajo.\n\n3. Licuar los ingredientes asados con un poco de caldo.\n\n4. Freír la salsa en una olla y agregar el resto del caldo.\n\n5. Cocinar por 15 minutos a fuego medio.\n\n6. Servir con las tiras de tortilla, crema, queso y aguacate.");
        values5.put(COLUMN_CATEGORIA, "Sopas");
        values5.put(COLUMN_FAVORITO, 0);
        values5.put(COLUMN_FECHA_CREACION, System.currentTimeMillis() - 4000);
        db.insert(TABLE_RECETAS, null, values5);
    }
}
