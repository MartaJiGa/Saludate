package com.svalero.saludate.adapter;

import android.app.DatePickerDialog;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.squareup.picasso.Picasso;
import com.svalero.saludate.R;
import com.svalero.saludate.ui.HealthEntryUI;
import com.svalero.saludate.util.Constants;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HealthEntryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private final List<HealthEntryUI> entries;
    private final OnImagePickerClickListener imagePickerListener;
    private final boolean isEditable;

    public interface OnImagePickerClickListener {
        void onImagePickerClick(int position);
    }

    public HealthEntryAdapter(List<HealthEntryUI> entries, boolean isEditable, OnImagePickerClickListener listener) {
        this.entries = entries;
        this.imagePickerListener = listener;
        this.isEditable = isEditable;
    }

    @Override
    public int getItemViewType(int position) {
        return entries.get(position).getHealthItem().getDataTypeCode();
    }

    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case Constants.BOOLEAN:
                return new BooleanViewHolder(inflater.inflate(R.layout.adapter_health_entry_boolean_item, parent, false));
            case Constants.INTEGER:
                return new IntegerViewHolder(inflater.inflate(R.layout.adapter_health_entry_integer_item, parent, false));
            case Constants.DECIMAL:
                return new DecimalViewHolder(inflater.inflate(R.layout.adapter_health_entry_decimal_item, parent, false));
            case Constants.IMAGE:
                return new ImageViewHolder(inflater.inflate(R.layout.adapter_health_entry_image_item, parent, false));
            case Constants.DATE:
                return new DateViewHolder(inflater.inflate(R.layout.adapter_health_entry_date_item, parent, false));
            default:
                return new TextViewHolder(inflater.inflate(R.layout.adapter_health_entry_text_item, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(RecyclerView.ViewHolder holder, int position) {
        HealthEntryUI entry = entries.get(position);
        switch (getItemViewType(position)) {
            case Constants.BOOLEAN:
                ((BooleanViewHolder) holder).bind(entry, isEditable);
                break;
            case Constants.INTEGER:
                ((IntegerViewHolder) holder).bind(entry, isEditable);
                break;
            case Constants.DECIMAL:
                ((DecimalViewHolder) holder).bind(entry, isEditable);
                break;
            case Constants.IMAGE:
                ((ImageViewHolder) holder).bind(entry, isEditable, position, imagePickerListener);
                break;
            case Constants.DATE:
                ((DateViewHolder) holder).bind(entry, isEditable);
                break;
            default:
                ((TextViewHolder) holder).bind(entry, isEditable);
                break;
        }
    }

    @Override
    public int getItemCount() { return entries.size(); }

    public List<HealthEntryUI> getEntries() { return entries; }


    //region ViewHolders

    static class BooleanViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        Switch swValue;

        BooleanViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_boolean_name);
            swValue = itemView.findViewById(R.id.entry_boolean_switch);
        }

        void bind(HealthEntryUI entry, boolean isEditable) {
            if (!isEditable) {
                setVisibilityByValue(itemView, entry.getBooleanValue() != null);
                if (entry.getBooleanValue() == null) return;
            }

            tvName.setText(entry.getHealthItem().getName());
            swValue.setFocusable(isEditable);
            swValue.setFocusableInTouchMode(isEditable);
            swValue.setClickable(isEditable);
            swValue.setCursorVisible(isEditable);
            swValue.setOnCheckedChangeListener(null);
            if (entry.getBooleanValue() != null) {
                swValue.setChecked(entry.getBooleanValue());
            }
            swValue.setOnCheckedChangeListener((btn, isChecked) ->
                    entry.setBooleanValue(isChecked));
        }
    }

    static class IntegerViewHolder extends RecyclerView.ViewHolder {
        TextInputLayout tilValue;
        TextInputEditText edtValue;
        TextWatcher watcher;

        IntegerViewHolder(View itemView) {
            super(itemView);
            tilValue = itemView.findViewById(R.id.til_entry_integer);
            edtValue = itemView.findViewById(R.id.edt_entry_integer);
        }

        void bind(HealthEntryUI entry, boolean isEditable) {
            if (!isEditable) {
                setVisibilityByValue(itemView, entry.getIntValue() != null);
                if (entry.getIntValue() == null) return;
            }

            tilValue.setHint(entry.getHealthItem().getName());
            edtValue.setFocusable(isEditable);
            edtValue.setFocusableInTouchMode(isEditable);
            edtValue.setClickable(isEditable);
            edtValue.setCursorVisible(isEditable);

            if (watcher != null)
                edtValue.removeTextChangedListener(watcher);

            edtValue.setText(entry.getIntValue() != null
                    ? String.valueOf(entry.getIntValue())
                    : "");

            watcher = new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable editable) {
                    try {
                        entry.setIntValue(editable.toString().isEmpty()
                                ? null
                                : Integer.parseInt(editable.toString()));
                    } catch (NumberFormatException ex) {
                        entry.setIntValue(null);
                    }
                }
            };

            edtValue.addTextChangedListener(watcher);
        }
    }

    static class DecimalViewHolder extends RecyclerView.ViewHolder {
        TextInputLayout tilValue;
        TextInputEditText edtValue;
        TextWatcher watcher;

        DecimalViewHolder(View itemView) {
            super(itemView);
            tilValue = itemView.findViewById(R.id.til_entry_decimal);
            edtValue = itemView.findViewById(R.id.edt_entry_decimal);
        }

        void bind(HealthEntryUI entry, boolean isEditable) {
            if (!isEditable) {
                setVisibilityByValue(itemView, entry.getDecimalValue() != null);
                if (entry.getDecimalValue() == null) return;
            }

            tilValue.setHint(entry.getHealthItem().getName());
            edtValue.setFocusable(isEditable);
            edtValue.setFocusableInTouchMode(isEditable);
            edtValue.setClickable(isEditable);
            edtValue.setCursorVisible(isEditable);

            if (watcher != null)
                edtValue.removeTextChangedListener(watcher);

            edtValue.setText(entry.getDecimalValue() != null
                    ? String.valueOf(entry.getDecimalValue())
                    : "");

            watcher = new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable editable) {
                    try {
                        entry.setDecimalValue(editable.toString().isEmpty()
                                ? null
                                : Double.parseDouble(editable.toString()));
                    } catch (NumberFormatException ex) {
                        entry.setDecimalValue(null);
                    }
                }
            };

            edtValue.addTextChangedListener(watcher);
        }
    }

    static class TextViewHolder extends RecyclerView.ViewHolder {
        TextInputLayout tilValue;
        TextInputEditText edtValue;
        TextWatcher watcher;

        TextViewHolder(View itemView) {
            super(itemView);
            tilValue = itemView.findViewById(R.id.til_entry_text);
            edtValue = itemView.findViewById(R.id.edt_entry_text);
        }

        void bind(HealthEntryUI entry, boolean isEditable) {
            if (!isEditable) {
                boolean hasValue = entry.getStringValue() != null && !entry.getStringValue().isEmpty();
                setVisibilityByValue(itemView, hasValue);
                if (!hasValue) return;
            }

            tilValue.setHint(entry.getHealthItem().getName());
            edtValue.setFocusable(isEditable);
            edtValue.setFocusableInTouchMode(isEditable);
            edtValue.setClickable(isEditable);
            edtValue.setCursorVisible(isEditable);

            if (watcher != null)
                edtValue.removeTextChangedListener(watcher);

            edtValue.setText(entry.getStringValue() != null ? entry.getStringValue() : "");

            watcher = new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override
                public void afterTextChanged(Editable editable) {
                    entry.setStringValue(editable.toString());
                }
            };

            edtValue.addTextChangedListener(watcher);
        }
    }

    static class ImageViewHolder extends RecyclerView.ViewHolder {
        TextView tvName;
        ImageView imgPreview;
        Button btnPickImage;

        ImageViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_entry_name);
            imgPreview = itemView.findViewById(R.id.img_entry_preview);
            btnPickImage = itemView.findViewById(R.id.btn_entry_pick_image);
        }

        void bind(HealthEntryUI entry, boolean isEditable, int position, OnImagePickerClickListener listener) {
            if (!isEditable) {
                boolean hasValue = entry.getImageValue() != null && !entry.getImageValue().isEmpty();
                setVisibilityByValue(itemView, hasValue);
                if (!hasValue) return;
            }

            tvName.setText(entry.getHealthItem().getName());

            if (entry.getImageValue() != null && !entry.getImageValue().isEmpty()) {
                imgPreview.setVisibility(View.VISIBLE);

                String imageStr = entry.getImageValue();

                if (imageStr.startsWith("http")) {
                    Picasso.get().load(Uri.parse(imageStr)).into(imgPreview);
                } else {
                    try {
                        byte[] decodedString = android.util.Base64.decode(imageStr, android.util.Base64.DEFAULT);
                        android.graphics.Bitmap decodedByte = android.graphics.BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                        imgPreview.setImageBitmap(decodedByte);
                    } catch (Exception e) {
                        imgPreview.setVisibility(View.GONE);
                    }
                }
            } else {
                imgPreview.setVisibility(View.GONE);
            }

            if (isEditable) {
                btnPickImage.setVisibility(View.VISIBLE);
                btnPickImage.setOnClickListener(v -> {
                    if (listener != null) listener.onImagePickerClick(position);
                });
            } else {
                btnPickImage.setVisibility(View.GONE);
                btnPickImage.setOnClickListener(null);
            }
        }
    }

    static class DateViewHolder extends RecyclerView.ViewHolder {
        TextInputLayout tilValue;
        TextInputEditText edtValue;

        DateViewHolder(View itemView) {
            super(itemView);
            tilValue = itemView.findViewById(R.id.til_entry_date);
            edtValue = itemView.findViewById(R.id.edt_entry_date);
        }

        void bind(HealthEntryUI entry, boolean isEditable) {
            if (!isEditable) {
                boolean hasValue = entry.getDateValue() != null && !entry.getDateValue().isEmpty();
                setVisibilityByValue(itemView, hasValue);
                if (!hasValue) return;
            }

            tilValue.setHint(entry.getHealthItem().getName());

            edtValue.setText(entry.getDateValue() != null
                    ? entry.getDateValue()
                    : "");

            edtValue.setFocusable(false);
            edtValue.setFocusableInTouchMode(false);

            if (isEditable) {
                edtValue.setOnClickListener(v -> {
                    Calendar calendar = Calendar.getInstance();

                    if (entry.getDateValue() != null && !entry.getDateValue().isEmpty()) {
                        try {
                            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                            calendar.setTime(dateFormat.parse(entry.getDateValue()));
                        } catch (ParseException ex) {
                            ex.printStackTrace();
                        }
                    }

                    new DatePickerDialog(itemView.getContext(),
                            (datePicker, year, month, day) -> {
                                String formatted = String.format(
                                        Locale.getDefault(),
                                        "%02d/%02d/%04d",
                                        day,
                                        month + 1,
                                        year);
                                entry.setDateValue(formatted);
                                edtValue.setText(formatted);
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                    ).show();
                });
            } else edtValue.setOnClickListener(null);
        }
    }

    //endregion

    private static void setVisibilityByValue(View itemView, boolean hasValue) {
        if (hasValue) {
            itemView.setVisibility(View.VISIBLE);
            itemView.setLayoutParams(
                    new RecyclerView.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            itemView.setVisibility(View.GONE);
            itemView.setLayoutParams(new RecyclerView.LayoutParams(0, 0));
        }
    }
}