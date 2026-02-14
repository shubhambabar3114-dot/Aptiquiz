package com.bob.quiz1.Adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bob.quiz1.Models.HistoryModel;
import com.bob.quiz1.R;

import java.util.ArrayList;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {

    private ArrayList<HistoryModel> list;

    public HistoryAdapter(ArrayList<HistoryModel> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_history, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HistoryModel model = list.get(position);
        
        String categoryInfo = model.getCategoryName() + " - " + model.getSubCategoryName();
        holder.tvCategoryInfo.setText(categoryInfo);
        
        holder.tvDate.setText("Date: " + model.getDate());
        holder.tvStatus.setText("Status: " + model.getStatus());
        holder.tvTotal.setText("Total: " + model.getTotalQuestions());
        holder.tvCorrect.setText("Correct: " + model.getCorrect());
        holder.tvWrong.setText("Wrong: " + model.getWrong());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoryInfo, tvDate, tvStatus, tvTotal, tvCorrect, tvWrong;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoryInfo = itemView.findViewById(R.id.tvCategoryInfo);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvCorrect = itemView.findViewById(R.id.tvCorrect);
            tvWrong = itemView.findViewById(R.id.tvWrong);
        }
    }
}
