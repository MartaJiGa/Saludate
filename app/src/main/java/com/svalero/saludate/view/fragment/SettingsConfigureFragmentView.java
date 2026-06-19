package com.svalero.saludate.view.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.work.Data;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.google.android.material.textfield.TextInputEditText;
import com.svalero.saludate.R;
import com.svalero.saludate.contract.SettingsConfigureContract;
import com.svalero.saludate.domain.HealthItem;
import com.svalero.saludate.presenter.SettingsConfigurePresenter;
import com.svalero.saludate.util.Constants;
import com.svalero.saludate.util.HealthReminderWorker;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class SettingsConfigureFragmentView extends Fragment implements SettingsConfigureContract.View {

    //region Properties

    private View view;
    private SettingsConfigurePresenter presenter;
    private ScrollView scrollView;
    private TextInputEditText edtName;
    private TextInputEditText edtDescription;
    private TextInputEditText edtRegularity;
    private Spinner settingsConfigureSpinner;
    private Spinner datatypeSpinner;
    private Spinner unitOfTimeSpinner;
    @SuppressLint("UseSwitchCompatOrMaterialCode")
    private Switch hasReminderSwitch;
    private Button btnSave;
    private ConstraintLayout spinnerElementSection;
    private ConstraintLayout settingsNameSection;
    private ConstraintLayout settingsDataTypeSection;
    private List<HealthItem> healthItemList;
    private HealthItem selectedHealthItem;
    private int selectedDatatypeSpinnerPosition;
    private int selectedUnitTimeSpinnerPosition;

    //endregion

    //region Lifecycle

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_settings_configure, container, false);

        healthItemList = new ArrayList<>();
        initializeControls();
        setControlVisibility();

        presenter = new SettingsConfigurePresenter(this, this.getContext());
        presenter.getHealthItemsData();

        return view;
    }

    //endregion

    //region Override from contract

    @Override
    public void clearInputs() {
        edtName.setText("");
        edtDescription.setText("");
        edtRegularity.setText("");
    }

    @Override
    public void setHealthItemsDataInControls(List<HealthItem> healthItems) {
        healthItemList.clear();
        healthItemList.addAll(healthItems);
        ((ArrayAdapter) settingsConfigureSpinner.getAdapter()).notifyDataSetChanged();
        setControlVisibility();

        if (!healthItemList.isEmpty()) {
            settingsConfigureSpinner.setSelection(0);
            selectedHealthItem = healthItemList.get(0);
            loadFormWithItem();
        }
    }

    @Override
    public void showError(String message) {
        new AlertDialog.Builder(view.getContext())
                .setTitle(R.string.errors_while_saving)
                .setMessage(message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    @Override
    public void onSaveSuccess() {
        Toast.makeText(getContext(), R.string.save_success, Toast.LENGTH_SHORT).show();

        if (selectedHealthItem != null) {
            //This line to tests:
            //scheduleImmediateTestNotification(selectedHealthItem);
            if (selectedHealthItem.isReminderEnabled())
                scheduleReminder(selectedHealthItem);
            else
                cancelReminder(selectedHealthItem.getId());
        }

        selectedHealthItem = null;
        presenter.getHealthItemsData();
    }

    @Override
    public void onDeleteSuccess() {
        Toast.makeText(getContext(), R.string.delete_success, Toast.LENGTH_SHORT).show();
        cancelReminder(selectedHealthItem.getId());
        selectedHealthItem = null;
        presenter.getHealthItemsData();
    }

    //endregion

    //region Methods

    private void initializeControls(){
        initializeLayout();
        initializeEditText();
        initializeSettingsConfigureSpinner();
        initializeDatatypeSpinner();
        initializeUnitOfTimeSpinner();
        initializeSwitch();
        initializeButtonListeners();
    }

    private void initializeLayout(){
        scrollView = view.findViewById(R.id.sv_settings_configure);
        spinnerElementSection = view.findViewById(R.id.settings_configure_spinner_section);
        settingsNameSection = view.findViewById(R.id.settings_element_name_layout);
        settingsDataTypeSection = view.findViewById(R.id.settings_element_datatype_layout);
    }

    private void initializeEditText(){
        edtName = view.findViewById(R.id.edt_general_name);
        edtDescription = view.findViewById(R.id.edt_general_description);
        edtRegularity = view.findViewById(R.id.edt_notification_regularity);
    }

    private void initializeSettingsConfigureSpinner(){
        settingsConfigureSpinner = view.findViewById(R.id.settings_configure_spinner);

        ArrayAdapter<HealthItem> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                healthItemList
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        settingsConfigureSpinner.setAdapter(adapter);

        settingsConfigureSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedHealthItem = healthItemList.get(position);
                loadFormWithItem();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void initializeDatatypeSpinner(){
        datatypeSpinner = view.findViewById(R.id.general_datatype_spinner);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this.requireContext(),
                R.array.datatype_array,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        datatypeSpinner.setAdapter(adapter);

        datatypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDatatypeSpinnerPosition = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void initializeUnitOfTimeSpinner(){
        unitOfTimeSpinner = view.findViewById(R.id.notification_unit_time_spinner);
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this.requireContext(),
                R.array.unit_of_time_array,
                android.R.layout.simple_spinner_item
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        unitOfTimeSpinner.setAdapter(adapter);

        unitOfTimeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedUnitTimeSpinnerPosition = position;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void initializeSwitch(){
        hasReminderSwitch = view.findViewById(R.id.notification_sending_switch);
    }

    private void initializeButtonListeners(){
        btnSave = view.findViewById(R.id.btn_settings_configure_save);

        btnSave.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View view) {
                saveElementData();
            }
        });
    }

    private void loadFormWithItem() {
        edtName.setText(selectedHealthItem.getName());
        edtDescription.setText(selectedHealthItem.getDescription());
        edtRegularity.setText(String.valueOf(selectedHealthItem.getRegularityNotification()));
        hasReminderSwitch.setChecked(selectedHealthItem.isReminderEnabled());
        datatypeSpinner.setSelection(selectedHealthItem.getDataTypeCode());
        unitOfTimeSpinner.setSelection(selectedHealthItem.getUnitOfTimeNotificationCode());
    }

    private void setControlVisibility(){
        if(healthItemList == null || healthItemList.size() == 0) {
            scrollView.setVisibility(View.GONE);
            spinnerElementSection.setVisibility(View.GONE);
            settingsNameSection.setVisibility(View.VISIBLE);
            settingsDataTypeSection.setVisibility(View.VISIBLE);
        }
        else {
            scrollView.setVisibility(View.VISIBLE);
            spinnerElementSection.setVisibility(View.VISIBLE);
            settingsNameSection.setVisibility(View.GONE);
            settingsDataTypeSection.setVisibility(View.GONE);
        }
    }

    public void prepareControlsToSaveNewElement() {
        scrollView.setVisibility(View.VISIBLE);
        spinnerElementSection.setVisibility(View.GONE);
        settingsNameSection.setVisibility(View.VISIBLE);
        settingsDataTypeSection.setVisibility(View.VISIBLE);

        healthItemList.clear();
        ((ArrayAdapter) settingsConfigureSpinner.getAdapter()).notifyDataSetChanged();
        selectedHealthItem = null;

        edtName.setText("");
        edtDescription.setText("");
        edtRegularity.setText("");
        datatypeSpinner.setSelection(0);
        unitOfTimeSpinner.setSelection(0);
        hasReminderSwitch.setChecked(false);
    }

    public void deleteElement(){
        if (selectedHealthItem == null) {
            Toast.makeText(getContext(), R.string.no_element_selected, Toast.LENGTH_SHORT).show();
            return;
        }
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.confirm_delete)
                .setMessage(R.string.confirm_delete_message)
                .setPositiveButton(R.string.ok, (dialog, which) ->
                        presenter.deleteHealthItem(selectedHealthItem.getId()))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @SuppressLint("SetTextI18n")
    private void saveElementData(){
        String regularityText = String.valueOf(edtRegularity.getText()).trim();

        if (regularityText.isEmpty() || Integer.parseInt(regularityText) < 15) {
            edtRegularity.setText("15");
            regularityText = "15";
        }

        int regularityNotification = Integer.parseInt(regularityText);

        HealthItem newHealthItem = new HealthItem();
        newHealthItem.setName(String.valueOf(edtName.getText()).trim());
        newHealthItem.setDescription(String.valueOf(edtDescription.getText()).trim());
        newHealthItem.setUnitOfTimeNotificationCode(selectedUnitTimeSpinnerPosition);
        newHealthItem.setRegularityNotification(regularityNotification);
        newHealthItem.setReminderEnabled(hasReminderSwitch.isChecked());

        if (selectedHealthItem == null)
            newHealthItem.setDataTypeCode(datatypeSpinner.getSelectedItemPosition());
        else
            newHealthItem.setDataTypeCode(selectedHealthItem.getDataTypeCode());

        if (selectedHealthItem == null) {
            saveHealthItemInfo(newHealthItem);
        } else if (checkAtLeastOneHealthItemDataDoesNotMatch(newHealthItem)) {
            newHealthItem.setId(selectedHealthItem.getId());
            saveHealthItemInfo(newHealthItem);
        } else {
            Toast.makeText(getContext(), R.string.no_changes_saving_element_info, Toast.LENGTH_SHORT).show();
        }
    }

    private boolean checkAtLeastOneHealthItemDataDoesNotMatch(HealthItem newHealthItem){
        boolean canUpdateUserData = false;

        if((selectedHealthItem.getName() == null && !newHealthItem.getName().equals(""))
                || (selectedHealthItem.getName() != null && !selectedHealthItem.getName().equalsIgnoreCase(newHealthItem.getName())))
            canUpdateUserData = true;

        if((selectedHealthItem.getDescription() == null && !newHealthItem.getDescription().equals(""))
                || (selectedHealthItem.getDescription() != null && !selectedHealthItem.getDescription().equalsIgnoreCase(newHealthItem.getDescription())))
            canUpdateUserData = true;

        if(selectedHealthItem.getDataTypeCode() != newHealthItem.getDataTypeCode())
            canUpdateUserData = true;

        if(selectedHealthItem.getUnitOfTimeNotificationCode() != newHealthItem.getUnitOfTimeNotificationCode())
            canUpdateUserData = true;

        if(selectedHealthItem.getRegularityNotification() != newHealthItem.getRegularityNotification())
            canUpdateUserData = true;

        if(selectedHealthItem.isReminderEnabled() != newHealthItem.isReminderEnabled())
            canUpdateUserData = true;

        return canUpdateUserData;
    }

    private void saveHealthItemInfo(HealthItem newHealthItem){
        selectedHealthItem = newHealthItem;
        presenter.saveOrUpdateHealthEntry(newHealthItem);
    }

    private void scheduleReminder(HealthItem item) {
        if (!item.isReminderEnabled()) {
            Log.d("scheduleReminder(HealthItem item)", "Disabled notification to: " + item.getName());
            return;
        }

        long intervalMinutes = getIntervalInMinutes(
                item.getRegularityNotification(),
                item.getUnitOfTimeNotificationCode()
        );

        if (intervalMinutes < 15) {
            Log.w("scheduleReminder(HealthItem item)", "Adjusted to 15: " + item.getName());
            intervalMinutes = 15;
        }

        Log.d("scheduleReminder(HealthItem item)", "Scheduling notification to: " + item.getName() + " every " + intervalMinutes + " minutes");

        Data inputData = new Data.Builder()
                .putString("item_name", item.getName())
                .build();

        PeriodicWorkRequest reminderRequest =
                new PeriodicWorkRequest.Builder(
                        HealthReminderWorker.class,
                        intervalMinutes,
                        TimeUnit.MINUTES
                )
                        .setInputData(inputData)
                        .build();

        WorkManager.getInstance(requireContext())
                .enqueueUniquePeriodicWork(
                        item.getId(),
                        ExistingPeriodicWorkPolicy.REPLACE,
                        reminderRequest
                );

        Log.d("scheduleReminder(HealthItem item)", "WorkManager: task to: " + item.getName());
    }

    private long getIntervalInMinutes(int regularity, int unitCode) {
        switch (unitCode) {
            case Constants.MINUTES: return regularity;
            case Constants.HOURS:   return regularity * 60L;
            case Constants.WEEKS:   return regularity * 60L * 24 * 7;
            case Constants.MONTHS:  return regularity * 60L * 24 * 30;
            case Constants.YEARS:   return regularity * 60L * 24 * 365;
            default:                return regularity * 60L * 24;
        }
    }

    private void cancelReminder(String healthItemId) {
        WorkManager.getInstance(requireContext())
                .cancelUniqueWork(healthItemId);
    }

    //endregion
}
