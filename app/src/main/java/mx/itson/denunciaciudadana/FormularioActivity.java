package mx.itson.denunciaciudadana;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FormularioActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;
    private EditText etNombre, etDireccion, etCelular, etCorreo, etdescripcion;
    private Spinner spColonia, spTipoReporte;
    private ImageView imgPrevisualizacion;
    private Button btnAdjuntar, btnEnviar, btnCancelar;
    private String cadenaBase64 = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_formulario);

        etNombre = findViewById(R.id.et_nombre);
        etDireccion = findViewById(R.id.et_direccion);
        etCelular = findViewById(R.id.et_celular);
        etCorreo = findViewById(R.id.et_correo);
        etdescripcion = findViewById(R.id.et_descripcion);
        spColonia = findViewById(R.id.sp_colonia);
        spTipoReporte = findViewById(R.id.sp_tipo_reporte);
        imgPrevisualizacion = findViewById(R.id.img_previsualizacion);
        btnAdjuntar = findViewById(R.id.btn_adjuntar_imagen);
        btnEnviar = findViewById(R.id.btn_enviar_reporte);
        btnCancelar = findViewById(R.id.btn_cancelar_reporte);

        btnAdjuntar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, PICK_IMAGE_REQUEST);
            }
        });

        btnEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ejecutarEnvioServicio();
            }
        });

        btnCancelar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uriImagen = data.getData();
            try {
                InputStream inputStream = getContentResolver().openInputStream(uriImagen);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                imgPrevisualizacion.setImageBitmap(bitmap);

                cadenaBase64 = convertirBitmapABase64(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Error al procesar la fotografía", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private String convertirBitmapABase64(Bitmap bitmap) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 70, byteArrayOutputStream); // Reduce peso al 70%
        byte[] bytesImagen = byteArrayOutputStream.toByteArray();
        String resultadoBase64 = Base64.encodeToString(bytesImagen, Base64.DEFAULT);

        return "data:image/png;base64," + resultadoBase64.trim().replace("\n", "");
    }

    private void ejecutarEnvioServicio() {
        String nombre = etNombre.getText().toString().trim();
        String direccion = etDireccion.getText().toString().trim();
        String colonia = spColonia.getSelectedItem().toString();
        String celular = etCelular.getText().toString().trim();
        String correo = etCorreo.getText().toString().trim();
        String tipo = spTipoReporte.getSelectedItem().toString();
        String descripcion = etdescripcion.getText().toString().trim();

        if (nombre.isEmpty() || direccion.isEmpty() || celular.isEmpty() ||
                correo.isEmpty() || descripcion.isEmpty() ||
                spColonia.getSelectedItemPosition() == 0 || spTipoReporte.getSelectedItemPosition() == 0) {
            Toast.makeText(this, "Por favor, complete todos los campos requeridos.", Toast.LENGTH_SHORT).show();
            return;
        }

        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    URL url = new URL("https://mcaconsultores.com.mx/apireporte/reporte.php");
                    HttpURLConnection conexion = (HttpURLConnection) url.openConnection();
                    conexion.setRequestMethod("POST");
                    conexion.setRequestProperty("Content-Type", "application/json");
                    conexion.setRequestProperty("Authorization", "Bearer a0f4dcad-5903-482f-8982-88ec8bc6156e");
                    conexion.setDoOutput(true);

                    JSONObject jsonCuerpo = new JSONObject();
                    jsonCuerpo.put("nombre_interesado", nombre);
                    jsonCuerpo.put("direccion", direccion);
                    jsonCuerpo.put("colonia", colonia.toUpperCase());
                    jsonCuerpo.put("celular", celular);
                    jsonCuerpo.put("correo", correo);
                    jsonCuerpo.put("tipo", tipo.toUpperCase());
                    jsonCuerpo.put("descripcion", descripcion);
                    jsonCuerpo.put("imagen", cadenaBase64);

                    byte[] input = jsonCuerpo.toString().getBytes(StandardCharsets.UTF_8);
                    try (OutputStream os = conexion.getOutputStream()) {
                        os.write(input, 0, input.length);
                    }

                    int codigoRespuesta = conexion.getResponseCode();

                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (codigoRespuesta == HttpURLConnection.HTTP_OK || codigoRespuesta == HttpURLConnection.HTTP_CREATED) {
                                Toast.makeText(FormularioActivity.this, "¡Denuncia registrada con éxito!", Toast.LENGTH_LONG).show();
                                finish();
                            } else {
                                Toast.makeText(FormularioActivity.this, "Error de Servidor. Código: " + codigoRespuesta, Toast.LENGTH_LONG).show();
                            }
                        }
                    });
                    conexion.disconnect();

                } catch (Exception e) {
                    e.printStackTrace();
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(FormularioActivity.this, "Problemas de conexión con la red.", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        });
    }
}