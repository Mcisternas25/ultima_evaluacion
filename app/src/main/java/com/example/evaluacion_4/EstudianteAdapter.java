package com.example.evaluacion_4;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

// Eliminamos la importación de FirebaseFirestore, ya que el Adapter solo maneja la UI.

public class EstudianteAdapter extends RecyclerView.Adapter<EstudianteAdapter.ViewHolder> {

    private static final String TAG = "EstudianteAdapter";

    private final Context context;
    private final ArrayList<Estudiante> lista;

    public EstudianteAdapter(Context context, ArrayList<Estudiante> lista) {
        this.context = context;
        // Asignamos final a la lista para indicar que no será reemplazada.
        // Usamos la lista provista.
        this.lista = lista;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // La responsabilidad de inflar el layout es del ViewHolder
        // Inflar el layout y pasarlo al constructor del ViewHolder
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_estudiante, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        // 1. Obtener el objeto
        Estudiante e = lista.get(position);

        // 2. Enlazar datos
        holder.txtNombre.setText(e.getNombre() + " " + e.getApellido());
        holder.txtRut.setText(context.getString(R.string.rut_label) + ": " + e.getRut()); // Mejor usar recursos string

        // 3. Configurar el Listener
        holder.itemView.setOnClickListener(v -> {
            Log.d(TAG, "Click en estudiante: " + e.getNombre());

            // Iniciar la nueva actividad
            Intent i = new Intent(context, VerActivity.class);
            // El ID del documento es la clave para obtener los detalles en VerActivity
            i.putExtra("idDocumento", e.getIdDocumento());
            context.startActivity(i);
        });
    }

    @Override
    public int getItemCount() {
        // Mejor práctica: verificar que la lista no sea nula, aunque en este caso se espera que no lo sea.
        return (lista != null) ? lista.size() : 0;
    }

    /**
     * ViewHolder: Contiene las vistas de cada elemento de la lista.
     */
    public static class ViewHolder extends RecyclerView.ViewHolder {

        final TextView txtNombre; // Uso de 'final' para indicar que no cambiarán después de la inicialización
        final TextView txtRut;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Inicialización de vistas (Binding)
            txtNombre = itemView.findViewById(R.id.txtNombreEst);
            txtRut = itemView.findViewById(R.id.txtRutEst);
        }
    }
}