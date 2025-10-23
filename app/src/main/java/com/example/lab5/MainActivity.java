package com.example.lab5;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab5.entity.Servicio;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ServicioAdapter adapter;
    private List<Servicio> listaServicios;
    private ActivityResultLauncher<Intent> formularioLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerViewServicios);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        listaServicios = ServicioStorage.cargarServicios(this);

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
                        if (nuevoServicio != null) {
                            listaServicios.add(nuevoServicio);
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

        if (servicio != null) {
            intent.putExtra("servicio_nombre", servicio.getNombre());
            intent.putExtra("servicio_monto", servicio.getMonto());
            intent.putExtra("servicio_fecha", servicio.getFechaVencimiento());
            intent.putExtra("servicio_periodicidad", servicio.getPeriodicidad());
            intent.putExtra("servicio_importancia", servicio.getImportancia());
        }

        formularioLauncher.launch(intent);
    }


    private void marcarComoPagado(Servicio servicio) {
        servicio.setPagado(true);
        ServicioStorage.guardarServicios(this, listaServicios);
        adapter.notifyDataSetChanged();
    }

    private void borrarServicio(Servicio servicio) {
        listaServicios.remove(servicio);
        ServicioStorage.guardarServicios(this, listaServicios);
        adapter.notifyDataSetChanged();
    }
}
