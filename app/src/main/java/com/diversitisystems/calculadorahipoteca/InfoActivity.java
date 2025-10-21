package com.diversitisystems.calculadorahipoteca;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

public class InfoActivity extends AppCompatActivity {

    private AdView adView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_info); // Asegúrate de que este archivo XML exista

        TextView tvInfo = findViewById(R.id.tvInfo);
        tvInfo.setText(getString(R.string.info_text));

        // ✅ Inicializa AdMob UNA vez
        MobileAds.initialize(this, initializationStatus -> {});

        // ✅ Asocia la vista del banner
        adView = findViewById(R.id.adView);

        // ✅ Carga el anuncio
        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
    }
}