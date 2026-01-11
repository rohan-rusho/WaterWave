package io.mobiapp.pvtappon;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextClimate, editTextWeight;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textWaterWaveResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextClimate = findViewById(R.id.editTextClimate);
        editTextWeight = findViewById(R.id.editTextWeight);
        btnCalculate = findViewById(R.id.btnCalculateWaterTarget);
        btnCopy = findViewById(R.id.btnCopyWaterWave);
        btnShare = findViewById(R.id.btnShareWaterWave);
        btnReset = findViewById(R.id.btnResetWaterWave);
        resultCard = findViewById(R.id.resultCardWaterWave);
        textWaterWaveResult = findViewById(R.id.textWaterWaveResult);

        resultCard.setVisibility(View.VISIBLE);
        textWaterWaveResult.setText("Adjusted water target will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateWaterTarget());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateWaterTarget() {
        String climateStr = editTextClimate.getText().toString().trim();
        String weightStr = editTextWeight.getText().toString().trim();

        if (climateStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Enter climate and weight.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float weight = Float.parseFloat(weightStr);
            String climate = climateStr.toLowerCase();

            if (weight <= 0) {
                resultText = "Weight must be >0.";
            } else if (!climate.equals("hot") && !climate.equals("mild") && !climate.equals("cold")) {
                resultText = "Climate: hot, mild, or cold.";
            } else {
                float base = weight * 0.033f;
                float target = base;
                if (climate.equals("hot")) target *= 1.2f;
                else if (climate.equals("cold")) target *= 0.9f;
                if (target < 1.0f) target = 1.0f;
                resultText = "Adjusted Water Target: " + String.format("%.2f", target) + " L";
            }

            textWaterWaveResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Adjusted Water Target:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Adjusted Water Target:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter a valid number for weight.";
            textWaterWaveResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Adjusted Water Target:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("WaterWave Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Adjusted Water Target:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextClimate.setText("");
        editTextWeight.setText("");
        resultText = "";
        textWaterWaveResult.setText("Adjusted water target will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}