package com.example.huellitasapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * UPDATE: recibe el ID del documento, carga los datos actuales y guarda los cambios con update().
 */
public class EditarActivity extends AppCompatActivity {

    private EditText inputNombre, inputEdad, inputDescripcion;
    private Spinner spinnerEspecie, spinnerEstado;
    private CheckBox checkVacunado;
    private Button btnActualizar;

    private String idMascota;
    private DocumentReference documento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar);

        // 1. Recibir el ID del documento via Intent
        idMascota = getIntent().getStringExtra(ListarActivity.EXTRA_ID);
        if (idMascota == null || idMascota.isEmpty()) {
            Toast.makeText(this, "No se recibió el ID de la mascota", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        inputNombre = findViewById(R.id.input_nombre);
        spinnerEspecie = findViewById(R.id.spinner_especie);
        inputEdad = findViewById(R.id.input_edad);
        checkVacunado = findViewById(R.id.check_vacunado);
        spinnerEstado = findViewById(R.id.spinner_estado);
        inputDescripcion = findViewById(R.id.input_descripcion);
        btnActualizar = findViewById(R.id.btn_actualizar);

        documento = FirebaseFirestore.getInstance()
                .collection(ListarActivity.COLECCION)
                .document(idMascota);

        // 2. Cargar los datos actuales en el formulario
        cargarDatos();

        btnActualizar.setOnClickListener(v -> actualizarMascota());
    }

    private void cargarDatos() {
        documento.get()
                .addOnSuccessListener(this::rellenarFormulario)
                .addOnFailureListener(e -> Toast.makeText(this,
                        "Error al cargar: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void rellenarFormulario(DocumentSnapshot snapshot) {
        if (snapshot == null || !snapshot.exists()) {
            Toast.makeText(this, "La mascota ya no existe", Toast.LENGTH_LONG).show();
            finish();
            return;
        }
        Mascota m = snapshot.toObject(Mascota.class);
        if (m == null) {
            return;
        }
        inputNombre.setText(m.getNombre());
        seleccionarEnSpinner(spinnerEspecie, m.getEspecie());
        inputEdad.setText(String.valueOf(m.getEdad()));
        checkVacunado.setChecked(m.isVacunado());
        seleccionarEnSpinner(spinnerEstado, m.getEstado());
        inputDescripcion.setText(m.getDescripcion());
    }

    // Deja seleccionada en el Spinner la opcion guardada (ej: "Gato")
    private void seleccionarEnSpinner(Spinner spinner, String valor) {
        if (valor == null) {
            return;
        }
        ArrayAdapter<?> opciones = (ArrayAdapter<?>) spinner.getAdapter();
        for (int i = 0; i < opciones.getCount(); i++) {
            if (valor.equals(opciones.getItem(i).toString())) {
                spinner.setSelection(i);
                return;
            }
        }
    }

    private void actualizarMascota() {
        String nombre = inputNombre.getText().toString().trim();
        String especie = spinnerEspecie.getSelectedItem().toString();
        String edadTexto = inputEdad.getText().toString().trim();
        boolean vacunado = checkVacunado.isChecked();
        String estado = spinnerEstado.getSelectedItem().toString();
        String descripcion = inputDescripcion.getText().toString().trim();

        // Validacion de campos obligatorios (la descripcion es opcional)
        if (TextUtils.isEmpty(nombre)) {
            inputNombre.setError("Ingrese el nombre");
            inputNombre.requestFocus();
            return;
        }
        if (spinnerEspecie.getSelectedItemPosition() == 0) {
            // la posicion 0 es "Seleccionar especie"
            Toast.makeText(this, "Seleccione la especie", Toast.LENGTH_SHORT).show();
            spinnerEspecie.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(edadTexto)) {
            inputEdad.setError("Ingrese la edad");
            inputEdad.requestFocus();
            return;
        }

        int edad;
        try {
            edad = Integer.parseInt(edadTexto);
        } catch (NumberFormatException e) {
            inputEdad.setError("La edad debe ser un número entero");
            inputEdad.requestFocus();
            return;
        }
        if (edad < 0 || edad > 30) {
            inputEdad.setError("Ingrese una edad entre 0 y 30 años");
            inputEdad.requestFocus();
            return;
        }

        // Campos a modificar (los nombres deben ser iguales a los del esquema)
        Map<String, Object> cambios = new HashMap<>();
        cambios.put("nombre", nombre);
        cambios.put("especie", especie);
        cambios.put("edad", edad);
        cambios.put("vacunado", vacunado);
        cambios.put("estado", estado);
        cambios.put("descripcion", descripcion);

        btnActualizar.setEnabled(false);

        // 3. update(): modifica solo los campos indicados del documento con ese ID
        documento.update(cambios)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, "Mascota actualizada", Toast.LENGTH_SHORT).show();
                    volverAlListado();
                })
                .addOnFailureListener(e -> {
                    btnActualizar.setEnabled(true);
                    Toast.makeText(this, "Error al actualizar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    // 4. Retornar al listado cerrando Ver y Editar
    private void volverAlListado() {
        Intent intent = new Intent(this, ListarActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}
