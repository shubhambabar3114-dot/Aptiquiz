package com.bob.quiz1.Adapters;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bob.quiz1.Models.CategoryModel;
import com.bob.quiz1.PaymentActivity;
import com.bob.quiz1.R;
import com.bob.quiz1.SubCategoryActivity;
import com.bob.quiz1.databinding.RvCategoryDesignBinding;
import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.viewHolder> {

    Context context;
    ArrayList<CategoryModel> list;
    ArrayList<CategoryModel> originalList;

    public CategoryAdapter(Context context, ArrayList<CategoryModel> list) {
        this.context = context;
        this.list = list;
        this.originalList = new ArrayList<>(list);
    }

    @NonNull
    @Override
    public viewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.rv_category_design, parent, false);
        return new viewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull viewHolder holder, int position) {

        CategoryModel categoryModel = list.get(position);

        holder.binding.categoryName.setText(categoryModel.getCategoryName());

        boolean imageSet = false;

        // Check if we have a BLOB first
        if (categoryModel.getCategoryImageBlob() != null && categoryModel.getCategoryImageBlob().length > 0) {
            try {
                byte[] blob = categoryModel.getCategoryImageBlob();
                Bitmap bitmap = BitmapFactory.decodeByteArray(blob, 0, blob.length);
                if (bitmap != null) {
                    holder.binding.categoryImage.setImageBitmap(bitmap);
                    imageSet = true;
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (!imageSet) {
            // Fallback to URL loading if blob is missing or decode failed
            String imgUrl = categoryModel.getCategoryImage();
            if (imgUrl != null && !imgUrl.trim().isEmpty()) {
                Picasso.get()
                        .load(imgUrl)
                        .placeholder(R.drawable.quizlogo2)
                        .error(R.drawable.quizlogo2)
                        .into(holder.binding.categoryImage);
            } else {
                // No Blob and No URL -> Show Placeholder explicitly
                holder.binding.categoryImage.setImageResource(R.drawable.quizlogo2);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (categoryModel.getStatus() != null && categoryModel.getStatus().equals("paid")) {
                SharedPreferences prefs = context.getSharedPreferences("quiz_prefs", Context.MODE_PRIVATE);
                boolean isPaid = prefs.getBoolean("is_paid", false);
                if (isPaid) {
                    Intent intent = new Intent(context, SubCategoryActivity.class);
                    intent.putExtra("catId", categoryModel.getKey());
                    intent.putExtra("name", categoryModel.getCategoryName());
                    context.startActivity(intent);
                } else {
                    Toast.makeText(context, "Please pay to unlock this category.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(context, PaymentActivity.class);
                    context.startActivity(intent);
                }
            } else {
                Intent intent = new Intent(context, SubCategoryActivity.class);
                intent.putExtra("catId", categoryModel.getKey());
                intent.putExtra("name", categoryModel.getCategoryName());
                context.startActivity(intent);
            }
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
            ArrayList<CategoryModel> filteredList = new ArrayList<>();
            for (CategoryModel model : originalList) {
                if (model.getCategoryName().toLowerCase().contains(query)) {
                    filteredList.add(model);
                }
            }
            list = filteredList;
        }
        notifyDataSetChanged();
    }

    public class viewHolder extends RecyclerView.ViewHolder {
        RvCategoryDesignBinding binding;

        public viewHolder(@NonNull View itemView) {
            super(itemView);

            binding = RvCategoryDesignBinding.bind(itemView);
        }
    }

}
