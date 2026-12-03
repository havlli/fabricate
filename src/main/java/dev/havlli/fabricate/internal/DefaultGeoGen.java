package dev.havlli.fabricate.internal;

import dev.havlli.fabricate.GeoGen;
import dev.havlli.fabricate.internal.provider.Geo;

public final class DefaultGeoGen implements GeoGen {

    private final Geo provider;

    public DefaultGeoGen(Geo provider) {
        this.provider = provider;
    }

    @Override
    public double latitude() {
        return provider.latitude();
    }

    @Override
    public double longitude() {
        return provider.longitude();
    }

    @Override
    public String coordinate() {
        return provider.coordinate();
    }

    @Override
    public String timezone() {
        return provider.timezone();
    }

    @Override
    public String countryCodeIso2() {
        return provider.countryCodeIso2();
    }

    @Override
    public String countryCodeIso3() {
        return provider.countryCodeIso3();
    }

    @Override
    public String geohash(int length) {
        return provider.geohash(length);
    }
}
