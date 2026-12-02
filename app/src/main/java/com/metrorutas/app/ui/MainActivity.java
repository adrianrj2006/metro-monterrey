package com.metrorutas.app.ui;

import android.app.Activity;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.metrorutas.app.R;
import com.metrorutas.app.algoritmo.Busqueda;
import com.metrorutas.app.algoritmo.Nodo;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

// Pantalla principal.
public class MainActivity extends Activity {

    /*
     * Hora de salida elegida por el usuario en la interfaz, nos la guardamos para poder
     * poder pasársela al código de búsqueda. Inicialmente -1 (antes de que el usuario elija)
     */
    private int horaElegida = -1;
    private int minutoElegido = -1;

    /*
     * Objeto búsqueda para poder pasarle al constructor los datos de la aplicación.
     * Los datos deben pasarse desde MainActivity porque extiende activity (que hereda context) y
     * tiene acceso al context de la aplicación (assets, res, etc). Se contruye al
     * cargar por primera vez la escena y luego se usa para las búsquedas de
     * la aplicación.
     */
    private Busqueda busqueda;

    /*
     * Uno de los arrays guarda los ids, el otro los nombres de las estaciones. Hacen falta los nombres
     * para rellenar los spinners de la interfaz (los desplegables).
     * idEstacion[0] contiene el id asociado a nombreEstaciones[0].
     */
    private final List<String> idsEstaciones = new ArrayList<>();      // para el algoritmo: "AZTLAN"
    private final List<String> nombresEstaciones = new ArrayList<>();  // para el usuario:   "Aztlán"

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        /*
         * Se crea la búsqueda pasándole al constructor de búsqueda los flujos de datos
         * ya abiertos haciendo un open de los assets (datos guardados en los csv).
         */
        try {
            busqueda = new Busqueda(
                    getAssets().open("datos/andenes.csv"),
                    getAssets().open("datos/escenarios_transbordo.csv"),
                    getAssets().open("datos/tramos.csv"),
                    getAssets().open("datos/estaciones.csv"));
        } catch (IOException e) {
            busqueda = null;
        }
        /*
         * Se rellenan los arrays de estaciones.
         * Se crea un adaptador que se rellena con los nombres de las estaciones,
         * Se buscan los spinners en la interfaz según el ID,
         * Se le asignan a los spinners el adaptador calculado.
         */
        cargarEstaciones();

