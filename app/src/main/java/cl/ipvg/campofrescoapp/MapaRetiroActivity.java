package cl.ipvg.campofrescoapp;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

public class MapaRetiroActivity extends AppCompatActivity implements SensorEventListener, LocationListener {

    private MapView mapView;
    private TextView tvResumenCliente, tvCoordenadas, tvSensorEstado;
    private LocationManager locationManager;
    private SensorManager sensorManager;
    private Sensor acelerometro;

    private GeoPoint puntoRetiro = new GeoPoint(-36.82699, -73.04977);
    private Marker marcador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().load(this, PreferenceManager.getDefaultSharedPreferences(this));
        setContentView(R.layout.activity_mapa_retiro);

        tvResumenCliente = findViewById(R.id.tvResumenCliente);
        tvCoordenadas = findViewById(R.id.tvCoordenadas);
        tvSensorEstado = findViewById(R.id.tvSensorEstado);
        Button btnUbicacionActual = findViewById(R.id.btnUbicacionActual);
        mapView = findViewById(R.id.mapView);

        String cliente = getIntent().getStringExtra("CLIENTE");
        int total = getIntent().getIntExtra("TOTAL", 0);
        tvResumenCliente.setText("Cliente: " + cliente + " | Total: $" + total);

        // Configurar Mapa
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(16.0);
        mapView.getController().setCenter(puntoRetiro);

        marcador = new Marker(mapView);
        marcador.setPosition(puntoRetiro);
        marcador.setTitle("Punto de Retiro - Campo Fresco");
        mapView.getOverlays().add(marcador);

        // Configurar Sensor Acelerómetro
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }

        // Iniciar GPS
        iniciarGPS();

        btnUbicacionActual.setOnClickListener(v -> {
            Toast.makeText(this, "Ubicación de retiro registrada correctamente", Toast.LENGTH_LONG).show();
        });
    }

    private void iniciarGPS() {
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            return;
        }
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 3000, 5, this);
        Location ultima = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (ultima != null) {
            actualizarPosicionMapa(ultima.getLatitude(), ultima.getLongitude());
        } else {
            tvCoordenadas.setText("GPS: Lat -36.8269, Lon -73.0497 (Local Campo Fresco)");
        }
    }

    private void actualizarPosicionMapa(double lat, double lon) {
        puntoRetiro = new GeoPoint(lat, lon);
        marcador.setPosition(puntoRetiro);
        marcador.setTitle("Tu Ubicación de Retiro");
        mapView.getController().animateTo(puntoRetiro);
        tvCoordenadas.setText(String.format("GPS Activo: Lat %.4f, Lon %.4f", lat, lon));
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        actualizarPosicionMapa(location.getLatitude(), location.getLongitude());
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            double aceleracion = Math.sqrt(x * x + y * y + z * z);

            if (aceleracion > 15.0) {
                mapView.getController().animateTo(puntoRetiro);
                tvSensorEstado.setText("Sensor Activado: ¡Mapa centrado por agitación!");
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
        if (acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            iniciarGPS();
        }
    }
}