package com.svalero.saludate.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.svalero.saludate.R;
import com.svalero.saludate.domain.HealthItem;

import java.util.List;

public class HealthItemAdapter extends RecyclerView.Adapter<HealthItemViewHolder> {

    //region Properties

    private List<HealthItem> items;
    //endregion

    //region Constructors
    public HealthItemAdapter(List<HealthItem> items) {
        this.items = items;
    }

    //endregion

    //region Override

    @NonNull
    @Override
    public HealthItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.adapter_health_item, parent, false);
        return new HealthItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull HealthItemViewHolder holder, int position) {
        HealthItem item = items.get(position);
        Context context = holder.itemView.getContext();

        holder.nameText.setText(item.getName());
        holder.frequencyText.setText(getFrequencyText(item, context));
        holder.datatypeText.setText(getDatatypeText(item, context));

        if (item.getDescription() != null && !item.getDescription().isEmpty()) {
            holder.descriptionText.setVisibility(View.VISIBLE);
            holder.descriptionText.setText(item.getDescription());
        } else holder.descriptionText.setVisibility(View.GONE);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    //endregion

    //region Methods

    private String getFrequencyText(HealthItem item, Context context){
        if(!item.isReminderEnabled())
            return context.getResources().getString(R.string.tracking_no_reminder);

        String[] unitOfTimeArray = context.getResources()
                .getStringArray(R.array.unit_of_time_array);

        return item.getRegularityNotification()
                + " "
                + unitOfTimeArray[item.getUnitOfTimeNotificationCode()];
    }

    private String getDatatypeText(HealthItem item, Context context){
        String[] dataTypeArray = context.getResources()
                .getStringArray(R.array.datatype_array);

        return context.getResources().getString(R.string.datatype)
                + ": "
                + dataTypeArray[item.getDataTypeCode()];
    }

    //endregion
}

class HealthItemViewHolder extends RecyclerView.ViewHolder {
    TextView nameText;
    TextView frequencyText;
    TextView datatypeText;
    TextView descriptionText;

    public HealthItemViewHolder(@NonNull View itemView) {
        super(itemView);
        nameText = itemView.findViewById(R.id.tv_health_item_name);
        frequencyText = itemView.findViewById(R.id.tv_health_item_frequency);
        datatypeText = itemView.findViewById(R.id.tv_health_item_datatype);
        descriptionText = itemView.findViewById(R.id.tv_health_item_description);
    }
}