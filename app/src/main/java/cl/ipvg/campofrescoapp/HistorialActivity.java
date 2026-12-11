package cl.ipvg.campofrescoapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;

public class HistorialActivity extends AppCompatActivity {

    private ListView lvHistorial;
    private TextView tvEstadoHistorial;
    private DBHelper dbHelper;
    private FirebaseFirestore dbFirestore;
    private String usuarioActual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historial);

        usuarioActual = getIntent().getStringExtra("USUARIO");
        if (usuarioActual == null) usuarioActual = "Cliente";

        lvHistorial = findViewById(R.id.lvHistorial);
        tvEstadoHistorial = findViewById(R.id.tvEstadoHistorial);
        Button btnVolver = findViewById(R.id.btnVolverHistorial);

        dbHelper = new DBHelper(this);
        dbFirestore = FirebaseFirestore.getInstance();

        cargarHistorial();

        btnVolver.setOnClickListener(v -> finish());
    }

    private void cargarHistorial() {
        // Cargar desde SQLite Local
        ArrayList<String> historialLocal = dbHelper.obtenerHistorial(usuarioActual);

        if (!historialLocal.isEmpty()) {
            tvEstadoHistorial.setText("Historial de pedidos de: " + usuarioActual + " (" + historialLocal.size() + " registrado/s)");
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, historialLocal);
            lvHistorial.setAdapter(adapter);
        } else {
            // Intentar cargar desde Firebase Cloud Firestore
            dbFirestore.collection("pedidos")
                    .whereEqualTo("cliente", usuarioActual)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && task.getResult() != null && !task.getResult().isEmpty()) {
                            ArrayList<String> historialNube = new ArrayList<>();
                            int count = 1;
                            for (QueryDocumentSnapshot doc : task.getResult()) {
                                String prods = doc.getString("productos");
                                Long tot = doc.getLong("total");
                                historialNube.add("Pedido #" + count + " (Nube)\nProductos: " + prods + "\nTotal: $" + (tot != null ? tot : 0));
                                count++;
                            }
                            tvEstadoHistorial.setText("Historial desde la Nube (" + historialNube.size() + " pedido/s)");
                            ArrayAdapter<String> adapter = new ArrayAdapter<>(HistorialActivity.this, android.R.layout.simple_list_item_1, historialNube);
                            lvHistorial.setAdapter(adapter);
                        } else {
                            tvEstadoHistorial.setText("No hay pedidos registrados para: " + usuarioActual);
                        }
                    });
        }
    }
}