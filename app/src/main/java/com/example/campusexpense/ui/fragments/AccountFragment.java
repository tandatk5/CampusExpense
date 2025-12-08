package com.example.campusexpense.ui.fragments;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.campusexpense.MainActivity;
import com.example.campusexpense.R;
import com.example.campusexpense.data.database.AppDatabase;
import com.example.campusexpense.data.database.UserDao;
import com.example.campusexpense.data.model.User;
import com.example.campusexpense.utils.LocaleUtils;

public class AccountFragment extends Fragment {
    private TextView welcomeText;
    private TextView usernameText;
    private TextView avatarText;
    private ImageView avatarImage;
    private Button categoryButton;
    private Button logoutButton;
    private Button changePhotoButton;
    private Button changeLanguageButton;
    private SharedPreferences sharedPreferences;
    private UserDao userDao;
    private int userId = -1;

    private final ActivityResultLauncher<String[]> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri == null || userId == -1 || userDao == null) {
                    return;
                }
                try {
                    requireContext().getContentResolver().takePersistableUriPermission(
                            uri,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                    );
                } catch (SecurityException ignored) {
                    // Persistable permission may not be needed on some devices.
                }
                String uriString = uri.toString();
                userDao.updateAvatar(userId, uriString);
                sharedPreferences.edit().putString("avatarUri", uriString).apply();
                bindAvatar(uriString, sharedPreferences.getString("username", ""));
                Toast.makeText(requireContext(), R.string.avatar_updated, Toast.LENGTH_SHORT).show();
            });

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Context context = requireContext();
        sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        userDao = AppDatabase.getInstance(context).userDao();
        userId = sharedPreferences.getInt("userId", -1);
    }

    @Nullable
    @Override
    public View onCreateView(@Nullable LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_account, container, false);

        welcomeText = view.findViewById(R.id.welcomeText);
        usernameText = view.findViewById(R.id.usernameText);
        avatarText = view.findViewById(R.id.avatarText);
        avatarImage = view.findViewById(R.id.avatarImage);
        categoryButton = view.findViewById(R.id.categoryButton);
        logoutButton = view.findViewById(R.id.logoutButton);
        changePhotoButton = view.findViewById(R.id.changePhotoButton);
        changeLanguageButton = view.findViewById(R.id.changeLanguageButton);

        String username = sharedPreferences.getString("username", "");
        String avatarUri = sharedPreferences.getString("avatarUri", null);

        if (userId != -1) {
            User currentUser = userDao.getUserById(userId);
            if (currentUser != null) {
                username = currentUser.getUsername();
                avatarUri = currentUser.getAvatarUri();
                sharedPreferences.edit()
                        .putString("username", username)
                        .putString("avatarUri", avatarUri)
                        .apply();
            }
        }

        welcomeText.setText(getString(R.string.welcome));
        usernameText.setText(username);
        bindAvatar(avatarUri, username);

        categoryButton.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToCategoryFragment();
            }
        });
        logoutButton.setOnClickListener(v -> logout());
        changePhotoButton.setOnClickListener(v -> pickAvatarImage());
        changeLanguageButton.setOnClickListener(v -> switchLanguage());
        return view;
    }

    private void pickAvatarImage() {
        imagePickerLauncher.launch(new String[]{"image/*"});
    }

    private void bindAvatar(@Nullable String avatarUri, String username) {
        if (avatarUri != null && !avatarUri.isEmpty()) {
            avatarImage.setVisibility(View.VISIBLE);
            avatarText.setVisibility(View.GONE);
            avatarImage.setImageURI(Uri.parse(avatarUri));
        } else {
            avatarImage.setVisibility(View.GONE);
            avatarText.setVisibility(View.VISIBLE);
            if (username != null && !username.isEmpty()) {
                char firstLetter = username.substring(0, 1).toUpperCase().charAt(0);
                avatarText.setText(String.valueOf(firstLetter));
            } else {
                avatarText.setText("");
            }
        }
    }

    private void logout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", false);
        editor.remove("avatarUri");
        editor.remove("username");
        editor.remove("userId");
        editor.apply();
        Intent intent = new Intent(getActivity(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }

    private void switchLanguage() {
        String current = LocaleUtils.getCurrentLanguage(requireContext());
        String next = current.equals("en") ? "vi" : "en";
        LocaleUtils.setNewLocale(requireContext(), next);
        Toast.makeText(requireContext(), next.equals("en") ? R.string.language_switched_en : R.string.language_switched_vi, Toast.LENGTH_SHORT).show();
        if (getActivity() != null) {
            getActivity().recreate();
        }
    }
}
