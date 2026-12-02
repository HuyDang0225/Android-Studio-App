package com.example.sportsconnect;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import java.util.List;

public class SharedViewModel extends AndroidViewModel {

    private final GameDao gameDao;
    private final LiveData<List<Game>> gameList;

    public SharedViewModel(@NonNull Application application) {
        super(application);
        gameDao = AppDatabase.getInstance(application).gameDao();
        gameList = gameDao.getAllGames();
    }

    public LiveData<List<Game>> getGameList() {
        return gameList;
    }

    public void initDefaultGames(List<Game> defaultGames) {
        if (defaultGames == null || defaultGames.isEmpty()) {
            return;
        }
        AppDatabase.databaseWriteExecutor.execute(() -> {
            if (gameDao.getGameCount() == 0) {
                gameDao.insertAllIgnore(defaultGames);
            }
        });
    }

    public void addGame(Game game) {
        if (game == null) {
            return;
        }
        AppDatabase.databaseWriteExecutor.execute(() -> gameDao.insertGame(game));
    }

    public void joinGame(Game game) {
        if (game == null) {
            return;
        }
        int current = game.getCurrentPlayers();
        int max = game.getMaxPlayers();
        if (max > 0 && current >= max) {
            return;
        }
        game.setCurrentPlayers(current + 1);

        AppDatabase.databaseWriteExecutor.execute(() -> gameDao.updateGame(game));
    }
}