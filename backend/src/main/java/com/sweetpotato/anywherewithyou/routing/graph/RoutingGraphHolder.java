package com.sweetpotato.anywherewithyou.routing.graph;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class RoutingGraphHolder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(RoutingGraphHolder.class);

    private final RoutingGraphLoader loader;
    private final AtomicReference<RoutingGraph> current =
            new AtomicReference<>(new RoutingGraph(List.of(), List.of(), List.of()));

    public RoutingGraphHolder(RoutingGraphLoader loader) {
        this.loader = loader;
    }

    @Override
    public void run(ApplicationArguments args) {
        reload();
    }

    public void reload() {
        RoutingGraph rebuilt = loader.load();
        current.set(rebuilt);
        log.info("RoutingGraph loaded: {} nodes", rebuilt.nodeCount());
    }

    public RoutingGraph get() {
        return current.get();
    }
}