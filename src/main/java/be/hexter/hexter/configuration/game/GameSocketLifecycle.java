package be.hexter.hexter.configuration.game;

import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import com.corundumstudio.socketio.AuthTokenResult;
import com.corundumstudio.socketio.AuthorizationResult;
import com.corundumstudio.socketio.Configuration;
import com.corundumstudio.socketio.HandshakeData;
import com.corundumstudio.socketio.SocketIONamespace;
import com.corundumstudio.socketio.SocketIOServer;

import be.hexter.hexter.model.AuthenticationToken;
import be.hexter.hexter.model.game.MouseInput;
import be.hexter.hexter.service.AuthenticationTokenService;
import be.hexter.hexter.service.game.ServerRenderedGameService;

@Component
@Profile("!test")
public class GameSocketLifecycle implements SmartLifecycle {

    private final SocketIOServer server;
    private volatile boolean running;

    public GameSocketLifecycle(
            @Value("${game.socket.port:9092}") int port,
            @Value("${game.socket.allowed-origin:}") String allowedOrigin,
            AuthenticationTokenService authenticationTokenService,
            ServerRenderedGameService gameService) {
        Configuration configuration = new Configuration();
        configuration.setPort(port);
        configuration.setMaxFramePayloadLength(1024 * 1024);
        configuration.setMaxHttpContentLength(1024 * 1024);
        configuration.setEnableCors(true);
        configuration.setAllowHeaders("Authorization,Content-Type");
        if (allowedOrigin != null && !allowedOrigin.isBlank()) {
            String[] origins = allowedOrigin.split(",");
            if (origins.length == 1) {
                configuration.setOrigin(stripTrailingSlash(origins[0].trim()));
            }
        }
        configuration.setAuthorizationListener(handshake ->
                isOriginAllowed(handshake, allowedOrigin)
                        ? AuthorizationResult.SUCCESSFUL_AUTHORIZATION
                        : AuthorizationResult.FAILED_AUTHORIZATION);

        server = new SocketIOServer(configuration);
        SocketIONamespace gameNamespace = server.addNamespace("/game");
        gameNamespace.addAuthTokenListener((authData, client) ->
                authorize(authData, authenticationTokenService));
        gameNamespace.addConnectListener(gameService::onConnect);
        gameNamespace.addDisconnectListener(gameService::onDisconnect);
        gameNamespace.addEventListener("mouse", MouseInput.class,
                (client, input, acknowledgement) -> gameService.onMouseInput(client, input));
    }

    private AuthTokenResult authorize(Object authData, AuthenticationTokenService authenticationTokenService) {
        if (!(authData instanceof Map<?, ?> authFields)) {
            return new AuthTokenResult(false, "Authentication is required.");
        }

        Object fingerprint = authFields.get("fingerprint");
        Object token = authFields.get("authenticationToken");
        if (!(fingerprint instanceof String fingerprintValue)
                || !(token instanceof String tokenValue)
                || fingerprintValue.isBlank()) {
            return new AuthTokenResult(false, "Authentication is required.");
        }

        UUID authenticationToken;
        try {
            authenticationToken = UUID.fromString(tokenValue);
        } catch (IllegalArgumentException exception) {
            return new AuthTokenResult(false, "Invalid authentication token.");
        }

        AuthenticationToken providedToken = AuthenticationToken.builder()
                .fingerprint(fingerprintValue)
                .authenticationToken(authenticationToken)
                .build();
        return authenticationTokenService.validateAuthenticationToken(providedToken)
                ? AuthTokenResult.AuthTokenResultSuccess
                : new AuthTokenResult(false, "Invalid authentication token.");
    }

    private static boolean isOriginAllowed(HandshakeData handshake, String allowedOrigin) {
        if (allowedOrigin == null || allowedOrigin.isBlank()) {
            return true;
        }

        String origin = handshake.getHttpHeaders().get("origin");
        if (origin == null || origin.isBlank() || "null".equalsIgnoreCase(origin)) {
            return true;
        }

        String normalizedOrigin = stripTrailingSlash(origin);
        for (String configuredOrigin : allowedOrigin.split(",")) {
            String pattern = stripTrailingSlash(configuredOrigin.trim());
            if ("*".equals(pattern) || normalizedOrigin.equalsIgnoreCase(pattern)) {
                return true;
            }
            if (pattern.contains("*") && globMatches(pattern, normalizedOrigin)) {
                return true;
            }
        }
        return false;
    }

    private static String stripTrailingSlash(String value) {
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    private static boolean globMatches(String pattern, String value) {
        String[] segments = pattern.split("\\*", -1);
        StringBuilder expression = new StringBuilder("^");
        for (int index = 0; index < segments.length; index++) {
            expression.append(Pattern.quote(segments[index]));
            if (index < segments.length - 1) {
                expression.append(".*");
            }
        }
        expression.append("$");
        return value.matches(expression.toString());
    }

    @Override
    public void start() {
        server.start();
        running = true;
    }

    @Override
    public void stop() {
        server.stop();
        running = false;
    }

    @Override
    public void stop(Runnable callback) {
        stop();
        callback.run();
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }
}
