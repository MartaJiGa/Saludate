package com.svalero.saludate.view.fragment;

import static android.app.Activity.RESULT_OK;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.svalero.saludate.R;
import com.svalero.saludate.adapter.HealthEntryAdapter;
import com.svalero.saludate.contract.CalendarSaveDayContract;
import com.svalero.saludate.domain.HealthEntry;
import com.svalero.saludate.domain.HealthItem;
import com.svalero.saludate.presenter.CalendarSaveDayPresenter;
import com.svalero.saludate.ui.HealthEntryUI;

import java.io.Serializable;
import java.nio.file.Files;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class CalendarSaveDayFragmentView extends Fragment implements CalendarSaveDayContract.View {

    //region Properties

    private View view;
    private CalendarSaveDayPresenter presenter;
    private static final String ARG_DATE = "selected_date";
    private static final String ARG_ITEM_LIST = "item_list";
    private static final String ARG_SAVED_ENTRIES = "saved_entries";
    private List<HealthEntry> healthEntriesList = new ArrayList<>();
    private List<HealthEntry> currentHealthEntries = new ArrayList<>();
    private List<HealthEntryUI> entryList = new ArrayList<>();
    private List<HealthItem> healthItemList;
    private HealthEntryAdapter adapter;
    private int pendingImagePosition = -1;
    private Calendar currentDate;
    private MaterialToolbar toolbar;
    private SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private Button btnSave;

    //endregion

    public static CalendarSaveDayFragmentView newInstance(String date, List<HealthItem> allHealthItemList, List<HealthEntry> savedEntries) {
        CalendarSaveDayFragmentView fragment = new CalendarSaveDayFragmentView();
        Bundle args = new Bundle();
        args.putString(ARG_DATE, date);
        args.putSerializable(ARG_ITEM_LIST, (Serializable) allHealthItemList);
        args.putSerializable(ARG_SAVED_ENTRIES, (Serializable) savedEntries);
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

        view = inflater.inflate(R.layout.fragment_calendar_save_day, container, false);
        presenter = new CalendarSaveDayPresenter(this, this.getContext());

        initializeControls();
        initializeListeners();

        getCurrentDate();

        if (healthItemList != null && !healthItemList.isEmpty())
            setHealthEntryDataInControls(healthEntriesList);

        return view;
    }

    //endregion

    //region Override from contract

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void setHealthEntryDataInControls(List<HealthEntry> healthEntries) {
        this.currentHealthEntries = healthEntries;
        android.util.Log.d("APP", "Building UI with items: " + (healthItemList != null ? healthItemList.size() : 0));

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

        if(entryList.size() > 0)
            btnSave.setVisibility(View.VISIBLE);
        else
            btnSave.setVisibility(View.INVISIBLE);

        RecyclerView recyclerView = view.findViewById(R.id.rv_calendar_save_day_list);

        if (recyclerView.getLayoutManager() == null)
            recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        if (adapter == null) {
            adapter = new HealthEntryAdapter(entryList, true, position -> {
                pendingImagePosition = position;
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                imagePickerLauncher.launch(intent);
            });
        } else adapter.notifyDataSetChanged();

        if (recyclerView.getAdapter() == null)
            recyclerView.setAdapter(adapter);
    }

    private final ActivityResultLauncher<Intent> imagePickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri imageUri = result.getData().getData();

                    if (imageUri != null) {
                        String base64Image = convertUriToBase64Compressed(imageUri);

                        if (base64Image != null) {
                            entryList.get(pendingImagePosition).setImageValue(base64Image);
                            adapter.notifyItemChanged(pendingImagePosition);
                        }
                    }
                }
            }
    );

    private String convertUriToBase64Compressed(Uri srcUri) {
        try {
            java.io.InputStream inputStream = requireContext().getContentResolver().openInputStream(srcUri);
            android.graphics.Bitmap originalBitmap = android.graphics.BitmapFactory.decodeStream(inputStream);
            if (inputStream != null) inputStream.close();

            android.graphics.Bitmap scaledBitmap = android.graphics.Bitmap.createScaledBitmap(originalBitmap, 500, 500, true);

            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            scaledBitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, baos);
            byte[] byteArray = baos.toByteArray();

            return android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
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
    }

    //endregion

    //region Methods

    private void initializeControls(){
        btnSave = view.findViewById(R.id.btn_calendar_save_day_saving);
        btnSave.setVisibility(View.INVISIBLE);
        initializeToolbar();
    }

    private void initializeToolbar(){
        toolbar = view.findViewById(R.id.calendar_save_day_toolbar);
        toolbar.setNavigationOnClickListener(v -> {
            requireActivity().onBackPressed();
        });
    }

    private void initializeListeners(){
        btnSave.setOnClickListener(v -> saveEntries());
    }

    private void getCurrentDate(){
        currentDate = Calendar.getInstance();
        if (getArguments() != null) {
            try {
                String dateStr = getArguments().getString(ARG_DATE);
                healthItemList = (List<HealthItem>) getArguments().getSerializable(ARG_ITEM_LIST);

                if (getArguments().getSerializable(ARG_SAVED_ENTRIES) != null) {
                    healthEntriesList = (List<HealthEntry>) getArguments().getSerializable(ARG_SAVED_ENTRIES);
                }

                currentDate.setTime(Objects.requireNonNull(simpleDateFormat.parse(dateStr)));
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    private void saveEntries() {
        String currentDateFormatted = simpleDateFormat.format(currentDate.getTime());

        List<HealthEntryUI> healthEntryUIFromAdapter = adapter.getEntries();
        List<HealthEntry> entriesToSave = new ArrayList<>();

        for (int i = 0; i < healthEntryUIFromAdapter.size(); i++) {
            HealthEntryUI uiEntry = healthEntryUIFromAdapter.get(i);
            HealthEntry entry = uiEntry.toHealthEntry();

            entry.setDateString(currentDateFormatted);
            entriesToSave.add(entry);
        }

        presenter.saveOrUpdateHealthEntries(entriesToSave);
    }

    //endregion
}
