package com.sweetpotato.anywherewithyou.osmimport;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

@Component
@Profile("osm-import")
public class OsmImportRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(OsmImportRunner.class);
    private static final int SAMPLE = 10;

    private final ImportRepository repository;
    private final Environment env;
    private final ResourceLoader resourceLoader;

    public OsmImportRunner(ImportRepository repository, Environment env, ResourceLoader resourceLoader) {
        this.repository = repository;
        this.env = env;
        this.resourceLoader = resourceLoader;
    }

    @Override
    public void run(String... args) throws Exception {
        String file = env.getProperty("osm.file");
        if (file == null || file.isBlank()) {
            throw new IllegalArgumentException(
                    "--osm.file=<classpath location, file path, or classpath:/file: URL> is required");
        }
        boolean dryRun = env.getProperty("osm.dry-run", Boolean.class, true);
        int minComponent = env.getProperty("osm.min-component", Integer.class, 5);

        Resource resource = resolve(file);
        if (!resource.exists()) {
            throw new IllegalArgumentException("OSM file not found: " + file + " (resolved to " + resource + ")");
        }

        ImportPlan plan;
        try (InputStream in = new BufferedInputStream(resource.getInputStream())) {
            plan = ImportPlanner.plan(in);
        }

        ImportStats stats = plan.stats();
        log.info("OSM import plan from {}: ways read={}, kept={}, skipped={}",
                file, stats.waysRead(), stats.waysKept(), stats.skippedByReason());
        log.info("Roads={}, segments={}, cut nodes={}, dropped zero-length pieces={}",
                plan.roads().size(), plan.segments().size(), plan.nodes().size(), stats.droppedZeroLengthPieces());
        log.info("Segments by type: {}", stats.segmentsByType());
        log.info("Segments walk-only={}, ride-only={}, both={}",
                stats.walkOnlySegments(), stats.rideOnlySegments(), stats.bothSegments());

        List<WalkComponentReporter.Component> components = WalkComponentReporter.report(plan, minComponent);
        log.info("Small walkable components (< {} segments): {}", minComponent, components.size());
        components.forEach(c -> log.info("  component segments={} at {},{} ways={}",
                c.segmentCount(), c.lat(), c.lon(), c.wayIds().stream().limit(SAMPLE).toList()));

        if (dryRun) {
            log.info("Dry run: nothing written. Use --osm.dry-run=false to persist.");
            return;
        }

        ImportRepository.PersistResult result = repository.persist(plan);
        log.info("Persisted: nodes upserted={}, roads inserted={} updated={}, segments inserted={} updated={}",
                result.nodesUpserted(), result.roadsInserted(), result.roadsUpdated(),
                result.segmentsInserted(), result.segmentsUpdated());
        log.info("Stale segments (kept in DB, not in this plan): {}", result.staleSegments().size());
        result.staleSegments().stream().limit(SAMPLE)
                .forEach(s -> log.info("  stale id={} road={} {}->{} piece={}",
                        s.id(), s.roadOsmId(), s.fromOsmNode(), s.toOsmNode(), s.pieceIdx()));
    }

    /** Explicit prefix wins; then a real file on disk; otherwise the classpath (works inside the jar). */
    private Resource resolve(String location) {
        if (location.startsWith("classpath:") || location.startsWith("file:")) {
            return resourceLoader.getResource(location);
        }
        Path path = Path.of(location);
        if (Files.exists(path)) {
            return new FileSystemResource(path);
        }
        return new ClassPathResource(location);
    }
}