package mx.itson.denunciaciudadana;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ContactoActivity extends AppCompatActivity {

    private LinearLayout layoutDireccion, layoutCorreo, layoutTelefono;
    private TextView btnReporte;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacto);

        layoutDireccion = findViewById(R.id.layout_direccion);
        layoutCorreo = findViewById(findViewById(R.id.layout_correo).getId());
        layoutTelefono = findViewById(R.id.layout_telefono);
        btnReporte = findViewById(R.id.btn_nav_reporte);

        btnReporte.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ContactoActivity.this, MainActivity.class);
                startActivity(intent);
                overridePendingTransition(0, 0);
                finish();
            }
        });

        layoutDireccion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Uri mapaUri = Uri.parse("geo:30.1111,-109.0433?q=Santa+Maria+de+la+Baceraca+Presidencia");
                Intent intentMapa = new Intent(Intent.ACTION_VIEW, mapaUri);
                startActivity(intentMapa);
            }
        });

        layoutCorreo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentCorreo = new Intent(Intent.ACTION_SENDTO);
                intentCorreo.setData(Uri.parse("mailto:julio.nava92307@potros.itson.edu.mx"));
                intentCorreo.putExtra(Intent.EXTRA_SUBJECT, "Reporte desde App");
                startActivity(intentCorreo);
            }
        });

        layoutTelefono.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intentLlamada = new Intent(Intent.ACTION_DIAL);
                intentLlamada.setData(Uri.parse("tel:6221002760"));
                startActivity(intentLlamada);
            }
        });
    }
}