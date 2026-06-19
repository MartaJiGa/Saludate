package com.svalero.saludate.view.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;

import androidx.fragment.app.Fragment;

import com.svalero.saludate.R;

public class CalendarFragmentView extends Fragment {

    //region Properties

    private View view;
    private CalendarView calendarView;

    //endregion

    //region Lifecycle

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_calendar, container, false);

        initializeControls();
        prepareListeners();

        return view;
    }

    //endregion

    //region Methods

    private void initializeControls(){
        calendarView = view.findViewById(R.id.cv_calendar);
    }

    private void prepareListeners(){
        calendarView.setOnDateChangeListener((cv, year, month, dayOfMonth) -> {
            String selectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;

            replaceFragment(CalendarCheckDayFragmentView.newInstance(selectedDate));
        });
    }

    private void replaceFragment(Fragment fragment){
        requireActivity().getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    //endregion
}
