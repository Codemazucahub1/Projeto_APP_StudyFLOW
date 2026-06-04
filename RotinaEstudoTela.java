package com.app.studyflow;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import com.google.android.material.snackbar.Snackbar;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;

import java.util.Locale;
import java.text.SimpleDateFormat;
import java.util.Date;

public class RotinaEstudoTela extends AppCompatActivity {
    TextView timerText;
    Button iniciar, pausar, resetar;

    EditText editEstudo, editDescanso;

    MaterialAutoCompleteTextView metodoSpinner;
    SwitchMaterial switchTdah;

    CountDownTimer countDownTimer;

    long tempoRestante;
    long tempoInicial;

    boolean rodando = false;
    boolean faseEstudo = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rotina_estudo_tela);

        timerText = findViewById(R.id.timerText);

        iniciar = findViewById(R.id.Iniciar);
        pausar = findViewById(R.id.Pausar);
        resetar = findViewById(R.id.Resetar);

        editEstudo = findViewById(R.id.editEstudo);
        editDescanso = findViewById(R.id.editDescanso);

        metodoSpinner = findViewById(R.id.metodoSpinner);
        switchTdah = findViewById(R.id.switchTdah);

        String[] metodos = {
                "Pomodoro",
                "Foco/total",
                "Concurso"
        };


        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                        android.R.layout.simple_list_item_1,
                        metodos);

        metodoSpinner.setAdapter(adapter);
        metodoSpinner.setKeyListener(null);

        metodoSpinner.setOnItemClickListener((parent, view, position, id) -> {

            switch(position){

                case 0: // Pomodoro
                    editEstudo.setText("25");
                    editDescanso.setText("5");
                    break;

                case 1: // Foque/total
                    editEstudo.setText("30");
                    editDescanso.setText("10");
                    break;

                case 2: // 52/17
                    editEstudo.setText("50");
                    editDescanso.setText("30");
                    break;
            }
            atualizarCronometro();
        });

        switchTdah.setOnCheckedChangeListener((buttonView, isChecked) -> {

            if(isChecked){

                editEstudo.setText("15");
                editDescanso.setText("5");

                atualizarCronometro();

                Snackbar.make(
                        findViewById(android.R.id.content),
                        "🧠 Modo TDAH ativado",
                        Snackbar.LENGTH_LONG
                ).show();
            }
        });

        iniciar.setOnClickListener(v -> iniciarTimer());

        pausar.setOnClickListener(v -> pausarTimer());

        resetar.setOnClickListener(v -> resetarTimer());

        atualizarCronometro();
    }

    private void atualizarCronometro() {

        String estudo = editEstudo.getText().toString();

        if(!estudo.isEmpty()) {

            tempoInicial = Long.parseLong(estudo) * 60000L;
            tempoRestante = tempoInicial;

            atualizarTexto();
        }
    }

    private void iniciarTimer() {

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        if (rodando)
            return;

        countDownTimer = new CountDownTimer(tempoRestante, 1000) {

            @Override
            public void onTick(long millisUntilFinished) {

                tempoRestante = millisUntilFinished;
                atualizarTexto();
            }

            @Override
            public void onFinish() {

                rodando = false;

                // O arthur aqui o banco salva após a sessão concluída
                // (data, minutos de estudo e minutos de descanso)
                if (faseEstudo) {

                    BancoEstudos banco = new BancoEstudos(RotinaEstudoTela.this);

                    String dataAtual =
                            new SimpleDateFormat(
                                    "dd/MM/yyyy",
                                    Locale.getDefault()
                            ).format(new Date());

                    banco.salvarSessao(
                            dataAtual,
                            Integer.parseInt(editEstudo.getText().toString()),
                            Integer.parseInt(editDescanso.getText().toString())
                    );

                    String descanso = editDescanso.getText().toString();

                    if (descanso.isEmpty()) {
                        descanso = "5";
                    }

                    tempoRestante = Long.parseLong(descanso) * 60000L;
                    faseEstudo = false;

                    Snackbar.make(
                            findViewById(android.R.id.content),
                            "☕ Hora do descanso!",
                            Snackbar.LENGTH_LONG
                    ).show();

                } else {

                    String estudo = editEstudo.getText().toString();

                    if (estudo.isEmpty()) {
                        estudo = "25";
                    }

                    tempoRestante = Long.parseLong(estudo) * 60000L;
                    faseEstudo = true;

                    Snackbar.make(
                            findViewById(android.R.id.content),
                            "📚 Volte aos estudos!",
                            Snackbar.LENGTH_LONG
                    ).show();
                }

                atualizarTexto();
                iniciarTimer();
            }
        };

        countDownTimer.start();
        rodando = true;
    }

    private void pausarTimer() {

        if(countDownTimer != null){

            countDownTimer.cancel();
            rodando = false;
        }
    }

    private void resetarTimer() {

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        rodando = false;
        faseEstudo = true;

        atualizarCronometro();
    }

    private void atualizarTexto() {

        int minutos = (int)(tempoRestante / 1000) / 60;
        int segundos = (int)(tempoRestante / 1000) % 60;

        String tempo = String.format(
                Locale.getDefault(),
                "%02d:%02d",
                minutos,
                segundos
        );

        timerText.setText(tempo);
    }
}
