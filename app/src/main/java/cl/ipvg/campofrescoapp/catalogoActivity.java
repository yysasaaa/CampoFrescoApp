package cl.ipvg.campofrescoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class catalogoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalogo);

        TextView tvBienvenida = findViewById(R.id.tvBienvenida);
        Button btnIrPedido = findViewById(R.id.btnIrPedido);

        String cliente = getIntent().getStringExtra("CLIENTE");
        if (cliente != null) {
            tvBienvenida.setText("Hola " + cliente + " - Ofertas de Hoy");
        }

        btnIrPedido.setOnClickListener(v -> {
            Intent intent = new Intent(catalogoActivity.this, pedidoActivity.class);
            intent.putExtra("CLIENTE", cliente);
            startActivity(intent);
        });