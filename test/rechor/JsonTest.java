package rechor;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JsonTest {

    @Test
    void primitivesAreSerialized() {
        assertEquals("\"hello\"", new Json.JString("hello").toString());
        assertEquals("123.0", new Json.JNumber(123).toString());
        assertEquals("123.456", new Json.JNumber(123.456).toString());
    }

    @Test
    void compositesAreSerialized() {
        Json.JArray array = new Json.JArray(List.of(new Json.JNumber(1), new Json.JString("a")));
        assertEquals("[1.0,\"a\"]", array.toString());

        Json.JObject object = new Json.JObject(Map.of("key", new Json.JNumber(2)));
        assertEquals("{\"key\":2.0}", object.toString());
    }
}
