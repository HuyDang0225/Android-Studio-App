package com.example.sportsconnect;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.List;

public class SharedViewModel extends ViewModel {
    // Holds the live list of games shared between fragments
    private final MutableLiveData<List<Game>> gameListLiveData = new MutableLiveData<>(new ArrayList<>());

    public LiveData<List<Game>> getGameList() {
        return gameListLiveData;
    }

    // Initialize with default sample games if empty
    public void initDefaultGames(List<Game> initialGames) {
        if (gameListLiveData.getValue() == null || gameListLiveData.getValue().isEmpty()) {
            gameListLiveData.setValue(initialGames);
        }
    }

    // Add a newly hosted game to the top of the list
    public void addGame(Game game) {
        List<Game> currentList = gameListLiveData.getValue();
        if (currentList != null) {
            List<Game> newList = new ArrayList<>(currentList);
            newList.add(0, game); // Adds to the very top
            gameListLiveData.setValue(newList);
        }
    }
}