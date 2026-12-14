package nl.dutchnations.server;

import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DropChatRedactionSettingsTest
{
    @Test
    public void defaultsOnAndOnlyOwnerCanPersistAChange() throws Exception
    {
        Path file = Files.createTempDirectory("drop-chat-redaction-").resolve("state.json");
        DutchNationsApi.Store store = new DutchNationsApi.Store(file);
        Constructor<DutchNationsApi> constructor = DutchNationsApi.class.getDeclaredConstructor(DutchNationsApi.Store.class, String.class);
        constructor.setAccessible(true);
        DutchNationsApi api = constructor.newInstance(store, "owner-test");
        Method handler = DutchNationsApi.class.getDeclaredMethod("dropChatRedaction", HttpExchange.class);
        handler.setAccessible(true);
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/api/drop-chat-redaction", exchange ->
        {
            try { handler.invoke(api, exchange); }
            catch (ReflectiveOperationException e) { throw new java.io.IOException(e); }
        });
        server.start();
        try
        {
            URI url = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/api/drop-chat-redaction");
            HttpClient http = HttpClient.newHttpClient();
            HttpRequest get = HttpRequest.newBuilder(url).GET().build();
            assertTrue(enabled(http.send(get, HttpResponse.BodyHandlers.ofString())));
            assertEquals(403, http.send(post(url, "{\"enabled\":false}").build(), HttpResponse.BodyHandlers.ofString()).statusCode());
            assertEquals(400, http.send(post(url, "{}").header("Authorization", "Bearer owner-test").build(),
                HttpResponse.BodyHandlers.ofString()).statusCode());
            assertTrue(store.dropChatRedactionEnabled());
            assertFalse(enabled(http.send(post(url, "{\"enabled\":false}").header("Authorization", "Bearer owner-test").build(),
                HttpResponse.BodyHandlers.ofString())));
            assertFalse(enabled(http.send(get, HttpResponse.BodyHandlers.ofString())));
            assertFalse(new DutchNationsApi.Store(file).dropChatRedactionEnabled());
        }
        finally { server.stop(0); }
    }

    private static HttpRequest.Builder post(URI url, String json)
    { return HttpRequest.newBuilder(url).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(json)); }

    private static boolean enabled(HttpResponse<String> response)
    {
        assertEquals(response.body(), 200, response.statusCode());
        return JsonParser.parseString(response.body()).getAsJsonObject().get("enabled").getAsBoolean();
    }
}
