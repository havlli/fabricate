package dev.havlli.fabricate.internal;

import java.util.function.Supplier;
import java.util.random.RandomGenerator;
import org.jspecify.annotations.Nullable;

public final class SimpleGen<T extends @Nullable Object> extends DefaultGen<T> {

    public SimpleGen(Supplier<? extends T> source, RandomGenerator rng) {
        super(source, rng);
    }
}
