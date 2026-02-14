package com.bob.quiz1;

import android.app.Dialog;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bob.quiz1.Adapters.SubCategoryAdapter;
import com.bob.quiz1.Models.SubCategoryModel;
import com.bob.quiz1.databinding.ActivitySubCategoryBinding;

import java.util.ArrayList;

public class SubCategoryActivity extends AppCompatActivity {

    ActivitySubCategoryBinding binding;
    SubCategoryAdapter adapter;
    ArrayList<SubCategoryModel> list;
    Dialog loadingDialog;
    private DbHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySubCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.loading_dialog);
        loadingDialog.setCancelable(false);
        loadingDialog.show();

        String categoryId = getIntent().getStringExtra("catId");
        String categoryName = getIntent().getStringExtra("name");
        binding.title.setText(categoryName);

        dbHelper = new DbHelper(this);
        list = dbHelper.getSubCategories(categoryId);

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        binding.rvCategory.setLayoutManager(layoutManager);

        adapter = new SubCategoryAdapter(this, list, categoryName);
        binding.rvCategory.setAdapter(adapter);

        loadingDialog.dismiss();

        binding.back.setOnClickListener(v -> finish());
    }
}
