package com.example.lab5;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.lab5.entity.Servicio;

import java.time.LocalDate;
import java.util.Calendar;

public class FormularioActivity extends AppCompatActivity {
    EditText editNombre, editMonto;
    Spinner spinnerPeriodicidad, spinnerImportancia;
    Button btnFecha, btnGuardar;
    LocalDate fechaSeleccionada;
    int posicionEditar = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        // Inicializar vistas
        editNombre = findViewById(R.id.editNombre);
        editMonto = findViewById(R.id.editMonto);
        btnFecha = findViewById(R.id.btnFecha);
        btnGuardar = findViewById(R.id.btnGuardar);
        spinnerPeriodicidad = findViewById(R.id.spinnerPeriodicidad);
        spinnerImportancia = findViewById(R.id.spinnerImportancia);

        // Configurar spinners
        String[] opcionesPeriodicidad = {"Una vez", "Mensual", "Bimestral", "Trimestral", "Anual"};
        ArrayAdapter<String> adapterPeriodicidad = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opcionesPeriodicidad);
        adapterPeriodicidad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriodicidad.setAdapter(adapterPeriodicidad);

        String[] opcionesImportancia = {"Alta", "Media", "Baja"};
        ArrayAdapter<String> adapterImportancia = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, opcionesImportancia);
        adapterImportancia.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerImportancia.setAdapter(adapterImportancia);

        // Configurar botón de fecha
        btnFecha.setOnClickListener(v -> {
            final Calendar calendario = Calendar.getInstance();
            int anio = calendario.get(Calendar.YEAR);
            int mes = calendario.get(Calendar.MONTH);
            int dia = calendario.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                fechaSeleccionada = LocalDate.of(year, month + 1, dayOfMonth);
                btnFecha.setText(fechaSeleccionada.toString());
            }, anio, mes, dia);

            datePickerDialog.show();
        });

        // ------------------------------------------------
        // Verificar si vienen datos del Intent (modo editar)
        // ------------------------------------------------
        Intent intent = getIntent();
        boolean esEdicion = intent != null && intent.hasExtra("servicio_nombre");
        posicionEditar = intent != null ? intent.getIntExtra("servicio_posicion", -1) : -1;

        if (esEdicion) {
            editNombre.setText(intent.getStringExtra("servicio_nombre"));
            editMonto.setText(String.valueOf(intent.getDoubleExtra("servicio_monto", 0.0)));

            // Fecha
            String fechaStr = intent.getStringExtra("servicio_fecha");
            if (fechaStr != null && !fechaStr.isEmpty()) {
                fechaSeleccionada = LocalDate.parse(fechaStr);
                btnFecha.setText(fechaSeleccionada.toString());
            }

            // Spinner periodicidad
            String periodicidad = intent.getStringExtra("servicio_periodicidad");
            if (periodicidad != null) {
                int pos = adapterPeriodicidad.getPosition(periodicidad);
                spinnerPeriodicidad.setSelection(pos);
            }

            // Spinner importancia
            String importancia = intent.getStringExtra("servicio_importancia");
            if (importancia != null) {
                int pos = adapterImportancia.getPosition(importancia);
                spinnerImportancia.setSelection(pos);
            }
        }


        // TODO: configurar btnGuardar.setOnClickListener(...) aquí más adelante


        btnGuardar.setOnClickListener(v -> {


            String nombre = editNombre.getText().toString().trim();
            String montoStr = editMonto.getText().toString().trim();
            String periodicidad = spinnerPeriodicidad.getSelectedItem().toString();
            String importancia = spinnerImportancia.getSelectedItem().toString();

            if (nombre.isEmpty() || montoStr.isEmpty() || fechaSeleccionada == null) {
                Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            double monto = Double.parseDouble(montoStr);

            Servicio nuevoServicio = new Servicio(nombre, monto, fechaSeleccionada.toString(), periodicidad, importancia,false);

            // Enviar el objeto de regreso a MainActivity
            Intent resultado = new Intent();
            resultado.putExtra("nuevo_servicio", nuevoServicio);
            resultado.putExtra("es_edicion", esEdicion); // 👈 importante
            resultado.putExtra("servicio_original", editNombre.getText().toString()); // nombre original (clave para reemplazar)
            if (esEdicion && posicionEditar != -1) {
                resultado.putExtra("posicion", posicionEditar);
            }


            setResult(RESULT_OK, resultado);
            finish();
        });
    }

}

