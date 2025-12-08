package com.example.campusexpense.data.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.campusexpense.data.model.User;

@Dao
public interface UserDao {
    @Insert
    long insert(User user);
    @Query("SELECT * FROM users WHERE username = :username")
    User getUserByUsername(String username);
    @Query("SELECT * FROM users WHERE username = :username AND password = :password")
    User login(String username, String password);
    @Query("SELECT COUNT(*) FROM users WHERE username = :username ")
    int checkUsernameExists(String username);

    @Query("SELECT * FROM users WHERE id = :userId")
    User getUserById(int userId);

    @Query("UPDATE users SET avatar_uri = :avatarUri WHERE id = :userId")
    void updateAvatar(int userId, String avatarUri);
}
