package com.diversitisystems.calculadorahipoteca;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import androidx.appcompat.widget.Toolbar;
import android.graphics.Typeface;


public class MainActivity extends AppCompatActivity {
    EditText etMonto, etInteres, etAnios;
    TextView tvResultado;
    Button btnCalcular, btnMasInfo;
    AdView adView;
    TableLayout tableAmortizacion;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        getSupportActionBar().setTitle("Calculadora Hipoteca");




        // ✅ Inicializar AdMob
        MobileAds.initialize(this, initializationStatus -> {});

        // ✅ Vincular vistas
        etMonto = findViewById(R.id.etMonto);
        etInteres = findViewById(R.id.etInteres);
        etAnios = findViewById(R.id.etAnios);
        tvResultado = findViewById(R.id.tvResultado);
        btnCalcular = findViewById(R.id.btnCalcular);
        adView = findViewById(R.id.adView);
        tableAmortizacion = findViewById(R.id.tableAmortizacion);



        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);

        // ✅ Listeners
        btnCalcular.setOnClickListener(v -> calcularHipoteca());


    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.menu_main, menu);

        // Forzar el color blanco del ícono para API < 26
        MenuItem item = menu.findItem(R.id.action_info);
        if (item.getIcon() != null) {
            item.getIcon().mutate().setTint(getResources().getColor(android.R.color.white));
        }
        return true;
    }


    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_info) {
            // Aquí lanzas la InfoActivity o lo que desees
            Intent intent = new Intent(this, InfoActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }



    private void calcularHipoteca() {
        try {
            double monto = Double.parseDouble(etMonto.getText().toString());
            double interesAnual = Double.parseDouble(etInteres.getText().toString()) / 100;
            int anios = Integer.parseInt(etAnios.getText().toString());

            double mensual = (monto * interesAnual / 12) / (1 - Math.pow(1 + interesAnual / 12, -anios * 12));
            tvResultado.setText(String.format("Pago mensual: $%.2f", mensual));
            generarTablaAmortizacion(monto, interesAnual, anios, mensual);

        } catch (Exception e) {
            Toast.makeText(this, "Verifica los datos", Toast.LENGTH_SHORT).show();
        }
    }

    private void generarTablaAmortizacion(double monto, double interesAnual, int anios, double mensual) {
        tableAmortizacion.removeAllViews(); // Limpiar tabla anterior

        // Encabezado
        TableRow header = new TableRow(this);
        header.setPadding(4, 4, 4, 4);

        String[] encabezados = {"Mes", "Pago", "Interés", "Capital", "Saldo"};
        for (String titulo : encabezados) {
            TextView tv = new TextView(this);
            tv.setText(titulo);
            tv.setTypeface(null, Typeface.BOLD); // ✅ Aquí se aplica negrita
            tv.setPadding(8, 8, 8, 8);
            header.addView(tv);
        }
        tableAmortizacion.addView(header);


        double saldo = monto;
        double interesMensual = interesAnual / 12;
        int totalPagos = anios * 12;

        for (int mes = 1; mes <= totalPagos; mes++) {
            double interes = saldo * interesMensual;
            double capital = mensual - interes;
            saldo -= capital;

            TableRow row = new TableRow(this);
            row.setPadding(4, 4, 4, 4);

            String[] datos = {
                    String.valueOf(mes),
                    String.format("$%.2f", mensual),
                    String.format("$%.2f", interes),
                    String.format("$%.2f", capital),
                    String.format("$%.2f", Math.max(saldo, 0)) // evitar negativos
            };

            for (String dato : datos) {
                TextView tv = new TextView(this);
                tv.setText(dato);
                tv.setPadding(8, 6, 8, 6);
                row.addView(tv);
            }

            tableAmortizacion.addView(row);
        }
    }

}