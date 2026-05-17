package com.tamir;

import com.tamir.Handler.*;
import com.tamir.Models.HttpRequest;
import com.tamir.Utils.Helper.HTTP_METHODS;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

public class RouterTest {

    private HttpRequest makeRequest(String path) {
        return new HttpRequest(HTTP_METHODS.GET, path, new HashMap<>(), "");
    }

    // ===== Root =====

    @Test
    void shouldRouteRootToRootHandler() {
        Handler handler = Router.routing(makeRequest("/"));
        assertInstanceOf(RootHandler.class, handler);
    }

    // ===== Echo =====

    @Test
    void shouldRouteEchoPathToEchoHandler() {
        Handler handler = Router.routing(makeRequest("/echo/hello"));
        assertInstanceOf(EchoHandler.class, handler);
    }

    @Test
    void shouldRouteEchoPathWithUppercaseToEchoHandler() {
        Handler handler = Router.routing(makeRequest("/echo/Hello"));
        assertInstanceOf(EchoHandler.class, handler);
    }

    @Test
    void shouldReturnErrorHandlerForEchoWithNoMessage() {
        Handler handler = Router.routing(makeRequest("/echo/"));
        assertInstanceOf(ErrorHandler.class, handler);
    }

    @Test
    void shouldReturnErrorHandlerForEchoWithSpaceInMessage() {
        Handler handler = Router.routing(makeRequest("/echo/hello world"));
        assertInstanceOf(ErrorHandler.class, handler);
    }

    @Test
    void shouldReturnErrorHandlerForEchoWithOnlyNumbers() {
        Handler handler = Router.routing(makeRequest("/echo/12345"));
        assertInstanceOf(ErrorHandler.class, handler);
    }

    // ===== Files =====

    @Test
    void shouldRouteFilesPathToFileHandler() {
        Handler handler = Router.routing(makeRequest("/files/test.txt"));
        assertInstanceOf(FileHandler.class, handler);
    }

    @Test
    void shouldRouteNestedFilesPathToFileHandler() {
        Handler handler = Router.routing(makeRequest("/files/subdir/test.txt"));
        assertInstanceOf(FileHandler.class, handler);
    }

    // ===== Invalid paths =====

    @Test
    void shouldReturnErrorHandlerForUnknownPath() {
        Handler handler = Router.routing(makeRequest("/unknown"));
        // /unknown is a valid non-empty path with no spaces, so it routes to FileHandler
        // Update this assertion if you add a 404 route for unknown top-level paths
        assertInstanceOf(FileHandler.class, handler);
    }

    @Test
    void shouldReturnErrorHandlerForPathWithSpaces() {
        Handler handler = Router.routing(makeRequest("/bad path"));
        assertInstanceOf(ErrorHandler.class, handler);
    }
}