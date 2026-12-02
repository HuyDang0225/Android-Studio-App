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
import androidx.lifecycle.ViewModelProvider;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class CreateFragment extends Fragment {

    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 100;
    private static final int MAX_TEXT_LENGTH = 80;
    private static final int MAX_LOCATION_LENGTH = 120;

    private SharedViewModel sharedViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        EditText etGameTitle = view.findViewById(R.id.etGameTitle);
        EditText etSportType = view.findViewById(R.id.etSportType);
        EditText etPeopleCount = view.findViewById(R.id.edittext_people_count);
        EditText etLocation = view.findViewById(R.id.edittext_location);
        EditText etDate = view.findViewById(R.id.edittext_date);
        EditText etTime = view.findViewById(R.id.edittext_time);
        Button btnCreateEvent = view.findViewById(R.id.btn_create_event);

        btnCreateEvent.setOnClickListener(v -> {
            String title = sanitizeText(etGameTitle.getText().toString());
            String sport = sanitizeText(etSportType.getText().toString());
            String location = sanitizeText(etLocation.getText().toString());
            String people = etPeopleCount.getText().toString().trim();
            String date = sanitizeText(etDate.getText().toString());
            String time = sanitizeText(etTime.getText().toString());

            if (title.isEmpty()) {
                etGameTitle.setError("Game title is required");
                Toast.makeText(getContext(), "Please enter a game title.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (title.length() > MAX_TEXT_LENGTH) {
                etGameTitle.setError("Keep title under " + MAX_TEXT_LENGTH + " characters");
                Toast.makeText(getContext(), "Game title is too long.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (sport.isEmpty()) {
                etSportType.setError("Sport type is required");
                Toast.makeText(getContext(), "Please enter a sport type.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!sport.matches("[a-zA-Z0-9 &/-]{2,30}")) {
                etSportType.setError("Use 2–30 letters or numbers");
                Toast.makeText(getContext(), "Invalid sport name format.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (location.isEmpty()) {
                etLocation.setError("Location is required");
                Toast.makeText(getContext(), "Please enter a game location.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (location.length() > MAX_LOCATION_LENGTH) {
                etLocation.setError("Keep location under " + MAX_LOCATION_LENGTH + " characters");
                Toast.makeText(getContext(), "Location is too long.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (people.isEmpty()) {
                etPeopleCount.setError("Player count is required");
                Toast.makeText(getContext(), "Please enter total spots.", Toast.LENGTH_SHORT).show();
                return;
            }

            int maxPlayers;
            try {
                maxPlayers = Integer.parseInt(people);
            } catch (NumberFormatException e) {
                etPeopleCount.setError("Enter a valid whole number");
                Toast.makeText(getContext(), "Player count must be a valid number.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (maxPlayers < MIN_PLAYERS || maxPlayers > MAX_PLAYERS) {
                etPeopleCount.setError("Enter between " + MIN_PLAYERS + " and " + MAX_PLAYERS + " players");
                Toast.makeText(getContext(),
                        "Spots must be between " + MIN_PLAYERS + " and " + MAX_PLAYERS + ".",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (date.isEmpty()) {
                etDate.setError("Date is required");
                Toast.makeText(getContext(), "Please enter a date.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (time.isEmpty()) {
                etTime.setError("Time is required");
                Toast.makeText(getContext(), "Please enter a time.", Toast.LENGTH_SHORT).show();
                return;
            }

            String id = UUID.randomUUID().toString();
            String locationAndTime = "📍 " + location + " • 🕒 " + date + " " + time;
            Game newGame = new Game(id, sport, title, locationAndTime, 1, maxPlayers);

            sharedViewModel.addGame(newGame);

            int newHostedCount = UserPrefs.incrementGamesHosted(requireContext());
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser != null) {
                Map<String, Object> stats = new HashMap<>();
                stats.put("gamesHosted", newHostedCount);
                FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(currentUser.getUid())
                        .set(stats, SetOptions.merge())
                        .addOnFailureListener(e -> {
                            if (isAdded()) {
                                Toast.makeText(getContext(),
                                        "Saved locally; cloud sync will retry later.",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
            }

            Toast.makeText(getContext(), "Event Created & Saved!", Toast.LENGTH_SHORT).show();

            etGameTitle.setText("");
            etSportType.setText("");
            etLocation.setText("");
            etPeopleCount.setText("");
            etDate.setText("");
            etTime.setText("");
        });
    }

    private String sanitizeText(String raw) {
        if (raw == null) return "";
        // Strip control characters and collapse repeated whitespace
        String cleaned = raw.replaceAll("[\\p{Cntrl}]", " ").trim().replaceAll("\\s+", " ");
        return cleaned;
    }
}