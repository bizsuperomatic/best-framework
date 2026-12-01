const { createProxyMiddleware } = require("http-proxy-middleware");

module.exports = function setupProxy(app) {
  const port = process.env.REACT_APP_GAME_SOCKET_PORT || "9092";
  app.use(
    "/socket.io",
    createProxyMiddleware({
      target: `http://localhost:${port}`,
      changeOrigin: true,
      ws: true,
    })
  );
};
