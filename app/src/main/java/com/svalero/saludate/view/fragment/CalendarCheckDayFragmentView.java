package com.svalero.saludate.view.fragment;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.svalero.saludate.R;
import com.svalero.saludate.adapter.HealthEntryAdapter;
import com.svalero.saludate.contract.CalendarCheckDayContract;
import com.svalero.saludate.domain.HealthEntry;
import com.svalero.saludate.domain.HealthItem;
import com.svalero.saludate.presenter.CalendarCheckDayPresenter;
import com.svalero.saludate.ui.HealthEntryUI;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarCheckDayFragmentView extends Fragment implements CalendarCheckDayContract.View {

    //region Properties

    private View view;
    private CalendarCheckDayPresenter presenter;
    private static final String ARG_DATE = "selected_date";
    private List<HealthEntryUI> entryList = new ArrayList<>();
    private List<HealthItem> healthItemList;
    private List<HealthEntry> currentHealthEntries = new ArrayList<>();
    private HealthEntryAdapter adapter;
    private int pendingImagePosition = -1;
    private Calendar currentDate;
    private TextView tvSelectedDate;
    private MaterialToolbar toolbar;
    private SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private ImageButton btnPrevious;
    private ImageButton btnNext;

    //endregion

    public static CalendarCheckDayFragmentView newInstance(String date) {
        CalendarCheckDayFragmentView fragment = new CalendarCheckDayFragmentView();
        Bundle args = new Bundle();
        args.putString(ARG_DATE, date);
        fragment.setArguments(args);
        return fragment;
    }

    //region Lifecycle

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_calendar_check_day, container, false);

        presenter = new CalendarCheckDayPresenter(this, this.getContext());

        initializeControls();
        initializeListeners();

        getCurrentDate();
        updateDateDisplay();

        presenter.getHealthItemsData();

        return view;
    }

    //endregion

    //region Override from contract

    @Override
    public void setHealthItemData(List<HealthItem> healthItems) {
        healthItemList = healthItems;
        loadEntriesForCurrentDate();
    }

    @Override
    public void setHealthEntryDataInControls(List<HealthEntry> healthEntries) {
        this.currentHealthEntries = healthEntries;
        Log.d("APP", "UI builded with items: " + (healthItemList != null
                ? healthItemList.size()
                : 0));

        entryList.clear();

        for(int i = 0; i < healthItemList.size(); i++){
            HealthItem item = healthItemList.get(i);
            HealthEntryUI uiEntry = new HealthEntryUI();
            uiEntry.setHealthItem(item);

            for(int j = 0; j < healthEntries.size(); j++){
                HealthEntry savedEntry = healthEntries.get(j);

                if (savedEntry.getIdHealthItem() != null && savedEntry.getIdHealthItem().equals(item.getId())) {
                    uiEntry.setId(savedEntry.getId());
                    uiEntry.setIdUser(savedEntry.getIdUser());
                    uiEntry.setStringValue(savedEntry.getStringValue());
                    uiEntry.setIntValue(savedEntry.getIntValue());
                    uiEntry.setDecimalValue(savedEntry.getDecimalValue());
                    uiEntry.setBooleanValue(savedEntry.getBooleanValue());
                    uiEntry.setImageValue(savedEntry.getImageValue());
                    uiEntry.setDateValue(savedEntry.getDateValue());
                    break;
                }
            }
            entryList.add(uiEntry);
        }

        boolean hasData = healthEntries != null && !healthEntries.isEmpty();
        updateToolbarMenuVisibility(hasData);

        RecyclerView recyclerView = view.findViewById(R.id.rv_calendar_check_day_list);

        if (recyclerView.getLayoutManager() == null)
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        if (adapter == null) {
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
            adapter = new HealthEntryAdapter(entryList, false, null);
            recyclerView.setAdapter(adapter);
        } else adapter.notifyDataSetChanged();

        if (recyclerView.getAdapter() == null)
            recyclerView.setAdapter(adapter);
    }

    @Override
    public void showError(String message) {
        new AlertDialog.Builder(view.getContext())
                .setTitle(R.string.errors_while_saving)
                .setMessage(message)
                .setPositiveButton(R.string.ok, null)
                .show();
    }

    //endregion

    //region Methods

    private void initializeControls(){
        tvSelectedDate = view.findViewById(R.id.tv_calendar_check_day_selected_date);
        btnPrevious = view.findViewById(R.id.btn_calendar_check_day_previous_day);
        btnNext = view.findViewById(R.id.btn_calendar_check_day_next_day);

        initializeToolbar();
    }

    private void initializeToolbar(){
        toolbar = view.findViewById(R.id.calendar_check_day_toolbar);

        toolbar.setNavigationOnClickListener(v -> {
            requireActivity().onBackPressed();
        });

        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.toolbar_element_add) {
                navigateToToolbarFragment();
                return true;

            } else if (item.getItemId() == R.id.toolbar_element_edit) {
                navigateToToolbarFragment();
                return true;
            }
            return false;
        });
    }

    private void navigateToToolbarFragment(){
        String dateStr = simpleDateFormat.format(currentDate.getTime());
        CalendarSaveDayFragmentView saveDayFragment = CalendarSaveDayFragmentView.newInstance(dateStr, healthItemList, currentHealthEntries);

        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, saveDayFragment)
                .addToBackStack(null)
                .commit();
    }

    private void initializeListeners(){
        btnPrevious.setOnClickListener(v -> {
            currentDate.add(Calendar.DAY_OF_MONTH, -1);
            updateDateDisplay();
            loadEntriesForCurrentDate();
        });

        btnNext.setOnClickListener(v -> {
            currentDate.add(Calendar.DAY_OF_MONTH, 1);
            updateDateDisplay();
            loadEntriesForCurrentDate();
        });
    }

    private void getCurrentDate(){
        currentDate = Calendar.getInstance();
        if (getArguments() != null) {
            try {
                String dateStr = getArguments().getString(ARG_DATE);
                currentDate.setTime(simpleDateFormat.parse(dateStr));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    private void updateDateDisplay() {
        tvSelectedDate.setText(simpleDateFormat.format(currentDate.getTime()));
    }

    private void loadEntriesForCurrentDate() {
        String date = simpleDateFormat.format(currentDate.getTime());
        presenter.getHealthEntriesByDate(date);
    }

    private void updateToolbarMenuVisibility(boolean hasData) {
        if (toolbar != null) {
            android.view.Menu menu = toolbar.getMenu();
            android.view.MenuItem addItem = menu.findItem(R.id.toolbar_element_add);
            android.view.MenuItem editItem = menu.findItem(R.id.toolbar_element_edit);

            if (addItem != null)
                addItem.setVisible(!hasData);
            if (editItem != null)
                editItem.setVisible(hasData);
        }
    }

    //endregion
}
