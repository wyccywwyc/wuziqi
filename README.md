# 五子棋游戏 🎮

一个基于Vue3 + SpringBoot的在线五子棋游戏，支持实时对战和房间系统。

## 🚀 功能特性

- ✅ **房间系统** - 创建房间并邀请好友对战
- ✅ **实时对战** - 基于WebSocket的实时通信
- ✅ **轮流下棋** - 严格的回合制游戏机制
- ✅ **胜负判断** - 自动检测五子连珠获胜
- ✅ **邀请链接** - 一键分享房间邀请链接
- ✅ **美观界面** - 现代化的游戏UI设计
- ✅ **游戏重置** - 房主可重新开始游戏

## 🎯 游戏玩法

1. **创建房间** - 输入昵称创建游戏房间
2. **邀请好友** - 分享房间ID或邀请链接
3. **开始游戏** - 房间满员后房主开始游戏
4. **轮流下棋** - 黑子先手，白子后手
5. **获胜条件** - 率先连成五子的玩家获胜

## 📁 项目结构

```
gomoku-game/
├── backend/                    # SpringBoot后端
│   ├── src/main/java/
│   │   └── com/example/gomoku/
│   │       ├── GomokuApplication.java
│   │       ├── config/
│   │       │   └── WebSocketConfig.java
│   │       ├── handler/
│   │       │   └── GameWebSocketHandler.java
│   │       ├── model/
│   │       │   ├── GameBoard.java
│   │       │   └── Room.java
│   │       └── service/
│   │           └── RoomManager.java
│   ├── src/main/resources/
│   │   └── application.yml
│   └── pom.xml
├── frontend/                   # Vue3前端
│   ├── src/
│   │   ├── App.vue
│   │   ├── main.js
│   │   └── style.css
│   ├── index.html
│   ├── package.json
│   └── vite.config.js
├── .gitignore
└── README.md
```

## 🛠️ 技术栈

### 后端
- **Java 17** - 编程语言
- **SpringBoot 3.2.0** - Web框架
- **WebSocket** - 实时通信
- **Maven** - 项目管理

### 前端
- **Vue 3** - 前端框架
- **Vite** - 构建工具
- **WebSocket** - 实时通信
- **CSS3** - 样式设计

## 🚀 快速开始

### 环境要求
- Java 17+
- Node.js 16+
- Maven 3.6+

### 1. 克隆项目
```bash
git clone https://github.com/your-username/gomoku-game.git
cd gomoku-game
```

### 2. 启动后端
```bash
cd backend
mvn spring-boot:run
```
后端服务将在 `http://localhost:8080` 启动

### 3. 启动前端
```bash
cd frontend
npm install
npm run dev
```
前端应用将在 `http://localhost:3000` 启动

### 4. 开始游戏
1. 打开浏览器访问 `http://localhost:3000`
2. 创建房间或加入房间
3. 等待好友加入后开始游戏

## 🎮 游戏截图

### 主菜单
- 创建房间
- 加入房间

### 房间等待
- 显示房间ID
- 邀请链接分享
- 玩家列表

### 游戏界面
- 15x15棋盘
- 实时对战
- 轮流提示

## 🔧 开发说明

### WebSocket消息类型
- `createRoom` - 创建房间
- `joinRoom` - 加入房间
- `startGame` - 开始游戏
- `move` - 下棋
- `resetGame` - 重置游戏

### 游戏状态
- `menu` - 主菜单
- `waiting` - 房间等待
- `playing` - 游戏中

## 📝 更新日志

### v1.0.0
- ✅ 基础五子棋游戏功能
- ✅ 房间系统
- ✅ 实时对战
- ✅ 轮流下棋机制
- ✅ 邀请好友功能

## 🤝 贡献

欢迎提交Issue和Pull Request来改进这个项目！

## 📄 许可证

MIT License