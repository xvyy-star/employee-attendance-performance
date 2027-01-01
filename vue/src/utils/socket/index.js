import { useStore } from "@/store";

const resolveSocketUrl = () => {
    const url = import.meta.env.VITE_STOCKET_BASE_URL != undefined
        ? import.meta.env.VITE_STOCKET_BASE_URL
        : "127.0.0.1:10086";
    return `ws://${url}`;
};

const isActiveState = (ws) =>
    ws && (ws.readyState === WebSocket.OPEN || ws.readyState === WebSocket.CONNECTING);

const socket = {
    ws: null,
    ws_url: null,
    onlineUserId: null,

    init(forceReconnect = false) {
        if (!forceReconnect && isActiveState(socket.ws)) {
            return;
        }
        if (forceReconnect && socket.ws) {
            socket.close();
        }
        socket.ws_url = resolveSocketUrl();
        if (!window.WebSocket) {
            window.WebSocket = window.MozWebSocket;
        }
        socket.ws = new WebSocket(socket.ws_url);
        socket.ws.onmessage = (message) => {
            socket.receive(message);
        };
        socket.ws.onclose = () => {
            console.log("ws连接断开");
            socket.ws = null;
        };
        socket.ws.onopen = () => {
            console.log("ws连接成功");
            socket.sendOnlinePresence();
        };
        socket.ws.onerror = () => {
            console.log("ws连接错误");
        };
    },

    sendOnlinePresence() {
        if (socket.onlineUserId == null || socket.ws?.readyState !== WebSocket.OPEN) {
            return;
        }
        socket.ws.send(JSON.stringify({
            id: socket.onlineUserId,
            ws_type: 1,
        }));
    },

    send(data, callback = null) {
        if (!socket.ws) {
            socket.init();
        }
        if (socket.ws.readyState === WebSocket.OPEN) {
            socket.ws.send(JSON.stringify(data));
            if (callback) {
                callback();
            }
        } else if (socket.ws.readyState === WebSocket.CONNECTING) {
            setTimeout(() => {
                socket.send(data, callback);
            }, 1000);
        } else {
            socket.init(true);
            setTimeout(() => {
                socket.send(data, callback);
            }, 1000);
        }
    },

    receive(message) {
        const useState = useStore();
        useState.DisService(message);
    },

    close(resetOnlineUser = false) {
        if (resetOnlineUser) {
            socket.onlineUserId = null;
        }
        if (socket.ws) {
            socket.ws.close();
            socket.ws = null;
        }
    },

    reconnect() {
        socket.init(true);
    },

    online(id) {
        if (!id) {
            return;
        }
        const sameUser = socket.onlineUserId === id;
        socket.onlineUserId = id;
        if (sameUser && isActiveState(socket.ws)) {
            return;
        }
        socket.init(!sameUser);
    },
};

export { socket };
