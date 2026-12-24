package id.maras.superapp;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;

/** Fixed routes confirmed on the public MARAS.ID site. No arbitrary URL from launcher extras. */
public final class MarasRoutes {
    public static final String HOME = "https://maras.id/";
    public static final String SHOP = HOME + "shop/";
    public static final String CART = HOME + "shop-cart/";
    public static final String FAVORITES = HOME + "wishlist/";
    public static final String ACCOUNT = HOME + "my-account/";
    public static final String SERVICES = HOME + "service/";

    private MarasRoutes() {}

    public static String forShortcut(String key) {
        if (key == null) return HOME;
        switch (key) {
            case "shop": return SHOP;
            case "cart": return CART;
            case "favorite": return FAVORITES;
            case "account": return ACCOUNT;
            case "service": return SERVICES;
            default: return HOME;
        }
    }

    private static URI parsed(String raw) {
        if (raw == null) return null;
        try { return new URI(raw); } catch (URISyntaxException ex) { return null; }
    }

    public static boolean isHttps(String raw) {
        URI uri = parsed(raw);
        return uri != null && "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
            && uri.getUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == 443);
    }

    public static boolean isTrusted(String raw) {
        URI uri = parsed(raw);
        if (!isHttps(raw) || uri == null) return false;
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        return host.equals("maras.id") || host.equals("www.maras.id");
    }

    public static boolean isPermittedSubframe(String raw) {
        return isHttps(raw) || "about:blank".equals(raw);
    }
}
