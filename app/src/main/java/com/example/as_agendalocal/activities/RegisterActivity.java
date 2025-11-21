package com.example.as_agendalocal.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.as_agendalocal.R;
import com.example.as_agendalocal.db.DBHelper;
import com.example.as_agendalocal.models.Usuario;
import com.example.as_agendalocal.utils.SessionManager;
import com.google.android.material.card.MaterialCardView;

public class RegisterActivity extends AppCompatActivity {

    EditText edtEmail, edtPassword, edtPasswordConfirm;
    Button btnRegister;
    TextView tvGoToLogin;

    MaterialCardView cardCiudadano, cardOrganizador;
    RadioButton rbCiudadano, rbOrganizador;

    DBHelper db;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = new DBHelper(this);
        sessionManager = new SessionManager(this);

        edtEmail = findViewById(R.id.edtRegisterEmail);
        edtPassword = findViewById(R.id.edtRegisterPassword);
        edtPasswordConfirm = findViewById(R.id.edtRegisterPasswordConfirm);
        btnRegister = findViewById(R.id.btnRegister);
        tvGoToLogin = findViewById(R.id.tvGoToLogin);

        cardCiudadano = findViewById(R.id.cardCiudadano);
        cardOrganizador = findViewById(R.id.cardOrganizador);
        rbCiudadano = findViewById(R.id.rbCiudadano);
        rbOrganizador = findViewById(R.id.rbOrganizador);

        View.OnClickListener listenerCiudadano = v -> {
            rbCiudadano.setChecked(true);
            rbOrganizador.setChecked(false);
        };

        View.OnClickListener listenerOrganizador = v -> {
            rbOrganizador.setChecked(true);
            rbCiudadano.setChecked(false);
        };

        cardCiudadano.setOnClickListener(listenerCiudadano);
        rbCiudadano.setOnClickListener(listenerCiudadano);

        cardOrganizador.setOnClickListener(listenerOrganizador);
        rbOrganizador.setOnClickListener(listenerOrganizador);

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intentarRegistro();
            }
        });

        tvGoToLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void intentarRegistro() {
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString().trim();
        String passwordConfirm = edtPasswordConfirm.getText().toString().trim();

        if (email.isEmpty() | password.isEmpty()) {
            Toast.makeText(this, "Email y contraseña son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!password.equals(passwordConfirm)) {
            Toast.makeText(this, "Las contraseñas no coinciden", Toast.LENGTH_SHORT).show();
            return;
        }

        int idRol;

        if (rbCiudadano.isChecked()) {
            idRol = 1;
        } else if (rbOrganizador.isChecked()) {
            idRol = 2;
        } else {
            Toast.makeText(this, "Debe seleccionar un rol", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean exito = db.insertarUsuario(email, password, idRol);

        if (!exito) {
            Toast.makeText(this, "Error: El correo ya está registrado", Toast.LENGTH_SHORT).show();
            return;
        }

        Usuario usuarioRegistrado = db.login(email, password);

        if (usuarioRegistrado == null) {
            Toast.makeText(this, "Error fatal al registrar", Toast.LENGTH_SHORT).show();
            return;
        }

        sessionManager.guardarSesion(usuarioRegistrado.getId(), usuarioRegistrado.getId_rol());

        Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}