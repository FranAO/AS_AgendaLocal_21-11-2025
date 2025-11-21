package com.example.as_agendalocal.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;
import com.example.as_agendalocal.models.Categoria;
import com.example.as_agendalocal.models.Evento;
import com.example.as_agendalocal.models.Usuario;
import java.util.ArrayList;

public class DBHelper extends SQLiteOpenHelper {

    public DBHelper(@Nullable Context context) {
        super(context, "DBHelper.db", null, 3);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE roles (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT UNIQUE NOT NULL, descripcion TEXT)");
        db.execSQL("CREATE TABLE usuarios (id INTEGER PRIMARY KEY AUTOINCREMENT, correo TEXT UNIQUE, contrasena TEXT, id_rol INTEGER, FOREIGN KEY (id_rol) REFERENCES roles (id))");
        db.execSQL("INSERT OR IGNORE INTO roles (id, nombre, descripcion) VALUES (1, 'Ciudadano', 'Usuario que asiste a eventos')");
        db.execSQL("INSERT OR IGNORE INTO roles (id, nombre, descripcion) VALUES (2, 'Organizador', 'Usuario que crea eventos')");

        db.execSQL("CREATE TABLE categorias (id INTEGER PRIMARY KEY AUTOINCREMENT, nombre TEXT UNIQUE NOT NULL)");
        db.execSQL("INSERT OR IGNORE INTO categorias (nombre) VALUES ('Social')");
        db.execSQL("INSERT OR IGNORE INTO categorias (nombre) VALUES ('Educativo')");
        db.execSQL("INSERT OR IGNORE INTO categorias (nombre) VALUES ('Medio Ambiente')");
        db.execSQL("INSERT OR IGNORE INTO categorias (nombre) VALUES ('Tecnología')");
        db.execSQL("INSERT OR IGNORE INTO categorias (nombre) VALUES ('Deporte')");

        db.execSQL("CREATE TABLE eventos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "id_remoto INTEGER," +
                "nombre TEXT," +
                "descripcion TEXT," +
                "fecha_hora TEXT," +
                "fecha_fin TEXT," +
                "latitud REAL," +
                "longitud REAL," +
                "direccion_texto TEXT," +
                "id_organizador INTEGER," +
                "id_categoria INTEGER," +
                "num_participantes INTEGER," +
                "estado INTEGER DEFAULT 0)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS eventos");
        db.execSQL("DROP TABLE IF EXISTS categorias");
        db.execSQL("DROP TABLE IF EXISTS usuarios");
        db.execSQL("DROP TABLE IF EXISTS roles");
        onCreate(db);
    }

    public Usuario login(String correo, String contrasena) {
        SQLiteDatabase db = this.getReadableDatabase();
        Usuario usuario = null;
        Cursor cursor = db.rawQuery("SELECT * FROM usuarios WHERE correo = ? AND contrasena = ?", new String[]{correo, contrasena});
        if (cursor.moveToFirst()) {
            usuario = new Usuario();
            usuario.setId(cursor.getInt(0));
            usuario.setCorreo(cursor.getString(1));
            usuario.setContrasena(cursor.getString(2));
            usuario.setId_rol(cursor.getInt(3));
        }
        cursor.close();
        return usuario;
    }

    public boolean insertarUsuario(String correo, String contrasena, int idRol) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("correo", correo);
        values.put("contrasena", contrasena);
        values.put("id_rol", idRol);
        long resultado = db.insert("usuarios", null, values);
        return resultado != -1;
    }

    public ArrayList<Categoria> obtenerCategorias() {
        ArrayList<Categoria> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM categorias", null);
        if(cursor.moveToFirst()) {
            do{
                Categoria cat = new Categoria();
                cat.setId(cursor.getInt(0));
                cat.setNombre(cursor.getString(1));
                lista.add(cat);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    public void guardarEventoLocal(Evento e) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("id_remoto", e.getId_remoto());
        values.put("nombre", e.getNombre());
        values.put("descripcion", e.getDescripcion());
        values.put("fecha_hora", e.getFecha_hora());
        values.put("fecha_fin", e.getFecha_fin());
        values.put("latitud", e.getLatitud());
        values.put("longitud", e.getLongitud());
        values.put("direccion_texto", e.getDireccion_texto());
        values.put("id_organizador", e.getId_organizador());
        values.put("id_categoria", e.getId_categoria());
        values.put("num_participantes", e.getNum_participantes());
        values.put("estado", e.getEstado());

        db.insert("eventos", null, values);
    }

    public ArrayList<Evento> obtenerEventosPendientes() {
        ArrayList<Evento> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM eventos WHERE estado = 0", null);
        if (cursor.moveToFirst()) {
            do {
                lista.add(mapearEvento(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    public void marcarEventoSincronizado(int idLocal, int idRemoto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("estado", 1);
        values.put("id_remoto", idRemoto);
        db.update("eventos", values, "id = ?", new String[]{String.valueOf(idLocal)});
    }

    public ArrayList<Evento> obtenerTodosEventosLocales() {
        ArrayList<Evento> lista = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM eventos ORDER BY id DESC", null);
        if (cursor.moveToFirst()) {
            do {
                lista.add(mapearEvento(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return lista;
    }

    public void limpiarCacheSincronizados() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("eventos", "estado = 1", null);
    }

    private Evento mapearEvento(Cursor cursor) {
        Evento e = new Evento();
        e.setId(cursor.getInt(0));
        e.setId_remoto(cursor.getInt(1));
        e.setNombre(cursor.getString(2));
        e.setDescripcion(cursor.getString(3));
        e.setFecha_hora(cursor.getString(4));
        e.setFecha_fin(cursor.getString(5));
        e.setLatitud(cursor.getDouble(6));
        e.setLongitud(cursor.getDouble(7));
        e.setDireccion_texto(cursor.getString(8));
        e.setId_organizador(cursor.getInt(9));
        e.setId_categoria(cursor.getInt(10));
        e.setNum_participantes(cursor.getInt(11));
        e.setEstado(cursor.getInt(12));
        return e;
    }
}