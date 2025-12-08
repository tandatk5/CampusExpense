package com.example.campusexpense.ui.budget;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.campusexpense.R;
import com.example.campusexpense.data.model.Budget;
import com.example.campusexpense.utils.CurrencyUtils;
import com.example.campusexpense.utils.LocaleUtils;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import com.example.campusexpense.utils.LocaleUtils;

public class BudgetRecyclerAdapter extends RecyclerView.Adapter<BudgetRecyclerAdapter.ViewHolder> {
    private List<Budget> budgets;
    private List<String> categories;
    private List<Double> spentAmounts;
    private OnEditClickListener onEditClickListener;
    private OnDeleteClickListener onDeleteClickListener;

    public interface OnEditClickListener {
        void onEditClick(Budget budget);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Budget budget);
    }

    @Override
    public int getItemCount() {
        return budgets.size();
    }
    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView categoryNameText;
        TextView periodText;
        TextView amountText;
        ImageButton editButton;
        ImageButton deleteButton;
        ProgressBar progressBar;
        TextView progressText;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            categoryNameText = itemView.findViewById(R.id.categoryNameText);
            periodText = itemView.findViewById(R.id.periodText);
            amountText = itemView.findViewById(R.id.amountText);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
            progressBar = itemView.findViewById(R.id.progressBar);
            progressText = itemView.findViewById(R.id.progressText);
        }

    }
    public BudgetRecyclerAdapter(List<Budget> budgets, List<String> categories, List<Double> spentAmounts,
                                 OnEditClickListener onEditClickListener,
                                 OnDeleteClickListener onDeleteClickListener) {
        this.budgets = budgets;
        this.categories = categories;
        this.spentAmounts = spentAmounts;
        this.onEditClickListener = onEditClickListener;
        this.onDeleteClickListener = onDeleteClickListener;
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_budget_card, parent, false);
        return new ViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Budget budget = budgets.get(position);
        Locale locale = LocaleUtils.getCurrentLocale(holder.itemView.getContext());
        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(locale);
        String categoryName = categories.get(position);
        holder.categoryNameText.setText(categoryName);
        holder.periodText.setText(budget.getPeriod());
        double amountDisplay = CurrencyUtils.toDisplay(budget.getAmount(), locale);
        holder.amountText.setText(currencyFormat.format(amountDisplay));

        double spent = 123123.00;
        if (spentAmounts != null && position < spentAmounts.size()) {
            spent = spentAmounts.get(position);
        }

        double percentage = budget.getAmount() > 0 ? (spent / budget.getAmount()) * 100 : 0;
        int progress = (int) Math.min(percentage, 100);
        holder.progressBar.setProgress(progress);
        holder.progressText.setText((int)percentage + "%");
        holder.editButton.setOnClickListener(v -> onEditClickListener.onEditClick(budget));
        holder.deleteButton.setOnClickListener(v -> onDeleteClickListener.onDeleteClick(budget));
    }
}
