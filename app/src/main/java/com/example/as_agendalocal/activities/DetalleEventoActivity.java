package com.example.as_agendalocal.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.as_agendalocal.R;
import com.example.as_agendalocal.db.DBHelper;
import com.example.as_agendalocal.models.Evento;
import com.example.as_agendalocal.utils.SessionManager;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DetalleEventoActivity extends AppCompatActivity implements OnMapReadyCallback {

    TextView tvNombre, tvDescripcion, tvFecha, tvDireccion, tvDetalleClima;
    Button btnInscribirme;
    MaterialToolbar toolbar;
    DBHelper db;
    SessionManager sessionManager;
    int eventoId;

    private GoogleMap mMap;
    private Evento evento;
    private RequestQueue queue;

    String API_INSCRIPCIONES = "https://691e0c08bb52a1db22bcdf87.mockapi.io/api/v1/inscripciones";
    String API_EVENTOS = "https://691e0c08bb52a1db22bcdf87.mockapi.io/api/v1/eventos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle_evento);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DBHelper(this);
        sessionManager = new SessionManager(this);
        queue = Volley.newRequestQueue(this);

        tvNombre = findViewById(R.id.tvDetalleNombre);
        tvDescripcion = findViewById(R.id.tvDetalleDescripcion);
        tvFecha = findViewById(R.id.tvDetalleFecha);
        tvDireccion = findViewById(R.id.tvDetalleDireccion);
        tvDetalleClima = findViewById(R.id.tvDetalleClima);
        btnInscribirme = findViewById(R.id.btnInscribirme);
        toolbar = findViewById(R.id.toolbar);

        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        cargarDatos();
        configurarVisibilidadRol();

        if (sessionManager.getRoleId() == 1) {
            verificarInscripcion();
        }

        btnInscribirme.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                inscribirUsuario();
            }
        });

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        if (evento != null) {
            LatLng ubicacionEvento = new LatLng(evento.getLatitud(), evento.getLongitud());
            mMap.addMarker(new MarkerOptions().position(ubicacionEvento).title(evento.getNombre()));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(ubicacionEvento, 15f));
            mMap.getUiSettings().setAllGesturesEnabled(false);
        }
    }

    private void configurarVisibilidadRol() {
        if (sessionManager.getRoleId() == 2) {
            btnInscribirme.setVisibility(View.GONE);
        } else {
            btnInscribirme.setVisibility(View.VISIBLE);
        }
    }

    private void cargarDatos() {
        Intent intent = getIntent();
        eventoId = intent.getIntExtra("EVENTO_ID", 0);

        evento = new Evento();
        evento.setId(intent.getIntExtra("EVENTO_ID", 0));
        evento.setNombre(intent.getStringExtra("EVENTO_NOMBRE"));
        evento.setDescripcion(intent.getStringExtra("EVENTO_DESC"));
        evento.setFecha_hora(intent.getStringExtra("EVENTO_FECHA"));
        evento.setDireccion_texto(intent.getStringExtra("EVENTO_DIR"));
        evento.setLatitud(intent.getDoubleExtra("EVENTO_LAT", 0));
        evento.setLongitud(intent.getDoubleExtra("EVENTO_LON", 0));
        evento.setNum_participantes(intent.getIntExtra("EVENTO_PARTICIPANTES", 0));

        if (evento.getNombre() == null) {
            Toast.makeText(this, "Error cargando datos del evento", Toast.LENGTH_SHORT).show();
            return;
        }

        tvNombre.setText(evento.getNombre());
        tvDescripcion.setText(evento.getDescripcion());
        tvFecha.setText(evento.getFecha_hora());
        tvDireccion.setText(evento.getDireccion_texto());
        toolbar.setTitle(evento.getNombre());

        // Para el clima, si hay fecha fin, validamos qué día tomar
        // Para simplificar, tomamos siempre la fecha de inicio para el pronóstico
        // Si el usuario quisiera ver el clima de otro día, se necesitaría un selector
        obtenerClima(evento.getLatitud(), evento.getLongitud(), evento.getFecha_hora());
    }

    private void verificarInscripcion() {
        int userId = sessionManager.getUserId();
        String url = API_INSCRIPCIONES + "?id_usuario=" + userId + "&id_evento=" + eventoId;

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    if (response.length() > 0) {
                        btnInscribirme.setText("Ya estás inscrito");
                        btnInscribirme.setEnabled(false);
                        btnInscribirme.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
                    }
                },
                error -> Log.e("DetalleEvento", "Error verificando inscripción: " + error.toString())
        );
        queue.add(request);
    }

    private void inscribirUsuario() {
        btnInscribirme.setEnabled(false);
        int userId = sessionManager.getUserId();

        try {
            JSONObject inscripcion = new JSONObject();
            inscripcion.put("id_usuario", userId);
            inscripcion.put("id_evento", eventoId);

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, API_INSCRIPCIONES, inscripcion,
                    response -> {
                        Toast.makeText(DetalleEventoActivity.this, "¡Te has inscrito exitosamente!", Toast.LENGTH_SHORT).show();
                        btnInscribirme.setText("Inscrito");

                        incrementarContadorEvento();
                    },
                    error -> {
                        Toast.makeText(DetalleEventoActivity.this, "Error al inscribirse", Toast.LENGTH_SHORT).show();
                        btnInscribirme.setEnabled(true);
                    }
            );
            queue.add(request);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void incrementarContadorEvento() {
        int nuevosParticipantes = evento.getNum_participantes() + 1;

        try {
            JSONObject update = new JSONObject();
            update.put("num_participantes", nuevosParticipantes);
            update.put("nombre", evento.getNombre());

            String url = API_EVENTOS + "/" + eventoId;

            JsonObjectRequest updateRequest = new JsonObjectRequest(Request.Method.PUT, url, update,
                    response -> Log.d("DetalleEvento", "Contador actualizado"),
                    error -> Log.e("DetalleEvento", "Error actualizando contador")
            );
            queue.add(updateRequest);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private String parsearFecha(String fechaEvento) {
        try {
            SimpleDateFormat formatoEntrada = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            Date date = formatoEntrada.parse(fechaEvento);

            // Lógica opcional: Si la fecha ya pasó, podríamos tomar "hoy" para ver el clima actual del lugar
            // Pero para un evento, generalmente interesa saber qué clima hará ESE día.
            // Si ya pasó, mostrar el histórico o el clima de ese día pasado (la API gratuita tiene límites en históricos)

            SimpleDateFormat formatoSalida = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
            return formatoSalida.format(date);
        } catch (ParseException e) {
            Log.e("DetalleEvento", "Error al parsear fecha", e);
            return null;
        }
    }

    private void obtenerClima(double lat, double lon, String fechaEvento) {
        String fechaApi = parsearFecha(fechaEvento);
        if (fechaApi == null) {
            tvDetalleClima.setText("Clima: Fecha inválida");
            return;
        }

        // La API toma start_date y end_date.
        // Si la fecha ya pasó hace mucho, la API podría devolver error o vacío en la capa gratuita de forecast.
        // Si la fecha es hoy o futuro cercano (hasta 14 días), devuelve el pronóstico.

        String url = String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&daily=weathercode&start_date=%s&end_date=%s&timezone=auto",
                lat, lon, fechaApi, fechaApi);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest
                (Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            int weatherCode = response.getJSONObject("daily").getJSONArray("weathercode").getInt(0);
                            tvDetalleClima.setText("Clima: " + convertirCodigoClima(weatherCode));
                        } catch (JSONException e) {
                            tvDetalleClima.setText("Clima: No disponible para esta fecha");
                        }
                    }
                }, new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        tvDetalleClima.setText("Clima: No disponible");
                    }
                });

        queue.add(jsonObjectRequest);
    }

    private String convertirCodigoClima(int code) {
        if (code == 0) return "Despejado";
        if (code == 1 || code == 2 || code == 3) return "Parcialmente Nublado";
        if (code == 45 || code == 48) return "Niebla";
        if (code >= 51 && code <= 57) return "Llovizna";
        if (code >= 61 && code <= 67) return "Lluvia";
        if (code >= 71 && code <= 77) return "Nieve";
        if (code >= 80 && code <= 82) return "Lluvia Intensa";
        if (code >= 95 && code <= 99) return "Tormenta Eléctrica";
        return "No disponible";
    }
}