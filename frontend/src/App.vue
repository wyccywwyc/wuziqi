<template>
  <div class="game-container">
    <div class="connection-status" :class="{ connected: isConnected, disconnected: !isConnected }">
      {{ isConnected ? '已连接' : '未连接' }}
    </div>
    
    <h1 class="game-title">五子棋</h1>
    
    <!-- 房间选择界面 -->
    <div v-if="gameState === 'menu'" class="menu-container">
      <div class="menu-options">
        <button class="btn btn-primary" @click="showCreateRoom = true">创建房间</button>
        <button class="btn btn-secondary" @click="showJoinRoom = true">加入房间</button>
      </div>
      
      <!-- 创建房间 -->
      <div v-if="showCreateRoom" class="modal">
        <div class="modal-content">
          <h3>创建房间</h3>
          <input v-model="playerName" placeholder="输入你的昵称" class="input" />
          <div class="modal-buttons">
            <button class="btn btn-primary" @click="createRoom">创建</button>
            <button class="btn btn-secondary" @click="showCreateRoom = false">取消</button>
          </div>
        </div>
      </div>
      
      <!-- 加入房间 -->
      <div v-if="showJoinRoom" class="modal">
        <div class="modal-content">
          <h3>加入房间</h3>
          <input v-model="playerName" placeholder="输入你的昵称" class="input" />
          <input v-model="roomIdInput" placeholder="输入房间ID" class="input" />
          <div class="modal-buttons">
            <button class="btn btn-primary" @click="joinRoom">加入</button>
            <button class="btn btn-secondary" @click="showJoinRoom = false">取消</button>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 房间等待界面 -->
    <div v-if="gameState === 'waiting'" class="room-container">
      <div class="room-info">
        <h2>房间: {{ currentRoomId }}</h2>
        <div class="invite-section">
          <p>邀请好友加入:</p>
          <div class="invite-link">
            <input :value="inviteLink" readonly class="input" />
            <button class="btn btn-copy" @click="copyInviteLink">复制链接</button>
          </div>
        </div>
        
        <div class="players-list">
          <h3>玩家列表 ({{ players.length }}/2)</h3>
          <div v-for="player in players" :key="player.id" class="player-item">
            <span class="player-name">{{ player.name }}</span>
            <span v-if="player.isHost" class="host-badge">房主</span>
          </div>
        </div>
        
        <div class="room-controls">
          <button 
            v-if="isHost && canStartGame" 
            class="btn btn-primary" 
            @click="startGame"
          >
            开始游戏
          </button>
          <button class="btn btn-secondary" @click="leaveRoom">离开房间</button>
        </div>
      </div>
    </div>
    
    <!-- 游戏界面 -->
    <div v-if="gameState === 'playing'" class="game-area">
      <div class="game-info">
        <div class="room-header">
          <span>房间: {{ currentRoomId }}</span>
          <div class="players-display">
            <span v-for="player in players" :key="player.id" class="player-tag">
              {{ player.name }}
            </span>
          </div>
        </div>
        
        <div v-if="!winner">
          <div>你是: <span class="my-player">{{ myPlayerName }}</span></div>
          <div>当前轮到: <span class="current-player" :class="{ 'my-turn': isMyTurn }">{{ currentPlayerName }}</span></div>
          <div v-if="isMyTurn" class="turn-indicator">轮到你了！</div>
        </div>
        <div v-if="winner" class="winner-message">
          🎉 {{ winnerName }} 获胜！
        </div>
      </div>
      
      <div class="board">
        <div v-for="(row, rowIndex) in board" :key="rowIndex" class="board-row">
          <div
            v-for="(cell, colIndex) in row"
            :key="colIndex"
            class="cell"
            :class="getCellClass(cell)"
            @click="makeMove(rowIndex, colIndex)"
          ></div>
        </div>
      </div>
      
      <div class="game-controls">
        <button v-if="isHost" class="btn" @click="resetGame">重新开始</button>
        <button class="btn btn-secondary" @click="leaveRoom">离开房间</button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'App',
  data() {
    return {
      board: Array(15).fill().map(() => Array(15).fill(0)),
      currentPlayer: 1,
      winner: 0,
      ws: null,
      isConnected: false,
      gameState: 'menu', // menu, waiting, playing
      currentRoomId: '',
      players: [],
      isHost: false,
      canStartGame: false,
      playerName: '',
      roomIdInput: '',
      showCreateRoom: false,
      showJoinRoom: false,
      myPlayerNumber: 0 // 我的玩家编号 (1=黑子, 2=白子)
    }
  },
  computed: {
    currentPlayerName() {
      return this.currentPlayer === 1 ? '黑子' : '白子'
    },
    winnerName() {
      return this.winner === 1 ? '黑子' : '白子'
    },
    inviteLink() {
      return `${window.location.origin}?roomId=${this.currentRoomId}`
    },
    isMyTurn() {
      return this.myPlayerNumber === this.currentPlayer
    },
    myPlayerName() {
      return this.myPlayerNumber === 1 ? '黑子' : '白子'
    }
  },
  mounted() {
    this.connectWebSocket()
    this.checkUrlParams()
  },
  beforeUnmount() {
    if (this.ws) {
      this.ws.close()
    }
  },
  methods: {
    connectWebSocket() {
      this.ws = new WebSocket('ws://localhost:8080/game')
      
      this.ws.onopen = () => {
        this.isConnected = true
        console.log('WebSocket连接已建立')
      }
      
      this.ws.onmessage = (event) => {
        const data = JSON.parse(event.data)
        this.handleWebSocketMessage(data)
      }
      
      this.ws.onclose = () => {
        this.isConnected = false
        console.log('WebSocket连接已关闭')
        // 尝试重连
        setTimeout(() => {
          this.connectWebSocket()
        }, 3000)
      }
      
      this.ws.onerror = (error) => {
        console.error('WebSocket错误:', error)
        this.isConnected = false
      }
    },
    
    handleWebSocketMessage(data) {
      switch (data.type) {
        case 'connected':
          console.log('WebSocket连接成功')
          break
          
        case 'roomCreated':
          this.currentRoomId = data.roomId
          this.players = data.players
          this.isHost = data.isHost
          this.gameState = 'waiting'
          this.showCreateRoom = false
          break
          
        case 'roomJoined':
          this.currentRoomId = data.roomId
          this.players = data.players
          this.isHost = data.isHost
          this.canStartGame = data.canStartGame
          this.gameState = 'waiting'
          this.showJoinRoom = false
          break
          
        case 'joinRoomFailed':
          alert(data.message)
          break
          
        case 'playerJoined':
        case 'playerLeft':
          this.players = data.players
          this.canStartGame = data.canStartGame
          break
          
        case 'gameStarted':
          this.board = data.board
          this.currentPlayer = data.currentPlayer
          this.players = data.players
          this.winner = 0
          this.gameState = 'playing'
          this.myPlayerNumber = data.myPlayerNumber
          break
          
        case 'gameUpdate':
          this.board = data.board
          this.currentPlayer = data.currentPlayer
          this.winner = data.winner
          break
          
        case 'gameReset':
          this.board = data.board
          this.currentPlayer = data.currentPlayer
          this.winner = 0
          // 确保游戏状态正确
          if (data.gameStarted) {
            this.gameState = 'playing'
          }
          break
          
        case 'moveError':
          alert(data.message)
          break
      }
    },
    
    checkUrlParams() {
      const urlParams = new URLSearchParams(window.location.search)
      const roomId = urlParams.get('roomId')
      if (roomId) {
        this.roomIdInput = roomId
        this.showJoinRoom = true
      }
    },
    
    createRoom() {
      if (!this.playerName.trim()) {
        alert('请输入昵称')
        return
      }
      
      const message = {
        type: 'createRoom',
        playerName: this.playerName
      }
      
      this.ws.send(JSON.stringify(message))
    },
    
    joinRoom() {
      if (!this.playerName.trim() || !this.roomIdInput.trim()) {
        alert('请输入昵称和房间ID')
        return
      }
      
      const message = {
        type: 'joinRoom',
        roomId: this.roomIdInput.toUpperCase(),
        playerName: this.playerName
      }
      
      this.ws.send(JSON.stringify(message))
    },
    
    leaveRoom() {
      const message = {
        type: 'leaveRoom'
      }
      
      this.ws.send(JSON.stringify(message))
      this.resetToMenu()
    },
    
    startGame() {
      const message = {
        type: 'startGame'
      }
      
      this.ws.send(JSON.stringify(message))
    },
    
    makeMove(row, col) {
      if (this.winner || this.board[row][col] !== 0 || !this.isConnected || this.gameState !== 'playing') {
        return
      }
      
      // 检查是否轮到我下棋
      if (!this.isMyTurn) {
        alert('还没轮到你下棋')
        return
      }
      
      const message = {
        type: 'move',
        row: row,
        col: col
      }
      
      this.ws.send(JSON.stringify(message))
    },
    
    resetGame() {
      if (!this.isConnected || !this.isHost) return
      
      const message = {
        type: 'resetGame'
      }
      
      this.ws.send(JSON.stringify(message))
    },
    
    copyInviteLink() {
      navigator.clipboard.writeText(this.inviteLink).then(() => {
        alert('邀请链接已复制到剪贴板')
      }).catch(() => {
        alert('复制失败，请手动复制链接')
      })
    },
    
    resetToMenu() {
      this.gameState = 'menu'
      this.currentRoomId = ''
      this.players = []
      this.isHost = false
      this.canStartGame = false
      this.winner = 0
      this.board = Array(15).fill().map(() => Array(15).fill(0))
      this.showCreateRoom = false
      this.showJoinRoom = false
      this.myPlayerNumber = 0
      
      // 清除URL参数
      window.history.replaceState({}, document.title, window.location.pathname)
    },
    
    getCellClass(cellValue) {
      if (cellValue === 1) return 'black'
      if (cellValue === 2) return 'white'
      return ''
    }
  }
}
</script>