package com.svalero.saludate.model;

import android.content.Context;
import android.util.Log;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.svalero.saludate.R;
import com.svalero.saludate.contract.SettingsTrackingContract;
import com.svalero.saludate.domain.HealthItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SettingsTrackingModel implements SettingsTrackingContract.Model {

    //region Properties

    private static final String TAG = SettingsConfigureModel.class.getSimpleName();
    private final FirebaseAuth mAuth;
    private final FirebaseFirestore db;

    //endregion

    //region Constructor

    public SettingsTrackingModel() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    //endregion

    //region Override from contract

    @Override
    public void getHealthItems(Context context, OnCompleteListener<List<HealthItem>> callback) {
        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        if (firebaseUser == null)
            callback.onComplete(Tasks.forException(new IllegalStateException(context.getString(R.string.error_user_not_authenticated))));

        db.collection("healthItem")
                .whereEqualTo("idUser", firebaseUser.getUid())
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<HealthItem> healthItems = new ArrayList<>();
                        for (DocumentSnapshot document : task.getResult()) {
                            HealthItem item = document.toObject(HealthItem.class);
                            if (item != null) {
                                item.setId(document.getId());
                                healthItems.add(item);
                            }
                        }
                        Log.d(TAG, "HealthItems retrieved: " + healthItems.size());
                        if (callback != null)
                            callback.onComplete(Tasks.forResult(healthItems));
                    } else {
                        Log.w(TAG, "Error getting healthItems.", task.getException());
                        if (callback != null)
                            callback.onComplete(Tasks.forException(Objects.requireNonNull(task.getException())));
                    }
                });
    }

    //endregion
}
