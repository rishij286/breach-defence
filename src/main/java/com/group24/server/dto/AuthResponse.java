package com.group24.server.dto;

import java.util.UUID;

public class AuthResponse {

    private String token;
    private UUID playerId;
    private String username;
    private Long coins;
    private Integer rank;
    private Integer gamesPlayed;
    private Integer gamesWon;

    public AuthResponse() {
    }

    public AuthResponse(
        String token,
        UUID playerId,
        String username,
        Long coins,
        Integer rank,
        Integer gamesPlayed,
        Integer gamesWon
    ) {
        this.token = token;
        this.playerId = playerId;
        this.username = username;
        this.coins = coins;
        this.rank = rank;
        this.gamesPlayed = gamesPlayed;
        this.gamesWon = gamesWon;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public void setPlayerId(UUID playerId) {
        this.playerId = playerId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getCoins() {
        return coins;
    }

    public void setCoins(Long coins) {
        this.coins = coins;
    }

    public Integer getRank() {
        return rank;
    }

    public void setRank(Integer rank) {
        this.rank = rank;
    }

    public Integer getGamesPlayed() {
        return gamesPlayed;
    }

    public void setGamesPlayed(Integer gamesPlayed) {
        this.gamesPlayed = gamesPlayed;
    }

    public Integer getGamesWon() {
        return gamesWon;
    }

    public void setGamesWon(Integer gamesWon) {
        this.gamesWon = gamesWon;
    }
}
