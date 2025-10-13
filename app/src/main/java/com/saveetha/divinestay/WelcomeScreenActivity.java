package com.saveetha.divinestay;

import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class WelcomeScreenActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome_screen);

        Button btnSubscribe = findViewById(R.id.btnSubscribe);
        TextView textMaybeLater = findViewById(R.id.textMaybeLater);

        // Underline "Maybe Later"
        textMaybeLater.setPaintFlags(
                textMaybeLater.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG
        );

        btnSubscribe.setOnClickListener(v ->
                Toast.makeText(this, "Not available right now", Toast.LENGTH_SHORT).show()
        );

        textMaybeLater.setOnClickListener(v -> {
            Intent intent = new Intent(WelcomeScreenActivity.this, LoginSignupActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
