package com.bob.quiz1.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import com.bob.quiz1.Models.SubCategoryModel;
import com.bob.quiz1.QuestionsActivity;
import com.bob.quiz1.R;
import com.bob.quiz1.databinding.RvSubcategoryDesignBinding;
import java.util.ArrayList;

public class SubCategoryAdapter extends RecyclerView.Adapter<SubCategoryAdapter.viewHolder> {

    Context context;
    ArrayList<SubCategoryModel> list;
    ArrayList<SubCategoryModel> originalList;
    String mainCategoryName;

    public SubCategoryAdapter(Context context, ArrayList<SubCategoryModel> list, String mainCategoryName) {
        this.context = context;
        this.list = list;
        this.originalList = new ArrayList<>(list);
        this.mainCategoryName = mainCategoryName;
    }

    @NonNull
    @Override
    public viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.rv_subcategory_design, parent, false);
        return new viewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull viewHolder holder, int position) {
        SubCategoryModel subCategoryModel = list.get(position);

        holder.binding.subCategoryName.setText(subCategoryModel.getCategoryName());

        holder.itemView.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Choose Exam Mode")
                    .setMessage("Start exam with or without camera?")
                    .setPositiveButton("With Camera", (dialog, which) -> {
                        Intent intent = new Intent(context, QuestionsActivity.class);
                        intent.putExtra("subCategoryId", subCategoryModel.getKey());
                        intent.putExtra("categoryName", mainCategoryName);
                        intent.putExtra("subCategoryName", subCategoryModel.getCategoryName());
                        intent.putExtra("useCamera", true);
                        context.startActivity(intent);
                    })
                    .setNegativeButton("Without Camera", (dialog, which) -> {
                        Intent intent = new Intent(context, QuestionsActivity.class);
                        intent.putExtra("subCategoryId", subCategoryModel.getKey());
                        intent.putExtra("categoryName", mainCategoryName);
                        intent.putExtra("subCategoryName", subCategoryModel.getCategoryName());
                        intent.putExtra("useCamera", false);
                        context.startActivity(intent);
                    })
                    .setCancelable(false)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public void search(String text) {
        String query = text.toLowerCase().trim();
        if (query.isEmpty()) {
            list = new ArrayList<>(originalList);
        } else {
            ArrayList<SubCategoryModel> filteredList = new ArrayList<>();
            for (SubCategoryModel model : originalList) {
                if (model.getCategoryName().toLowerCase().contains(query)) {
                    filteredList.add(model);
                }
            }
            list = filteredList;
        }
        notifyDataSetChanged();
    }

    public class viewHolder extends RecyclerView.ViewHolder {
        RvSubcategoryDesignBinding binding;
        public viewHolder(@NonNull View itemView) {
            super(itemView);
            binding = RvSubcategoryDesignBinding.bind(itemView);
        }
    }
}
