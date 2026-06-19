package com.svalero.saludate.view.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.saludate.R;
import com.svalero.saludate.adapter.HealthItemAdapter;
import com.svalero.saludate.contract.SettingsTrackingContract;
import com.svalero.saludate.domain.HealthItem;
import com.svalero.saludate.presenter.SettingsTrackingPresenter;

import java.util.ArrayList;
import java.util.List;

public class SettingsTrackingFragmentView extends Fragment implements SettingsTrackingContract.View {

    //region Properties

    private View view;
    private SettingsTrackingPresenter presenter;
    private HealthItemAdapter healthItemAdapter;
    private RecyclerView recyclerView;
    private TextView tvEmptyList;
    private List<HealthItem> healthItemList;

    //endregion

    //region Lifecycle

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        view = inflater.inflate(R.layout.fragment_settings_tracking, container, false);

        initializeControls();

        this.presenter = new SettingsTrackingPresenter(this, this.getContext());
        presenter.getHealthItemsData();

        return view;
    }

    //endregion

    //region Override from contract

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void setHealthItemsDataInControls(List<HealthItem> healthItems) {
        healthItemList.clear();
        healthItemList.addAll(healthItems);
        healthItemAdapter.notifyDataSetChanged();
        updateEmptyState();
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
        tvEmptyList = view.findViewById(R.id.tv_empty_tracking_list);
        initializeElementList();
    }

    private void initializeElementList(){
        healthItemList = new ArrayList<>();
        healthItemAdapter = new HealthItemAdapter(healthItemList);

        recyclerView = view.findViewById(R.id.rv_tracking_list);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(healthItemAdapter);
    }

    private void updateEmptyState() {
        if (healthItemList.isEmpty()) {
            tvEmptyList.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmptyList.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    //endregion
}
