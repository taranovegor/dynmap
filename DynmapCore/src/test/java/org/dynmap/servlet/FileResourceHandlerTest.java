package org.dynmap.servlet;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;

import org.eclipse.jetty.server.Server;
import org.eclipse.jetty.server.ServerConnector;
import org.eclipse.jetty.server.handler.ContextHandler;
import org.eclipse.jetty.util.resource.FileResource;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class FileResourceHandlerTest {
    private Server server;
    private int port;

    @Before
    public void setUp() throws Exception {
        File web = Files.createTempDirectory("dynmap-web").toFile();
        File tiles = new File(web, "tiles/world/flat");
        tiles.mkdirs();
        Files.write(new File(tiles, "0_0.png").toPath(), new byte[] { 1 });
        Files.write(new File(web, "index.html").toPath(), new byte[] { 2 });
        web.deleteOnExit();

        FileResourceHandler handler = new FileResourceHandler();
        handler.setBaseResource(new FileResource(web.toURI().toURL()));
        handler.setBlockedDirectory(new File(web, "tiles"));
        ContextHandler context = new ContextHandler();
        context.setHandler(handler);
        server = new Server();
        ServerConnector connector = new ServerConnector(server);
        server.addConnector(connector);
        server.setHandler(context);
        server.start();
        port = connector.getLocalPort();
    }

    @After
    public void tearDown() throws Exception {
        server.stop();
    }

    private int status(String path) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL("http://127.0.0.1:" + port + path).openConnection();
        c.setInstanceFollowRedirects(false);
        return c.getResponseCode();
    }

    @Test
    public void servesFilesOutsideTheBlockedFolder() throws Exception {
        assertEquals(200, status("/index.html"));
    }

    @Test
    public void refusesFilesInsideTheBlockedFolder() throws Exception {
        assertEquals(404, status("/tiles/world/flat/0_0.png"));
        assertEquals(404, status("//tiles/world/flat/0_0.png"));
        assertEquals(404, status("/./tiles/world/flat/0_0.png"));
    }
}
