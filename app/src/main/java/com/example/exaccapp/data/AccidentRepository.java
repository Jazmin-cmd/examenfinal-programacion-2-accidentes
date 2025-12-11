package com.example.exaccapp.data;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.exaccapp.data.local.AppDatabase;
import com.example.exaccapp.data.local.dao.AccidentDao;
import com.example.exaccapp.data.remote.ApiService;
import com.example.exaccapp.data.remote.RetrofitClient;
import com.example.exaccapp.logs.EventLogger;
import com.example.exaccapp.model.Accident;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AccidentRepository {

    private AccidentDao mAccidentDao;
    private LiveData<List<Accident>> mAllAccidents;
    private ApiService mApiService;
    private Application mApplication;

    public AccidentRepository(Application application) {
        mApplication = application;
        AppDatabase db = AppDatabase.getDatabase(application);
        mAccidentDao = db.accidentDao();
        mAllAccidents = mAccidentDao.getAllAccidents();
        mApiService = RetrofitClient.getClient().create(ApiService.class);
    }

    public LiveData<List<Accident>> getAllAccidents() {
        return mAllAccidents;
    }

    public void insert(Accident accident) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mAccidentDao.insert(accident);
            EventLogger.logEvent(mApplication, "New accident record created locally.");
            sendToServer(accident);
        });
    }

    public void update(Accident accident) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mAccidentDao.update(accident);
            EventLogger.logEvent(mApplication, "Accident record updated locally.");
            sendToServer(accident);
        });
    }

    public void delete(Accident accident) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            mAccidentDao.delete(accident);
            EventLogger.logEvent(mApplication, "Accident record deleted locally.");
        });
    }

    private void sendToServer(Accident accident) {
        Map<String, RequestBody> params = new HashMap<>();
        params.put("nombreCompletoFuncionario", RequestBody.create(MultipartBody.FORM, accident.getNombreCompletoFuncionario()));
        params.put("cedula", RequestBody.create(MultipartBody.FORM, accident.getCedula()));
        params.put("ips", RequestBody.create(MultipartBody.FORM, accident.getIps()));
        params.put("fechaAccidente", RequestBody.create(MultipartBody.FORM, accident.getFechaAccidente()));
        params.put("diasReposo", RequestBody.create(MultipartBody.FORM, String.valueOf(accident.getDiasReposo())));
        params.put("reposo", RequestBody.create(MultipartBody.FORM, String.valueOf(accident.isReposo())));
        params.put("antiguedad", RequestBody.create(MultipartBody.FORM, String.valueOf(accident.getAntiguedad())));
        params.put("coberturaSeguroPrivado", RequestBody.create(MultipartBody.FORM, String.valueOf(accident.isCoberturaSeguroPrivado())));
        params.put("contactoEmergencia", RequestBody.create(MultipartBody.FORM, accident.getContactoEmergencia()));

        MultipartBody.Part imagePart = null;
        if (accident.getFotoUri() != null) {
            File imageFile = new File(accident.getFotoUri());
            if (imageFile.exists()) {
                RequestBody requestFile = RequestBody.create(MediaType.parse("image/jpeg"), imageFile);
                imagePart = MultipartBody.Part.createFormData("foto", imageFile.getName(), requestFile);
            }
        }

        mApiService.sendAccident(params, imagePart).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    EventLogger.logEvent(mApplication, "Accident record synchronized with server.");
                } else {
                    EventLogger.logEvent(mApplication, "Error synchronizing accident record with server. Response code: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                EventLogger.logEvent(mApplication, "Failed to synchronize accident record with server: " + t.getMessage());
            }
        });
    }
}
