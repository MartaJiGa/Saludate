package com.svalero.saludate.model;

import android.content.Context;
import android.util.Log;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.svalero.saludate.R;
import com.svalero.saludate.contract.SettingsConfigureContract;
import com.svalero.saludate.domain.HealthItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class SettingsConfigureModel implements SettingsConfigureContract.Model {

    //region Properties

    private static final String TAG = SettingsConfigureModel.class.getSimpleName();
    private final FirebaseAuth mAuth;
    private final FirebaseFirestore db;

    //endregion

    //region Constructor

    public SettingsConfigureModel() {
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
    public void saveOrUpdateHealthEntry(HealthItem healthItem, Context context, OnCompleteListener<String> callback) {
        FirebaseUser firebaseUser = mAuth.getCurrentUser();
        if (firebaseUser == null)
            callback.onComplete(Tasks.forException(new IllegalStateException(context.getString(R.string.error_user_not_authenticated))));

        healthItem.setIdUser(firebaseUser.getUid());

        DocumentReference documentReference;

        if (healthItem.getId() != null && !healthItem.getId().trim().isEmpty()) {
            documentReference = db.collection("healthItem").document(healthItem.getId());
        } else {
            documentReference = db.collection("healthItem").document();
            healthItem.setId(documentReference.getId());
        }

        documentReference.set(healthItem)
                .addOnSuccessListener(unused -> {
                    Log.d(TAG, "saveOrUpdateHealthItem OK, id: " + healthItem.getId());
                    if (callback != null)
                        callback.onComplete(Tasks.forResult(healthItem.getId()));
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "saveOrUpdateHealthItem error", e);
                    if (callback != null)
                        callback.onComplete(Tasks.forException(e));
                });
    }

    @Override
    public void deleteHealthItem(String id, Context context, OnCompleteListener<Void> callback) {
        db.collection("healthItem")
                .document(id)
                .get()
                .addOnCompleteListener(task -> {
                    Log.d(TAG, "healthItemToDeleteFound OK, id: " + id);
                    if (task.isSuccessful()) {
                        DocumentSnapshot documentSnapshot = task.getResult();
                        FirebaseUser firebaseUser = mAuth.getCurrentUser();
                        if (firebaseUser == null)
                            callback.onComplete(Tasks.forException(new IllegalStateException(context.getString(R.string.error_user_not_authenticated))));

                        if (documentSnapshot.exists() && firebaseUser.getUid()
                                .equals(documentSnapshot.getString("idUser"))) {
                            documentSnapshot.getReference()
                                    .delete()
                                    .addOnCompleteListener(deleteTask -> {
                                        Log.d(TAG, "deleteHealthItem OK, id: " + id);
                                        if (callback != null)
                                            callback.onComplete(deleteTask);
                                    });
                        } else {
                            if (callback != null)
                                callback.onComplete(Tasks.forException(
                                        new SecurityException("No autorizado")));
                        }
                    } else {
                        Log.w(TAG, "deleteHealthItem error", task.getException());
                        if (callback != null)
                            callback.onComplete(Tasks.forException(Objects.requireNonNull(task.getException())));
                    }
                });
    }

    //endregion
}
