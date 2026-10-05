// wss(本番/HTTPS) / ws(ローカル) を自動判定
const wsProtocol = location.protocol === "https:" ? "wss:" : "ws:";
const ws = new WebSocket(`${wsProtocol}//${location.host}/chat`);
let wsReady = false;
let currentRoom = null;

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
const logoutBtn = document.getElementById("logoutBtn");

ws.onopen = () => {
  wsReady = true;
  console.log("WebSocket接続成功");
};

ws.onerror = (err) => {
  console.error("WebSocketエラー:", err);
};

ws.onclose = (event) => {
  if (event.code === 1008 || event.code === 1006) {
    alert("ログインが必要です。ログイン画面に移動します。");
    window.location.href = "/login";
  }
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

createRoomBtn.onclick = async () => {
  const room = roomInput.value.trim();
  if (!room) return;

  const res = await fetch("/rooms", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ name: room })
  });
  const data = await res.json();

  if (!data.success) {
    alert(data.message || "ルーム作成に失敗しました");
    return;
  }

  roomInput.value = "";
  await loadHistory();
  enterRoom(room);
};

async function loadHistory(keyword = "") {
  const res = await fetch("/rooms");
  const rooms = await res.json();

  historyList.innerHTML = "";

  const filtered = keyword
    ? rooms.filter(r => r.toLowerCase().includes(keyword.toLowerCase()))
    : rooms;

  filtered.forEach(room => {
    const li = document.createElement("li");
    li.textContent = room;
    li.onclick = () => enterRoom(room);
    historyList.appendChild(li);
  });
}

if (searchInput) {
  searchInput.addEventListener("input", () => {
    loadHistory(searchInput.value);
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
    text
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

logoutBtn.onclick = () => {
  window.location.href = "/logout";
};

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