package com.example.campusexpense.ui.fragments;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.campusexpense.R;
import com.example.campusexpense.data.database.AppDatabase;
import com.example.campusexpense.data.database.BudgetDao;
import com.example.campusexpense.data.database.CategoryDao;
import com.example.campusexpense.data.database.ExpenseDao;
import com.example.campusexpense.data.database.UserDao;
import com.example.campusexpense.data.model.Budget;
import com.example.campusexpense.data.model.Category;
import com.example.campusexpense.data.model.User;

import java.text.NumberFormat;
import java.util.Calendar;
import java.util.List;

import com.example.campusexpense.utils.CurrencyUtils;
import com.example.campusexpense.utils.LocaleUtils;

public class HomeFragment extends Fragment {

    private TextView welcomeText, totalExpenseText, budgetCategoryText, budgetAmountText,
            budgetSpentText, noBudget_text, transactionsCountText, avgDailySpentText,
            summaryTotalBudgetText, summarySpentText, summaryRemainingText;
    private ProgressBar budgetProgressBar;
    private LinearLayout budgetContainer;

    private SharedPreferences sharedPreferences;
    private UserDao userDao;
    private ExpenseDao expenseDao;
    private BudgetDao budgetDao;
    private CategoryDao categoryDao;
    private int currentUserId;
    private NumberFormat currencyFormat;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        initViews(view);
        initDatabase();
        currencyFormat = CurrencyUtils.currencyFormat(LocaleUtils.getCurrentLocale(requireContext()));
        sharedPreferences = getActivity().getSharedPreferences("user_prefs", 0);
        currentUserId = sharedPreferences.getInt("userId", -1);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (currentUserId != -1) {
            loadData();
        }
    }

    private void initViews(View view) {
        welcomeText = view.findViewById(R.id.welcomeText);
        totalExpenseText = view.findViewById(R.id.totalExpenseText);
        budgetCategoryText = view.findViewById(R.id.budgetCategoryText);
        budgetAmountText = view.findViewById(R.id.budgetAmountText);
        budgetSpentText = view.findViewById(R.id.budgetSpentText);
        noBudget_text = view.findViewById(R.id.noBudget_text);
        transactionsCountText = view.findViewById(R.id.transactionsCountText);
        avgDailySpentText = view.findViewById(R.id.avgDailySpentText);
        summaryTotalBudgetText = view.findViewById(R.id.summaryTotalBudgetText);
        summarySpentText = view.findViewById(R.id.summarySpentText);
        summaryRemainingText = view.findViewById(R.id.summaryRemainingText);
        budgetProgressBar = view.findViewById(R.id.budgetProgressBar);
        budgetContainer = view.findViewById(R.id.budgetContainer);
    }

    private void initDatabase() {
        AppDatabase database = AppDatabase.getInstance(getContext());
        userDao = database.userDao();
        expenseDao = database.expenseDao();
        budgetDao = database.budgetDao();
        categoryDao = database.categoryDao();
    }

    private void loadData() {
        // Load User Info
        User user = userDao.getUserById(currentUserId);
        if (user != null) {
            String name = user.getUsername();
            if (name != null && !name.isEmpty()) {
                welcomeText.setText(getString(R.string.home_welcome_user, name));
            } else {
                welcomeText.setText(getString(R.string.home_welcome_back));
            }
        }

        // Monthly Date Range
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.DAY_OF_MONTH, 1);
        long startDate = calendar.getTimeInMillis();
        calendar.add(Calendar.MONTH, 1);
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        long endDate = calendar.getTimeInMillis();

        // Total Expense This Month
        Double totalExpense = expenseDao.getTotalExpensesByDateRange(currentUserId, startDate, endDate);
        double totalExpenseUsd = totalExpense != null ? totalExpense : 0.0;
        totalExpenseText.setText(currencyFormat.format(CurrencyUtils.toDisplay(totalExpenseUsd, LocaleUtils.getCurrentLocale(requireContext()))));

        // Budget Info (show first budget for now)
        List<Budget> budgets = budgetDao.getAllBudgetsByUser(currentUserId);
        if (budgets != null && !budgets.isEmpty()) {
            budgetContainer.setVisibility(View.VISIBLE);
            noBudget_text.setVisibility(View.GONE);

            Budget firstBudget = budgets.get(0);
            Category category = categoryDao.getById(firstBudget.getCategoryId());
            budgetCategoryText.setText(category != null ? category.getName() : getString(R.string.unknown_category));
            double budgetDisplay = CurrencyUtils.toDisplay(firstBudget.getAmount(), LocaleUtils.getCurrentLocale(requireContext()));
            budgetAmountText.setText(getString(R.string.budget_amount_label, currencyFormat.format(budgetDisplay)));

            Double spentForBudget = expenseDao.getTotalExpensesByCategoryAndDateRange(currentUserId, firstBudget.getCategoryId(), startDate, endDate);
            spentForBudget = spentForBudget != null ? spentForBudget : 0.0;
            double spentDisplay = CurrencyUtils.toDisplay(spentForBudget, LocaleUtils.getCurrentLocale(requireContext()));
            budgetSpentText.setText(currencyFormat.format(spentDisplay));

            double percentage = firstBudget.getAmount() > 0 ? (spentForBudget / firstBudget.getAmount()) * 100 : 0;
            budgetProgressBar.setProgress((int) percentage);
        } else {
            budgetContainer.setVisibility(View.GONE);
            noBudget_text.setVisibility(View.VISIBLE);
        }

        // Quick Stats
        int transactionCount = expenseDao.getExpenseCountByDateRange(currentUserId, startDate, endDate);
        transactionsCountText.setText(String.valueOf(transactionCount));

        long daysInMonth = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        double avgDailySpentUsd = (totalExpense != null && daysInMonth > 0) ? totalExpense / daysInMonth : 0.0;
        double avgDailyDisplay = CurrencyUtils.toDisplay(avgDailySpentUsd, LocaleUtils.getCurrentLocale(requireContext()));
        avgDailySpentText.setText(currencyFormat.format(avgDailyDisplay));


        // Monthly Summary
        Double totalBudget = budgetDao.getTotalBudgetByUser(currentUserId);
        totalBudget = totalBudget != null ? totalBudget : 0.0;
        double totalBudgetDisplay = CurrencyUtils.toDisplay(totalBudget, LocaleUtils.getCurrentLocale(requireContext()));
        summaryTotalBudgetText.setText(currencyFormat.format(totalBudgetDisplay));

        double totalSpentUsd = totalExpense != null ? totalExpense : 0.0;
        double totalSpentDisplay = CurrencyUtils.toDisplay(totalSpentUsd, LocaleUtils.getCurrentLocale(requireContext()));
        summarySpentText.setText(currencyFormat.format(totalSpentDisplay));

        double remainingUsd = totalBudget - totalSpentUsd;
        double remainingDisplay = CurrencyUtils.toDisplay(remainingUsd, LocaleUtils.getCurrentLocale(requireContext()));
        summaryRemainingText.setText(currencyFormat.format(remainingDisplay));
    }
}
