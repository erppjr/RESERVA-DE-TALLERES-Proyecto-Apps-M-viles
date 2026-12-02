package com.example.reservatalleres;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

/**
 *Configuración de la Reserva.
 * Esta pantalla permite al usuario seleccionar el taller deseado,
 * elegir la modalidad, opciones adicionales,
 * ingresar el número de plazas y seleccionar la fecha y hora de la reserva.
 */
public class ConfiguracionReservaActivity extends AppCompatActivity {

    // Nombre del archivo SharedPreferences común para toda la app
    private static final String PREFS_NAME = "ReservaPrefs";

    // Lista de talleres que se cargarán en el desplegable  de talleres
    private final String[] talleres = {
            "Selecciona un taller",
            "Programación Android",
            "Diseño gráfico",
            "Fotografía",
            "Robótica"
    };

    // Declaración de variables para los componentes gráficos de la interfaz
    private Spinner spTaller;
    private RadioGroup rgModalidad;
    private RadioButton rbPresencial;
    private RadioButton rbOnline;
    private CheckBox cbMaterial;
    private CheckBox cbCertificado;
    private EditText etPlazas;
    private DatePicker dpFecha;
    private TimePicker tpHora;
    private CheckBox cbCondiciones;
    private Button btnAnterior;
    private Button btnLimpiar;
    private Button btnRevisar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // llamamos al archivo XML correspondiente
        setContentView(R.layout.activity_configuracion_reserva);

        // asignamos a las referencias que creamos antes con los ids de los elementos de la interfaz
        spTaller = findViewById(R.id.spTaller);
        rgModalidad = findViewById(R.id.rgModalidad);
        rbPresencial = findViewById(R.id.rbPresencial);
        rbOnline = findViewById(R.id.rbOnline);
        cbMaterial = findViewById(R.id.cbMaterial);
        cbCertificado = findViewById(R.id.cbCertificado);
        etPlazas = findViewById(R.id.etPlazas);
        dpFecha = findViewById(R.id.dpFecha);
        tpHora = findViewById(R.id.tpHora);
        cbCondiciones = findViewById(R.id.cbCondiciones);
        btnAnterior = findViewById(R.id.btnAnterior);
        btnLimpiar = findViewById(R.id.btnLimpiar);
        btnRevisar = findViewById(R.id.btnRevisar);



