package com.example.iotmonitor;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends AppCompatActivity {

    TextView tvTitle, tvStatus, tvTemperature, tvHumidity, tvLedStatus, tvAlert, tvLastMeasurement;
    EditText etThreshold;
    Switch switchLed;
    Button btnSimulate, btnReset;
    ImageView ivStatus;

    int defaultAlertColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        tvTitle = findViewById(R.id.tvTitle);
        tvStatus = findViewById(R.id.tvStatus);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvHumidity = findViewById(R.id.tvHumidity);
        tvLedStatus = findViewById(R.id.tvLedStatus);
        tvAlert = findViewById(R.id.tvAlert);
        tvLastMeasurement = findViewById(R.id.tvLastMeasurement);
        etThreshold = findViewById(R.id.etThreshold);
        switchLed = findViewById(R.id.switchLed);
        btnSimulate = findViewById(R.id.btnSimulate);
        btnReset = findViewById(R.id.btnReset);
        ivStatus = findViewById(R.id.ivStatus);

        defaultAlertColor = tvAlert.getCurrentTextColor();

        btnSimulate.setOnClickListener(v -> {
            Random random = new Random();

            double temperature = 20 + random.nextDouble() * 15;
            temperature = Math.round(temperature * 10) / 10.0;

            int humidite = 30 + random.nextInt(51);

            tvTemperature.setText(String.format(Locale.FRANCE, "Température : %.1f °C", temperature));
            tvHumidity.setText("Humidité : " + humidite + " %");
            tvStatus.setText("État : mesure simulée");
            ivStatus.setImageResource(android.R.drawable.presence_online);

            String heure = new SimpleDateFormat("HH:mm:ss", Locale.FRANCE).format(new Date());
            tvLastMeasurement.setText("Dernière mesure : " + heure);

            verifierSeuil(temperature);

            Log.d("IoTMonitor", "Température : " + temperature + " °C, Humidité : " + humidite + " %");
        });

        switchLed.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                tvLedStatus.setText("LED : ON");
                tvLedStatus.setTextColor(Color.parseColor("#4CAF50"));
                Log.d("IoTMonitor", "LED activée");
            } else {
                tvLedStatus.setText("LED : OFF");
                tvLedStatus.setTextColor(Color.GRAY);
                Log.d("IoTMonitor", "LED désactivée");
            }
        });

        btnReset.setOnClickListener(v -> {
            tvTemperature.setText("Température : -- °C");
            tvHumidity.setText("Humidité : -- %");
            tvStatus.setText("État : non connecté");
            tvAlert.setText("Alerte : aucune");
            tvAlert.setTextColor(defaultAlertColor);
            tvLastMeasurement.setText("Dernière mesure : --");
            switchLed.setChecked(false);
            tvLedStatus.setText("LED : OFF");
            tvLedStatus.setTextColor(Color.GRAY);
            etThreshold.setText("");
            ivStatus.setImageResource(android.R.drawable.presence_offline);
            Log.d("IoTMonitor", "Interface réinitialisée");
        });
    }

    private void verifierSeuil(double temperature) {
        String seuilTexte = etThreshold.getText().toString().trim();

        if (seuilTexte.isEmpty()) {
            tvAlert.setText("Seuil invalide");
            tvAlert.setTextColor(Color.parseColor("#FF9800"));
            return;
        }

        try {
            double seuil = Double.parseDouble(seuilTexte.replace(',', '.'));

            if (Double.isNaN(seuil) || Double.isInfinite(seuil)) {
                throw new NumberFormatException();
            }

            if (temperature >= seuil) {
                tvAlert.setText("Alerte : température élevée");
                tvAlert.setTextColor(Color.RED);
            } else {
                tvAlert.setText("Température normale");
                tvAlert.setTextColor(Color.parseColor("#4CAF50"));
            }
        } catch (NumberFormatException e) {
            tvAlert.setText("Seuil invalide");
            tvAlert.setTextColor(Color.parseColor("#FF9800"));
        }
    }
}