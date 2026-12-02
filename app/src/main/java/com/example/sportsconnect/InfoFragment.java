package com.example.sportsconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;

public class InfoFragment extends Fragment {

    private static final int MIN_NAME_LENGTH = 2;
    private static final int MAX_NAME_LENGTH = 60;
    private static final int MIN_ADDRESS_LENGTH = 5;
    private static final int MAX_ADDRESS_LENGTH = 140;

    private EditText etName;
    private EditText etAddress;
    private EditText etFavoriteSport;
    private Button btnSaveProfile;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_info, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        etName = view.findViewById(R.id.etName);
        etAddress = view.findViewById(R.id.etAddress);
        etFavoriteSport = view.findViewById(R.id.etFavoriteSport);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String defaultName = (currentUser != null && currentUser.getDisplayName() != null)
                ? sanitizeText(currentUser.getDisplayName())
                : "";

        etName.setText(UserPrefs.getName(getContext(), defaultName));
        etAddress.setText(UserPrefs.getAddress(getContext(), "4000 Central Florida Blvd, Orlando, FL"));
        String savedSport = UserPrefs.getFavoriteSport(getContext(), "");
        etFavoriteSport.setText("Not set".equals(savedSport) ? "" : savedSport);

        btnSaveProfile.setOnClickListener(v -> {
            String newName = sanitizeText(etName.getText().toString());
            String newAddress = sanitizeText(etAddress.getText().toString());
            String newSport = sanitizeText(etFavoriteSport.getText().toString());

            if (newName.isEmpty()) {
                etName.setError("Name is required");
                Toast.makeText(getContext(), "Please enter your name.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newName.length() < MIN_NAME_LENGTH || newName.length() > MAX_NAME_LENGTH) {
                etName.setError("Name must be " + MIN_NAME_LENGTH + "–" + MAX_NAME_LENGTH + " characters");
                Toast.makeText(getContext(), "Please enter a valid name.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!newName.matches("[a-zA-Z .'-]+")) {
                etName.setError("Name contains invalid characters");
                Toast.makeText(getContext(), "Name can only contain letters, spaces, hyphens, or apostrophes.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newAddress.isEmpty()) {
                etAddress.setError("Address is required");
                Toast.makeText(getContext(), "Please enter your address.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (newAddress.length() < MIN_ADDRESS_LENGTH || newAddress.length() > MAX_ADDRESS_LENGTH) {
                etAddress.setError("Enter a valid address (" + MIN_ADDRESS_LENGTH + "–" + MAX_ADDRESS_LENGTH + " chars)");
                Toast.makeText(getContext(), "Address length is invalid.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newSport.isEmpty() && !newSport.matches("[a-zA-Z0-9 &/-]{2,30}")) {
                etFavoriteSport.setError("Use 2–30 letters or numbers");
                Toast.makeText(getContext(), "Invalid favorite sport format.", Toast.LENGTH_SHORT).show();
                return;
            }

            String sportToStore = newSport.isEmpty() ? "Not set" : newSport;

            UserPrefs.saveUserProfile(getContext(), newName, newAddress, sportToStore);

            if (currentUser != null) {
                Map<String, Object> updates = new HashMap<>();
                updates.put("name", newName);
                updates.put("address", newAddress);
                updates.put("favoriteSport", sportToStore);
                if (currentUser.getPhotoUrl() != null) {
                    updates.put("photoUrl", currentUser.getPhotoUrl().toString());
                }

                FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(currentUser.getUid())
                        .set(updates, SetOptions.merge())
                        .addOnFailureListener(e -> {
                            if (isAdded()) {
                                Toast.makeText(getContext(),
                                        "Saved locally; cloud sync will retry later.",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            Toast.makeText(getContext(), "Profile saved!", Toast.LENGTH_SHORT).show();
            requireActivity().getSupportFragmentManager().popBackStack();
        });
    }

    private String sanitizeText(String raw) {
        if (raw == null) return "";
        return raw.replaceAll("[\\p{Cntrl}]", " ").trim().replaceAll("\\s+", " ");
    }
}