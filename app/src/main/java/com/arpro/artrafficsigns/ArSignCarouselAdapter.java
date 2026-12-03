package com.arpro.artrafficsigns;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.arpro.artrafficsigns.model.TrafficSign;
import com.arpro.artrafficsigns.view.TrafficSignCanvasView;

import java.util.List;

public class ArSignCarouselAdapter extends RecyclerView.Adapter<ArSignCarouselAdapter.Holder> {

    public interface OnSignPickListener {
        void onSignPicked(TrafficSign sign);
    }

    private final List<TrafficSign> signs;
    private final OnSignPickListener listener;
    private String selectedId;

    public ArSignCarouselAdapter(List<TrafficSign> signs, String initialId, OnSignPickListener listener) {
        this.signs = signs;
        this.selectedId = initialId;
        this.listener = listener;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_ar_sign, parent, false);
        return new Holder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        TrafficSign sign = signs.get(position);
        holder.signView.setShowPoleAndShadow(false);
        holder.signView.setSign(sign);
        holder.tvName.setText(sign.getName());

        boolean selected = sign.getId().equals(selectedId);
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(24f);
        bg.setColor(selected ? 0xFF1D4ED8 : 0xFF1E293B);
        bg.setStroke(selected ? 4 : 2, selected ? 0xFF38BDF8 : 0x33FFFFFF);
        holder.root.setBackground(bg);

        holder.root.setOnClickListener(v -> {
            selectedId = sign.getId();
            notifyDataSetChanged();
            listener.onSignPicked(sign);
        });
    }

    @Override
    public int getItemCount() {
        return signs.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final LinearLayout root;
        final TrafficSignCanvasView signView;
        final TextView tvName;

        Holder(@NonNull View itemView) {
            super(itemView);
            root = itemView.findViewById(R.id.carouselItemRoot);
            signView = itemView.findViewById(R.id.carouselSignView);
            tvName = itemView.findViewById(R.id.tvCarouselName);
        }
    }
}
