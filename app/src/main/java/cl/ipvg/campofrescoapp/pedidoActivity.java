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

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class pedidoActivity extends AppCompatActivity {

    private Spinner spProductos;
    private EditText etCantidad;
    private TextView tvTablaProducto, tvTablaCantidad, tvTablaTotal;
    private DBHelper dbHelper;
    private FirebaseFirestore dbFirestore;
    private String usuarioActual;

    private final String[] productos = {
            "Tomates  ($1.200)",
            "Papas  ($1.800)",
            "Brócoli  ($1.500)",
            "Choclo  ($1.000)",
            "Beterraga Chilena ($1.100)",
            "Habas Frescas ($1.600)",
            "Canasta Familiar Surtida ($3.500)"
    };

    private final String[] nombresLimpios = {
            "Tomates Limachinos",
            "Papas Nueva Cosecha",
            "Brócoli Fresco",
            "Choclo Pastelero",
            "Beterraga Chilena",
            "Habas Frescas",
            "Canasta Familiar Surtida"
    };

    private final int[] precios = {1200, 1800, 1500, 1000, 1100, 1600, 3500};

    // Variables acumuladoras para el carrito
    private String listaProductosTexto = "";
    private String listaCantidadesTexto = "";
    private String resumenParaBD = "";
    private int cantidadTotalAcumulada = 0;
    private int totalCalculado = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pedido);

        dbHelper = new DBHelper(this);
        dbFirestore = FirebaseFirestore.getInstance();

        usuarioActual = getIntent().getStringExtra("USUARIO");
        if (usuarioActual == null) usuarioActual = "Cliente";

        spProductos = findViewById(R.id.spProductos);
        etCantidad = findViewById(R.id.etCantidad);
        tvTablaProducto = findViewById(R.id.tvTablaProducto);
        tvTablaCantidad = findViewById(R.id.tvTablaCantidad);
        tvTablaTotal = findViewById(R.id.tvTablaTotal);
        Button btnCalcular = findViewById(R.id.btnCalcular);
        Button btnConfirmarPedido = findViewById(R.id.btnConfirmarPedido);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, productos);
        spProductos.setAdapter(adapter);

        int seleccion = getIntent().getIntExtra("PRODUCTO_INDEX", 0);
        if (seleccion >= 0 && seleccion < productos.length) {
            spProductos.setSelection(seleccion);
        }

        // Agrega cada verdura al boton resumen sin borrar las anteriores
        btnCalcular.setOnClickListener(v -> agregarAlResumen());

        btnConfirmarPedido.setOnClickListener(v -> {
            // Si aún no presionó "Actualizar Resumen", agregamos lo que tenga seleccionado en pantalla
            if (totalCalculado == 0) {
                if (!agregarAlResumen()) return;
            }

            // 1. Guardar en SQLite local
            boolean guardadoLocal = dbHelper.insertarPedido(usuarioActual, resumenParaBD, cantidadTotalAcumulada, totalCalculado);

            // 2. Guardar en Firebase Cloud Firestore
            Map<String, Object> pedidoNube = new HashMap<>();
            pedidoNube.put("cliente", usuarioActual);
            pedidoNube.put("productos", resumenParaBD);
            pedidoNube.put("cantidadTotal", cantidadTotalAcumulada);
            pedidoNube.put("total", totalCalculado);
            dbFirestore.collection("pedidos").add(pedidoNube);

            if (guardadoLocal) {
                Toast.makeText(this, "Pedido guardado en SQLite y Cloud Firestore", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(pedidoActivity.this, MapaRetiroActivity.class);
                intent.putExtra("CLIENTE", usuarioActual);
                intent.putExtra("TOTAL", totalCalculado);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Error al guardar el pedido", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean agregarAlResumen() {
        String cantStr = etCantidad.getText().toString().trim();
        if (cantStr.isEmpty() || Integer.parseInt(cantStr) <= 0) {
            etCantidad.setError("Ingresa una cantidad mayor a 0");
            return false;
        }

        int pos = spProductos.getSelectedItemPosition();
        int cant = Integer.parseInt(cantStr);
        int subtotal = precios[pos] * cant;

        totalCalculado += subtotal;
        cantidadTotalAcumulada += cant;

        if (listaProductosTexto.isEmpty()) {
            listaProductosTexto = nombresLimpios[pos] + " (x" + cant + ")";
            listaCantidadesTexto = String.valueOf(cant);
            resumenParaBD = nombresLimpios[pos] + " x" + cant;
        } else {
            listaProductosTexto += "\n" + nombresLimpios[pos] + " (x" + cant + ")";
            listaCantidadesTexto += "\n" + cant;
            resumenParaBD += ", " + nombresLimpios[pos] + " x" + cant;
        }

        tvTablaProducto.setText(listaProductosTexto);
        tvTablaCantidad.setText(listaCantidadesTexto);
        tvTablaTotal.setText("$" + totalCalculado);

        etCantidad.setText("");
        Toast.makeText(this, "Agregado: " + nombresLimpios[pos], Toast.LENGTH_SHORT).show();
        return true;
    }
}