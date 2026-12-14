package com.exemplo.toqueauto;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(48, 96, 48, 48);

        TextView info = new TextView(this);
        info.setTextSize(16);
        info.setText("Toque Auto\n\n1) Ative \"Toque Auto\" nos serviços de acessibilidade.\n"
            + "2) Defina o intervalo entre toques (ms).\n"
            + "3) Abra o painel, arraste o círculo vermelho até o lugar desejado e aperte ▶.\n");
        l.addView(info);

        Button acc = new Button(this);
        acc.setText("1. Ativar acessibilidade");
        acc.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            }
        });
        l.addView(acc);

        final EditText iv = new EditText(this);
        iv.setInputType(InputType.TYPE_CLASS_NUMBER);
        iv.setHint("Intervalo em ms (mín. 50)");
        iv.setText(String.valueOf(getSharedPreferences("c", 0).getLong("i", 500)));
        l.addView(iv);

        Button open = new Button(this);
        open.setText("2. Abrir painel flutuante");
        open.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                try {
                    long val = Long.parseLong(iv.getText().toString());
                    getSharedPreferences("c", 0).edit().putLong("i", val).apply();
                } catch (Exception ignored) {}
                if (TouchService.instance == null) {
                    Toast.makeText(MainActivity.this, "Ative a acessibilidade primeiro", Toast.LENGTH_LONG).show();
                } else {
                    TouchService.instance.showPanel();
                    moveTaskToBack(true);
                }
            }
        });
        l.addView(open);
        setContentView(l);
    }
}
