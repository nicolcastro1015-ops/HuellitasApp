package com.example.huellitasapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter propio del RecyclerView: convierte cada objeto Mascota en una tarjeta (item_mascota.xml).
 */
public class MascotaAdapter extends RecyclerView.Adapter<MascotaAdapter.MascotaViewHolder> {

    // Interfaz para avisar a ListarActivity que se presiono una tarjeta
    public interface OnMascotaClickListener {
        void onMascotaClick(Mascota mascota);
    }

    private final List<Mascota> mascotas;
    private final OnMascotaClickListener listener;

    public MascotaAdapter(List<Mascota> mascotas, OnMascotaClickListener listener) {
        this.mascotas = mascotas;
        this.listener = listener;
    }

    // 1. Crea la vista de una tarjeta a partir del XML
    @NonNull
    @Override
    public MascotaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_mascota, parent, false);
        return new MascotaViewHolder(vista);
    }

    // 2. Rellena la tarjeta con los datos de la mascota en esa posicion
    @Override
    public void onBindViewHolder(@NonNull MascotaViewHolder holder, int position) {
        Mascota m = mascotas.get(position);

        holder.txtAvatar.setText(emojiDe(m.getEspecie()));
        holder.txtNombre.setText(m.getNombre());
        holder.txtEspecieEdad.setText(m.getEspecie() + " · " + m.getEdad()
                + (m.getEdad() == 1 ? " año" : " años"));
        holder.txtEstado.setText(m.getEstado());

        // al tocar la tarjeta se envia la mascota (con su ID) a ListarActivity
        holder.itemView.setOnClickListener(v -> listener.onMascotaClick(m));
    }

    // Emoji del avatar segun la especie (tambien lo usa VerActivity)
    public static String emojiDe(String especie) {
        if ("Perro".equals(especie)) {
            return "🐶";
        } else if ("Gato".equals(especie)) {
            return "🐱";
        }
        return "🐾";
    }

    // 3. Cantidad de tarjetas a dibujar
    @Override
    public int getItemCount() {
        return mascotas.size();
    }

    // ViewHolder: guarda las referencias a las vistas de una tarjeta
    static class MascotaViewHolder extends RecyclerView.ViewHolder {
        TextView txtAvatar, txtNombre, txtEspecieEdad, txtEstado;

        MascotaViewHolder(@NonNull View itemView) {
            super(itemView);
            txtAvatar = itemView.findViewById(R.id.item_avatar);
            txtNombre = itemView.findViewById(R.id.item_nombre);
            txtEspecieEdad = itemView.findViewById(R.id.item_especie_edad);
            txtEstado = itemView.findViewById(R.id.item_estado);
        }
    }
}
