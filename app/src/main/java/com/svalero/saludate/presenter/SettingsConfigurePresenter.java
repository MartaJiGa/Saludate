package com.svalero.saludate.presenter;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.svalero.saludate.contract.SettingsConfigureContract;
import com.svalero.saludate.domain.HealthItem;
import com.svalero.saludate.model.SettingsConfigureModel;

import java.util.List;
import java.util.Objects;

public class SettingsConfigurePresenter implements SettingsConfigureContract.Presenter {

    //region Properties

    private final SettingsConfigureContract.View view;
    private final SettingsConfigureContract.Model model;
    private final Context context;

    //endregion

    //region Constructor

    public SettingsConfigurePresenter(SettingsConfigureContract.View view, Context context) {
        this.view = view;
        this.model = new SettingsConfigureModel();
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
                    view.clearInputs();
                    view.setHealthItemsDataInControls((List<HealthItem>) task.getResult());
                } else {
                    view.clearInputs();
                    view.showError(Objects.requireNonNull(task.getException()).getMessage());
                }
            }
        });
    }

    @Override
    public void saveOrUpdateHealthEntry(HealthItem healthItem) {
        model.saveOrUpdateHealthEntry(healthItem, context, task -> {
            if (task.isSuccessful())
                view.onSaveSuccess();
            else view.showError(task.getException().getMessage());
        });
    }

    @Override
    public void deleteHealthItem(String id) {
        model.deleteHealthItem(id, context, task -> {
            if (task.isSuccessful())
                view.onDeleteSuccess();
            else view.showError(task.getException().getMessage());
        });
    }

    //endregion
}
