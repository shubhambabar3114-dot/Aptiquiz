package com.bob.quiz1;

import android.app.Dialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySubCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loadingDialog = new Dialog(this);
        loadingDialog.setContentView(R.layout.loading_dialog);
        loadingDialog.setCancelable(false);
        loadingDialog.show();

        DbHelper dbHelper = new DbHelper(this);
        String categoryId = getIntent().getStringExtra("catId");
        String categoryName = getIntent().getStringExtra("categoryName");

        // Load data before initializing the adapter to ensure search works correctly
        list = dbHelper.getSubCategories(categoryId);

        binding.rvCategory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SubCategoryAdapter(this, list, categoryName);
        binding.rvCategory.setAdapter(adapter);

        loadingDialog.dismiss();

        binding.searchEt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.search(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}
