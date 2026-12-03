package dev.havlli.fabricate.internal;

import dev.havlli.fabricate.CommerceGen;
import dev.havlli.fabricate.internal.provider.Commerce;

public final class DefaultCommerceGen implements CommerceGen {

    private final Commerce provider;

    public DefaultCommerceGen(Commerce provider) {
        this.provider = provider;
    }

    @Override
    public String productName() {
        return provider.productName();
    }

    @Override
    public String department() {
        return provider.department();
    }

    @Override
    public String sku() {
        return provider.sku();
    }

    @Override
    public String ean13() {
        return provider.ean13();
    }

    @Override
    public String isbn13() {
        return provider.isbn13();
    }

    @Override
    public String colorName() {
        return provider.colorName();
    }

    @Override
    public String colorHex() {
        return provider.colorHex();
    }

    @Override
    public String colorRgb() {
        return provider.colorRgb();
    }
}
