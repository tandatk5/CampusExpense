package com.example.campusexpense.ui.fragments;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusexpense.R;
import com.example.campusexpense.data.database.AppDatabase;
import com.example.campusexpense.data.database.CategoryDao;
import com.example.campusexpense.data.database.UserDao;
import com.example.campusexpense.data.model.Category;
import com.example.campusexpense.ui.category.CategoryRecyclerAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class CategoryFragment extends Fragment {
    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private CategoryRecyclerAdapter adapter;
    private List<Category> categories;
    private UserDao userDao;
    private TextView emptyView;
    private CategoryDao categoryDao;
    private SharedPreferences sharedPreferences;
    private int currentUserId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);
        recyclerView = view.findViewById(R.id.recyclerView);
        fabAdd = view.findViewById(R.id.fabAdd);
        emptyView = view.findViewById(R.id.emptyView);
        AppDatabase appDatabase = AppDatabase.getInstance(requireContext());
        categoryDao = appDatabase.categoryDao();

        sharedPreferences = requireActivity().getSharedPreferences("user_prefs", 0);
        currentUserId = sharedPreferences.getInt("userId", -1);

        categories = new ArrayList<>();
        adapter = new CategoryRecyclerAdapter(categories, this::showEditDialog, this::showDeleteDialog);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        fabAdd.setOnClickListener(v -> showAddDialog());

        refreshList();
        return view;
    }

    private void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_category, null);
        EditText nameInput = view.findViewById(R.id.nameInput);
        Button saveButton = view.findViewById(R.id.saveButton);
        Button cancelButton = view.findViewById(R.id.cancelButton);
        builder.setView(view);
        AlertDialog dialog = builder.create();
        saveButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                Toast.makeText(requireContext(), R.string.error_empty_category_name,
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Category category = new Category(name, currentUserId);
            categoryDao.insert(category);
            refreshList();
            dialog.dismiss();
            Toast.makeText(requireContext(), R.string.category_added, Toast.LENGTH_SHORT).show();
        });
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();

    }
    private void refreshList() {
        categories.clear();
        categories.addAll(categoryDao.getAll(currentUserId));
        adapter.notifyDataSetChanged();

        if (categories.isEmpty()) {
            emptyView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            emptyView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
    private void showDeleteDialog(Category category) {
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.delete_category))
                .setMessage(getString(R.string.confirm_delete_category))
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    categoryDao.delete(category);
                    refreshList();
                    Toast.makeText(requireContext(), "Category deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
    private void showEditDialog(Category category) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_category, null);
        EditText nameInput = view.findViewById(R.id.nameInput);
        Button saveButton = view.findViewById(R.id.saveButton);
        Button cancelButton = view.findViewById(R.id.cancelButton);
        builder.setView(view);
        AlertDialog dialog = builder.create();
        nameInput.setText(category.getName());
        saveButton.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                Toast.makeText(requireContext(), R.string.error_empty_category_name,
                        Toast.LENGTH_SHORT).show();
                return;
            }
            category.setName(name);
            categoryDao.update(category);
            refreshList();
            dialog.dismiss();
            Toast.makeText(requireContext(), R.string.category_updated, Toast.LENGTH_SHORT).show();
        });
        cancelButton.setOnClickListener(v -> dialog.dismiss());
        dialog.show();
        }
}
