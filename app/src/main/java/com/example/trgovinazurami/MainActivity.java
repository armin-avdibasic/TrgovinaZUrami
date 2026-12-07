package com.example.trgovinazurami;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 1. Povežemo XML elemente
        TextView txtPodnaslov = findViewById(R.id.txtPodnaslov);
        RecyclerView seznam = findViewById(R.id.recyclerViewUre);

        // 2. Podatki: seznam ur
        List<Ura> ure = new ArrayList<>();
        ure.add(new Ura("Casio F-91W", "digitalna, klasika", 19.90));
        ure.add(new Ura("Casio G-Shock GA-2100", "digitalno-analogna, robustna", 99.00));
        ure.add(new Ura("Citizen Eco-Drive", "solarna, analogna", 189.00));
        ure.add(new Ura("Seiko 5 Sports", "avtomatska, jeklena", 279.00));
        ure.add(new Ura("Tissot PRX", "kvarčna, jeklena", 395.00));
        ure.add(new Ura("Garmin Forerunner 265", "pametna, športna", 449.00));

        // Niz iz strings.xml s številom ur (%1$d)
        txtPodnaslov.setText(getString(R.string.podnaslov_trgovina, ure.size()));

        // 3. Ure prikažemo eno pod drugo
        seznam.setLayoutManager(new LinearLayoutManager(this));

        // 4. Adapter: ob kliku na uro pokažemo Toast in odpremo NakupActivity
        UraAdapter adapter = new UraAdapter(ure, ura -> {
            Toast.makeText(
                    MainActivity.this,
                    getString(R.string.toast_izbral, ura.getIme()),
                    Toast.LENGTH_SHORT
            ).show();

            Intent intent = new Intent(
                    MainActivity.this,
                    NakupActivity.class
            );
            // Z Intentom pošljemo podatke o uri na drugi zaslon
            intent.putExtra("ime", ura.getIme());
            intent.putExtra("cena", ura.getCena());

            startActivity(intent);
        });

        seznam.setAdapter(adapter);

        // 5. Ali je bila aplikacija odprta s klikom na obvestilo?
        preveriOdpiranjeIzObvestila(getIntent());
    }

    // Pokliče se, ko je MainActivity že odprt in ga znova odpre obvestilo
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        preveriOdpiranjeIzObvestila(intent);
    }

    private void preveriOdpiranjeIzObvestila(Intent intent) {
        if (intent != null
                && intent.getBooleanExtra("iz_obvestila", false)) {
            Toast.makeText(
                    MainActivity.this,
                    getString(R.string.toast_iz_obvestila),
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
