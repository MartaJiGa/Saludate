package com.svalero.saludate.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;

import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.svalero.saludate.R;

public class SettingsFragmentView extends Fragment {

    //region Properties

    private View view;
    private Spinner settingsSpinner;
    private MaterialToolbar toolbar;
    private Fragment fragment;

    //endregion

    //region Lifecycle

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_settings, container, false);

        initializeControls();

        if (savedInstanceState == null) {
            getChildFragmentManager()
                    .beginTransaction()
                    .replace(
                            R.id.fcv_settings,
                            new SettingsTrackingFragmentView()
                    )
                    .commit();
        }

        return view;
    }

    //endregion

    //region Methods

    private void initializeControls(){
        initializeToolbar();
        initializeSpinner();
        settingsSpinner.setSelection(0);
    }

    private void initializeToolbar(){
        toolbar = view.findViewById(R.id.settings_toolbar);
        toolbar.setNavigationOnClickListener(v -> {
            requireActivity().onBackPressed();
        });
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.toolbar_element_add) {
                SettingsConfigureFragmentView configureFragment =
                        (SettingsConfigureFragmentView) getChildFragmentManager()
                                .findFragmentById(R.id.fcv_settings);
                if (configureFragment != null)
                    configureFragment.prepareControlsToSaveNewElement();
                return true;
            } else if (item.getItemId() == R.id.toolbar_element_delete) {
                SettingsConfigureFragmentView configureFragment =
                        (SettingsConfigureFragmentView) getChildFragmentManager()
                                .findFragmentById(R.id.fcv_settings);
                if (configureFragment != null) {
                    configureFragment.deleteElement();
                }
                return true;
            }
            return false;
        });
    }

    private void initializeSpinner(){
        settingsSpinner = view.findViewById(R.id.settings_spinner);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this.requireContext(),
                R.array.settings_array,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        settingsSpinner.setAdapter(adapter);

        settingsSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(position == 0){
                    fragment = new SettingsTrackingFragmentView();
                    toolbar.getMenu().findItem(R.id.toolbar_element_add).setVisible(false);
                    toolbar.getMenu().findItem(R.id.toolbar_element_delete).setVisible(false);
                } else{
                    fragment = new SettingsConfigureFragmentView();
                    toolbar.getMenu().findItem(R.id.toolbar_element_add).setVisible(true);
                    toolbar.getMenu().findItem(R.id.toolbar_element_delete).setVisible(true);
                }

                getChildFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fcv_settings, fragment)
                        .commit();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    //endregion
}
