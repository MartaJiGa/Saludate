package com.svalero.saludate.contract;

import android.content.Context;

import com.google.android.gms.tasks.OnCompleteListener;
import com.svalero.saludate.domain.HealthItem;

import java.util.List;

public interface SettingsTrackingContract {
    interface Model {
        void getHealthItems(Context context, OnCompleteListener<List<HealthItem>> callback);
    }

    interface View {
        void setHealthItemsDataInControls(List<HealthItem> healthItems);
        void showError(String message);
    }

    interface Presenter {
        void getHealthItemsData();
    }
}