        ArrayAdapter<String> adaptador = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, nombresEstaciones);
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        Spinner spinnerOrigen = findViewById(R.id.spinnerOrigen);
        Spinner spinnerDestino = findViewById(R.id.spinnerDestino);

        spinnerOrigen.setAdapter(adaptador);
        spinnerDestino.setAdapter(adaptador);

        // Botón de la hora. Al pulsarlo se abre el reloj de Android.
        Button botonHora = findViewById(R.id.botonHora);
        botonHora.setOnClickListener(v -> abrirReloj(botonHora));

        // Le asigna al boton buscar la funcion buscarRuta al ser clicado
        findViewById(R.id.botonBuscar).setOnClickListener(v -> buscarRuta());

        /*
         * Barra de pestañas. al elegir una se muestra su página y se ocultan las demás.
         * La barra está fuera de las páginas, así que siempre se queda visible.
         */
        View paginaViaje = findViewById(R.id.paginaViaje);
        View paginaPlano = findViewById(R.id.paginaPlano);
        View paginaLineas = findViewById(R.id.paginaLineas);

        RadioGroup barraPestanas = findViewById(R.id.barraPestanas);
        barraPestanas.setOnCheckedChangeListener((grupo, idPestana) -> {
            paginaViaje.setVisibility(idPestana == R.id.pestanaViaje ? View.VISIBLE : View.GONE);
            paginaPlano.setVisibility(idPestana == R.id.pestanaPlano ? View.VISIBLE : View.GONE);
            paginaLineas.setVisibility(idPestana == R.id.pestanaLineas ? View.VISIBLE : View.GONE);
        });
    }

    // Lee estaciones_ids.csv y rellena las listas de ids y nombres.
    private void cargarEstaciones() {
        try (BufferedReader bf = new BufferedReader(new InputStreamReader(getAssets().open("datos/estaciones_ids.csv"), StandardCharsets.UTF_8))) {

            // Se separan los campos de la linea por "," y se rellenan los arrays.
            String linea = bf.readLine(); // Se consume la primera linea (cabecera de los csv).
            while ((linea = bf.readLine()) != null) {
                if (linea.trim().isEmpty()) continue;
                String[] partes = linea.split(",");
                idsEstaciones.add(partes[0]);
                nombresEstaciones.add(partes[1]);
            }
        } catch (IOException e) {
            idsEstaciones.clear();
            nombresEstaciones.clear();
        }
    }

    /*
     * Buscar los elementos de la interfaz, accede a sus valores, llama a Busqueda con los
     * elementos que ha seleccionado el usuario y le pasa a la escena del itinerario
     * un Intent, una petición que se rellena con los datos calculados por búsqueda convertidos
     * a tipos sencillos de datos para que el Intent los admita.
     */
    private void buscarRuta() {
        if (busqueda == null || idsEstaciones.isEmpty()) {
            avisar(R.string.error_datos);
            return;
        }
        if (horaElegida == -1) {
            avisar(R.string.falta_hora);
            return;
        }

        // Leer la interfaz, convertir nombre estación a id y recoger los valores seleccionados por el usuario.
        Spinner spinnerOrigen = findViewById(R.id.spinnerOrigen);
        Spinner spinnerDestino = findViewById(R.id.spinnerDestino);

        CheckBox checkLluvia = findViewById(R.id.checkLluvia);
        CheckBox checkTransbordos = findViewById(R.id.checkTransbordos);

        RadioGroup grupoPerfil = findViewById(R.id.grupoPerfil);

        String origen = idsEstaciones.get(spinnerOrigen.getSelectedItemPosition());
        String destino = idsEstaciones.get(spinnerDestino.getSelectedItemPosition());
        if (origen.equals(destino)) {
            avisar(R.string.mismo_origen_destino);
            return;
        }

        String franja = franjaDeHora(horaElegida, minutoElegido);
        String perfil = perfilElegido(grupoPerfil.getCheckedRadioButtonId());

        boolean lluvia = checkLluvia.isChecked();
        boolean ignorarTransbordos = checkTransbordos.isChecked();

        // Llamar al algoritmo
        List<Nodo> ruta = busqueda.busqueda(origen, destino, franja, perfil, lluvia, ignorarTransbordos);
        if (ruta == null || ruta.isEmpty()) {
            avisar(R.string.sin_ruta);
            return;
        }

        /*
         * Pasar la ruta al itinerario. Esa escena no ve las variables de otra,
         * así que los datos viajan dentro del Intent.
         */
        ArrayList<String> ids = new ArrayList<>();
        ArrayList<String> nombres = new ArrayList<>();
        ArrayList<String> lineas = new ArrayList<>();

        for (Nodo n : ruta) {
            ids.add(n.getNodo());
            lineas.add(n.getLinea());
            int posicion = idsEstaciones.indexOf(n.getNodo());
            nombres.add(posicion >= 0 ? nombresEstaciones.get(posicion) : n.getNodo());
        }

        Intent intent = new Intent(this, ItinerarioActivity.class);

        intent.putStringArrayListExtra(ItinerarioActivity.EXTRA_IDS, ids);
        intent.putStringArrayListExtra(ItinerarioActivity.EXTRA_NOMBRES, nombres);
        intent.putStringArrayListExtra(ItinerarioActivity.EXTRA_LINEAS, lineas);
                intent.putExtra(ItinerarioActivity.EXTRA_MINUTO_SALIDA, horaElegida * 60 + minutoElegido);

        // Segundos acumulados hasta cada nodo (mismo orden que la ruta).
        List<Double> tiempos = busqueda.getTiemposTrayectos();
        double[] segundos = new double[tiempos.size()];
        for (int i = 0; i < tiempos.size(); i++) {
            segundos[i] = tiempos.get(i);
        }
        intent.putExtra(ItinerarioActivity.EXTRA_SEGUNDOS, segundos);
        startActivity(intent);
    }

    // Traduce una hora a la franja asociada
    private String franjaDeHora(int hora, int minuto) {
        double h = hora + minuto / 60.0;
        if (h < 6 || h >= 22) return "NOCHE";
        boolean puntaManana = h >= 6.5 && h < 9.5;
        boolean puntaTarde = h >= 17.5 && h < 20.5;
        return (puntaManana || puntaTarde) ? "PUNTA" : "VALLE";
    }

    // Traduce el botón marcado en el grupo "Perfil" al texto que usan los CSV y el código búsqueda
    private String perfilElegido(int idBotonMarcado) {
        if (idBotonMarcado == R.id.perfilMovilidad) return "MOVILIDAD_REDUCIDA";
        if (idBotonMarcado == R.id.perfilEquipaje) return "EQUIPAJE";
        return "NORMAL";
    }

    // Muestra un mensaje breve en la parte de abajo de la pantalla.
    private void avisar(int idTexto) {
        Toast.makeText(this, idTexto, Toast.LENGTH_SHORT).show();
    }

    // Muestra el reloj y, al pulsar Aceptar, guarda la hora y la escribe en el botón.
    private void abrirReloj(Button botonHora) {
        // El reloj empieza en la hora actual
        Calendar ahora = Calendar.getInstance();
        int horaInicial = ahora.get(Calendar.HOUR_OF_DAY);
        int minutoInicial = ahora.get(Calendar.MINUTE);

        TimePickerDialog reloj = new TimePickerDialog(this, (vista, hora, minuto) -> {
            horaElegida = hora;
            minutoElegido = minuto;
            botonHora.setText(String.format(Locale.getDefault(), "%02d:%02d", hora, minuto));
            botonHora.setTextColor(getColor(R.color.texto));
        }, horaInicial, minutoInicial, true);

        reloj.show();
    }
}
