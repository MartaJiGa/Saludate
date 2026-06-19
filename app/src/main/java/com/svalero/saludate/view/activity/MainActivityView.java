package com.svalero.saludate.view.activity;

import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.Manifest;
import android.util.Log;

import com.svalero.saludate.R;
import com.svalero.saludate.presenter.UserLoginPresenter;
import com.svalero.saludate.view.fragment.CalendarFragmentView;
import com.svalero.saludate.view.fragment.UserFragmentView;

public class MainActivityView extends AppCompatActivity {

    //region Properties

    private BottomNavigationView bottomNavigationView;
    private static final int NOTIFICATION_PERMISSION_REQUEST = 101;

    //endregion

    //region Lifecycle

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottom_navigation);

        prepareListeners();
        requestNotificationPermission();

        // Load main fragment
        bottomNavigationView.setSelectedItemId(R.id.nav_calendar);
        loadFragment(new CalendarFragmentView());
    }

    //endregion

    //region Methods

    private void prepareListeners(){
        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            if (item.getItemId() == R.id.nav_calendar)
                fragment = new CalendarFragmentView();
            else if (item.getItemId() == R.id.nav_user)
                fragment = new UserFragmentView();

            if (fragment != null) {
                loadFragment(fragment);
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment){
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment, null)
                .commit();
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            {
                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        NOTIFICATION_PERMISSION_REQUEST);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == NOTIFICATION_PERMISSION_REQUEST) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Log.d("PERMISSION", "Notification permission accepted");
            } else {
                Log.w("PERMISSION", "Notification permission denied");
            }
        }
    }

    //endregion
}
