package com.example.evaluacion_4;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;

public class VerActivity extends AppCompatActivity {

    private static final String TAG = "VerActivity";

    // 1. Declaración de Vistas
    private TextView txtNombre, txtRut, txtEdad;
    private Button btnEditar, btnEliminar;

    private FirebaseFirestore db;
    private String idDocumento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);

        // Inicialización de Firebase
        db = FirebaseFirestore.getInstance();

        // 2. Inicialización de Vistas (Mejorar con View Binding)
        initViews();

        // Obtener el ID del documento
        idDocumento = getIntent().getStringExtra("idDocumento");
        if (idDocumento == null) {
            Toast.makeText(this, "ID de estudiante no proporcionado.", Toast.LENGTH_SHORT).show();
            finish(); // Cierra si no hay ID
            return;
        }

        // 3. Configurar Listeners
        setupListeners();
    }

    // 3. Flujo de Datos: Usar onResume para recargar si regresamos de la Edición
    @Override
    protected void onResume() {
        super.onResume();
        cargarDatos();
    }

    // Inicialización de Vistas
    private void initViews() {
        txtNombre = findViewById(R.id.txtNombreVer);
        txtRut = findViewById(R.id.txtRutVer);
        txtEdad = findViewById(R.id.txtEdadVer);

        btnEditar = findViewById(R.id.btnEditar);
        btnEliminar = findViewById(R.id.btnEliminar);
    }

    // Nomenclatura: Separar la configuración de Listeners
    private void setupListeners() {
        btnEditar.setOnClickListener(v -> {
            Intent i = new Intent(this, EditarActivity.class);
            i.putExtra("idDocumento", idDocumento);
            startActivity(i);
        });

        // 4. Implementación del Diálogo de Confirmación
        btnEliminar.setOnClickListener(v -> mostrarDialogoConfirmacion());
    }

    private void cargarDatos() {
        db.collection("estudiantes")
                .document(idDocumento)
                .get()
                .addOnSuccessListener(doc -> {
                    // Verificación de existencia del documento
                    if (doc.exists()) {
                        txtNombre.setText(doc.getString("nombre") + " " + doc.getString("apellido"));
                        txtRut.setText(getString(R.string.rut_label) + ": " + doc.getString("rut"));
                        txtEdad.setText(getString(R.string.edad_label) + ": " + doc.getLong("edad"));
                    } else {
                        // Documento no encontrado
                        Toast.makeText(this, "Estudiante no encontrado.", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                // 2. Manejo de Errores al Cargar Datos
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al cargar datos del estudiante: " + idDocumento, e);
                    Toast.makeText(this, "Error al cargar datos.", Toast.LENGTH_LONG).show();
                    finish();
                });
    }

    // 4. Método para mostrar el Diálogo de Confirmación
    private void mostrarDialogoConfirmacion() {
        new AlertDialog.Builder(this)
                .setTitle("Confirmar Eliminación")
                .setMessage("¿Estás seguro de que deseas eliminar a este estudiante? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminar())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminar() {
        db.collection("estudiantes")
                .document(idDocumento)
                .delete()
                .addOnSuccessListener(v -> {
                    Toast.makeText(this, "Estudiante eliminado exitosamente.", Toast.LENGTH_SHORT).show();
                    finish(); // Cierra la actividad y regresa a ListarActivity
                })
                // 2. Manejo de Errores al Eliminar
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Error al eliminar el estudiante: " + idDocumento, e);
                    Toast.makeText(this, "Error: No se pudo eliminar el estudiante. Intente de nuevo.", Toast.LENGTH_LONG).show();
                });
    }
}