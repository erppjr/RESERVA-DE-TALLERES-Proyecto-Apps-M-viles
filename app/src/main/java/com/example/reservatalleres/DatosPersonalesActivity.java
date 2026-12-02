package com.example.reservatalleres;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Solicitud de Datos Personales.
 * Esta pantalla recopila la información personal del usuario (Nombre, Correo, Teléfono),
 * sus preferencias de notificaciones, para guardarlos en SharedPreferences.
 */
public class DatosPersonalesActivity extends AppCompatActivity {

    // Nombre del archivo SharedPreferences común para toda la app
    private static final String PREFS_NAME = "ReservaPrefs";

    // Declaración de las variables para los componentes gráficos de la interfaz
    private EditText etNombre;
    private EditText etCorreo;
    private EditText etTelefono;
    private Switch swNotificaciones;
    private CheckBox cbInformacion;
    private Button btnContinuar;
    private Button btnLimpiar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // llamamos al archivo XML correspondiente
        setContentView(R.layout.activity_datos_personales);

        // asignamos a las referencias que creamos antes con los ids de los elementos de la interfaz
        etNombre = findViewById(R.id.etNombre);
        etCorreo = findViewById(R.id.etCorreo);
        etTelefono = findViewById(R.id.etTelefono);
        swNotificaciones = findViewById(R.id.swNotificaciones);
        cbInformacion = findViewById(R.id.cbInformacion);
        btnContinuar = findViewById(R.id.btnContinuar);
        btnLimpiar = findViewById(R.id.btnLimpiar);




        // Carga y muestra los datos de SharedPreferences
        cargarDatosGuardados();

        // llamamos a las funciones de los botones"

        btnLimpiar.setOnClickListener(v -> limpiarCampos());
        btnContinuar.setOnClickListener(v -> validarYContinuar());
    }

    // cargamos los datos guardados en SharedPreferences al iniciar
    private void cargarDatosGuardados() {
        // iniciamos sharedpreferences
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Lectura de valores.
        // Si la clave no existe s e usa el valor por defecto indicado en el segundo parametro
        String nombre = preferences.getString("nombre", "");
        String correo = preferences.getString("correo", "");
        String telefono = preferences.getString("telefono", "");
        boolean notificaciones = preferences.getBoolean("notificaciones", false);
        boolean informacion = preferences.getBoolean("informacion", false);

        // mostramos los datos guardados en la interfaz
        etNombre.setText(nombre);
        etCorreo.setText(correo);
        etTelefono.setText(telefono);
        swNotificaciones.setChecked(notificaciones);
        cbInformacion.setChecked(informacion);
    }


     // retablece los balores preeterminados

    private void limpiarCampos() {
        // Restablece los textos a vacío
        etNombre.setText("");
        etCorreo.setText("");
        etTelefono.setText("");

        // Desmarca el Switch y el CheckBox
        swNotificaciones.setChecked(false);
        cbInformacion.setChecked(false);

        // Borra los mensajes de error de los campos
        etNombre.setError(null);
        etCorreo.setError(null);
        etTelefono.setError(null);
    }


     //Valida que los datos ingresados por el usuario sean validos.
     //Si la validación es exitosa, guarda los datos en SharedPreferences y cambiamos de pantalla


    private void validarYContinuar() {
        // Obtiene el texto ingresado en cada campo y elimina espacios en blanco al inicio y final de la cadena de texto
        // y los guardamos en variables
        String nombre = etNombre.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();

        boolean esValido = true; // Bandera para rastrear la validez del formulario

        //Definicion recomendacion de la IA
        //El método .setError(CharSequence error)
        //es una función nativa de Android (heredada de la clase TextView / EditText) diseñada para la validación visual de formularios.
        //Cuando ejecutas campoTexto.setError("Mensaje de error"), Android hace automáticamente dos cosas:
        //1.
        //Muestra el icono de exclamación rojo (!): Coloca automáticamente un icono circular rojo con un signo de exclamación en el extremo derecho dentro del campo EditText.
        //2.
        //Muestra un globo emergente (Tooltip): Al seleccionar o hacer clic en ese campo, despliega una pequeña ventana flotante de color rojo con el texto descriptivo del error que le pasaste como parámetro.




        // 1. Validación del Nombre (que no esté vacío)
        if (TextUtils.isEmpty(nombre)) {
            etNombre.setError("El nombre no puede estar vacío");
            esValido = false;
        }

        // 2. Validación del Correo Electrónico (que no esté vacío y cumpla el formato de e-mail estándar)
        if (TextUtils.isEmpty(correo)) {
            etCorreo.setError("El correo no puede estar vacío");
            esValido = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {   //verifica el formato del correo electrónico
            etCorreo.setError("Ingrese un correo electrónico válido");
            esValido = false;
        }

        // 3. Validación del Teléfono (que no esté vacío)
        if (TextUtils.isEmpty(telefono)) {
            etTelefono.setError("El teléfono no puede estar vacío");
            esValido = false;
        }

        // Si todos los campos son validos, procedemos a guardar e ir a la siguiente pantalla
        if (esValido) {
            // iniciamos sharedpreferences otrvez y un editor para escribir los datos a guarda
            SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = preferences.edit();

            // Almacena las claves y sus respectivos valores
            editor.putString("nombre", nombre);
            editor.putString("correo", correo);
            editor.putString("telefono", telefono);
            editor.putBoolean("notificaciones", swNotificaciones.isChecked());
            editor.putBoolean("informacion", cbInformacion.isChecked());

            // Guarda los cambios
            editor.apply();

            // Inten para cambiar de pantalla
            Intent intent = new Intent(DatosPersonalesActivity.this, ConfiguracionReservaActivity.class);
            startActivity(intent);
        }
    }
}