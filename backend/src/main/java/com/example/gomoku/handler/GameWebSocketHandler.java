package com.example.gomoku.handler;

import com.example.gomoku.model.Room;
import com.example.gomoku.service.RoomManager;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.Map;

public class GameWebSocketHandler extends TextWebSocketHandler {
    
    private final RoomManager roomManager = new RoomManager();
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        // 发送连接成功消息
        String message = objectMapper.writeValueAsString(Map.of(
            "type", "connected",
            "sessionId", session.getId()
        ));
        session.sendMessage(new TextMessage(message));
    }
    
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        JsonNode jsonNode = objectMapper.readTree(message.getPayload());
        String type = jsonNode.get("type").asText();
        String sessionId = session.getId();
        
        switch (type) {
            case "createRoom":
                handleCreateRoom(session, jsonNode);
                break;
            case "joinRoom":
                handleJoinRoom(session, jsonNode);
                break;
            case "leaveRoom":
                handleLeaveRoom(session);
                break;
            case "startGame":
                handleStartGame(session);
                break;
            case "move":
                handleMove(session, jsonNode);
                break;
            case "resetGame":
                handleResetGame(session);
                break;
        }
    }
    
    private void handleCreateRoom(WebSocketSession session, JsonNode jsonNode) throws Exception {
        String playerName = jsonNode.has("playerName") ? jsonNode.get("playerName").asText() : "玩家";
        Room room = roomManager.createRoom(session.getId(), session, playerName);
        
        String response = objectMapper.writeValueAsString(Map.of(
            "type", "roomCreated",
            "roomId", room.getRoomId(),
            "players", room.getPlayerList(),
            "isHost", true
        ));
        session.sendMessage(new TextMessage(response));
    }
    
    private void handleJoinRoom(WebSocketSession session, JsonNode jsonNode) throws Exception {
        String roomId = jsonNode.get("roomId").asText();
        String playerName = jsonNode.has("playerName") ? jsonNode.get("playerName").asText() : "玩家";
        
        Room room = roomManager.joinRoom(roomId, session.getId(), session, playerName);
        
        if (room == null) {
            String response = objectMapper.writeValueAsString(Map.of(
                "type", "joinRoomFailed",
                "message", "房间不存在或已满"
            ));
            session.sendMessage(new TextMessage(response));
            return;
        }
        
        // 通知加入者
        String joinResponse = objectMapper.writeValueAsString(Map.of(
            "type", "roomJoined",
            "roomId", room.getRoomId(),
            "players", room.getPlayerList(),
            "isHost", session.getId().equals(room.getHostId()),
            "canStartGame", room.canStartGame()
        ));
        session.sendMessage(new TextMessage(joinResponse));
        
        // 通知房间内其他玩家
        broadcastToRoom(room, Map.of(
            "type", "playerJoined",
            "players", room.getPlayerList(),
            "canStartGame", room.canStartGame()
        ), session.getId());
    }
    
    private void handleLeaveRoom(WebSocketSession session) throws Exception {
        Room room = roomManager.leaveRoom(session.getId());
        if (room != null) {
            broadcastToRoom(room, Map.of(
                "type", "playerLeft",
                "players", room.getPlayerList(),
                "canStartGame", room.canStartGame()
            ), null);
        }
    }
    
    private void handleStartGame(WebSocketSession session) throws Exception {
        Room room = roomManager.getRoomByPlayer(session.getId());
        if (room != null && room.canStartGame() && session.getId().equals(room.getHostId())) {
            room.startGame();
            
            // 给每个玩家发送包含其玩家编号的游戏开始消息
            room.getPlayers().forEach((playerId, playerSession) -> {
                try {
                    String message = objectMapper.writeValueAsString(Map.of(
                        "type", "gameStarted",
                        "board", room.getGameBoard().getBoard(),
                        "currentPlayer", room.getGameBoard().getCurrentPlayer(),
                        "players", room.getPlayerList(),
                        "myPlayerNumber", room.getPlayerNumbers().get(playerId)
                    ));
                    playerSession.sendMessage(new TextMessage(message));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
        }
    }
    
    private void handleMove(WebSocketSession session, JsonNode jsonNode) throws Exception {
        Room room = roomManager.getRoomByPlayer(session.getId());
        if (room == null || !room.isGameStarted()) {
            return;
        }
        
        // 检查是否轮到该玩家下棋
        if (!room.isPlayerTurn(session.getId())) {
            // 发送错误消息给尝试下棋的玩家
            String errorMessage = objectMapper.writeValueAsString(Map.of(
                "type", "moveError",
                "message", "还没轮到你下棋"
            ));
            session.sendMessage(new TextMessage(errorMessage));
            return;
        }
        
        int row = jsonNode.get("row").asInt();
        int col = jsonNode.get("col").asInt();
        
        if (room.getGameBoard().makeMove(row, col)) {
            boolean isWin = room.getGameBoard().checkWin(row, col);
            int winner = isWin ? room.getGameBoard().getCurrentPlayer() : 0;
            
            if (!isWin) {
                room.getGameBoard().switchPlayer();
            }
            
            broadcastToRoom(room, Map.of(
                "type", "gameUpdate",
                "board", room.getGameBoard().getBoard(),
                "currentPlayer", room.getGameBoard().getCurrentPlayer(),
                "lastMove", Map.of("row", row, "col", col),
                "winner", winner
            ), null);
        }
    }
    
    private void handleResetGame(WebSocketSession session) throws Exception {
        Room room = roomManager.getRoomByPlayer(session.getId());
        if (room != null && session.getId().equals(room.getHostId())) {
            room.restartGame(); // 使用新的restartGame方法
            
            broadcastToRoom(room, Map.of(
                "type", "gameReset",
                "board", room.getGameBoard().getBoard(),
                "currentPlayer", room.getGameBoard().getCurrentPlayer(),
                "gameStarted", room.isGameStarted()
            ), null);
        }
    }
    
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        handleLeaveRoom(session);
    }
    
    private void broadcastToRoom(Room room, Map<String, Object> messageData, String excludeSessionId) {
        String message;
        try {
            message = objectMapper.writeValueAsString(messageData);
        } catch (Exception e) {
            e.printStackTrace();
            return;
        }
        
        room.getPlayers().forEach((playerId, session) -> {
            if (!playerId.equals(excludeSessionId)) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }
}