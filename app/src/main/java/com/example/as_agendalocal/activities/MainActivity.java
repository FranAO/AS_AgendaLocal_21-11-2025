package com.example.as_agendalocal.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.as_agendalocal.R;
import com.example.as_agendalocal.adapters.EventoAdapter;
import com.example.as_agendalocal.db.DBHelper;
import com.example.as_agendalocal.models.Evento;
import com.example.as_agendalocal.utils.SessionManager;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    RecyclerView recyclerEventos;
    ExtendedFloatingActionButton fabCrearEvento;
    LinearLayout layoutEmpty;
    SessionManager sessionManager;
    EventoAdapter adapter;
    ArrayList<Evento> listaEventos;
    DBHelper db;

    String API_URL = "https://691e0c08bb52a1db22bcdf87.mockapi.io/api/v1/eventos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        com.google.android.material.appbar.MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        db = new DBHelper(this);
        sessionManager = new SessionManager(this);

        recyclerEventos = findViewById(R.id.recyclerEventos);
        fabCrearEvento = findViewById(R.id.fabCrearEvento);
        layoutEmpty = findViewById(R.id.layoutEmpty);

        recyclerEventos.setLayoutManager(new LinearLayoutManager(this));

        listaEventos = new ArrayList<>();
        adapter = new EventoAdapter(this, listaEventos, sessionManager);
        recyclerEventos.setAdapter(adapter);

        configurarVisibilidadRol();

        fabCrearEvento.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CrearEventoActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        sincronizarPendientes();
        cargarEventos();
    }

    private void configurarVisibilidadRol() {
        int idRol = sessionManager.getRoleId();
        if (idRol == 2) {
            fabCrearEvento.setVisibility(View.VISIBLE);
        } else {
            fabCrearEvento.setVisibility(View.GONE);
        }
    }

    private void sincronizarPendientes() {
        ArrayList<Evento> pendientes = db.obtenerEventosPendientes();
        if (!pendientes.isEmpty()) {
            Toast.makeText(this, "Sincronizando " + pendientes.size() + " pendientes...", Toast.LENGTH_SHORT).show();
            for (Evento e : pendientes) {
                int nuevoIdRemoto = enviarApi(e);
                if (nuevoIdRemoto > 0) {
                    db.marcarEventoSincronizado(e.getId(), nuevoIdRemoto);
                }
            }
            Toast.makeText(this, "Sincronización completada", Toast.LENGTH_SHORT).show();
        }
    }

    private int enviarApi(Evento e) {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            con.setDoOutput(true);

            JSONObject json = new JSONObject();
            json.put("nombre", e.getNombre());
            json.put("descripcion", e.getDescripcion());
            json.put("fecha_hora", e.getFecha_hora());
            json.put("fecha_fin", e.getFecha_fin());
            json.put("latitud", e.getLatitud());
            json.put("longitud", e.getLongitud());
            json.put("direccion_texto", e.getDireccion_texto());
            json.put("id_organizador", e.getId_organizador());
            json.put("id_categoria", e.getId_categoria());
            json.put("num_participantes", e.getNum_participantes());

            try (OutputStream os = con.getOutputStream()) {
                byte[] input = json.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_CREATED || responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                StringBuilder respuesta = new StringBuilder();
                String linea;
                while ((linea = reader.readLine()) != null) {
                    respuesta.append(linea);
                }
                JSONObject responseJson = new JSONObject(respuesta.toString());
                return responseJson.optInt("id", 0);
            }
            return 0;
        } catch (Exception ex) {
            return 0;
        }
    }

    private void cargarEventos() {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(2000);

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(con.getInputStream()));
                StringBuilder respuesta = new StringBuilder();
                String linea;

                while ((linea = reader.readLine()) != null) {
                    respuesta.append(linea);
                }

                JSONArray array = new JSONArray(respuesta.toString());

                db.limpiarCacheSincronizados();

                for (int i = 0; i < array.length(); i++) {
                    JSONObject obj = array.getJSONObject(i);
                    Evento evento = new Evento();

                    evento.setId_remoto(obj.optInt("id"));
                    evento.setNombre(obj.optString("nombre"));
                    evento.setDescripcion(obj.optString("descripcion"));
                    evento.setFecha_hora(obj.optString("fecha_hora"));
                    evento.setFecha_fin(obj.optString("fecha_fin"));
                    evento.setLatitud(obj.optDouble("latitud"));
                    evento.setLongitud(obj.optDouble("longitud"));
                    evento.setDireccion_texto(obj.optString("direccion_texto"));
                    evento.setId_organizador(obj.optInt("id_organizador"));
                    evento.setId_categoria(obj.optInt("id_categoria"));
                    evento.setNum_participantes(obj.optInt("num_participantes", 0));
                    evento.setEstado(1);

                    db.guardarEventoLocal(evento);
                }
            }
        } catch (Exception e) {
            Toast.makeText(this, "Modo Offline", Toast.LENGTH_SHORT).show();
        }

        actualizarListaDesdeDB();
    }

    private void actualizarListaDesdeDB() {
        runOnUiThread(() -> {
            listaEventos.clear();
            listaEventos.addAll(db.obtenerTodosEventosLocales());
            adapter.notifyDataSetChanged();

            if (listaEventos.isEmpty()) {
                if(layoutEmpty != null) layoutEmpty.setVisibility(View.VISIBLE);
            } else {
                if(layoutEmpty != null) layoutEmpty.setVisibility(View.GONE);
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_logout) {
            sessionManager.cerrarSesion();
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}