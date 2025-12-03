package com.example.evaluacion_4;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;

// Ya no necesitamos HashMap ni Map si usamos el POJO Estudiante

public class AgregarActivity extends AppCompatActivity {

    private static final String TAG = "AgregarActivity";

    // Declaración de Vistas
    private EditText edtRut, edtNombre, edtApellido, edtEdad;
    private Button btnGuardar;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar);

        // Inicialización de Vistas
        initViews();

        db = FirebaseFirestore.getInstance();

        btnGuardar.setOnClickListener(v -> guardarEstudiante());
    }

    // Método para inicializar vistas de forma limpia
    private void initViews() {
        edtRut = findViewById(R.id.edtRut);
        edtNombre = findViewById(R.id.edtNombre);
        edtApellido = findViewById(R.id.edtApellido);
        edtEdad = findViewById(R.id.edtEdad);
        btnGuardar = findViewById(R.id.btnGuardar);
    }

    private void guardarEstudiante() {
        String rut = edtRut.getText().toString().trim();
        String nombre = edtNombre.getText().toString().trim();
        String apellido = edtApellido.getText().toString().trim();
        String edadStr = edtEdad.getText().toString().trim();

        // 1. Validación de campos obligatorios
        if (rut.isEmpty() || nombre.isEmpty() || apellido.isEmpty() || edadStr.isEmpty()) {
            Toast.makeText(this, "Complete todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        int edad;
        // 1. Validación Crítica: Manejar NumberFormatException
        try {
            edad = Integer.parseInt(edadStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "La edad debe ser un número válido.", Toast.LENGTH_SHORT).show();
            edtEdad.requestFocus();
            return;
        }

        // 3. Reutilización: Usar el POJO Estudiante para el mapeo (más limpio)
        // Nota: Pasamos null o "" para idDocumento ya que Firebase lo generará
        Estudiante nuevoEstudiante = new Estudiante(null, rut, nombre, apellido, edad);

        db.collection("estudiantes")
                // Firebase es inteligente y puede serializar el POJO Estudiante
                .add(nuevoEstudiante)
                .addOnSuccessListener(docRef -> {
                    Log.d(TAG, "Documento guardado con ID: " + docRef.getId());
                    Toast.makeText(this, "Guardado correctamente", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    // 4. Manejo de Errores: Registrar el fallo
                    Log.e(TAG, "Error al guardar el documento.", e);
                    Toast.makeText(this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}