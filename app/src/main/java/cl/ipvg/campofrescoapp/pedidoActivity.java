package cl.ipvg.campofrescoapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class pedidoActivity extends AppCompatActivity {

    private Spinner spProductos;
    private EditText etCantidad;
    private TextView tvTablaProducto, tvTablaCantidad, tvTablaTotal;
    private DBHelper dbHelper;

    private String[] productos = {
            "Tomates Limachinos ($1.200)",
            "Papas Nueva Cosecha ($1.800)",
            "Canasta Familiar Surtida ($3.500)"
    };
    private int[] precios = {1200, 1800, 3500};

    private int totalCalculado = 0;
    private int cantidadSeleccionada = 0;
    private String productoSeleccionado = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedido);

        spProductos = findViewById(R.id.spProductos);
        etCantidad = findViewById(R.id.etCantidad);
        tvTablaProducto = findViewById(R.id.tvTablaProducto);
        tvTablaCantidad = findViewById(R.id.tvTablaCantidad);
        tvTablaTotal = findViewById(R.id.tvTablaTotal);
        Button btnCalcular = findViewById(R.id.btnCalcular);
        Button btnConfirmarPedido = findViewById(R.id.btnConfirmarPedido);

        dbHelper = new DBHelper(this);
        String cliente = getIntent().getStringExtra("CLIENTE");
        if (cliente == null) cliente = "Cliente";

        // Cargar datos en el Spinner
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, productos);
        spProductos.setAdapter(adapter);

        // Proceso de cálculo y actualización de TableLayout
        btnCalcular.setOnClickListener(v -> calcularTotal());

        final String clienteFinal = cliente;
        btnConfirmarPedido.setOnClickListener(v -> {
            if (totalCalculado == 0) {
                calcularTotal();
                if (totalCalculado == 0) return;
            }

            boolean guardado = dbHelper.insertarPedido(clienteFinal, productoSeleccionado, cantidadSeleccionada, totalCalculado);
            if (guardado) {
                Toast.makeText(this, "Pedido guardado en Base de Datos", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(pedidoActivity.this, MapaRetiroActivity.class);
                intent.putExtra("CLIENTE", clienteFinal);
                intent.putExtra("TOTAL", totalCalculado);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Error al guardar pedido", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void calcularTotal() {
        String cantStr = etCantidad.getText().toString().trim();
        if (cantStr.isEmpty()) {
            etCantidad.setError("Ingresa una cantidad");
            return;
        }

        cantidadSeleccionada = Integer.parseInt(cantStr);
        int posicion = spProductos.getSelectedItemPosition();
        productoSeleccionado = productos[posicion];
        totalCalculado = precios[posicion] * cantidadSeleccionada;

        // Actualizar la tabla resumen
        tvTablaProducto.setText(productoSeleccionado.split("\\(")[0].trim());
        tvTablaCantidad.setText(String.valueOf(cantidadSeleccionada));
        tvTablaTotal.setText("$" + totalCalculado);
    }
}