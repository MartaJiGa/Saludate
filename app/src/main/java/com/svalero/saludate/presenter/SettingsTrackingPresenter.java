package com.svalero.saludate.presenter;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.svalero.saludate.contract.SettingsTrackingContract;
import com.svalero.saludate.domain.HealthItem;
import com.svalero.saludate.model.SettingsTrackingModel;

import java.util.List;
import java.util.Objects;

public class SettingsTrackingPresenter implements SettingsTrackingContract.Presenter {

    //region Properties

    private final SettingsTrackingContract.View view;
    private final SettingsTrackingContract.Model model;
    private final Context context;

    //endregion

    //region Constructor

    public SettingsTrackingPresenter(SettingsTrackingContract.View view, Context context) {
        this.view = view;
        this.model = new SettingsTrackingModel();
        this.context = context;
    }

    //endregion

    //region Override from contract

    @Override
    public void getHealthItemsData() {
        model.getHealthItems(context, new OnCompleteListener<List<HealthItem>>() {
            @Override
            public void onComplete(@NonNull Task<List<HealthItem>> task) {
                if (task.isSuccessful())
                    view.setHealthItemsDataInControls((List<HealthItem>) task.getResult());
                else
                    view.showError(Objects.requireNonNull(task.getException()).getMessage());
            }
        });
    }

    //endregion
}
