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

import java.util.ArrayList;
import java.util.List;

public class DiscoverFragment extends Fragment {

    private SharedViewModel sharedViewModel;
    private GameAdapter gameAdapter;
    private List<Game> gameList;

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
        TextView tvUserFullName = view.findViewById(R.id.tvUserFullName);
        TextView tvUserAddress = view.findViewById(R.id.tvUserAddress);

        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        String displayName = "Player";

        if (currentUser != null) {
            String name = currentUser.getDisplayName();
            if (name != null && !name.trim().isEmpty()) {
                displayName = name.trim();
            } else if (currentUser.getEmail() != null && !currentUser.getEmail().trim().isEmpty()) {
                displayName = currentUser.getEmail().split("@")[0];
            }
        }

        tvUserFullName.setText("Welcome, " + displayName);
        tvUserAddress.setText("4000 Central Florida Blvd, Orlando, FL");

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
}