        // Configuración del selector de talleres (Spinner):
        // se usa un ArrayAdapter para vincular la lista 'talleres' con la vista
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, talleres);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spTaller.setAdapter(adapter);

        // Establece el selector de hora en formato de 24 horas
        tpHora.setIs24HourView(true);

        // cargamos lo datos guardados
        cargarDatosGuardados();

        // por lo que tengo entendido al cambiar de pantalla, la nueva pantalla se superpone encima de la original
        //por lo que esta funcion reconoce cuando el boton es presionado y borra la instancia "finish()" de la pantalla actual "v"
        //al borrarla el programa muestra la pantalla anterior
        btnAnterior.setOnClickListener(v -> finish());

        //restablece la configuración a sus valores por defecto
        btnLimpiar.setOnClickListener(v -> limpiarCampos());

        // llama a la funcion validarYRevisar() cuando el boton es presionado
        btnRevisar.setOnClickListener(v -> validarYRevisar());
    }


    //Carga las selecciones previamente guardadas en SharedPreferences para restaurar el estado del formulario.

    private void cargarDatosGuardados() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Restaura la posición del Spinner seleccionada previamente
        int tallerPos = preferences.getInt("taller_pos", 0);
        if (tallerPos >= 0 && tallerPos < talleres.length) {
            spTaller.setSelection(tallerPos); //selecciona la posicion actual del spinner en la lista de talleres
        }

        // Restaura la modalidad seleccionada
        String modalidad = preferences.getString("modalidad", "");
        if ("Presencial".equalsIgnoreCase(modalidad)) {
            rbPresencial.setChecked(true);
        } else if ("Online".equalsIgnoreCase(modalidad)) {
            rbOnline.setChecked(true);
        }

        // Restaura el estado de los CheckBoxes
        cbMaterial.setChecked(preferences.getBoolean("material", false));
        cbCertificado.setChecked(preferences.getBoolean("certificado", false));
        cbCondiciones.setChecked(preferences.getBoolean("condiciones", false));

        // Restaura el texto del número de plazas
        String plazas = preferences.getString("plazas", "");
        etPlazas.setText(plazas);

        // Restaura la fecha seleccionada en el DatePicker
        int anio = preferences.getInt("anio", -1);
        int mes = preferences.getInt("mes", -1);
        int dia = preferences.getInt("dia", -1);
        if (anio != -1 && mes != -1 && dia != -1) {
            dpFecha.updateDate(anio, mes, dia);
        }

        // Restaura la hora seleccionada en el TimePicker
        int hora = preferences.getInt("hora_val", -1);
        int minuto = preferences.getInt("minuto_val", -1);
        if (hora != -1 && minuto != -1) {
            tpHora.setHour(hora);
            tpHora.setMinute(minuto);
        }
    }


    //Restablece los controles de la pantalla de configuración a su estado inicial por defecto.
    private void limpiarCampos() {
        spTaller.setSelection(0);          // Vuelve al primer ítem ("Selecciona un taller")
        rgModalidad.clearCheck();          // Desmarca ambos RadioButton (Presencial / Online)
        cbMaterial.setChecked(false);      // Desmarca casilla de material
        cbCertificado.setChecked(false);   // Desmarca casilla de certificado
        cbCondiciones.setChecked(false);   // Desmarca aceptación de condiciones
        etPlazas.setText("");              // Limpia el texto de plazas
        etPlazas.setError(null);           // Limpia posibles mensajes de error en el campo de plazas
    }


    //Realiza las comprobaciones de validacion para todos los controles del formulario.
    //Si los datos son correctos, guarda la configuracion en SharedPreferences y cambiamos a la siguiente pantalla.

    private void validarYRevisar() {
        // 1. Validar selección del Spinner (debe ser mayor a 0 para que funcione)
        int posicionTaller = spTaller.getSelectedItemPosition();
        if (posicionTaller <= 0) {
            Toast.makeText(this, "Debe seleccionar un taller", Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Validar selección de Modalidad (debe haber una opción seleccionada)
        int idModalidad = rgModalidad.getCheckedRadioButtonId();
        if (idModalidad == -1) {   //si no se selecciona ninguna se envia un toast
            Toast.makeText(this, "Debe seleccionar una modalidad", Toast.LENGTH_SHORT).show();
            return;
        }

        // 3. Validar campo de plazas (que no esté vacío y sea un número entre 1 y 10)
        String plazasTexto = etPlazas.getText().toString().trim();    //ajusta el formato
        if (TextUtils.isEmpty(plazasTexto)) {
            etPlazas.setError("Ingrese el número de plazas");
            return;
        }

        int plazas;
        try {
            plazas = Integer.parseInt(plazasTexto);     //verifica el formato
        } catch (NumberFormatException e) {
            etPlazas.setError("Número de plazas inválido");
            return;
        }

        if (plazas < 1 || plazas > 10) {        //verifica si el numero de plazas esta entre 1 y 10
            etPlazas.setError("El número de plazas debe ser entre 1 y 10");
            return;
        }

        // 4. Validar que el usuario haya aceptado las condiciones de inscripción
        if (!cbCondiciones.isChecked()) {
            Toast.makeText(this, "Debe aceptar las condiciones de inscripción", Toast.LENGTH_SHORT).show();
            return;
        }

        // OBTENCIÓN Y FORMATO DE LOS DATOS SELECCIONADOS
        String tallerSeleccionado = talleres[posicionTaller];
        String modalidadSeleccionada = (idModalidad == R.id.rbPresencial) ? "Presencial" : "Online";

        // Obtener fecha (Nota: los meses van de 0 a 11, por eso se le suma +1 para mostrar)
        int dia = dpFecha.getDayOfMonth();
        int mes = dpFecha.getMonth();
        int anio = dpFecha.getYear();
        String fechaFormateada = String.format(Locale.getDefault(), "%02d/%02d/%04d", dia, mes + 1, anio);      // esto sirve para dar un formato visual de 3 dígitos a la fecha "09/05/2023"

        // Obtener hora y minutos del TimePicker
        int hora = tpHora.getHour();
        int minuto = tpHora.getMinute();
        String horaFormateada = String.format(Locale.getDefault(), "%02d:%02d", hora, minuto);  // esto sirve para dar un formato visual de dos dígitos a la hora y los minutos "09:05"

        // ALMACENAMIENTO EN SHAREDPREFERENCES
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();

        //le pedimos que guarde los datos de las variables que hemos creado anteriormente en sus respectivas keys
        editor.putInt("taller_pos", posicionTaller);
        editor.putString("taller", tallerSeleccionado);
        editor.putString("modalidad", modalidadSeleccionada);
        editor.putBoolean("material", cbMaterial.isChecked());
        editor.putBoolean("certificado", cbCertificado.isChecked());
        editor.putString("plazas", String.valueOf(plazas));
        editor.putInt("plazas_num", plazas);
        editor.putInt("dia", dia);
        editor.putInt("mes", mes);
        editor.putInt("anio", anio);
        editor.putString("fecha", fechaFormateada);
        editor.putInt("hora_val", hora);
        editor.putInt("minuto_val", minuto);
        editor.putString("hora", horaFormateada);
        editor.putBoolean("condiciones", cbCondiciones.isChecked());
        
        // Aplica todos los datos guardados
        editor.apply();

        // NAVEGACIÓN HACIA LA SIGUIENTE PANTALLA (ResumenReservaActivity)
        Intent intent = new Intent(ConfiguracionReservaActivity.this, ResumenReservaActivity.class);
        startActivity(intent);
    }
}