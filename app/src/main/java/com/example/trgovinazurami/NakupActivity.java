package com.example.trgovinazurami;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

public class NakupActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "narocila";
    private static final int NOTIFICATION_ID = 101;

    private NotificationManagerCompat notificationManager;
    private ActivityResultLauncher<String> dovoljenjeLauncher;

    // Besedilo obvestila pripravimo ob kliku na Kupi
    private String naslovObvestila;
    private String kratkoBesedilo;
    private String daljseBesedilo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nakup);

        // 1. Preberemo podatke, ki jih je poslal MainActivity (Intent)
        String imeUre = getIntent().getStringExtra("ime");
        double osnovnaCena = getIntent().getDoubleExtra("cena", 0);

        // 2. Povežemo XML elemente
        TextView txtIzbranaUra = findViewById(R.id.txtIzbranaUra);
        TextView txtOsnovnaCena = findViewById(R.id.txtOsnovnaCena);
        EditText editIme = findViewById(R.id.editIme);
        RadioGroup groupPascek = findViewById(R.id.groupPascek);
        CheckBox checkEmbalaza = findViewById(R.id.checkEmbalaza);
        CheckBox checkGraviranje = findViewById(R.id.checkGraviranje);
        CheckBox checkGarancija = findViewById(R.id.checkGarancija);
        Spinner spinnerDostava = findViewById(R.id.spinnerDostava);
        TextView txtCenaDostave = findViewById(R.id.txtCenaDostave);
        Button btnKupi = findViewById(R.id.btnKupi);
        Button btnPocisti = findViewById(R.id.btnPocisti);
        TextView txtPovzetek = findViewById(R.id.txtPovzetek);
        Button btnNazaj = findViewById(R.id.btnNazaj);

        txtIzbranaUra.setText(imeUre);
        txtOsnovnaCena.setText(getString(R.string.osnovna_cena, osnovnaCena));

        // 3. Spinner: seznam načinov dostave
        String[] dostave = {
                getString(R.string.dostava_osebno),
                getString(R.string.dostava_posta),
                getString(R.string.dostava_hitra)
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        dostave
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDostava.setAdapter(adapter);

        // Ob spremembi izbire takoj izpišemo ceno dostave
        spinnerDostava.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id) {

                        txtCenaDostave.setText(
                                getString(R.string.cena_dostave, cenaDostave(position))
                        );
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                        // Ni izbranega elementa
                    }
                }
        );

        // 4. Pripravimo obvestila: kanal in zahtevo za dovoljenje
        notificationManager = NotificationManagerCompat.from(this);
        ustvariKanal();

        dovoljenjeLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                dovoljeno -> {
                    if (dovoljeno) {
                        prikaziObvestilo();
                    } else {
                        Toast.makeText(
                                NakupActivity.this,
                                getString(R.string.toast_ni_dovoljenja),
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                }
        );

        // 5. Gumb Kupi
        btnKupi.setOnClickListener(v -> {

            // A. Preberemo ime kupca (EditText)
            String ime = editIme.getText().toString().trim();

            if (ime.isEmpty()) {
                editIme.setError(getString(R.string.napaka_ime));
                Toast.makeText(
                        NakupActivity.this,
                        getString(R.string.toast_prazno),
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            // B. Preberemo izbrani pašček (RadioButton)
            int izbraniId = groupPascek.getCheckedRadioButtonId();

            if (izbraniId == -1) {
                Toast.makeText(
                        NakupActivity.this,
                        getString(R.string.toast_izberi_pascek),
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            RadioButton izbraniRadio = findViewById(izbraniId);
            String pascek = izbraniRadio.getText().toString();

            double skupaj = osnovnaCena;

            if (izbraniId == R.id.radioKovinski) {
                skupaj = skupaj + 25;
            }

            // C. Preberemo označene dodatke (CheckBox)
            StringBuilder dodatki = new StringBuilder();

            if (checkEmbalaza.isChecked()) {
                dodatki.append(getString(R.string.dodatek_embalaza)).append(", ");
                skupaj = skupaj + 5;
            }
            if (checkGraviranje.isChecked()) {
                dodatki.append(getString(R.string.dodatek_graviranje)).append(", ");
                skupaj = skupaj + 15;
            }
            if (checkGarancija.isChecked()) {
                dodatki.append(getString(R.string.dodatek_garancija)).append(", ");
                skupaj = skupaj + 20;
            }

            if (dodatki.length() > 0) {
                // Odstranimo zadnjo vejico in presledek
                dodatki.setLength(dodatki.length() - 2);
            } else {
                dodatki.append(getString(R.string.brez_dodatkov));
            }

            // D. Preberemo izbrano dostavo (Spinner)
            String dostava = spinnerDostava.getSelectedItem().toString();
            int pozicija = spinnerDostava.getSelectedItemPosition();
            skupaj = skupaj + cenaDostave(pozicija);

            // E. Prikažemo povzetek in Toast
            String povzetek = getString(R.string.povzetek,
                    ime, imeUre, pascek, dodatki.toString(), dostava, skupaj);

            txtPovzetek.setText(povzetek);

            Toast.makeText(
                    NakupActivity.this,
                    getString(R.string.toast_nakup, ime),
                    Toast.LENGTH_LONG
            ).show();

            // F. Pripravimo in pošljemo obvestilo
            naslovObvestila = getString(R.string.obvestilo_naslov, ime);
            kratkoBesedilo = getString(R.string.obvestilo_besedilo, imeUre, skupaj);
            daljseBesedilo = povzetek;

            preveriDovoljenje();
        });

        // 6. Gumb Počisti: vse nastavimo nazaj na začetek
        btnPocisti.setOnClickListener(v -> {
            editIme.setText("");
            groupPascek.clearCheck();
            checkEmbalaza.setChecked(false);
            checkGraviranje.setChecked(false);
            checkGarancija.setChecked(false);
            spinnerDostava.setSelection(0);
            txtPovzetek.setText("");

            Toast.makeText(
                    NakupActivity.this,
                    getString(R.string.toast_pocisceno),
                    Toast.LENGTH_SHORT
            ).show();
        });

        // 7. Gumb Nazaj: zapremo ta Activity in se vrnemo v trgovino
        btnNazaj.setOnClickListener(v -> {
            finish();
        });
    }

    // Vrne ceno dostave glede na položaj v Spinnerju (štetje od 0)
    private double cenaDostave(int pozicija) {
        switch (pozicija) {
            case 1:
                return 3.50;   // Pošta Slovenije
            case 2:
                return 7.00;   // Hitra dostava
            default:
                return 0;      // Osebni prevzem
        }
    }

    // Kanal za obvestila (Android 8+)
    private void ustvariKanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel kanal = new NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.kanal_ime),
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            kanal.setDescription(getString(R.string.kanal_opis));

            NotificationManager manager =
                    getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(kanal);
            }
        }
    }

    // Na Androidu 13+ najprej vprašamo za dovoljenje
    private void preveriDovoljenje() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {

            dovoljenjeLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            return;
        }

        prikaziObvestilo();
    }

    // Zgradimo in prikažemo obvestilo
    private void prikaziObvestilo() {
        // Klik na obvestilo odpre trgovino (MainActivity)
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra("iz_obvestila", true);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder obvestilo =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(R.drawable.ic_notification)
                        .setContentTitle(naslovObvestila)
                        .setContentText(kratkoBesedilo)
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText(daljseBesedilo))
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .setContentIntent(pendingIntent)
                        .setAutoCancel(true);

        // Pred notify() še enkrat preverimo dovoljenje
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        notificationManager.notify(NOTIFICATION_ID, obvestilo.build());
    }
}
