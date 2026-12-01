import { render } from "@testing-library/react";
import { io } from "socket.io-client";
import GameCanvas, { getGameSocketUrl } from "./GameCanvas";

jest.mock("socket.io-client", () => ({
  io: jest.fn(),
}));

const originalSocketUrl = process.env.REACT_APP_GAME_SOCKET_URL;

afterEach(() => {
  jest.clearAllMocks();
  if (originalSocketUrl === undefined) {
    delete process.env.REACT_APP_GAME_SOCKET_URL;
  } else {
    process.env.REACT_APP_GAME_SOCKET_URL = originalSocketUrl;
  }
});

test("uses the forwarded game port for a Codespaces-hosted frontend", () => {
  expect(getGameSocketUrl({
    protocol: "https:",
    hostname: "didactic-broccoli-qv9pgg6q9jxx2pp9-8080.app.github.dev",
    origin: "https://didactic-broccoli-qv9pgg6q9jxx2pp9-8080.app.github.dev",
  })).toBe("https://didactic-broccoli-qv9pgg6q9jxx2pp9-9092.app.github.dev/game");
});

test("sends Codespaces credentials with the forwarded socket connection", () => {
  const socketUrl = "https://didactic-broccoli-qv9pgg6q9jxx2pp9-9092.app.github.dev/game";
  process.env.REACT_APP_GAME_SOCKET_URL = socketUrl;
  io.mockReturnValue({
    on: jest.fn(),
    off: jest.fn(),
    disconnect: jest.fn(),
    emit: jest.fn(),
  });

  render(
    <GameCanvas
      fingerprint={{ visitorId: "visitor" }}
      authenticationToken="token"
    />
  );

  expect(io).toHaveBeenCalledWith(
    socketUrl,
    expect.objectContaining({
      withCredentials: true,
      auth: { fingerprint: "visitor", authenticationToken: "token" },
    })
  );
});
