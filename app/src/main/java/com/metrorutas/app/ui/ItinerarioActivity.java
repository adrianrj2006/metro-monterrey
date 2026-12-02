package com.metrorutas.app.ui;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.metrorutas.app.R;

import java.util.ArrayList;
import java.util.Locale;

// Página del itinerario. Recibe la ruta calculada desde MainActivity.
public class ItinerarioActivity extends Activity {

    // Nombres de los datos que se pasan en el Intent.
    public static final String EXTRA_IDS = "ids";
    public static final String EXTRA_NOMBRES = "nombres";
    public static final String EXTRA_LINEAS = "lineas";

    // Hora de salida en minutos desde medianoche 08:15 -> 495.
    public static final String EXTRA_MINUTO_SALIDA = "minutoSalida";

    /*
     * Segundos acumulados desde la salida hasta cada nodo de la ruta.
     * segundos[i] es el tiempo de ids.get(i).
     */
    public static final String EXTRA_SEGUNDOS = "segundos";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_itinerario);

        // Boton volver. cierra esta página y se ve otra vez la anterior (Viaje).
        findViewById(R.id.botonVolver).setOnClickListener(v -> finish());

        // Sacar los datos del Intent.
        ArrayList<String> ids = getIntent().getStringArrayListExtra(EXTRA_IDS);
        ArrayList<String> nombres = getIntent().getStringArrayListExtra(EXTRA_NOMBRES);
        ArrayList<String> lineas = getIntent().getStringArrayListExtra(EXTRA_LINEAS);

        int minutoSalida = getIntent().getIntExtra(EXTRA_MINUTO_SALIDA, -1);
        double[] segundos = getIntent().getDoubleArrayExtra(EXTRA_SEGUNDOS);
        if (ids == null || nombres == null || lineas == null || ids.isEmpty()) return;

        // Parte superior: Se busca en la escena y se rellena con los valores calculados.
        TextView horaSalida = findViewById(R.id.horaSalida);
        TextView horaLlegada = findViewById(R.id.horaLlegada);

        horaSalida.setText(formatearHora(minutoSalida, 0));
        horaLlegada.setText(formatearHora(minutoSalida, segundoDe(segundos, ids.size() - 1)));

        /* Se crea un inflador que se va a ir rellenando elemento a elemento según
         * la ruta calculada por búsqueda. Si es una parada se añade el layout de la parada
         * debajo del layout de la escena activa ("listaParadaas") y si es un transbordo
         * igual pero usando el layout del transbordo. Luego rellena los datos del layout
         * que se ha añadido a partir de los datos calculados y lo muestra.
         */
        LinearLayout listaParadas = findViewById(R.id.listaParadas);
        LayoutInflater inflador = getLayoutInflater();
        int paradas = 0;
        int transbordos = 0;

        for (int i = 0; i < ids.size(); i++) {
            // Misma estación que la anterior pero en otra línea = transbordo.
            boolean esTransbordo = i > 0 && ids.get(i).equals(ids.get(i - 1));

            if (esTransbordo) {
                View fila = inflador.inflate(R.layout.item_transbordo, listaParadas, false);
                TextView texto = fila.findViewById(R.id.textoTransbordo);
                texto.setText(getString(R.string.transbordo_a, lineas.get(i)));
                listaParadas.addView(fila);

                transbordos++;
            } else {
                View fila = inflador.inflate(R.layout.item_parada, listaParadas, false);

                TextView hora = fila.findViewById(R.id.horaParada);
                TextView nombre = fila.findViewById(R.id.nombreParada);
                TextView linea = fila.findViewById(R.id.lineaParada);
                View trazo = fila.findViewById(R.id.trazoParada);
                View punto = fila.findViewById(R.id.puntoParada);

                hora.setText(formatearHora(minutoSalida, segundoDe(segundos, i)));
                nombre.setText(nombres.get(i));
                linea.setText(lineas.get(i));

                // Trazo y punto con el color de la línea (L1 amarillo, L2 verde, L3 naranja).
                int color = getColor(colorDeLinea(lineas.get(i)));
                trazo.setBackgroundColor(color);
                punto.setBackgroundTintList(ColorStateList.valueOf(color));

                // Origen y destino en negrita.
                boolean esExtremo = i == 0 || i == ids.size() - 1;
                if (esExtremo) nombre.setTypeface(null, Typeface.BOLD);

                listaParadas.addView(fila);
                paradas++;
            }
        }

        // Resumen bajo la sección superior.
        TextView resumen = findViewById(R.id.textoResumen);
        resumen.setText(getString(R.string.resumen_ruta, paradas, transbordos));
    }

    // Segundos acumulados hasta la posición i de la ruta, o -1 si no hay dato para esa posición.
    private double segundoDe(double[] segundos, int i) {
        if (segundos == null || i >= segundos.length) return -1;
        return segundos[i];
    }

    // Hora de salida + segundos transcurridos. "HH:mm". Si falta algún dato "--:--".
    private String formatearHora(int minutoSalida, double segundosTranscurridos) {
        if (minutoSalida < 0 || segundosTranscurridos < 0) return getString(R.string.hora_vacia);
        int totalMinutos = minutoSalida + (int) Math.round(segundosTranscurridos / 60.0);
        int hora = (totalMinutos / 60) % 24;
        int minuto = totalMinutos % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", hora, minuto);
    }

    // Color de cada línea, definido en colors.xml.
    private int colorDeLinea(String linea) {
        switch (linea) {
            case "L2": return R.color.linea2;
            case "L3": return R.color.linea3;
            default:   return R.color.linea1;
        }
    }
}
