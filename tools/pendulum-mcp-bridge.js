// Based on https://github.com/IAFEnvoy/Pendulum (LGPL-3.0) mcp-bridge.js, modified locally:
// retries and reconnects instead of exiting when Minecraft is not running yet or exits,
// buffering stdin while disconnected so the agent no longer needs restarting around runClient.
// Usage: node mcp-bridge.js [host] [port]
// Env:   PENDULUM_HOST (default: 127.0.0.1)
//        PENDULUM_PORT (default: 25566)
const net = require("net");

const host = process.argv[2] || process.env.PENDULUM_HOST || "127.0.0.1";
const port = parseInt(process.argv[3] || process.env.PENDULUM_PORT || "25566", 10);
const RETRY_MS = 1000;

let socket = null;
let connected = false;
let stdinEnded = false;
let retryTimer = null;
let stdoutBuffer = "";
const pending = [];

function scheduleReconnect() {
  if (stdinEnded || retryTimer) return;
  retryTimer = setTimeout(connect, RETRY_MS);
}

function connect() {
  retryTimer = null;
  if (stdinEnded) return;
  const s = net.createConnection({ host, port });
  socket = s;
  let down = false;
  const onDown = (err) => {
    if (down) return;
    down = true;
    if (socket === s) socket = null;
    const wasConnected = connected;
    connected = false;
    stdoutBuffer = "";
    s.destroy();
    if (stdinEnded) return;
    if (wasConnected) {
      console.error(`[mcp-bridge] Connection to Pendulum MCP at ${host}:${port} lost; will reconnect`);
    } else if (err) {
      console.error(`[mcp-bridge] Waiting for Pendulum MCP at ${host}:${port} (${err.message})`);
    }
    scheduleReconnect();
  };
  s.once("connect", () => {
    connected = true;
    console.error(`[mcp-bridge] Connected to Pendulum MCP at ${host}:${port}`);
    for (const chunk of pending.splice(0)) s.write(chunk);
  });
  s.on("data", (d) => {
    stdoutBuffer += d.toString();
    let idx;
    while ((idx = stdoutBuffer.indexOf("\n")) >= 0) {
      process.stdout.write(stdoutBuffer.slice(0, idx + 1));
      stdoutBuffer = stdoutBuffer.slice(idx + 1);
    }
  });
  s.on("error", onDown);
  s.on("close", () => onDown());
}

process.stdin.on("data", (chunk) => {
  if (socket && connected) socket.write(chunk);
  else pending.push(chunk);
});
process.stdin.on("end", () => {
  stdinEnded = true;
  if (retryTimer) clearTimeout(retryTimer);
  if (socket) socket.destroy();
  process.exit(0);
});
process.on("SIGTERM", () => process.exit(0));
process.on("SIGINT", () => process.exit(0));

connect();
