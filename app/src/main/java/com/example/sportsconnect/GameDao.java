package com.example.sportsconnect;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface GameDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertGame(Game game);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertAllIgnore(List<Game> games);

    @Query("SELECT * FROM games")
    LiveData<List<Game>> getAllGames();

    @Query("SELECT COUNT(*) FROM games")
    int getGameCount();
    @Update
    void updateGame(Game game) ;
}



