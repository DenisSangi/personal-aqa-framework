package api.services;

import api.core.RestClient;
import com.sun.net.httpserver.HttpServer;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.net.InetSocketAddress;

import static org.testng.Assert.*;

public class LoginStubTest {

    private HttpServer server;

    // Поднимает заглушку, которая на /api/verifyLogin всегда отвечает телом body.
    // Возвращает сервис, у которого RestClient смотрит на заглушку.
    private LoginApiService serviceWithStub(String body) throws IOException {
        server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/api/verifyLogin", ex -> {
            byte[] b = body.getBytes();
            ex.sendResponseHeaders(200, b.length);
            ex.getResponseBody().write(b);
            ex.close();
        });
        server.start();
        RestClient stub = new RestClient("http://localhost:" + server.getAddress().getPort());
        return new LoginApiService(stub);          // ← вот она, инъекция
    }

    @AfterMethod(alwaysRun = true)
    public void stopStub() {
        if (server != null) server.stop(0);
    }

    @Test
    public void code200ReturnsTrue() throws IOException {
        LoginApiService service = serviceWithStub("{\"responseCode\":200}");
        assertTrue(service.verifyLogin("a@b.c", "any"));
    }

    // TODO 1: code404ReturnsFalse
    @Test
    public void code404ReturnsFalse() throws IOException {
        LoginApiService service = serviceWithStub("{\"responseCode\":404}");
        assertFalse(service.verifyLogin("a@b.c", "any"));
    }

    // TODO 2: code500ThrowsRuntimeException
    @Test
    public void code500ThrowsRuntimeException() throws IOException {
        LoginApiService service = serviceWithStub("{\"responseCode\":500}");
        assertThrows(RuntimeException.class, () -> service.verifyLogin("a@b.c", "any"));
    }
}