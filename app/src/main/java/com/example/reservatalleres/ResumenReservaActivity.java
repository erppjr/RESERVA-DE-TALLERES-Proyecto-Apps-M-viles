package com.example.reservatalleres;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Resumen de la Reserva.
 * Esta pantalla muestra una recopilación final de todos los datos introducidos
 * por el usuario en las actividades anteriores (Datos Personales + Configuración de la Reserva),
 * leyéndolos directamente desde SharedPreferences.
 */
public class ResumenReservaActivity extends AppCompatActivity {


    private static final String PREFS_NAME = "ReservaPrefs";

    // Componentes para mostrar los Datos Personales
    private TextView tvNombre;
    private TextView tvCorreo;
    private TextView tvTelefono;
    private TextView tvNotificaciones;
    private TextView tvInformacion;

    // Componentes para mostrar los Datos de la Reserva
    private TextView tvTaller;
    private TextView tvModalidad;
    private TextView tvPlazas;
    private TextView tvMaterial;
    private TextView tvCertificado;
    private TextView tvFecha;
    private TextView tvHora;

    // Botones de acción final
    private Button btnVolver;
    private Button btnEnviar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Carga el archivo XML correspondiente
        setContentView(R.layout.activity_resumen_reserva);

        // Vinculación de TextViews de Datos Personales
        tvNombre = findViewById(R.id.tvNombre);
        tvCorreo = findViewById(R.id.tvCorreo);
        tvTelefono = findViewById(R.id.tvTelefono);
        tvNotificaciones = findViewById(R.id.tvNotificaciones);
        tvInformacion = findViewById(R.id.tvInformacion);

        // Vinculación de TextViews de Datos de la Reserva
        tvTaller = findViewById(R.id.tvTaller);
        tvModalidad = findViewById(R.id.tvModalidad);
        tvPlazas = findViewById(R.id.tvPlazas);
        tvMaterial = findViewById(R.id.tvMaterial);
        tvCertificado = findViewById(R.id.tvCertificado);
        tvFecha = findViewById(R.id.tvFecha);
        tvHora = findViewById(R.id.tvHora);

        // Vinculación de Botones
        btnVolver = findViewById(R.id.btnVolver);
        btnEnviar = findViewById(R.id.btnEnviar);



        // Carga y muestra en los TextViews la información completa consolidada en SharedPreferences
        mostrarDatosGuardados();

        // Listener para el botón "Volver": destruye la pantalla actual y regresa a la pantalla anterior para editar
        btnVolver.setOnClickListener(v -> finish());

        // Listener para el botón "Enviar":
        // simula la confirmación final de la reserva enviando un mensaje Toast
        btnEnviar.setOnClickListener(v -> Toast.makeText(ResumenReservaActivity.this, "Reserva enviada correctamente", Toast.LENGTH_SHORT).show());
    }


     //Lee los datos almacenados en SharedPreferences (Datos Personales + Configuración)
     //y los muestra

    private void mostrarDatosGuardados() {
        // Acceso al almacenamiento de SharedPreferences
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // 1. Lectura de Datos Personales
        String nombre = preferences.getString("nombre", "");
        String correo = preferences.getString("correo", "");
        String telefono = preferences.getString("telefono", "");
        boolean notificaciones = preferences.getBoolean("notificaciones", false);
        boolean informacion = preferences.getBoolean("informacion", false);

        // 2. Lectura de Datos de la Reserva
        String taller = preferences.getString("taller", "");
        String modalidad = preferences.getString("modalidad", "");
        String plazas = preferences.getString("plazas", "");
        boolean material = preferences.getBoolean("material", false);
        boolean certificado = preferences.getBoolean("certificado", false);
        String fecha = preferences.getString("fecha", "");
        String hora = preferences.getString("hora", "");

        // 3. Asignación de valores a los TextViews correspondientes en su formato correspondiente
        tvNombre.setText("Nombre: " + nombre);
        tvCorreo.setText("Correo: " + correo);
        tvTelefono.setText("Teléfono: " + telefono);
        // mostrar textos explicativos en lugar de true/false
        tvNotificaciones.setText("Notificaciones: " + (notificaciones ? "Activadas" : "Desactivadas"));
        tvInformacion.setText("Información: " + (informacion ? "Sí" : "No"));

        tvTaller.setText("Taller: " + taller);
        tvModalidad.setText("Modalidad: " + modalidad);
        tvPlazas.setText("Plazas: " + plazas);
        tvMaterial.setText("Material: " + (material ? "Sí" : "No"));
        tvCertificado.setText("Certificado: " + (certificado ? "Sí" : "No"));
        tvFecha.setText("Fecha: " + fecha);
        tvHora.setText("Hora: " + hora);
    }
}