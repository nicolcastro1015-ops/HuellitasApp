package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla principal (READ): lista todas las mascotas en tiempo real.
 */
public class ListarActivity extends AppCompatActivity {

    // Nombre de la coleccion y clave del Intent, usadas por todas las Activities
    public static final String COLECCION = "mascotas";
    public static final String EXTRA_ID = "id_mascota";

    private RecyclerView recyclerMascotas;
    private TextView textoVacio;
    private MascotaAdapter adapter;
    private final List<Mascota> mascotas = new ArrayList<>();

    private FirebaseFirestore db;
    private ListenerRegistration listener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listar);

        recyclerMascotas = findViewById(R.id.recycler_mascotas);
        textoVacio = findViewById(R.id.texto_vacio);
        Button btnAgregar = findViewById(R.id.btn_agregar);

        // RecyclerView: LayoutManager (lista vertical) + Adapter propio
        adapter = new MascotaAdapter(mascotas, mascota -> {
            // DETALLE: se envia SOLO el ID del documento con putExtra
            Intent intent = new Intent(ListarActivity.this, VerActivity.class);
            intent.putExtra(EXTRA_ID, mascota.getId());
            startActivity(intent);
        });
        recyclerMascotas.setLayoutManager(new LinearLayoutManager(this));
        recyclerMascotas.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();

        // Acceso para agregar nuevas mascotas
        btnAgregar.setOnClickListener(v ->
                startActivity(new Intent(ListarActivity.this, AgregarActivity.class)));
    }

    @Override
    protected void onStart() {
        super.onStart();
        escucharTiempoReal();
    }

    // READ en tiempo real: la lista se actualiza sola cuando cualquier voluntario
    // agrega, edita o elimina una mascota (incluso desde otro dispositivo)
    private void escucharTiempoReal() {
        listener = db.collection(COLECCION)
                .orderBy("nombre", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        Toast.makeText(this, "Error al leer: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    mostrarMascotas(snapshots);
                });
    }

    // Convierte cada documento en un objeto Mascota y refresca el RecyclerView
    private void mostrarMascotas(QuerySnapshot snapshots) {
        mascotas.clear();
        if (snapshots != null) {
            for (DocumentSnapshot doc : snapshots.getDocuments()) {
                Mascota m = doc.toObject(Mascota.class);
                if (m != null) {
                    m.setId(doc.getId());   // IMPORTANTE: guardar el ID del documento
                    mascotas.add(m);
                }
            }
        }
        adapter.notifyDataSetChanged();

        // mensaje cuando no hay mascotas
        textoVacio.setVisibility(mascotas.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerMascotas.setVisibility(mascotas.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    protected void onStop() {
        super.onStop();
        // IMPORTANTE: liberar el listener para no consumir datos ni memoria
        if (listener != null) {
            listener.remove();
            listener = null;
        }
    }
}
