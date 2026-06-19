package com.svalero.saludate.contract;

import android.content.Context;

import com.google.android.gms.tasks.OnCompleteListener;
import com.svalero.saludate.domain.HealthItem;

import java.util.List;

public interface SettingsConfigureContract {
    interface Model {
        void getHealthItems(Context context, OnCompleteListener<List<HealthItem>> callback);
        void saveOrUpdateHealthEntry(HealthItem healthItem, Context context, OnCompleteListener<String> callback);
        void deleteHealthItem(String id, Context context, OnCompleteListener<Void> callback);
    }

    interface View {
        void clearInputs();
        void setHealthItemsDataInControls(List<HealthItem> healthItems);
        void showError(String message);
        void onSaveSuccess();
        void onDeleteSuccess();
    }

    interface Presenter {
        void getHealthItemsData();
        void saveOrUpdateHealthEntry(HealthItem healthItem);
        void deleteHealthItem(String id);
    }
}
