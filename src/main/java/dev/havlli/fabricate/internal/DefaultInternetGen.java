package dev.havlli.fabricate.internal;

import dev.havlli.fabricate.InternetGen;
import dev.havlli.fabricate.internal.provider.Internet;

public final class DefaultInternetGen implements InternetGen {

    private final Internet provider;

    public DefaultInternetGen(Internet provider) {
        this.provider = provider;
    }

    @Override
    public String email() {
        return provider.email();
    }

    @Override
    public String email(String firstName, String lastName) {
        return provider.email(firstName, lastName);
    }

    @Override
    public String domain() {
        return provider.domain();
    }

    @Override
    public String url() {
        return provider.url();
    }

    @Override
    public String ipv4() {
        return provider.ipv4();
    }

    @Override
    public String ipv6() {
        return provider.ipv6();
    }

    @Override
    public String macAddress() {
        return provider.macAddress();
    }

    @Override
    public String userAgent() {
        return provider.userAgent();
    }

    @Override
    public String slug() {
        return provider.slug();
    }

    @Override
    public int port() {
        return provider.port();
    }

    @Override
    public String ipv6Compressed() {
        return provider.ipv6Compressed();
    }

    @Override
    public String urlWithQuery() {
        return provider.urlWithQuery();
    }

    @Override
    public String apiKey() {
        return provider.apiKey();
    }

    @Override
    public String bearerToken() {
        return provider.bearerToken();
    }

    @Override
    public String imageUrl() {
        return provider.imageUrl();
    }

    @Override
    public String username() {
        return provider.username();
    }
}
