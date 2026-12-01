import React, { useCallback, useEffect, useRef, useState } from "react";
import { io } from "socket.io-client";
import "./GameCanvas.scss";

const CANVAS_WIDTH = 960;
const CANVAS_HEIGHT = 540;

export function getGameSocketUrl(location = window.location) {
  if (process.env.REACT_APP_GAME_SOCKET_URL) {
    return process.env.REACT_APP_GAME_SOCKET_URL;
  }
  if (process.env.NODE_ENV === "development") {
    return `${location.origin}/game`;
  }
  const protocol = location.protocol === "https:" ? "https:" : "http:";
  const port = process.env.REACT_APP_GAME_SOCKET_PORT || "9092";
  const codespacesHostname = location.hostname.replace(
    /-\d+\.app\.github\.dev$/,
    `-${port}.app.github.dev`
  );
  if (codespacesHostname !== location.hostname) {
    return `${protocol}//${codespacesHostname}/game`;
  }
  return `${protocol}//${location.hostname}:${port}/game`;
}

function GameCanvas({ fingerprint, authenticationToken }) {
  const canvasRef = useRef(null);
  const socketRef = useRef(null);
  const [connectionStatus, setConnectionStatus] = useState("Connecting to game server…");
  const visitorId = fingerprint?.visitorId;

  useEffect(() => {
    if (!visitorId || !authenticationToken) {
      setConnectionStatus("Waiting for your authenticated session…");
      return undefined;
    }

    let active = true;
    const socketUrl = getGameSocketUrl();
    const socketOrigin = new URL(socketUrl, window.location.origin);
    const socket = io(socketUrl, {
      withCredentials: socketOrigin.hostname.endsWith(".app.github.dev"),
      auth: {
        fingerprint: visitorId,
        authenticationToken,
      },
    });
    socketRef.current = socket;

    const handleFrame = async (frame) => {
      try {
        const image = frame instanceof Blob
          ? frame
          : new Blob([frame], { type: "image/png" });
        const bitmap = await createImageBitmap(image);
        const canvas = canvasRef.current;
        if (active && canvas) {
          canvas.getContext("2d").drawImage(bitmap, 0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);
        }
        bitmap.close();
      } catch (error) {
        if (active) {
          setConnectionStatus(`Unable to display server frame: ${error.message}`);
        }
      }
    };

    const handleConnect = () => setConnectionStatus("Connected to game server");
    const handleDisconnect = () => setConnectionStatus("Disconnected from game server");
    const handleConnectError = (error) => setConnectionStatus(`Game server error: ${error.message}`);
    const handleGameError = (message) => setConnectionStatus(String(message));

    socket.on("frame", handleFrame);
    socket.on("connect", handleConnect);
    socket.on("disconnect", handleDisconnect);
    socket.on("connect_error", handleConnectError);
    socket.on("game:error", handleGameError);

    return () => {
      active = false;
      socket.off("frame", handleFrame);
      socket.off("connect", handleConnect);
      socket.off("disconnect", handleDisconnect);
      socket.off("connect_error", handleConnectError);
      socket.off("game:error", handleGameError);
      socket.disconnect();
      if (socketRef.current === socket) {
        socketRef.current = null;
      }
    };
  }, [visitorId, authenticationToken]);

  const sendMouseEvent = useCallback((type, event) => {
    const canvas = canvasRef.current;
    const socket = socketRef.current;
    if (!canvas || !socket) {
      return;
    }
    if (type === "leave") {
      socket.emit("mouse", { type, x: 0, y: 0 });
      return;
    }

    const bounds = canvas.getBoundingClientRect();
    if (bounds.width === 0 || bounds.height === 0) {
      return;
    }
    socket.emit("mouse", {
      type,
      x: (event.clientX - bounds.left) / bounds.width,
      y: (event.clientY - bounds.top) / bounds.height,
    });
  }, []);

  return (
    <section className="game-canvas-wrapper">
      <canvas
        ref={canvasRef}
        className="game-canvas"
        width={CANVAS_WIDTH}
        height={CANVAS_HEIGHT}
        aria-label="Server-rendered game. Mouse actions are processed by the backend."
        onPointerMove={(event) => sendMouseEvent("move", event)}
        onPointerDown={(event) => {
          event.currentTarget.setPointerCapture?.(event.pointerId);
          sendMouseEvent("down", event);
        }}
        onPointerUp={(event) => sendMouseEvent("up", event)}
        onPointerLeave={() => sendMouseEvent("leave")}
      />
      <output className="game-connection-status" aria-live="polite">
        {connectionStatus}
      </output>
    </section>
  );
}

export default GameCanvas;
