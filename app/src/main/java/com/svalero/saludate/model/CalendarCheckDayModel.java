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
import com.svalero.saludate.contract.CalendarCheckDayContract;
import com.svalero.saludate.domain.HealthEntry;
import com.svalero.saludate.domain.HealthItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CalendarCheckDayModel implements CalendarCheckDayContract.Model {

    //region Properties

    private static final String TAG = CalendarCheckDayModel.class.getSimpleName();
    private final FirebaseAuth mAuth;
    private final FirebaseFirestore db;

    //endregion

    //region Constructor

    public CalendarCheckDayModel() {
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

    @Override
    public void getHealthEntriesByDate(String date, Context context, OnCompleteListener<List<HealthEntry>> callback) {
        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        if (firebaseUser == null)
            callback.onComplete(Tasks.forException(new IllegalStateException(context.getString(R.string.error_user_not_authenticated))));

        db.collection("healthEntry")
                .whereEqualTo("idUser", firebaseUser.getUid())
                .whereEqualTo("dateString", date)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        List<HealthEntry> healthEntries = new ArrayList<>();
                        for (DocumentSnapshot document : task.getResult()) {
                            HealthEntry item = document.toObject(HealthEntry.class);
                            if (item != null) {
                                item.setId(document.getId());
                                healthEntries.add(item);
                            }
                        }
                        Log.d(TAG, "healthEntries retrieved: " + healthEntries.size());
                        if (callback != null)
                            callback.onComplete(Tasks.forResult(healthEntries));
                    } else {
                        Log.w(TAG, "Error getting healthEntries.", task.getException());
                        if (callback != null)
                            callback.onComplete(Tasks.forException(Objects.requireNonNull(task.getException())));
                    }
                });
    }

    //endregion
}
