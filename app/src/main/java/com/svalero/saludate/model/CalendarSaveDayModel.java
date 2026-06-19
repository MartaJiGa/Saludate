package com.svalero.saludate.model;

import android.content.Context;
import android.util.Log;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.svalero.saludate.R;
import com.svalero.saludate.contract.CalendarSaveDayContract;
import com.svalero.saludate.domain.HealthEntry;

import java.util.List;

public class CalendarSaveDayModel implements CalendarSaveDayContract.Model {

    //region Properties

    private static final String TAG = CalendarSaveDayModel.class.getSimpleName();
    private final FirebaseAuth mAuth;
    private final FirebaseFirestore db;

    //endregion

    //region Constructor

    public CalendarSaveDayModel() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    //endregion

    //region Override from contract

    @Override
    public void saveOrUpdateHealthEntries(List<HealthEntry> healthEntries, Context context, OnCompleteListener<String> callback) {
        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        if (firebaseUser == null)
            callback.onComplete(Tasks.forException(new IllegalStateException(context.getString(R.string.error_user_not_authenticated))));

        WriteBatch batch = db.batch();

        for (HealthEntry entry : healthEntries) {
            entry.setIdUser(firebaseUser.getUid());

            DocumentReference documentReference;

            if (entry.getId() != null && !entry.getId().trim().isEmpty()) {
                documentReference = db.collection("healthEntry").document(entry.getId());
            } else {
                documentReference = db.collection("healthEntry").document();
                entry.setId(documentReference.getId());
            }
            batch.set(documentReference, entry);
        }

        batch.commit()
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "saveOrUpdateHealthEntries OK");
                    if (callback != null)
                        callback.onComplete(Tasks.forResult("OK"));
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "saveOrUpdateHealthEntries error", e);
                    if (callback != null)
                        callback.onComplete(Tasks.forException(e));
                });
    }

    //endregion
}
