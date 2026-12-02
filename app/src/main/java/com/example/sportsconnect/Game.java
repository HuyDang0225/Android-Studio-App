package com.example.sportsconnect;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.util.UUID;

@Entity(tableName = "games")
public class Game {

    @PrimaryKey
    @NonNull
    private String id;
    private String sport;
    private String title;
    private String locationAndTime;
    private int currentPlayers;
    private int maxPlayers;

    public Game() {
        this.id = UUID.randomUUID().toString();
    }

    public Game(@NonNull String id, String sport, String title, String locationAndTime,
                int currentPlayers, int maxPlayers) {
        this.id = id;
        this.sport = sport;
        this.title = title;
        this.locationAndTime = locationAndTime;
        this.currentPlayers = currentPlayers;
        this.maxPlayers = maxPlayers;
    }

    @NonNull public String getId() { return id; }
    public void setId(@NonNull String id) { this.id = id; }

    public String getSport() { return sport; }
    public void setSport(String sport) { this.sport = sport; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLocationAndTime() { return locationAndTime; }
    public void setLocationAndTime(String locationAndTime) { this.locationAndTime = locationAndTime; }

    public int getCurrentPlayers() { return currentPlayers; }
    public void setCurrentPlayers(int currentPlayers) { this.currentPlayers = currentPlayers; }

    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }
}