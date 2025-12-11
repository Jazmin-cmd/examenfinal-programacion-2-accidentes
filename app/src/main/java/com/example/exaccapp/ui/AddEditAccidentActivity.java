package com.example.exaccapp.ui;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;
import com.example.exaccapp.MainActivity;
import com.example.exaccapp.R;
import com.example.exaccapp.model.Accident;
import com.example.exaccapp.viewmodel.AccidentViewModel;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.google.android.material.textfield.TextInputLayout;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEditAccidentActivity extends AppCompatActivity {

    private static final int REQUEST_IMAGE_CAPTURE = 1;
    private static final int CAMERA_PERMISSION_REQUEST_CODE = 100;

    private EditText mEditTextNombreCompleto;
    private EditText mEditTextCedula;
    private SwitchMaterial mSwitchIps;
    private EditText mEditTextFechaAccidente;
    private TextInputLayout mTextFieldDiasReposo;
    private EditText mEditTextDiasReposo;
    private CheckBox mCheckBoxReposo;
    private EditText mEditTextAntiguedad;
    private CheckBox mCheckBoxCoberturaSeguro;
    private EditText mEditTextContactoEmergencia;
    private Button mButtonTomarFoto;
    private ImageView mImageViewFoto;
    private Button mButtonGuardar;

    private AccidentViewModel mAccidentViewModel;
    private String mCurrentPhotoPath;
    private Accident mCurrentAccident;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_accident);

        mEditTextNombreCompleto = findViewById(R.id.editTextNombreCompleto);
        mEditTextCedula = findViewById(R.id.editTextCedula);
        mSwitchIps = findViewById(R.id.switchIps);
        mEditTextFechaAccidente = findViewById(R.id.editTextFechaAccidente);
        mTextFieldDiasReposo = findViewById(R.id.textFieldDiasReposo);
        mEditTextDiasReposo = findViewById(R.id.editTextDiasReposo);
        mCheckBoxReposo = findViewById(R.id.checkBoxReposo);
        mEditTextAntiguedad = findViewById(R.id.editTextAntiguedad);
        mCheckBoxCoberturaSeguro = findViewById(R.id.checkBoxCoberturaSeguro);
        mEditTextContactoEmergencia = findViewById(R.id.editTextContactoEmergencia);
        mButtonTomarFoto = findViewById(R.id.buttonTomarFoto);
        mImageViewFoto = findViewById(R.id.imageViewFoto);
        mButtonGuardar = findViewById(R.id.buttonGuardar);

        mAccidentViewModel = new ViewModelProvider(this).get(AccidentViewModel.class);

        Intent intent = getIntent();
        if (intent.hasExtra(MainActivity.EXTRA_ACCIDENT)) {
            setTitle(getString(R.string.edit_accident));
            mCurrentAccident = (Accident) intent.getSerializableExtra(MainActivity.EXTRA_ACCIDENT);
            populateUI(mCurrentAccident);
        } else {
            setTitle(getString(R.string.add_accident));
        }

        mCheckBoxReposo.setOnCheckedChangeListener((buttonView, isChecked) -> {
            mTextFieldDiasReposo.setVisibility(isChecked ? View.VISIBLE : View.GONE);
        });

        mEditTextFechaAccidente.setOnClickListener(v -> showDatePickerDialog());

        mButtonTomarFoto.setOnClickListener(v -> {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_REQUEST_CODE);
            } else {
                dispatchTakePictureIntent();
            }
        });

        mButtonGuardar.setOnClickListener(v -> {
            saveAccident();
        });
    }

    private void populateUI(Accident accident) {
        mEditTextNombreCompleto.setText(accident.getNombreCompletoFuncionario());
        mEditTextCedula.setText(accident.getCedula());
        mSwitchIps.setChecked(accident.getIps().equals(getString(R.string.yes)));
        mEditTextFechaAccidente.setText(accident.getFechaAccidente());
        mCheckBoxReposo.setChecked(accident.isReposo());
        mTextFieldDiasReposo.setVisibility(accident.isReposo() ? View.VISIBLE : View.GONE);
        mEditTextDiasReposo.setText(String.valueOf(accident.getDiasReposo()));
        mEditTextAntiguedad.setText(String.valueOf(accident.getAntiguedad()));
        mCheckBoxCoberturaSeguro.setChecked(accident.isCoberturaSeguroPrivado());
        mEditTextContactoEmergencia.setText(accident.getContactoEmergencia());
        mCurrentPhotoPath = accident.getFotoUri();
        if (mCurrentPhotoPath != null) {
            mImageViewFoto.setImageURI(Uri.parse(mCurrentPhotoPath));
        }
    }

    private void showDatePickerDialog() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                (view, year1, monthOfYear, dayOfMonth) -> {
                    String selectedDate = dayOfMonth + "/" + (monthOfYear + 1) + "/" + year1;
                    mEditTextFechaAccidente.setText(selectedDate);
                }, year, month, day);
        datePickerDialog.show();
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                // Error occurred while creating the File
            }
            if (photoFile != null) {
                Uri photoURI = FileProvider.getUriForFile(this,
                        "com.example.exaccapp.fileprovider",
                        photoFile);
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQUEST_IMAGE_CAPTURE);
            }
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );
        mCurrentPhotoPath = image.getAbsolutePath();
        return image;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_IMAGE_CAPTURE && resultCode == RESULT_OK) {
            mImageViewFoto.setImageURI(Uri.parse(mCurrentPhotoPath));
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                dispatchTakePictureIntent();
            } else {
                Toast.makeText(this, getString(R.string.camera_permission_required), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveAccident() {
        String nombreCompleto = mEditTextNombreCompleto.getText().toString().trim();
        String cedula = mEditTextCedula.getText().toString().trim();
        String fechaAccidente = mEditTextFechaAccidente.getText().toString().trim();

        if (TextUtils.isEmpty(nombreCompleto)) {
            mEditTextNombreCompleto.setError(getString(R.string.required_field));
            return;
        }

        if (TextUtils.isEmpty(cedula)) {
            mEditTextCedula.setError(getString(R.string.required_field));
            return;
        }

        if (TextUtils.isEmpty(fechaAccidente)) {
            mEditTextFechaAccidente.setError(getString(R.string.required_field));
            Toast.makeText(this, getString(R.string.please_select_a_date), Toast.LENGTH_SHORT).show();
            return;
        }

        String ips = mSwitchIps.isChecked() ? getString(R.string.yes) : getString(R.string.no);
        boolean reposo = mCheckBoxReposo.isChecked();
        String diasReposoStr = mEditTextDiasReposo.getText().toString().trim();
        int diasReposo = 0;
        if (reposo && !TextUtils.isEmpty(diasReposoStr)) {
            diasReposo = Integer.parseInt(diasReposoStr);
        }

        String antiguedadStr = mEditTextAntiguedad.getText().toString().trim();
        int antiguedad = 0;
        if (!TextUtils.isEmpty(antiguedadStr)) {
            antiguedad = Integer.parseInt(antiguedadStr);
        }

        boolean coberturaSeguro = mCheckBoxCoberturaSeguro.isChecked();
        String contactoEmergencia = mEditTextContactoEmergencia.getText().toString().trim();

        if (mCurrentAccident != null) {
            mCurrentAccident.setNombreCompletoFuncionario(nombreCompleto);
            mCurrentAccident.setCedula(cedula);
            mCurrentAccident.setIps(ips);
            mCurrentAccident.setFechaAccidente(fechaAccidente);
            mCurrentAccident.setDiasReposo(diasReposo);
            mCurrentAccident.setReposo(reposo);
            mCurrentAccident.setAntiguedad(antiguedad);
            mCurrentAccident.setCoberturaSeguroPrivado(coberturaSeguro);
            mCurrentAccident.setContactoEmergencia(contactoEmergencia);
            mCurrentAccident.setFotoUri(mCurrentPhotoPath);
            mAccidentViewModel.update(mCurrentAccident);
        } else {
            Accident accident = new Accident();
            accident.setNombreCompletoFuncionario(nombreCompleto);
            accident.setCedula(cedula);
            accident.setIps(ips);
            accident.setFechaAccidente(fechaAccidente);
            accident.setDiasReposo(diasReposo);
            accident.setReposo(reposo);
            accident.setAntiguedad(antiguedad);
            accident.setCoberturaSeguroPrivado(coberturaSeguro);
            accident.setContactoEmergencia(contactoEmergencia);
            accident.setFotoUri(mCurrentPhotoPath);
            mAccidentViewModel.insert(accident);
        }
        finish();
    }
}
