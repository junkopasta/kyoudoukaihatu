const ws = new WebSocket("ws://localhost:8080/chat");
let wsReady = false;
let currentRoom = null;

// ===== ユーザー名管理 =====
let username = localStorage.getItem("username");
if (!username) {
  username = prompt("名前を入力してください");
  localStorage.setItem("username", username);
}

// ===== DOM =====
const messages = document.getElementById("messages");
const input = document.getElementById("messageInput");
const sendBtn = document.getElementById("sendBtn");
const roomInput = document.getElementById("roomInput");
const createRoomBtn = document.getElementById("createRoomBtn");
const historyList = document.getElementById("roomHistory");
const currentRoomEl = document.getElementById("currentRoom");
const searchInput = document.getElementById("roomSearchInput");
const settingBtn = document.querySelector(".setting-btn");
const settingPanel = document.getElementById("settingPanel");
const bgColorPicker = document.getElementById("bgColorPicker");
const closeSetting = document.getElementById("closeSetting");

// ===== WebSocket =====
ws.onopen = () => {
  wsReady = true;
  console.log("WebSocket接続成功");
};

ws.onerror = (err) => {
  console.error("WebSocketエラー:", err);
};

function joinRoom(room) {
  if (!wsReady) return;
  ws.send(JSON.stringify({ type: "join", room }));
}

function enterRoom(room) {
  currentRoom = room;
  currentRoomEl.textContent = `ルーム：${room}`;
  messages.innerHTML = "";
  joinRoom(room);
}

createRoomBtn.onclick = () => {
  const room = roomInput.value.trim();
  if (!room) return;

  const rooms = JSON.parse(localStorage.getItem("rooms") || "[]");
  if (!rooms.includes(room)) {
    rooms.push(room);
    localStorage.setItem("rooms", JSON.stringify(rooms));
  }

  roomInput.value = "";
  loadHistory();
  enterRoom(room);
};

function loadHistory(filteredRooms = null) {
  historyList.innerHTML = "";
  const rooms = JSON.parse(localStorage.getItem("rooms") || "[]");
  const displayRooms = filteredRooms || rooms;

  displayRooms.forEach(room => {
    const li = document.createElement("li");
    li.textContent = room;
    li.onclick = () => enterRoom(room);
    historyList.appendChild(li);
  });
}

if (searchInput) {
  searchInput.addEventListener("input", () => {
    const keyword = searchInput.value.toLowerCase();
    const rooms = JSON.parse(localStorage.getItem("rooms") || "[]");

    if (!keyword) {
      loadHistory();
      return;
    }

    const filtered = rooms.filter(room =>
      room.toLowerCase().includes(keyword)
    );

    loadHistory(filtered);
  });
}

sendBtn.onclick = () => {
  if (!currentRoom) {
    alert("ルームを選択してください");
    return;
  }

  const text = input.value.trim();
  if (!text) return;

  ws.send(JSON.stringify({
    type: "message",
    room: currentRoom,
    text,
    username
  }));

  input.value = "";
};

ws.onmessage = (e) => {
  const data = JSON.parse(e.data);
  if (data.room !== currentRoom) return;

  const li = document.createElement("li");

  const meta = document.createElement("div");
  meta.style.fontSize = "12px";
  meta.style.color = "gray";
  meta.textContent = `No.${data.number} ｜ ${data.username} ｜ ${data.date}`;

  const messageText = document.createElement("div");
  messageText.textContent = data.text;

  li.appendChild(meta);
  li.appendChild(messageText);
  messages.appendChild(li);
};

// ===== 背景色設定 =====
settingBtn.onclick = () => {
  settingPanel.classList.toggle("show");
};

closeSetting.onclick = () => {
  settingPanel.classList.remove("show");
};

bgColorPicker.addEventListener("input", () => {
  document.body.style.backgroundColor = bgColorPicker.value;
  localStorage.setItem("bgColor", bgColorPicker.value);
});

const savedColor = localStorage.getItem("bgColor");
if (savedColor) {
  document.body.style.backgroundColor = savedColor;
  bgColorPicker.value = savedColor;
}

loadHistory();