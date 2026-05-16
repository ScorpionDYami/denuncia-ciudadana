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

import androidx.annotation.NonNull;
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
    private static final int TAKE_PHOTO_REQUEST = 2;
    private static final int CAMERA_PERMISSION_CODE = 100; // Código para identificar la solicitud de permiso
    private EditText etNombre, etDireccion, etCelular, etCorreo, etdescripcion;
    private Spinner spColonia, spTipoReporte;
    private ImageView imgPrevisualizacion;
    private Button btnAdjuntar, btnEnviar, btnCancelar;
    private String cadenaBase64 = null;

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
                CharSequence[] opciones = {"Seleccionar de Galería", "Tomar Fotografía", "Cancelar"};

                android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(FormularioActivity.this);
                builder.setTitle("Adjuntar Evidencia");
                builder.setItems(opciones, new android.content.DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(android.content.DialogInterface dialog, int item) {
                        if (opciones[item].equals("Seleccionar de Galería")) {
                            Intent intentGaleria = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                            startActivityForResult(intentGaleria, PICK_IMAGE_REQUEST);

                        } else if (opciones[item].equals("Tomar Fotografía")) {
                            if (androidx.core.content.ContextCompat.checkSelfPermission(FormularioActivity.this,
                                    android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {

                                abrirCamaraNativa();

                            } else {
                                androidx.core.app.ActivityCompat.requestPermissions(FormularioActivity.this,
                                        new String[]{android.Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
                            }

                        } else if (opciones[item].equals("Cancelar")) {
                            dialog.dismiss();
                        }
                    }
                });
                builder.show();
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

        if (resultCode == RESULT_OK && data != null) {

            // CASO 1: El usuario eligió foto desde la Galería
            if (requestCode == PICK_IMAGE_REQUEST && data.getData() != null) {
                Uri uriImagen = data.getData();
                try {
                    InputStream inputStream = getContentResolver().openInputStream(uriImagen);
                    Bitmap bitmap = BitmapFactory.decodeStream(inputStream);

                    imgPrevisualizacion.setImageBitmap(bitmap);
                    cadenaBase64 = convertirBitmapABase64(bitmap);
                } catch (Exception e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Error al procesar la imagen de la galería", Toast.LENGTH_SHORT).show();
                }
            }

            // CASO 2: El usuario tomó una fotografía con la Cámara
            else if (requestCode == TAKE_PHOTO_REQUEST) {
                Bundle extras = data.getExtras();
                if (extras != null) {
                    Bitmap bitmapCamara = (Bitmap) extras.get("data");

                    if (bitmapCamara != null) {
                        imgPrevisualizacion.setImageBitmap(bitmapCamara);
                        cadenaBase64 = convertirBitmapABase64(bitmapCamara);
                    }
                } else {
                    Toast.makeText(this, "No se pudo obtener la captura de la cámara.", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }

    private void abrirCamaraNativa() {
        Intent intentCamara = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            startActivityForResult(intentCamara, TAKE_PHOTO_REQUEST);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al abrir la cámara física.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {

                abrirCamaraNativa();
            } else {
                Toast.makeText(this, "Se requiere el permiso de la cámara para tomar la fotografía.", Toast.LENGTH_LONG).show();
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