package com.svalero.saludate.presenter;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.svalero.saludate.contract.CalendarCheckDayContract;
import com.svalero.saludate.domain.HealthEntry;
import com.svalero.saludate.domain.HealthItem;
import com.svalero.saludate.model.CalendarCheckDayModel;

import java.util.List;
import java.util.Objects;

public class CalendarCheckDayPresenter implements CalendarCheckDayContract.Presenter {

    //region Properties

    private final CalendarCheckDayContract.View view;
    private final CalendarCheckDayContract.Model model;
    private final Context context;

    //endregion

    //region Constructor

    public CalendarCheckDayPresenter(CalendarCheckDayContract.View view, Context context) {
        this.view = view;
        this.model = new CalendarCheckDayModel();
        this.context = context;
    }

    //endregion

    //region Override from contract
    @Override
    public void getHealthItemsData() {
        model.getHealthItems(context, new OnCompleteListener<List<HealthItem>>() {
            @Override
            public void onComplete(@NonNull Task<List<HealthItem>> task) {
                if (task.isSuccessful()) {
                    view.setHealthItemData((List<HealthItem>) task.getResult());
                } else {
                    view.showError(Objects.requireNonNull(task.getException()).getMessage());
                }
            }
        });
    }

    @Override
    public void getHealthEntriesByDate(String date) {
        model.getHealthEntriesByDate(date, context, new OnCompleteListener<List<HealthEntry>>() {
            @Override
            public void onComplete(@NonNull Task<List<HealthEntry>> task) {
                if (task.isSuccessful()) {
                    view.setHealthEntryDataInControls((List<HealthEntry>) task.getResult());
                } else {
                    view.showError(Objects.requireNonNull(task.getException()).getMessage());
                }
            }
        });
    }

    //endregion
}
