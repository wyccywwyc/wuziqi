package com.example.gomoku.service;

import com.example.gomoku.model.Room;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketSession;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RoomManager {
    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, String> sessionToRoom = new ConcurrentHashMap<>();
    private final Random random = new Random();
    
    public Room createRoom(String hostId, WebSocketSession hostSession, String hostName) {
        String roomId = generateRoomId();
        Room room = new Room(roomId, hostId, hostSession, hostName);
        rooms.put(roomId, room);
        sessionToRoom.put(hostId, roomId);
        return room;
    }
    
    public Room joinRoom(String roomId, String playerId, WebSocketSession session, String playerName) {
        Room room = rooms.get(roomId);
        if (room == null) {
            return null;
        }
        
        if (room.addPlayer(playerId, session, playerName)) {
            sessionToRoom.put(playerId, roomId);
            return room;
        }
        return null;
    }
    
    public Room leaveRoom(String playerId) {
        String roomId = sessionToRoom.remove(playerId);
        if (roomId == null) {
            return null;
        }
        
        Room room = rooms.get(roomId);
        if (room != null) {
            room.removePlayer(playerId);
            if (room.isEmpty()) {
                rooms.remove(roomId);
                return null;
            }
        }
        return room;
    }
    
    public Room getRoomByPlayer(String playerId) {
        String roomId = sessionToRoom.get(playerId);
        return roomId != null ? rooms.get(roomId) : null;
    }
    
    public Room getRoomById(String roomId) {
        return rooms.get(roomId);
    }
    
    private String generateRoomId() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder roomId = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            roomId.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        // 确保房间ID唯一
        if (rooms.containsKey(roomId.toString())) {
            return generateRoomId();
        }
        
        return roomId.toString();
    }
    
    public int getTotalRooms() {
        return rooms.size();
    }
    
    public int getTotalPlayers() {
        return sessionToRoom.size();
    }
}