package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

/**
 * DETALLE: recibe el ID del documento, lo consulta en Firestore y muestra todos sus campos.
 * Desde aqui se puede Editar o Eliminar (con confirmacion).
 */
public class VerActivity extends AppCompatActivity {

    private TextView txtAvatar, txtNombre, txtEspecie, txtEdad, txtVacunado, txtEstado, txtDescripcion;
    private String idMascota;
    private DocumentReference documento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ver);

        // 1. Recibir el ID del documento enviado desde ListarActivity
        idMascota = getIntent().getStringExtra(ListarActivity.EXTRA_ID);
        if (idMascota == null || idMascota.isEmpty()) {
            Toast.makeText(this, "No se recibió el ID de la mascota", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        txtAvatar = findViewById(R.id.ver_avatar);
        txtNombre = findViewById(R.id.ver_nombre);
        txtEspecie = findViewById(R.id.ver_especie);
        txtEdad = findViewById(R.id.ver_edad);
        txtVacunado = findViewById(R.id.ver_vacunado);
        txtEstado = findViewById(R.id.ver_estado);
        txtDescripcion = findViewById(R.id.ver_descripcion);
        Button btnEditar = findViewById(R.id.btn_editar);
        Button btnEliminar = findViewById(R.id.btn_eliminar);

        documento = FirebaseFirestore.getInstance()
                .collection(ListarActivity.COLECCION)
                .document(idMascota);

        // 2. Consultar el documento en Firestore
        cargarMascota();

        // EDITAR: se reenvia el mismo ID a EditarActivity
        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(VerActivity.this, EditarActivity.class);
            intent.putExtra(ListarActivity.EXTRA_ID, idMascota);
            startActivity(intent);
        });

        // ELIMINAR: primero se pide confirmacion con un AlertDialog
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());
    }

    private void cargarMascota() {
        documento.get()
                .addOnSuccessListener(this::mostrar)
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Error al cargar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void mostrar(DocumentSnapshot snapshot) {
        if (snapshot == null || !snapshot.exists()) {
            Toast.makeText(this, "La mascota ya no existe", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        Mascota m = snapshot.toObject(Mascota.class);
        if (m == null) {
            return;
        }
        m.setId(snapshot.getId());

        txtAvatar.setText(MascotaAdapter.emojiDe(m.getEspecie()));
        txtNombre.setText(m.getNombre());
        txtEspecie.setText("Especie: " + m.getEspecie());
        txtEdad.setText("Edad: " + m.getEdad() + (m.getEdad() == 1 ? " año" : " años"));
        txtVacunado.setText("Vacunado: " + (m.isVacunado() ? "Sí" : "No"));
        txtEstado.setText("Estado: " + m.getEstado());
        String descripcion = m.getDescripcion();
        if (descripcion == null || descripcion.isEmpty()) {
            descripcion = "Sin descripción";
        }
        txtDescripcion.setText("Descripción:\n" + descripcion);
    }

    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar mascota")
                .setMessage("¿Seguro que deseas eliminar esta mascota? Esta acción no se puede deshacer.")
                .setPositiveButton("Sí, eliminar", (dialog, which) -> eliminar())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // DELETE: elimina el documento por su ID y vuelve a ListarActivity
    private void eliminar() {
        documento.delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Mascota eliminada", Toast.LENGTH_SHORT).show();
                    volverAlListado();
                })
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void volverAlListado() {
        Intent intent = new Intent(this, ListarActivity.class);
        // CLEAR_TOP cierra las pantallas que estaban encima del listado
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
