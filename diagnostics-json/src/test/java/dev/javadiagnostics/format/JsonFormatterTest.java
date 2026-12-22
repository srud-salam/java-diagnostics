package dev.javadiagnostics.format;
import dev.javadiagnostics.concurrent.ConcurrencyInspector.BarrierSnapshot;
import tools.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class JsonFormatterTest {
    @Test void writesStructuredRecord() {
        var mapper = JsonMapper.builder().build();
        var json = new JsonFormatter(mapper).format(new BarrierSnapshot(2, 1, 1, false));
        assertEquals(2, mapper.readTree(json).get("parties").asInt());
    }
}
