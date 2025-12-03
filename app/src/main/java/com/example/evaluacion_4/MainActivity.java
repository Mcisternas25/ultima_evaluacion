package com.example.evaluacion_4;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    private Button btnIrALista;
    private Button btnIrAAgregar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        btnIrALista = findViewById(R.id.btnIrALista);
        btnIrAAgregar = findViewById(R.id.btnIrAAgregar);

        btnIrALista.setOnClickListener(v -> {
            // Navegar a la actividad que muestra la lista de estudiantes
            Intent intent = new Intent(MainActivity.this, ListarActivity.class);
            startActivity(intent);
        });

        btnIrAAgregar.setOnClickListener(v -> {
            // Navegar a la actividad para agregar un nuevo estudiante
            Intent intent = new Intent(MainActivity.this, AgregarActivity.class);
            startActivity(intent);
        });
    }
}