package com.example.campusexpense.data.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "budgets")
public class Budget {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private  int userId;
    private int categoryId;
    private double amount;
    private String period;
    private long createAt;

public Budget() {}
public Budget(int userId, int categoryId, double amount, String period){
    this.userId = userId;
    this.categoryId = categoryId;
    this.amount = amount;
    this.period = period;
    this.createAt = System.currentTimeMillis();
}
public int getId() {return id;}
public void setId(int id) {this.id = id;}
public int getCategoryId() {return categoryId;}
public void setCategoryId(int categoryId) {this.categoryId = categoryId;}
public double getAmount() {return amount;}
public void setAmount(double amount) {this.amount = amount;}
public String getPeriod() {return period;}
public void setPeriod(String period) {this.period = period;}
public long getCreateAt() {return createAt;}
public void setCreateAt(long createAt) {this.createAt = createAt;}
public int getUserId() {return userId;}
public void setUserId(int userId) {this.userId = userId;}
}


