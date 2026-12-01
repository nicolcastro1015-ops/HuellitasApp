package com.example.huellitasapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;

/**
 * CREATE: formulario para registrar una nueva mascota en la coleccion "mascotas".
 */
public class AgregarActivity extends AppCompatActivity {

    private EditText inputNombre, inputEdad, inputDescripcion;
    private Spinner spinnerEspecie, spinnerEstado;
    private CheckBox checkVacunado;
    private Button btnGuardar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar);

        inputNombre = findViewById(R.id.input_nombre);
        spinnerEspecie = findViewById(R.id.spinner_especie);
        inputEdad = findViewById(R.id.input_edad);
        checkVacunado = findViewById(R.id.check_vacunado);
        spinnerEstado = findViewById(R.id.spinner_estado);
        inputDescripcion = findViewById(R.id.input_descripcion);
        btnGuardar = findViewById(R.id.btn_guardar);

        btnGuardar.setOnClickListener(v -> guardarMascota());
    }

    private void guardarMascota() {
        String nombre = inputNombre.getText().toString().trim();
        String especie = spinnerEspecie.getSelectedItem().toString();
        String edadTexto = inputEdad.getText().toString().trim();
        boolean vacunado = checkVacunado.isChecked();
        String estado = spinnerEstado.getSelectedItem().toString();
        String descripcion = inputDescripcion.getText().toString().trim();

        // 1. Validacion de campos obligatorios (la descripcion es opcional)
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

        // 2. Validar que la edad sea un entero valido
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

        // evita registrar dos veces si se presiona el boton repetidamente
        btnGuardar.setEnabled(false);

        Mascota nueva = new Mascota(nombre, especie, edad, vacunado, estado, descripcion);

        // 3. add(): crea un documento nuevo con ID automatico
        FirebaseFirestore.getInstance()
                .collection(ListarActivity.COLECCION)
                .add(nueva)
                .addOnSuccessListener(ref -> {
                    Toast.makeText(this, "Mascota registrada correctamente",
                            Toast.LENGTH_SHORT).show();
                    finish();   // vuelve al listado, que se actualiza solo (tiempo real)
                })
                .addOnFailureListener(e -> {
                    btnGuardar.setEnabled(true);
                    Toast.makeText(this, "Error al registrar: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }
}
