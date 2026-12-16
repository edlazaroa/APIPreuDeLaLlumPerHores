package com.example.apipreudelallumperhores;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private final List<String> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;
    private TextView tvOrigen;
    private PreciosDB db;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ListView list = findViewById(R.id.list);
        tvOrigen = findViewById(R.id.tvOrigen);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, items);
        list.setAdapter(adapter);

        db = new PreciosDB(this);
        prefs = getSharedPreferences("config", MODE_PRIVATE);

        String hoy = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        String ultima = prefs.getString("ultima_fecha", "");

        if (hoy.equals(ultima)) {
            // Mismo día: usamos la BBDD local
            mostrarDesdeBD("Datos de la BBDD local (" + hoy + ")");
        } else {
            // Otro día: leemos de la API y actualizamos BBDD + preferencias
            leerDeApi(hoy);
        }
    }

    private void mostrarDesdeBD(String origen) {
        items.clear();
        items.addAll(db.leer());
        adapter.notifyDataSetChanged();
        tvOrigen.setText(origen);
    }

    private void leerDeApi(final String hoy) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://apidatos.ree.es")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        PrecioService service = retrofit.create(PrecioService.class);

        service.getPrecios(hoy + "T00:00", hoy + "T23:59", "hour")
                .enqueue(new Callback<PrecioResponse>() {
            @Override
            public void onResponse(Call<PrecioResponse> call, Response<PrecioResponse> response) {
                if (!response.isSuccessful() || response.body() == null
                        || response.body().included == null
                        || response.body().included.isEmpty()) {
                    fallback("Error de la API: " + response.code());
                    return;
                }
                // Buscamos la serie PVPC (si no, la primera)
                PrecioResponse.Included serie = response.body().included.get(0);
                for (PrecioResponse.Included inc : response.body().included) {
                    if (inc.type != null && inc.type.toUpperCase().contains("PVPC")) {
                        serie = inc;
                        break;
                    }
                }

                double[] precios = new double[24];
                for (PrecioResponse.Valor v : serie.attributes.values) {
                    // datetime: 2026-12-16T13:00:00.000+01:00 -> hora = 13
                    int hora = Integer.parseInt(v.datetime.substring(11, 13));
                    if (hora >= 0 && hora < 24) {
                        precios[hora] = v.value / 1000.0; // €/MWh -> €/kWh
                    }
                }

                db.guardar(hoy, precios);
                prefs.edit().putString("ultima_fecha", hoy).apply();
                mostrarDesdeBD("Datos leídos de la API (" + hoy + ")");
            }

            @Override
            public void onFailure(Call<PrecioResponse> call, Throwable t) {
                fallback("Sin conexión: " + t.getMessage());
            }
        });
    }

    // Si falla la API, enseñamos lo último que haya en la BBDD
    private void fallback(String motivo) {
        Toast.makeText(this, motivo, Toast.LENGTH_LONG).show();
        mostrarDesdeBD("Datos antiguos de la BBDD local");
    }
}
