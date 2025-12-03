package com.example.evaluacion_4;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils; // Importación para validación de textos
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class EditarActivity extends AppCompatActivity {

    private static final String TAG = "EditarActivity";

    // Declaración de Vistas
    private EditText edtNombre, edtApellido, edtRut, edtEdad;
    private Button btnActualizar;

    private FirebaseFirestore db;
    private String idDocumento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar);

        // Inicialización de Vistas
        initViews();

        // Inicialización de Firebase
        db = FirebaseFirestore.getInstance();

        // Obtener el ID del documento
        idDocumento = getIntent().getStringExtra("idDocumento");

        if (idDocumento == null || idDocumento.isEmpty()) {
            Toast.makeText(this, "Error: ID de estudiante no válido.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        cargarDatos();

        btnActualizar.setOnClickListener(v -> actualizar());
    }

    // Método para inicializar vistas de forma limpia
    private void initViews() {
        edtNombre = findViewById(R.id.edtNombre);
        edtApellido = findViewById(R.id.edtApellido);
        edtRut = findViewById(R.id.edtRut);
        edtEdad = findViewById(R.id.edtEdad);
        btnActualizar = findViewById(R.id.btnActualizar);
    }

    private void cargarDatos() {
        db.collection("estudiantes")
                .document(idDocumento)
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        edtNombre.setText(doc.getString("nombre"));
                        edtApellido.setText(doc.getString("apellido"));
                        edtRut.setText(doc.getString("rut"));

                        // 4. Mapeo seguro: Manejar posibles valores nulos de 'edad'
                        Long edadLong = doc.getLong("edad");
                        if (edadLong != null) {
                            edtEdad.setText(String.valueOf(edadLong));
                        }
                    } else {
                        Toast.makeText(this, "Estudiante no encontrado.", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                // 2. Manejo de Errores al cargar
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al cargar datos: ", e);
                    Toast.makeText(this, "Error de red al cargar los datos.", Toast.LENGTH_LONG).show();
                    finish();
                });
    }

    private void actualizar() {
        String nombre = edtNombre.getText().toString().trim();
        String apellido = edtApellido.getText().toString().trim();
        String rut = edtRut.getText().toString().trim();
        String edadStr = edtEdad.getText().toString().trim();

        // 1. Validación de Entrada (Crítico)
        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(rut) || TextUtils.isEmpty(edadStr)) {
            Toast.makeText(this, "Todos los campos obligatorios deben estar llenos.", Toast.LENGTH_SHORT).show();
            return;
        }

        int edad;
        try {
            // Validación de formato de número para 'edad'
            edad = Integer.parseInt(edadStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "La edad debe ser un número válido.", Toast.LENGTH_SHORT).show();
            edtEdad.requestFocus();
            return;
        }

        // Uso de Map para mayor claridad al enviar la actualización
        Map<String, Object> updates = new HashMap<>();
        updates.put("nombre", nombre);
        updates.put("apellido", apellido);
        updates.put("rut", rut);
        updates.put("edad", edad);

        // Ejecución de la actualización en Firebase
        db.collection("estudiantes")
                .document(idDocumento)
                .update(updates)
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "Actualizado exitosamente.", Toast.LENGTH_SHORT).show();
                    finish();
                })
                // 2. Manejo de Errores al actualizar
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al actualizar documento: ", e);
                    Toast.makeText(this, "Error: No se pudo actualizar el estudiante.", Toast.LENGTH_LONG).show();
                });
    }
}