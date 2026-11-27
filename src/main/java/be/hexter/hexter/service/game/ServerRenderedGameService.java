package be.hexter.hexter.service.game;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.DisposableBean;
import org.springframework.stereotype.Service;

import com.corundumstudio.socketio.SocketIOClient;

import be.hexter.hexter.model.game.MouseInput;

@Service
public class ServerRenderedGameService implements DisposableBean {

    private static final int SPIN_COST = 10;
    private static final int ANIMATION_FRAMES = 14;
    private static final long FRAME_DELAY_MILLIS = 90;
    private static final String[] SYMBOLS = { "SUN", "MOON", "STAR", "GEM", "COMET" };
    private static final int[] TRIPLE_PAYOUTS = { 100, 80, 60, 50, 40 };

    private final ConcurrentMap<UUID, GameSession> sessions = new ConcurrentHashMap<>();
    private final ScheduledExecutorService frameScheduler;
    private final GameCanvasRenderer renderer;

    public ServerRenderedGameService(GameCanvasRenderer renderer) {
        this.renderer = renderer;
        ThreadFactory threadFactory = task -> {
            Thread thread = new Thread(task, "server-game-frame");
            thread.setDaemon(true);
            return thread;
        };
        this.frameScheduler = Executors.newScheduledThreadPool(2, threadFactory);
    }

    public void onConnect(SocketIOClient client) {
        GameSession session = new GameSession();
        sessions.put(client.getSessionId(), session);
        sendFrame(client, session);
    }

    public void onDisconnect(SocketIOClient client) {
        GameSession session = sessions.remove(client.getSessionId());
        if (session != null) {
            synchronized (session) {
                if (session.pendingFrame != null) {
                    session.pendingFrame.cancel(false);
                }
            }
        }
    }

    public void onMouseInput(SocketIOClient client, MouseInput input) {
        GameSession session = sessions.get(client.getSessionId());
        if (session == null) {
            client.sendEvent("game:error", "Game session is not ready.");
            return;
        }
        if (!isValid(input)) {
            client.sendEvent("game:error", "Invalid mouse event.");
            return;
        }

        boolean renderFrame;
        boolean startSpin = false;
        synchronized (session) {
            boolean hovered = "leave".equals(input.getType())
                    ? false
                    : GameCanvasRenderer.isSpinButtonHit(input.getX(), input.getY());
            renderFrame = session.spinHovered != hovered;
            session.spinHovered = hovered;

            if ("down".equals(input.getType()) && hovered && !session.spinning) {
                startSpin = true;
            }
        }

        if (startSpin) {
            startSpin(client, session);
        } else if (renderFrame) {
            sendFrame(client, session);
        }
    }

    private boolean isValid(MouseInput input) {
        if (input == null || input.getType() == null) {
            return false;
        }
        if (!"move".equals(input.getType()) && !"down".equals(input.getType())
                && !"up".equals(input.getType()) && !"leave".equals(input.getType())) {
            return false;
        }
        if ("leave".equals(input.getType())) {
            return true;
        }
        return Double.isFinite(input.getX()) && Double.isFinite(input.getY())
                && input.getX() >= 0 && input.getX() <= 1
                && input.getY() >= 0 && input.getY() <= 1;
    }

    private void startSpin(SocketIOClient client, GameSession session) {
        boolean insufficientCredits;
        synchronized (session) {
            if (session.spinning) {
                return;
            }
            insufficientCredits = session.credits < SPIN_COST;
            if (insufficientCredits) {
                session.status = "NOT ENOUGH CREDITS";
            } else {
                session.credits -= SPIN_COST;
                session.spinning = true;
                session.status = "THE REELS ARE TURNING";
                session.finalSymbols = randomSymbols();
                session.pendingPayout = payoutFor(session.finalSymbols);
            }
        }
        if (insufficientCredits) {
            sendFrame(client, session);
            return;
        }

        sendFrame(client, session);
        scheduleAnimationFrame(client, session, 0);
    }

    private void scheduleAnimationFrame(SocketIOClient client, GameSession session, int frameNumber) {
        ScheduledFuture<?> scheduled = frameScheduler.schedule(() -> {
            if (sessions.get(client.getSessionId()) != session) {
                return;
            }

            boolean continueAnimation;
            synchronized (session) {
                if (!session.spinning) {
                    return;
                }
                if (frameNumber >= ANIMATION_FRAMES) {
                    session.symbols = session.finalSymbols;
                    session.credits += session.pendingPayout;
                    session.status = resultMessage(session.pendingPayout);
                    session.spinning = false;
                    session.pendingFrame = null;
                    continueAnimation = false;
                } else {
                    session.symbols = randomSymbols();
                    session.status = "THE REELS ARE TURNING";
                    continueAnimation = true;
                }
            }

            sendFrame(client, session);
            if (continueAnimation) {
                scheduleAnimationFrame(client, session, frameNumber + 1);
            }
        }, FRAME_DELAY_MILLIS, TimeUnit.MILLISECONDS);

        synchronized (session) {
            if (sessions.get(client.getSessionId()) == session && session.spinning) {
                session.pendingFrame = scheduled;
            } else {
                scheduled.cancel(false);
            }
        }
    }

    private int payoutFor(String[] symbols) {
        if (symbols[0].equals(symbols[1]) && symbols[1].equals(symbols[2])) {
            for (int index = 0; index < SYMBOLS.length; index++) {
                if (SYMBOLS[index].equals(symbols[0])) {
                    return TRIPLE_PAYOUTS[index];
                }
            }
        }
        return symbols[0].equals(symbols[1]) || symbols[1].equals(symbols[2])
                || symbols[0].equals(symbols[2]) ? SPIN_COST * 2 : 0;
    }

    private String resultMessage(int payout) {
        if (payout >= 40) {
            return "THREE MATCH  ·  +" + payout + " CREDITS";
        }
        if (payout > 0) {
            return "PAIR MATCH  ·  +" + payout + " CREDITS";
        }
        return "NO MATCH  ·  TRY AGAIN";
    }

    private String[] randomSymbols() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        return new String[] {
                SYMBOLS[random.nextInt(SYMBOLS.length)],
                SYMBOLS[random.nextInt(SYMBOLS.length)],
                SYMBOLS[random.nextInt(SYMBOLS.length)]
        };
    }

    private void sendFrame(SocketIOClient client, GameSession session) {
        GameFrame frame;
        synchronized (session) {
            frame = new GameFrame(session.credits, session.symbols.clone(), session.status,
                    session.spinning, session.spinHovered);
        }
        client.sendEvent("frame", renderer.render(frame));
    }

    @Override
    public void destroy() {
        sessions.values().forEach(session -> {
            synchronized (session) {
                if (session.pendingFrame != null) {
                    session.pendingFrame.cancel(false);
                }
            }
        });
        frameScheduler.shutdownNow();
    }

    private static class GameSession {
        private int credits = 1000;
        private String[] symbols = { "SUN", "GEM", "MOON" };
        private String[] finalSymbols;
        private String status = "MOVE TO THE BUTTON, THEN CLICK TO SPIN";
        private boolean spinning;
        private boolean spinHovered;
        private int pendingPayout;
        private ScheduledFuture<?> pendingFrame;
    }
}
