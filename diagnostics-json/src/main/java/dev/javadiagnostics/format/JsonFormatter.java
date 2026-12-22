package dev.javadiagnostics.format;

import tools.jackson.databind.json.JsonMapper;
import java.util.Objects;

/** Jackson 3 adapter for normalized snapshots only. */
public final class JsonFormatter implements DebugFormatter {
    private final JsonMapper mapper;
    public JsonFormatter(JsonMapper mapper) { this.mapper = Objects.requireNonNull(mapper); }
    @Override public String format(Object snapshot) {
        return mapper.writerWithDefaultPrettyPrinter().writeValueAsString(SnapshotValues.normalize(snapshot));
    }
}
