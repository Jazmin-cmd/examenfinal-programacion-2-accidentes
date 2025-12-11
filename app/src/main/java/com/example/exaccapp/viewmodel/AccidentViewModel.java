package com.example.exaccapp.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.example.exaccapp.data.AccidentRepository;
import com.example.exaccapp.model.Accident;

import java.util.List;

public class AccidentViewModel extends AndroidViewModel {

    private AccidentRepository mRepository;
    private LiveData<List<Accident>> mAllAccidents;

    public AccidentViewModel(@NonNull Application application) {
        super(application);
        mRepository = new AccidentRepository(application);
        mAllAccidents = mRepository.getAllAccidents();
    }

    public LiveData<List<Accident>> getAllAccidents() {
        return mAllAccidents;
    }

    public void insert(Accident accident) {
        mRepository.insert(accident);
    }

    public void update(Accident accident) {
        mRepository.update(accident);
    }

    public void delete(Accident accident) {
        mRepository.delete(accident);
    }
}
