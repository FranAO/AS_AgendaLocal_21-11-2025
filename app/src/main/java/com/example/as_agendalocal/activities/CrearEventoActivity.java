package com.example.as_agendalocal.activities;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.StrictMode;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.as_agendalocal.R;
import com.example.as_agendalocal.db.DBHelper;
import com.example.as_agendalocal.models.Categoria;
import com.example.as_agendalocal.models.Evento;
import com.example.as_agendalocal.utils.SessionManager;
import com.google.android.material.appbar.MaterialToolbar;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class CrearEventoActivity extends AppCompatActivity {

    EditText edtNombre, edtDescripcion, edtFechaInicio, edtFechaFin, edtDireccion, edtLatitud, edtLongitud;
    AutoCompleteTextView spinnerCategorias;
    Button btnGuardarEvento, btnSeleccionarMapa;
    MaterialToolbar toolbar;

    DBHelper db;
    SessionManager sessionManager;
    ArrayList<Categoria> listaCategorias;
    Categoria categoriaSeleccionada;
    Evento eventoExistente = null;

    ActivityResultLauncher<Intent> mapResultLauncher;
    Calendar calendarioInicio = Calendar.getInstance();
    Calendar calendarioFin = Calendar.getInstance();

    String API_URL = "https://691e0c08bb52a1db22bcdf87.mockapi.io/api/v1/eventos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_crear_evento);

        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DBHelper(this);
        sessionManager = new SessionManager(this);

        toolbar = findViewById(R.id.toolbar);
        edtNombre = findViewById(R.id.edtEventoNombre);
        edtDescripcion = findViewById(R.id.edtEventoDescripcion);
        edtFechaInicio = findViewById(R.id.edtEventoFecha);
        edtFechaFin = findViewById(R.id.edtEventoFechaFin);
        edtDireccion = findViewById(R.id.edtEventoDireccion);
        edtLatitud = findViewById(R.id.edtEventoLatitud);
        edtLongitud = findViewById(R.id.edtEventoLongitud);
        spinnerCategorias = findViewById(R.id.spinnerCategorias);
        btnGuardarEvento = findViewById(R.id.btnGuardarEvento);
        btnSeleccionarMapa = findViewById(R.id.btnSeleccionarMapa);

        cargarCategorias();
        configurarSelectorFecha(edtFechaInicio, calendarioInicio);
        configurarSelectorFecha(edtFechaFin, calendarioFin);

        int eventoId = getIntent().getIntExtra("EVENTO_ID", 0);
        if (eventoId > 0) {
            eventoExistente = new Evento();
            eventoExistente.setId(eventoId);
            eventoExistente.setNombre(getIntent().getStringExtra("EVENTO_NOMBRE"));
            eventoExistente.setDescripcion(getIntent().getStringExtra("EVENTO_DESC"));
            eventoExistente.setFecha_hora(getIntent().getStringExtra("EVENTO_FECHA"));
            eventoExistente.setFecha_fin(getIntent().getStringExtra("EVENTO_FECHA_FIN"));
            eventoExistente.setDireccion_texto(getIntent().getStringExtra("EVENTO_DIR"));
            eventoExistente.setLatitud(getIntent().getDoubleExtra("EVENTO_LAT", 0));
            eventoExistente.setLongitud(getIntent().getDoubleExtra("EVENTO_LON", 0));
            eventoExistente.setId_categoria(getIntent().getIntExtra("EVENTO_CAT", 0));
            eventoExistente.setId_organizador(getIntent().getIntExtra("EVENTO_ORG", 0));
            eventoExistente.setNum_participantes(getIntent().getIntExtra("EVENTO_PARTICIPANTES", 0));

            poblarCampos(eventoExistente);
            toolbar.setTitle("Editar Evento");
            btnGuardarEvento.setText("Guardar Cambios");
        }

        mapResultLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        double lat = result.getData().getDoubleExtra("LATITUD", 0.0);
                        double lon = result.getData().getDoubleExtra("LONGITUD", 0.0);
                        String dir = result.getData().getStringExtra("DIRECCION_TEXTO");
                        edtLatitud.setText(String.valueOf(lat));
                        edtLongitud.setText(String.valueOf(lon));
                        edtDireccion.setText(dir);
                    }
                });

        btnSeleccionarMapa.setOnClickListener(v -> {
            Intent intent = new Intent(CrearEventoActivity.this, SeleccionarUbicacionActivity.class);
            intent.putExtra("DIRECCION_BUSCADA", edtDireccion.getText().toString());
            mapResultLauncher.launch(intent);
        });

        btnGuardarEvento.setOnClickListener(v -> procesarGuardado());
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void poblarCampos(Evento evento) {
        edtNombre.setText(evento.getNombre());
        edtDescripcion.setText(evento.getDescripcion());
        edtFechaInicio.setText(evento.getFecha_hora());

        if (evento.getFecha_fin() != null && !evento.getFecha_fin().equals("null")) {
            edtFechaFin.setText(evento.getFecha_fin());
        }
        edtDireccion.setText(evento.getDireccion_texto());
        edtLatitud.setText(String.valueOf(evento.getLatitud()));
        edtLongitud.setText(String.valueOf(evento.getLongitud()));

        for (Categoria cat : listaCategorias) {
            if (cat.getId() == evento.getId_categoria()) {
                spinnerCategorias.setText(cat.getNombre(), false);
                categoriaSeleccionada = cat;
                break;
            }
        }
    }

    private void configurarSelectorFecha(EditText editText, Calendar calendar) {
        DatePickerDialog.OnDateSetListener dateSetListener = (view, year, month, dayOfMonth) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            mostrarSelectorHora(editText, calendar);
        };
        editText.setOnClickListener(v -> new DatePickerDialog(CrearEventoActivity.this, dateSetListener,
                calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show());
    }

    private void mostrarSelectorHora(EditText editText, Calendar calendar) {
        TimePickerDialog.OnTimeSetListener timeSetListener = (view, hourOfDay, minute) -> {
            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendar.set(Calendar.MINUTE, minute);
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
            editText.setText(sdf.format(calendar.getTime()));
        };
        new TimePickerDialog(CrearEventoActivity.this, timeSetListener,
                calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true).show();
    }

    private void cargarCategorias() {
        listaCategorias = db.obtenerCategorias();
        ArrayAdapter<Categoria> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, listaCategorias);
        spinnerCategorias.setAdapter(adapter);
        spinnerCategorias.setOnItemClickListener((parent, view, position, id) ->
                categoriaSeleccionada = (Categoria) parent.getItemAtPosition(position)
        );
    }

    private boolean hayInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        Network network = cm.getActiveNetwork();
        if (network == null) return false;
        NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
        return capabilities != null && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
    }

    private void procesarGuardado() {
        String nombre = edtNombre.getText().toString().trim();
        String descripcion = edtDescripcion.getText().toString().trim();
        String fechaInicio = edtFechaInicio.getText().toString().trim();
        String fechaFin = edtFechaFin.getText().toString().trim();
        String direccion = edtDireccion.getText().toString().trim();
        String latStr = edtLatitud.getText().toString().trim();
        String lonStr = edtLongitud.getText().toString().trim();

        if (nombre.isEmpty() || fechaInicio.isEmpty() || fechaFin.isEmpty() || direccion.isEmpty() || latStr.isEmpty()) {
            Toast.makeText(this, "Complete los campos obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }
        if (categoriaSeleccionada == null) {
            Toast.makeText(this, "Seleccione una categoría", Toast.LENGTH_SHORT).show();
            return;
        }

        Evento nuevoEvento = new Evento();
        if (eventoExistente != null) {
            nuevoEvento.setId(eventoExistente.getId());
            nuevoEvento.setId_remoto(eventoExistente.getId_remoto());
        }

        nuevoEvento.setNombre(nombre);
        nuevoEvento.setDescripcion(descripcion);
        nuevoEvento.setFecha_hora(fechaInicio);
        nuevoEvento.setFecha_fin(fechaFin);
        nuevoEvento.setDireccion_texto(direccion);
        nuevoEvento.setLatitud(Double.parseDouble(latStr));
        nuevoEvento.setLongitud(Double.parseDouble(lonStr));
        nuevoEvento.setId_categoria(categoriaSeleccionada.getId());
        nuevoEvento.setId_organizador(sessionManager.getUserId());
        nuevoEvento.setNum_participantes(eventoExistente != null ? eventoExistente.getNum_participantes() : 0);

        if (hayInternet()) {
            if (enviarApi(nuevoEvento)) {
                Toast.makeText(this, "Evento guardado en la Nube", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                guardarLocalmente(nuevoEvento);
            }
        } else {
            guardarLocalmente(nuevoEvento);
        }
    }

    private void guardarLocalmente(Evento e) {
        e.setEstado(0);
        e.setId_remoto(0);
        db.guardarEventoLocal(e);
        Toast.makeText(this, "Guardado Localmente (Offline). Se subirá al detectar internet.", Toast.LENGTH_LONG).show();
        finish();
    }

    private boolean enviarApi(Evento e) {
        try {
            String endpoint = API_URL;
            String method = "POST";
            if (eventoExistente != null && eventoExistente.getId_remoto() > 0) {
                method = "PUT";
                endpoint = API_URL + "/" + eventoExistente.getId_remoto();
            }
            URL url = new URL(endpoint);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod(method);
            con.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            con.setDoOutput(true);
            con.setConnectTimeout(3000);

            JSONObject json = new JSONObject();
            json.put("nombre", e.getNombre());
            json.put("descripcion", e.getDescripcion());
            json.put("fecha_hora", e.getFecha_hora());
            json.put("fecha_fin", e.getFecha_fin());
            json.put("latitud", e.getLatitud());
            json.put("longitud", e.getLongitud());
            json.put("direccion_texto", e.getDireccion_texto());
            json.put("id_categoria", e.getId_categoria());
            json.put("id_organizador", e.getId_organizador());
            json.put("num_participantes", e.getNum_participantes());

            try (OutputStream os = con.getOutputStream()) {
                byte[] input = json.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }
            int responseCode = con.getResponseCode();
            return (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED);
        } catch (Exception ex) {
            return false;
        }
    }
}