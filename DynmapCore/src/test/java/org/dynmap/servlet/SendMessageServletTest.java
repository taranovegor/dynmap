package org.dynmap.servlet;

import static org.junit.Assert.assertEquals;

import org.dynmap.utils.IpAddressMatcher;
import org.junit.Before;
import org.junit.Test;

public class SendMessageServletTest {
    private SendMessageServlet servlet;

    @Before
    public void setUp() {
        servlet = new SendMessageServlet();
        servlet.proxyaddress.add(new IpAddressMatcher("127.0.0.1"));
        servlet.proxyaddress.add(new IpAddressMatcher("::1"));
    }

    @Test
    public void usesRemoteAddressWithoutHeader() {
        assertEquals("127.0.0.1", servlet.clientAddress("127.0.0.1", null));
    }

    @Test
    public void ignoresAddressesTheClientAddedOnTheLeft() {
        assertEquals("6.6.6.6", servlet.clientAddress("127.0.0.1", "5.5.5.5, 6.6.6.6"));
    }

    @Test
    public void skipsTrustedProxiesOnTheRight() {
        assertEquals("6.6.6.6", servlet.clientAddress("127.0.0.1", "5.5.5.5, 6.6.6.6, 127.0.0.1"));
    }

    @Test
    public void usesRemoteAddressWhenChainHasOnlyProxies() {
        assertEquals("127.0.0.1", servlet.clientAddress("127.0.0.1", "127.0.0.1, ::1"));
    }

    @Test
    public void usesRemoteAddressWhenEntryIsNotAnAddress() {
        assertEquals("127.0.0.1", servlet.clientAddress("127.0.0.1", "<img src=x>"));
    }

    @Test
    public void keepsOnlyNameCharactersInClientNames() {
        assertEquals("imgsrcxAdmin", SendMessageServlet.cleanClientName("<img src=x>Admin"));
        assertEquals("Steve_1-b", SendMessageServlet.cleanClientName("Steve_1-b"));
        assertEquals("", SendMessageServlet.cleanClientName("<>"));
    }
}
