package com.svalero.saludate.contract;

import android.content.Context;

import com.google.android.gms.tasks.OnCompleteListener;
import com.svalero.saludate.domain.HealthEntry;
import com.svalero.saludate.domain.HealthItem;

import java.util.List;

public interface CalendarCheckDayContract {
    interface Model {
        void getHealthItems(Context context, OnCompleteListener<List<HealthItem>> callback);
        void getHealthEntriesByDate(String date, Context context, OnCompleteListener<List<HealthEntry>> callback);
    }

    interface View {
        void setHealthItemData(List<HealthItem> healthItems);
        void setHealthEntryDataInControls(List<HealthEntry> healthEntries);
        void showError(String message);
    }

    interface Presenter {
        void getHealthItemsData();
        void getHealthEntriesByDate(String date);
    }
}
