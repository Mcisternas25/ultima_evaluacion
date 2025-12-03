package com.example.evaluacion_4;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query; // Importación para Query, aunque no se use aun
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List; // Mejor usar la interfaz List

public class ListarActivity extends AppCompatActivity {

    private static final String TAG = "ListarActivity";

    // 1. Uso de la interfaz List y 'final' si no se reasigna
    private final List<Estudiante> lista = new ArrayList<>();
    private EstudianteAdapter adapter;

    private FirebaseFirestore db;

    // Nota: Si usas ViewBinding (recomendado), reemplazarías estas declaraciones
    private RecyclerView recycler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);

        // Inicialización de Firebase
        db = FirebaseFirestore.getInstance();

        // 2. Inicialización de Vistas y RecyclerView
        recycler = findViewById(R.id.recyclerEstudiantes);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        // Inicializar el Adapter con el contexto y la lista
        adapter = new EstudianteAdapter(this, (ArrayList<Estudiante>) lista);
        recycler.setAdapter(adapter);

        // Llamada a la función de obtención de datos
        obtenerDatos();
    }

    private void obtenerDatos() {
        // Mejor práctica: Usar orderBy() para consistencia en la lista
        db.collection("estudiantes")
                // Opcional: ordenar la consulta por un campo (ej: nombre)
                // .orderBy("nombre", Query.Direction.ASCENDING)
                .get()
                .addOnCompleteListener(queryTask -> {
                    if (queryTask.isSuccessful()) {

                        // Si la tarea es exitosa, limpiamos la lista
                        lista.clear();

                        // Iteramos sobre los documentos
                        for (QueryDocumentSnapshot document : queryTask.getResult()) {

                            // Mapeo más robusto
                            try {
                                Estudiante e = new Estudiante(
                                        document.getId(),
                                        document.getString("rut"),
                                        document.getString("nombre"),
                                        document.getString("apellido"),
                                        // Seguridad: usar .intValue() solo después de verificar .getLong()
                                        document.getLong("edad") != null ? document.getLong("edad").intValue() : 0
                                );
                                lista.add(e);

                            } catch (Exception e) {
                                // Muestra un log si un documento tiene un formato inesperado
                                Log.e(TAG, "Error al mapear documento: " + document.getId(), e);
                            }
                        }

                        // Notificar al adaptador que los datos han cambiado
                        adapter.notifyDataSetChanged();
                        Log.d(TAG, "Datos de Firestore cargados correctamente.");

                    } else {
                        // 3. Manejo de Errores (Crítico)
                        Log.w(TAG, "Error obteniendo documentos.", queryTask.getException());
                        Toast.makeText(this, "Error al cargar datos: " + queryTask.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e -> {
                    // Manejo de fallos en la conexión o permisos
                    Log.e(TAG, "Fallo total de la operación GET.", e);
                    Toast.makeText(this, "Fallo de conexión o permisos.", Toast.LENGTH_LONG).show();
                });
    }
}