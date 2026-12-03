package dev.havlli.fabricate.internal;

import dev.havlli.fabricate.FinanceGen;
import dev.havlli.fabricate.internal.provider.Finance;

public final class DefaultFinanceGen implements FinanceGen {

    private final Finance provider;

    public DefaultFinanceGen(Finance provider) {
        this.provider = provider;
    }

    @Override
    public String creditCard() {
        return provider.creditCard();
    }

    @Override
    public String creditCard(String brand) {
        return provider.creditCard(brand);
    }

    @Override
    public String cvv() {
        return provider.cvv();
    }

    @Override
    public String cvv4() {
        return provider.cvv4();
    }

    @Override
    public String cardExpiry() {
        return provider.cardExpiry();
    }

    @Override
    public String currencyCode() {
        return provider.currencyCode();
    }

    @Override
    public String money(String currencyCode) {
        return provider.money(currencyCode);
    }

    @Override
    public String money() {
        return provider.money();
    }

    @Override
    public String iban() {
        return provider.iban();
    }

    @Override
    public String iban(String countryCode) {
        return provider.iban(countryCode);
    }
}
