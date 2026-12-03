package com.arpro.artrafficsigns;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.arpro.artrafficsigns.model.SignCategory;
import com.arpro.artrafficsigns.model.TrafficSign;
import com.arpro.artrafficsigns.model.TrafficSignsDataset;
import com.arpro.artrafficsigns.util.TtsHelper;
import com.arpro.artrafficsigns.view.TrafficSignCanvasView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

/**
 * Module 2: RTO Traffic Sign Encyclopedia with search, category chips,
 * and bright detail BottomSheetDialog with TextToSpeech voice playback.
 */
public class CatalogActivity extends AppCompatActivity {

    private CatalogAdapter adapter;
    private TtsHelper ttsHelper;
    private SignCategory activeCategory = null;
    private String searchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_catalog);

        ttsHelper = new TtsHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.rvCatalog);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CatalogAdapter(this::showSignBottomSheet);
        rv.setAdapter(adapter);

        EditText etSearch = findViewById(R.id.etSearch);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s != null ? s.toString() : "";
                refreshList();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        ChipGroup chipGroup = findViewById(R.id.chipGroupFilter);
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                activeCategory = null;
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipMandatory) activeCategory = SignCategory.MANDATORY;
                else if (id == R.id.chipCautionary) activeCategory = SignCategory.CAUTIONARY;
                else if (id == R.id.chipInformatory) activeCategory = SignCategory.INFORMATORY;
                else activeCategory = null;
            }
            refreshList();
        });

        refreshList();
    }

    private void refreshList() {
        adapter.submitList(TrafficSignsDataset.filter(activeCategory, searchQuery));
    }

    private void showSignBottomSheet(TrafficSign sign) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.bottom_sheet_sign_detail, null);

        TrafficSignCanvasView signView = view.findViewById(R.id.sheetSignView);
        signView.setShowPoleAndShadow(false);
        signView.setSign(sign);

        TextView tvBadge = view.findViewById(R.id.tvSheetBadge);
        tvBadge.setText(sign.getCategory().getFormattedBadge(sign.getCode()));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(sign.getCategory().getBadgeColor());
        bg.setCornerRadius(24f);
        tvBadge.setBackground(bg);
        tvBadge.setPadding(18, 5, 18, 5);

        ((TextView) view.findViewById(R.id.tvSheetName)).setText(sign.getName());
        ((TextView) view.findViewById(R.id.tvSheetRule)).setText(sign.getRule());
        ((TextView) view.findViewById(R.id.tvSheetSafety)).setText(sign.getSafetyTip());
        ((TextView) view.findViewById(R.id.tvSheetFine)).setText(sign.getFine());

        view.findViewById(R.id.btnSheetSpeak).setOnClickListener(v ->
                ttsHelper.speak(sign.getSpeechText()));

        dialog.setContentView(view);
        dialog.show();
    }

    @Override
    protected void onDestroy() {
        ttsHelper.shutdown();
        super.onDestroy();
    }

    private static class CatalogAdapter extends RecyclerView.Adapter<CatalogAdapter.Holder> {

        interface OnItemClick {
            void onClick(TrafficSign sign);
        }

        private final List<TrafficSign> items = new ArrayList<>();
        private final OnItemClick onClick;

        CatalogAdapter(OnItemClick onClick) {
            this.onClick = onClick;
        }

        void submitList(List<TrafficSign> list) {
            items.clear();
            items.addAll(list);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_catalog_sign, parent, false);
            return new Holder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull Holder holder, int position) {
            TrafficSign sign = items.get(position);
            holder.signView.setShowPoleAndShadow(false);
            holder.signView.setSign(sign);
            holder.tvBadge.setText(sign.getCategory().getFormattedBadge(sign.getCode()));
            holder.tvBadge.setTextColor(sign.getCategory().getBadgeColor());
            holder.tvName.setText(sign.getName());
            holder.tvRule.setText(sign.getRule());
            holder.itemView.setOnClickListener(v -> onClick.onClick(sign));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            final TrafficSignCanvasView signView;
            final TextView tvBadge;
            final TextView tvName;
            final TextView tvRule;

            Holder(@NonNull View itemView) {
                super(itemView);
                signView = itemView.findViewById(R.id.itemSignView);
                tvBadge = itemView.findViewById(R.id.tvItemBadge);
                tvName = itemView.findViewById(R.id.tvItemName);
                tvRule = itemView.findViewById(R.id.tvItemRule);
            }
        }
    }
}
