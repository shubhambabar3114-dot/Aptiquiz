package com.bob.quiz1.Adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bob.quiz1.Models.SubCategoryModel;
import com.bob.quiz1.QuestionsActivity;
import com.bob.quiz1.R;
import com.bob.quiz1.databinding.RvSubcategoryDesignBinding;

import java.util.ArrayList;

public class SubCategoryAdapter extends RecyclerView.Adapter<SubCategoryAdapter.viewHolder> {

    Context context;
    ArrayList<SubCategoryModel> list;
    String mainCategoryName;

    public SubCategoryAdapter(Context context, ArrayList<SubCategoryModel> list, String mainCategoryName) {
        this.context = context;
        this.list = list;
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
        
        // --- DEBUGGING CHANGE: Display the ID on the screen ---
        String displayText = subCategoryModel.getCategoryName() + "\nID: " + subCategoryModel.getKey();
        holder.binding.subCategoryName.setText(displayText);
        // ------------------------------------------------------

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, QuestionsActivity.class);
            intent.putExtra("subCategoryId", subCategoryModel.getKey());
            intent.putExtra("categoryName", mainCategoryName);
            intent.putExtra("subCategoryName", subCategoryModel.getCategoryName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class viewHolder extends RecyclerView.ViewHolder {
        RvSubcategoryDesignBinding binding;
        public viewHolder(@NonNull View itemView) {
            super(itemView);
            binding = RvSubcategoryDesignBinding.bind(itemView);
        }
    }
}
