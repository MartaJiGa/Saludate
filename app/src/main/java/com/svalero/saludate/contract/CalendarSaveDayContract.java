package com.svalero.saludate.contract;

import android.content.Context;

import com.google.android.gms.tasks.OnCompleteListener;
import com.svalero.saludate.domain.HealthEntry;

import java.util.List;

public interface CalendarSaveDayContract {
    interface Model {
        void saveOrUpdateHealthEntries(List<HealthEntry> healthEntries, Context context, OnCompleteListener<String> callback);
    }

    interface View {
        void setHealthEntryDataInControls(List<HealthEntry> healthEntries);
        void showError(String message);
        void onSaveSuccess();
    }

    interface Presenter {
        void saveOrUpdateHealthEntries(List<HealthEntry> healthEntries);
    }
}
