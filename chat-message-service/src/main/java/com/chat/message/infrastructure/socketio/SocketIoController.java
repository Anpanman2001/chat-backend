package com.chat.message.infrastructure.socketio;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.async.DeferredResult;

@RestController
@RequestMapping(path = "/socket.io", produces = "text/plain;charset=UTF-8")
@RequiredArgsConstructor
public class SocketIoController {

    private final SocketIoSessionRegistry registry;

    @GetMapping(params = "!sid")
    public String open() {
        SocketIoSessionRegistry.Session session = registry.create();
        return "0{\"sid\":\"" + session.getEngineSid()
                + "\",\"upgrades\":[],\"pingInterval\":25000,\"pingTimeout\":60000,\"maxPayload\":1000000}";
    }

    @GetMapping(params = "sid")
    public DeferredResult<String> poll(@RequestParam String sid) {
        SocketIoSessionRegistry.Session session = registry.get(sid);
        if (session == null) {
            DeferredResult<String> closed = new DeferredResult<>();
            closed.setResult("1");
            return closed;
        }
        return registry.poll(session);
    }

    @PostMapping(params = "sid")
    public ResponseEntity<String> receive(@RequestParam String sid,
                                          @RequestBody(required = false) String body) {
        SocketIoSessionRegistry.Session session = registry.get(sid);
        if (session == null || body == null || body.isEmpty()) {
            return ResponseEntity.ok("ok");
        }
        for (String packet : body.split(SocketIoSessionRegistry.RECORD_SEPARATOR)) {
            if (packet.startsWith("40")) {
                registry.enqueue(session,
                        "40{\"sid\":\"" + session.getSocketioSid() + "\"}");
            } else if (packet.equals("2")) {
                registry.enqueue(session, "3");
            }
        }
        return ResponseEntity.ok("ok");
    }

    @DeleteMapping(params = "sid")
    public ResponseEntity<String> close(@RequestParam String sid) {
        registry.close(sid);
        return ResponseEntity.ok("ok");
    }
}
