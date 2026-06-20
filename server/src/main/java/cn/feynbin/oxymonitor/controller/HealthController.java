package cn.feynbin.oxymonitor.controller;

import io.r2dbc.spi.ConnectionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

    private static final Logger log = LoggerFactory.getLogger(HealthController.class);

    private final ConnectionFactory connectionFactory;

    public HealthController(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @GetMapping("/health")
    public Mono<Map<String, String>> health() {
        log.info("oxy-monitor health check");
        return Mono.just(Map.of(
            "status", "up",
            "app", "oxy-monitor"
        ));
    }

    @GetMapping("/db-health")
    public Mono<Map<String, String>> dbHealth() {
        log.info("oxy-monitor DB connectivity check");
        return Mono.from(connectionFactory.create())
            .flatMap(conn -> Mono.from(conn.close())
                .then(Mono.just(Map.of(
                    "status", "up",
                    "db", "connected"
                ))))
            .onErrorResume(e -> {
                log.error("DB connection failed", e);
                return Mono.just(Map.of(
                    "status", "down",
                    "error", e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName()
                ));
            });
    }
}
