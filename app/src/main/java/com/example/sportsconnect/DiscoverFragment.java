package com.example.sportsconnect;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class DiscoverFragment extends Fragment {

    private SharedViewModel sharedViewModel;
    private GameAdapter gameAdapter;
    private List<Game> gameList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_discover, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.recyclerGameFeed); // Ensure this matches your RecyclerView ID in fragment_discover.xml
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        gameList = new ArrayList<>();
        gameAdapter = new GameAdapter(gameList, game->{
            // handle join game click action here later
        });
        recyclerView.setAdapter(gameAdapter);

        // Initialize SharedViewModel
        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        // Seed initial sample games if list is empty
        List<Game> sampleGames = new ArrayList<>();
        sampleGames.add(new Game("1", "Basketball", "3v3 Full Court Run", "📍 Lake Eola Park • 🕒 Today, 6:00 PM", 4, 6));
        sampleGames.add(new Game("2", "Soccer", "Casual Grass Pickup", "📍 UCF Memory Mall • 🕒 Tomorrow, 5:30 PM", 8, 10));
        sampleGames.add(new Game("3", "Soccer", "Casual Grass Pickup", "📍 UCF RWC Park • 🕒 Tomorrow, 7:00 PM", 5, 11));
        sampleGames.add(new Game("4", "Badminton", "Badminton Pickup ", "📍 UCF Memory Mall • 🕒 Today, 5:30 PM", 2, 4));
        sharedViewModel.initDefaultGames(sampleGames);

        // Observe changes to the game list
        sharedViewModel.getGameList().observe(getViewLifecycleOwner(), updatedGames -> {
            gameList.clear();
            gameList.addAll(updatedGames);
            gameAdapter.notifyDataSetChanged();
        });
    }
}