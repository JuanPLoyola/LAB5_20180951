package com.example.lab5;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab5.entity.Servicio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ServicioAdapter adapter;
    private List<Servicio> listaServicios;
    private ActivityResultLauncher<Intent> formularioLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        1);
            }
        }


        NotificacionUtils.crearCanal(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerViewServicios);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listaServicios = ServicioStorage.cargarServicios(this);

        for (Servicio s : listaServicios) {
            if (!s.isPagado() && LocalDate.parse(s.getFechaVencimiento()).isBefore(LocalDate.now())) {
                NotificacionUtils.mostrarNotificacion(this, s);
            }
        }

        adapter = new ServicioAdapter(listaServicios, new ServicioAdapter.ServicioListener() {
            @Override
            public void onEditar(Servicio s) {
                abrirFormulario(s);
            }

            @Override
            public void onEliminar(Servicio s) {
                borrarServicio(s);
            }

            @Override
            public void onPagar(Servicio s) {
                marcarComoPagado(s);
            }
        });

        recyclerView.setAdapter(adapter);
        formularioLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Servicio nuevoServicio = (Servicio) result.getData().getSerializableExtra("nuevo_servicio");
                        int posicion = result.getData().getIntExtra("servicio_posicion", -1);

                        if (nuevoServicio != null) {
                            if (posicion != -1) {
                                // Modo edición: reemplazar en la posición original
                                listaServicios.set(posicion, nuevoServicio);
                            } else {
                                // Nuevo servicio: agregar
                                listaServicios.add(nuevoServicio);
                            }
                            ServicioStorage.guardarServicios(this, listaServicios);
                            adapter.notifyDataSetChanged();
                        }
                    }
                }
        );


        Button btnAgregar = findViewById(R.id.btnAgregar);
        btnAgregar.setOnClickListener(v -> abrirFormulario(null));    }

    private void abrirFormulario(Servicio servicio) {
        Intent intent = new Intent(this, FormularioActivity.class);
        int index = listaServicios.indexOf(servicio);
        if (servicio != null) {
            intent.putExtra("servicio_nombre", servicio.getNombre());
            intent.putExtra("servicio_monto", servicio.getMonto());
            intent.putExtra("servicio_fecha", servicio.getFechaVencimiento());
            intent.putExtra("servicio_periodicidad", servicio.getPeriodicidad());
            intent.putExtra("servicio_importancia", servicio.getImportancia());

            intent.putExtra("servicio_posicion", index);
        }

        formularioLauncher.launch(intent);
    }


    private void marcarComoPagado(Servicio servicio) {
        servicio.setPagado(true);

        // Guardar pago en el historial
        guardarPagoEnHistorial(servicio);

        // Calcular nueva fecha de vencimiento según periodicidad
        LocalDate nuevaFecha = calcularNuevaFecha(servicio.getFechaVencimiento(), servicio.getPeriodicidad());
        servicio.setFechaVencimiento(nuevaFecha.toString());

        // Guardar cambios
        ServicioStorage.guardarServicios(this, listaServicios);
        adapter.notifyDataSetChanged();
    }


    private void borrarServicio(Servicio servicio) {
        listaServicios.remove(servicio);
        ServicioStorage.guardarServicios(this, listaServicios);
        adapter.notifyDataSetChanged();
    }
    private LocalDate calcularNuevaFecha(String fechaActual, String periodicidad) {
        LocalDate fecha = LocalDate.parse(fechaActual);

        switch (periodicidad.toLowerCase()) {
            case "mensual":
                return fecha.plusMonths(1);
            case "bimestral":
                return fecha.plusMonths(2);
            case "trimestral":
                return fecha.plusMonths(3);
            case "anual":
                return fecha.plusYears(1);
            default: // "una vez" u otro valor
                return fecha;
        }
    }

    private void guardarPagoEnHistorial(Servicio servicio) {
        List<String> historial = ServicioStorage.cargarHistorial(this);

        String nombre = servicio.getNombre();
        String monto = String.valueOf(servicio.getMonto());
        String vencimiento = servicio.getFechaVencimiento();

        LocalDate hoy = LocalDate.now();
        LocalDate fechaVenc = LocalDate.parse(vencimiento);
        long diasAnticipacion = ChronoUnit.DAYS.between(hoy, fechaVenc);

        String registro = nombre + " | $" + monto + " | Pagado " + diasAnticipacion + " día(s) antes";
        historial.add(registro);

        ServicioStorage.guardarHistorial(this, historial);
    }


}
