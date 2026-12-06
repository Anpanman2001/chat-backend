package com.chat.message.infrastructure.socketio;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.async.DeferredResult;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.LinkedBlockingQueue;

@Component
@RequiredArgsConstructor
public class SocketIoSessionRegistry {

    public static final String RECORD_SEPARATOR = "\u001e";
    private static final long POLL_TIMEOUT_MS = 20_000L;

    private final ObjectMapper objectMapper;
    private final ConcurrentMap<String, Session> sessions = new ConcurrentHashMap<>();

    public Session create() {
        Session session = new Session(UUID.randomUUID().toString());
        sessions.put(session.engineSid, session);
        return session;
    }

    public Session get(String sid) {
        return sid == null ? null : sessions.get(sid);
    }

    public void close(String sid) {
        Session session = sessions.remove(sid);
        if (session != null) {
            DeferredResult<String> pending = session.pendingPoll;
            if (pending != null && !pending.isSetOrExpired()) {
                session.pendingPoll = null;
                pending.setResult("1");
            }
        }
    }

    public DeferredResult<String> poll(Session session) {
        DeferredResult<String> result = new DeferredResult<>(POLL_TIMEOUT_MS, "2");
        String batch = drain(session);
        if (!batch.isEmpty()) {
            result.setResult(batch);
            return result;
        }
        session.pendingPoll = result;
        result.onCompletion(() -> {
            if (session.pendingPoll == result) {
                session.pendingPoll = null;
            }
        });
        return result;
    }

    public void enqueue(Session session, String packet) {
        DeferredResult<String> pending = session.pendingPoll;
        if (pending != null && !pending.isSetOrExpired()) {
            if (session.pendingPoll == pending) {
                session.pendingPoll = null;
                pending.setResult(packet);
            }
        } else {
            session.outbound.offer(packet);
        }
    }

    public void broadcast(String event, Object payload) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException ex) {
            return;
        }
        String packet = "42[\"" + event + "\"," + json + "]";
        sessions.values().forEach(session -> enqueue(session, packet));
    }

    private String drain(Session session) {
        List<String> packets = new ArrayList<>();
        session.outbound.drainTo(packets);
        return String.join(RECORD_SEPARATOR, packets);
    }

    public static final class Session {
        private final String engineSid;
        private final String socketioSid = UUID.randomUUID().toString();
        private final BlockingQueue<String> outbound = new LinkedBlockingQueue<>();
        private volatile DeferredResult<String> pendingPoll;

        private Session(String engineSid) {
            this.engineSid = engineSid;
        }

        public String getEngineSid() {
            return engineSid;
        }

        public String getSocketioSid() {
            return socketioSid;
        }
    }
}
