package com.svalero.saludate.presenter;

import android.content.Context;

import com.svalero.saludate.contract.CalendarSaveDayContract;
import com.svalero.saludate.domain.HealthEntry;
import com.svalero.saludate.model.CalendarSaveDayModel;

import java.util.List;

public class CalendarSaveDayPresenter implements CalendarSaveDayContract.Presenter {

    //region Properties

    private final CalendarSaveDayContract.View view;
    private final CalendarSaveDayContract.Model model;
    private final Context context;

    //endregion

    //region Constructor

    public CalendarSaveDayPresenter(CalendarSaveDayContract.View view, Context context) {
        this.view = view;
        this.model = new CalendarSaveDayModel();
        this.context = context;
    }

    //endregion

    //region Override from contract

    @Override
    public void saveOrUpdateHealthEntries(List<HealthEntry> healthEntries) {
        model.saveOrUpdateHealthEntries(healthEntries, context, task -> {
            if (task.isSuccessful()) {
                view.onSaveSuccess();
            } else {
                view.showError(task.getException().getMessage());
            }
        });
    }

    //endregion
}
