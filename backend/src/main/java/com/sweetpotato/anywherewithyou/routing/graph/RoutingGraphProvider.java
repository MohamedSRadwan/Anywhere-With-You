package com.sweetpotato.anywherewithyou.routing.graph;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class RoutingGraphProvider implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(RoutingGraphProvider.class);

    private final RoutingGraphBuilder builder;
    private final AtomicReference<RoutingGraph> current =
            new AtomicReference<>(new RoutingGraph(List.of(), List.of(), List.of()));

    public RoutingGraphProvider(RoutingGraphBuilder builder) {
        this.builder = builder;
    }

    @Override
    public void run(ApplicationArguments args) {
        reload();
    }

    public synchronized void reload() {
        RoutingGraph rebuilt = builder.build();
        current.set(rebuilt);
        log.info("RoutingGraph loaded: {} nodes", rebuilt.nodeCount());
    }

    public RoutingGraph current() {
        return current.get();
    }
}