package com.example.sportsconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DiscoverFragment extends Fragment {

    private static final String DEFAULT_ADDRESS = "4000 Central Florida Blvd, Orlando, FL";

    private SharedViewModel sharedViewModel;
    private GameAdapter gameAdapter;
    private List<Game> gameList;
    private TextView tvUserFullName;
    private TextView tvUserAddress;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_discover, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Bind and populate top user greeting and location header
        tvUserFullName = view.findViewById(R.id.tvUserFullName);
        tvUserAddress = view.findViewById(R.id.tvUserAddress);

        refreshUserHeader();
        syncHeaderFromFirestore();

        // Set up RecyclerView and GameAdapter
        RecyclerView recyclerView = view.findViewById(R.id.recyclerGameFeed);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        gameList = new ArrayList<>();
        gameAdapter = new GameAdapter(gameList, clickedGame -> {
            int current = clickedGame.getCurrentPlayers();
            int max = clickedGame.getMaxPlayers();
            if (max > 0 && current >= max) {
                Toast.makeText(getContext(), "This game is already full.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Increment spots filled and persist to Room via SharedViewModel
            sharedViewModel.joinGame(clickedGame);

            JoinedGamesStore.joinGame(requireContext(), clickedGame,
                    new JoinedGamesStore.OperationCallback() {
                        @Override
                        public void onSuccess() {
                            if (!isAdded()) return;

                            int newJoinedCount = UserPrefs.incrementGamesJoined(requireContext());
                            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
                            if (user != null) {
                                Map<String, Object> stats = new HashMap<>();
                                stats.put("gamesJoined", newJoinedCount);
                                FirebaseFirestore.getInstance()
                                        .collection("users")
                                        .document(user.getUid())
                                        .set(stats, SetOptions.merge());
                            }

                            Toast.makeText(getContext(),
                                    "Joined! A group chat is now available in Messages.",
                                    Toast.LENGTH_SHORT).show();
                            gameAdapter.notifyDataSetChanged();
                        }

                        @Override
                        public void onError(Exception exception) {
                            if (!isAdded()) return;
                            Toast.makeText(getContext(),
                                    "Could not save your joined game.",
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
        recyclerView.setAdapter(gameAdapter);

        // Seed initial sample games in Room only when the games table is empty
        List<Game> sampleGames = new ArrayList<>();
        sampleGames.add(new Game("1", "Basketball", "3v3 Full Court Run", "📍 Lake Eola Park • 🕒 Today, 6:00 PM", 4, 6));
        sampleGames.add(new Game("2", "Soccer", "Casual Grass Pickup", "📍 UCF Memory Mall • 🕒 Tomorrow, 5:30 PM", 8, 10));
        sampleGames.add(new Game("3", "Soccer", "Casual Grass Pickup", "📍 UCF RWC Park • 🕒 Tomorrow, 7:00 PM", 5, 11));
        sampleGames.add(new Game("4", "Badminton", "Badminton Pickup ", "📍 UCF Memory Mall • 🕒 Today, 5:30 PM", 2, 4));
        sharedViewModel.initDefaultGames(sampleGames);

        // Observe Room LiveData through SharedViewModel
        sharedViewModel.getGameList().observe(getViewLifecycleOwner(), updatedGames -> {
            int previousSize = gameList.size();
            gameList.clear();
            if (updatedGames != null) {
                gameList.addAll(updatedGames);
            }
            gameAdapter.notifyDataSetChanged();

            if (updatedGames != null && updatedGames.size() > previousSize) {
                recyclerView.scrollToPosition(0);
            }
        });

        JoinedGamesStore.loadJoinedGames(requireContext(), new JoinedGamesStore.GamesCallback() {
            @Override
            public void onLoaded(List<Game> games) {
                if (!isAdded()) return;
                gameAdapter.notifyDataSetChanged();
            }

            @Override
            public void onError(Exception exception) {
                // The feed remains usable even if joined-game data cannot be loaded.
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshUserHeader();
    }

    private void refreshUserHeader() {
        if (tvUserFullName == null || tvUserAddress == null) return;

        String fallbackName = getFallbackDisplayName();
        String savedName = UserPrefs.getName(getContext(), fallbackName);
        String savedAddress = UserPrefs.getAddress(getContext(), DEFAULT_ADDRESS);

        tvUserFullName.setText("Welcome, " + savedName);
        tvUserAddress.setText(savedAddress);
    }

    private void syncHeaderFromFirestore() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) return;

        FirebaseFirestore.getInstance()
                .collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(doc -> {
                    if (!isAdded()) return;
                    User user = doc.toObject(User.class);
                    if (user == null) return;

                    String fallbackName = getFallbackDisplayName();
                    String resolvedName = (user.getName() != null && !user.getName().trim().isEmpty())
                            ? user.getName().trim()
                            : UserPrefs.getName(getContext(), fallbackName);
                    String resolvedAddress = (user.getAddress() != null && !user.getAddress().trim().isEmpty())
                            ? user.getAddress().trim()
                            : UserPrefs.getAddress(getContext(), DEFAULT_ADDRESS);
                    String resolvedSport = (user.getFavoriteSport() != null && !user.getFavoriteSport().trim().isEmpty())
                            ? user.getFavoriteSport().trim()
                            : UserPrefs.getFavoriteSport(getContext(), "Not set");

                    UserPrefs.saveUserProfile(getContext(), resolvedName, resolvedAddress, resolvedSport);
                    refreshUserHeader();
                });
    }

    private String getFallbackDisplayName() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String name = currentUser.getDisplayName();
            if (name != null && !name.trim().isEmpty()) {
                return name.trim();
            } else if (currentUser.getEmail() != null && !currentUser.getEmail().trim().isEmpty()) {
                return currentUser.getEmail().split("@")[0];
            }
        }
        return "Player";
    }
}