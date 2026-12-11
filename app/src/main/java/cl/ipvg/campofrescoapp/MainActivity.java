package cl.ipvg.campofrescoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etUsuario, etPassword;
    private Button btnIngresar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etUsuario = findViewById(R.id.etUsuario);
        etPassword = findViewById(R.id.etPassword);
        btnIngresar = findViewById(R.id.btnIngresar);

        btnIngresar.setOnClickListener(v -> {
            String usuario = etUsuario.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (usuario.isEmpty()) {
                etUsuario.setError("Ingresa tu usuario");
                return;
            }
            if (password.length() < 4) {
                etPassword.setError("Mínimo 4 caracteres");
                return;
            }

            Toast.makeText(this, "Bienvenido a Campo Fresco, " + usuario, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(MainActivity.this, catalogoActivity.class);
            intent.putExtra("CLIENTE", usuario);
            startActivity(intent);
            finish();
        });
    }
}