package com.example.sportsconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class ProfileFragment extends Fragment {

    private EditText userName;
    private TextView favoriteSportInput;
    private TextView userAddress;
    private TextView tvGamesJoinedCount;
    private TextView tvGamesHostedCount;
    private ImageView profilePicture;
    private Button buttonEditProfile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        userName = view.findViewById(R.id.textUserName);
        favoriteSportInput = view.findViewById(R.id.textFavoriteSportInput);
        userAddress = view.findViewById(R.id.textUserAddress);
        tvGamesJoinedCount = view.findViewById(R.id.tvGamesJoinedCount);
        tvGamesHostedCount = view.findViewById(R.id.tvGamesHostedCount);
        profilePicture = view.findViewById(R.id.img_profile_picture);
        buttonEditProfile = view.findViewById(R.id.buttonEditProfile);

        // Keep name read-only on Profile screen; edits happen in InfoFragment
        userName.setEnabled(false);

        buttonEditProfile.setOnClickListener(v -> {
            int containerId = ((ViewGroup) requireView().getParent()).getId();
            requireActivity().getSupportFragmentManager()
                    .beginTransaction()
                    .replace(containerId, new InfoFragment())
                    .addToBackStack(null)
                    .commit();
        });

        loadProfile();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfile();
    }

    private void loadProfile() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String fallbackName = (currentUser != null && currentUser.getDisplayName() != null
                && !currentUser.getDisplayName().trim().isEmpty())
                ? currentUser.getDisplayName().trim()
                : "Player";
        String fallbackAddress = "4000 Central Florida Blvd, Orlando, FL";
        String fallbackSport = "Not set";

        // Load locally saved values immediately (works offline and on app reload)
        userName.setText(UserPrefs.getName(getContext(), fallbackName));
        favoriteSportInput.setText(UserPrefs.getFavoriteSport(getContext(), fallbackSport));
        userAddress.setText(UserPrefs.getAddress(getContext(), fallbackAddress));
        tvGamesJoinedCount.setText(String.valueOf(UserPrefs.getGamesJoined(getContext())));
        tvGamesHostedCount.setText(String.valueOf(UserPrefs.getGamesHosted(getContext())));

        if (currentUser == null) return;
        String uid = currentUser.getUid();

        if (currentUser.getPhotoUrl() != null) {
            Glide.with(this).load(currentUser.getPhotoUrl()).into(profilePicture);
        }

        FirebaseFirestore.getInstance()
                .collection("users").document(uid).get()
                .addOnSuccessListener(doc -> {
                    if (!isAdded()) return;

                    User user = doc.toObject(User.class);
                    if (user == null) return;

                    String resolvedName = (user.getName() != null && !user.getName().trim().isEmpty())
                            ? user.getName().trim()
                            : UserPrefs.getName(getContext(), fallbackName);
                    String resolvedAddress = (user.getAddress() != null && !user.getAddress().trim().isEmpty())
                            ? user.getAddress().trim()
                            : UserPrefs.getAddress(getContext(), fallbackAddress);
                    String resolvedSport = (user.getFavoriteSport() != null && !user.getFavoriteSport().trim().isEmpty())
                            ? user.getFavoriteSport().trim()
                            : UserPrefs.getFavoriteSport(getContext(), fallbackSport);

                    int resolvedJoined = Math.max(user.getGamesJoined(), UserPrefs.getGamesJoined(getContext()));
                    int resolvedHosted = Math.max(user.getGamesHosted(), UserPrefs.getGamesHosted(getContext()));

                    userName.setText(resolvedName);
                    favoriteSportInput.setText(resolvedSport);
                    userAddress.setText(resolvedAddress);
                    tvGamesJoinedCount.setText(String.valueOf(resolvedJoined));
                    tvGamesHostedCount.setText(String.valueOf(resolvedHosted));

                    UserPrefs.saveUserProfile(getContext(), resolvedName, resolvedAddress, resolvedSport);
                    UserPrefs.setGameStats(getContext(), resolvedJoined, resolvedHosted);

                    if (user.getPhotoUrl() != null && !user.getPhotoUrl().trim().isEmpty()) {
                        Glide.with(this).load(user.getPhotoUrl()).into(profilePicture);
                    }
                });
    }
}