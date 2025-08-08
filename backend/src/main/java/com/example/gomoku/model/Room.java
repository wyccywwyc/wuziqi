package com.example.gomoku.model;

import org.springframework.web.socket.WebSocketSession;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Room {
    private String roomId;
    private Map<String, WebSocketSession> players;
    private Map<String, String> playerNames;
    private Map<String, Integer> playerNumbers; // 玩家编号映射 (1=黑子, 2=白子)
    private GameBoard gameBoard;
    private String hostId;
    private boolean gameStarted;
    private int maxPlayers = 2;
    
    public Room(String roomId, String hostId, WebSocketSession hostSession, String hostName) {
        this.roomId = roomId;
        this.hostId = hostId;
        this.players = new ConcurrentHashMap<>();
        this.playerNames = new ConcurrentHashMap<>();
        this.playerNumbers = new ConcurrentHashMap<>();
        this.gameBoard = new GameBoard();
        this.gameStarted = false;
        
        this.players.put(hostId, hostSession);
        this.playerNames.put(hostId, hostName);
        this.playerNumbers.put(hostId, 1); // 房主是黑子(玩家1)
    }
    
    public boolean addPlayer(String playerId, WebSocketSession session, String playerName) {
        if (players.size() >= maxPlayers) {
            return false;
        }
        players.put(playerId, session);
        playerNames.put(playerId, playerName);
        playerNumbers.put(playerId, 2); // 加入的玩家是白子(玩家2)
        return true;
    }
    
    public void removePlayer(String playerId) {
        players.remove(playerId);
        playerNames.remove(playerId);
        playerNumbers.remove(playerId);
        if (playerId.equals(hostId) && !players.isEmpty()) {
            // 如果房主离开，选择新房主
            hostId = players.keySet().iterator().next();
        }
    }
    
    public boolean canStartGame() {
        return players.size() == 2 && !gameStarted;
    }
    
    public void startGame() {
        if (canStartGame()) {
            gameStarted = true;
            gameBoard.reset();
        }
    }
    
    public void resetGame() {
        gameBoard.reset();
        gameStarted = false; // 重置为false，然后通过startGame重新开始
    }
    
    public void restartGame() {
        if (players.size() == 2) {
            gameBoard.reset();
            gameStarted = true;
        }
    }
    
    public boolean isPlayerTurn(String playerId) {
        Integer playerNumber = playerNumbers.get(playerId);
        return playerNumber != null && playerNumber == gameBoard.getCurrentPlayer();
    }
    
    public boolean isEmpty() {
        return players.isEmpty();
    }
    
    public List<Map<String, Object>> getPlayerList() {
        List<Map<String, Object>> playerList = new ArrayList<>();
        for (Map.Entry<String, String> entry : playerNames.entrySet()) {
            Map<String, Object> player = new HashMap<>();
            player.put("id", entry.getKey());
            player.put("name", entry.getValue());
            player.put("isHost", entry.getKey().equals(hostId));
            player.put("playerNumber", playerNumbers.get(entry.getKey()));
            playerList.add(player);
        }
        return playerList;
    }
    
    // Getters and Setters
    public String getRoomId() { return roomId; }
    public Map<String, WebSocketSession> getPlayers() { return players; }
    public Map<String, String> getPlayerNames() { return playerNames; }
    public Map<String, Integer> getPlayerNumbers() { return playerNumbers; }
    public GameBoard getGameBoard() { return gameBoard; }
    public String getHostId() { return hostId; }
    public boolean isGameStarted() { return gameStarted; }
    public int getPlayerCount() { return players.size(); }
}