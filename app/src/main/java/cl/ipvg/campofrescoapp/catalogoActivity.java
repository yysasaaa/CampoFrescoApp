package cl.ipvg.campofrescoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class catalogoActivity extends AppCompatActivity {

    private String usuarioActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo);

        usuarioActual = getIntent().getStringExtra("USUARIO");
        if (usuarioActual == null) usuarioActual = "Cliente";

        TextView tvBienvenida = findViewById(R.id.tvBienvenida);
        tvBienvenida.setText("Hola " + usuarioActual + " - Ofertas de Hoy");

        Button btnIrPedido = findViewById(R.id.btnIrPedido);
        Button btnVerHistorial = findViewById(R.id.btnVerHistorial);

        btnIrPedido.setOnClickListener(v -> {
            Intent intent = new Intent(catalogoActivity.this, pedidoActivity.class);
            intent.putExtra("USUARIO", usuarioActual);
            startActivity(intent);
        });

        btnVerHistorial.setOnClickListener(v -> {
            Intent intent = new Intent(catalogoActivity.this, HistorialActivity.class);
            intent.putExtra("USUARIO", usuarioActual);
            startActivity(intent);
        });
    }
}