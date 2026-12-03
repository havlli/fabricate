package dev.havlli.fabricate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import dev.havlli.fabricate.internal.DefaultGen;
import dev.havlli.fabricate.internal.LegacyProviders;
import dev.havlli.fabricate.internal.provider.Addresses;
import dev.havlli.fabricate.internal.provider.Commerce;
import dev.havlli.fabricate.internal.provider.DevOps;
import dev.havlli.fabricate.internal.provider.Finance;
import dev.havlli.fabricate.internal.provider.Geo;
import dev.havlli.fabricate.internal.provider.Internet;
import dev.havlli.fabricate.internal.random.Rng;
import dev.havlli.fabricate.internal.sink.DefaultSink;
import dev.havlli.fabricate.sink.Sink;
import dev.havlli.fabricate.sink.SqlSink;
import dev.havlli.fabricate.spi.LocaleData;
import dev.havlli.fabricate.spi.LocaleProvider;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@SuppressWarnings("removal") // Verify the retained Fake compatibility shims.
class ApiPolishTest {
    private static Fabricate seeded() {
        return Fabricate.builder().seed(42L).build();
    }

    @AfterEach
    void resetFake() {
        Fake.seed(Fake.DEFAULT_SEED);
        Fake.locale(Locale.ENGLISH);
    }

    @ParameterizedTest
    @ValueSource(strings = {"street", "city", "state", "postalCode", "country"})
    void componentAccessorsPreserveLegacySequence(String field) throws Exception {
        for (Locale locale : Fabricate.availableLocales()) {
            for (long seed : new long[]{0, 42, -7}) {
                Fabricate actual = Fabricate.builder().locale(locale).seed(seed).build();
                Fabricate expected = Fabricate.builder().locale(locale).seed(seed).build();
                AddressGen gen = actual.address();
                Addresses legacy = LegacyProviders.addresses(expected);
                for (int i = 0; i < 20; i++) {
                    assertThat(AddressGen.class.getMethod(field).invoke(gen))
                            .isEqualTo(Addresses.class.getMethod(field).invoke(legacy));
                    assertThat(actual.random().nextLong()).isEqualTo(expected.random().nextLong());
                }
            }
        }
    }

    @Test
    void componentAccessorsHonorFixedAndLazyOverrides() {
        checkComponent(AddressGen::street, AddressGen::street, AddressGen::street);
        checkComponent(AddressGen::city, AddressGen::city, AddressGen::city);
        checkComponent(AddressGen::state, AddressGen::state, AddressGen::state);
        checkComponent(AddressGen::postalCode, AddressGen::postalCode, AddressGen::postalCode);
        checkComponent(AddressGen::country, AddressGen::country, AddressGen::country);
    }

    private static void checkComponent(BiFunction<AddressGen, String, AddressGen> fixed,
            BiFunction<AddressGen, Gen<? extends String>, AddressGen> generated,
            Function<AddressGen, String> draw) {
        Fabricate fab = seeded();
        Fabricate expected = seeded();
        AddressGen base = fab.address();
        AddressGen constant = fixed.apply(base, "fixed");
        AtomicInteger calls = new AtomicInteger();
        AddressGen dynamic = generated.apply(base, fab.gen(() -> {
            calls.incrementAndGet();
            return fab.text().hex(12);
        }));
        assertThat(calls).hasValue(0);
        for (int i = 0; i < 3; i++) {
            assertThat(draw.apply(constant)).isEqualTo("fixed");
            assertThat(draw.apply(dynamic)).isEqualTo(expected.text().hex(12));
        }
        assertThat(calls).hasValue(3);
        assertThat(draw.apply(base)).isEqualTo(draw.apply(expected.address()));
        assertThat(fab.random().nextLong()).isEqualTo(expected.random().nextLong());
    }

    @Test
    void fakeAndTemplateComponentsMatchLegacyDraws() {
        for (Locale locale : Fabricate.availableLocales()) {
            Fabricate fab = Fabricate.builder().locale(locale).seed(42L).build();
            Fabricate expected = Fabricate.builder().locale(locale).seed(42L).build();
            Fake.use(fab);
            Addresses legacy = LegacyProviders.addresses(expected);
            for (int i = 0; i < 20; i++) {
                assertThat(Fake.city()).isEqualTo(legacy.city());
                assertThat(Fake.country()).isEqualTo(legacy.country());
                assertThat(fab.expand("{city}/{country}"))
                        .isEqualTo(legacy.city() + "/" + legacy.country());
                assertThat(fab.random().nextLong()).isEqualTo(expected.random().nextLong());
            }
        }
    }

    @Test
    void providerHierarchiesAreSealedAndConsumerSpiStaysOpen() {
        for (Class<?> role : List.of(Gen.class, RecordGen.class, AddressGen.class, PersonGen.class,
                NameGen.class, PhoneGen.class, DateOfBirthGen.class, DateGen.class, JobGen.class,
                IdentityGen.class, PasswordGen.class, NumberGen.class, BoolGen.class, TextGen.class,
                FileGen.class, InternetGen.class, GeoGen.class, FinanceGen.class, CommerceGen.class,
                DevOpsGen.class, Sink.class, SqlSink.class)) {
            assertThat(role.isSealed()).as(role.getName()).isTrue();
            checkClosedHierarchy(role);
        }
        assertThat(Gen.class.getPermittedSubclasses()).containsExactlyInAnyOrder(
                RecordGen.class, AddressGen.class, PersonGen.class, DefaultGen.class);
        assertThat(Sink.class.getPermittedSubclasses()).containsExactlyInAnyOrder(SqlSink.class, DefaultSink.class);
        assertThat(Modifier.isAbstract(DefaultGen.class.getModifiers())).isTrue();
        assertThat(Modifier.isAbstract(DefaultSink.class.getModifiers())).isTrue();
        assertThat(LocaleData.class.isSealed()).isFalse();
        assertThat(LocaleProvider.class.isSealed()).isFalse();
        for (var field : Fabricate.class.getDeclaredFields()) {
            assertThat(Modifier.isPrivate(field.getModifiers())).as(field.getName()).isTrue();
        }
    }

    private static void checkClosedHierarchy(Class<?> type) {
        if (type.isSealed()) {
            for (Class<?> child : type.getPermittedSubclasses()) checkClosedHierarchy(child);
        } else {
            assertThat(Modifier.isFinal(type.getModifiers())).as(type.getName()).isTrue();
            assertThat(type.getPackageName()).startsWith("dev.havlli.fabricate.internal");
        }
    }

    @Test
    void wrapperMethodsPreserveRawProviderSequences() throws Exception {
        Fabricate actual = seeded();
        Fabricate expected = seeded();
        Rng rng = new Rng(expected.random());
        Object[][] pairs = {
            {InternetGen.class, actual.internet(), new Internet(expected.locale(), rng)},
            {GeoGen.class, actual.geo(), new Geo(rng)},
            {FinanceGen.class, actual.finance(), new Finance(rng)},
            {CommerceGen.class, actual.commerce(), new Commerce(rng)},
            {DevOpsGen.class, actual.devops(), new DevOps(rng)}
        };
        for (Object[] pair : pairs) {
            Class<?> role = (Class<?>) pair[0];
            assertThat(role.isInstance(pair[2])).isFalse();
            for (var method : role.getDeclaredMethods()) {
                Object[] args = switch (method.getName()) {
                    case "email" -> method.getParameterCount() == 0 ? new Object[0] : new Object[]{"Ada", "Lovelace"};
                    case "geohash" -> new Object[]{8};
                    case "creditCard" -> method.getParameterCount() == 0 ? new Object[0] : new Object[]{"VISA"};
                    case "iban" -> method.getParameterCount() == 0 ? new Object[0] : new Object[]{"DE"};
                    case "money" -> method.getParameterCount() == 0 ? new Object[0] : new Object[]{"USD"};
                    default -> new Object[0];
                };
                var raw = pair[2].getClass().getMethod(method.getName(), method.getParameterTypes());
                for (int i = 0; i < 10; i++) {
                    assertThat(method.invoke(pair[1], args)).as(method.toString()).isEqualTo(raw.invoke(pair[2], args));
                    assertThat(actual.random().nextLong()).isEqualTo(expected.random().nextLong());
                }
            }
        }
    }

    @Test
    void helpersRejectNullBeforeDrawingRandomness() {
        Fabricate fab = seeded();
        expectNull(() -> fab.choice((String[]) null), "values");
        expectNull(() -> fab.choice((List<String>) null), "values");
        expectNull(() -> fab.sample(null, 0), "values");
        expectNull(() -> fab.shuffle(null), "values");
        expectNull(() -> fab.repeat(0, null), "supplier");
        expectNull(() -> fab.optional(0, null), "supplier");
        expectNull(() -> fab.optional(1, null), "supplier");
        Fake.use(fab);
        expectNull(() -> Fake.choice((String[]) null), "values");
        expectNull(() -> Fake.choice((List<String>) null), "values");
        expectNull(() -> Fake.optional(0, null), "supplier");
        assertThat(fab.random().nextLong()).isEqualTo(seeded().random().nextLong());
    }

    @Test
    void templatesRejectNullWithParameterNames() {
        Fabricate fab = seeded();
        expectNull(() -> fab.templates().with(null, () -> "x"), "name");
        expectNull(() -> fab.templates().with("x", null), "supplier");
        expectNull(() -> fab.templates().expand(null), "template");
        expectNull(() -> fab.expand(null), "template");
        assertThat(fab.random().nextLong()).isEqualTo(seeded().random().nextLong());
    }

    @Test
    void weightedFactoryRejectsNullWithParameterNames() {
        Fabricate fab = seeded();
        expectNull(() -> WeightedPicker.of(null, Map.of("a", 1)), "rng");
        expectNull(() -> WeightedPicker.of(fab.random(), null), "weights");
        Map<String, Integer> weights = new HashMap<>();
        weights.put("a", null);
        expectNull(() -> WeightedPicker.of(fab.random(), weights), "weight");
        assertThat(fab.random().nextLong()).isEqualTo(seeded().random().nextLong());
    }

    @Test
    void uniqueRejectsNullSourceAndNegativeCountWithoutDrawing() {
        expectNull(() -> Unique.of(null), "source");
        expectNull(() -> Unique.of(null, 10), "source");
        AtomicInteger calls = new AtomicInteger();
        Unique<Integer> unique = Unique.of(calls::incrementAndGet);
        assertThatThrownBy(() -> unique.list(-1)).isInstanceOf(IllegalArgumentException.class)
                .hasMessage("count must be >= 0");
        assertThat(calls).hasValue(0);
    }

    @Test
    void fakeUseRejectsNullAndClearsRememberedSeed() throws Exception {
        Fake.seed(123L);
        Fabricate original = Fake.fabricate();
        expectNull(() -> Fake.use(null), "fabricate");
        assertThat(Fake.fabricate()).isSameAs(original);
        var rememberedSeed = Fake.class.getDeclaredField("currentSeed");
        rememberedSeed.setAccessible(true);
        assertThat(rememberedSeed.get(null)).isEqualTo(123L);
        Fabricate injected = seeded();
        Fake.use(injected);
        assertThat(Fake.fabricate()).isSameAs(injected);
        assertThat(rememberedSeed.get(null)).isNull();
        Fake.locale(Locale.GERMAN);
        assertThat(Fake.fabricate()).isNotSameAs(injected);
        assertThat(Fake.fabricate().locale().locale()).isEqualTo(Locale.GERMAN);
        assertThat(rememberedSeed.get(null)).isNull();
    }

    @Test
    void subtypeInputsCanProduceSupertypeResults() {
        Fabricate fab = seeded();
        Supplier<Integer> source = () -> 7;
        List<Integer> values = List.of(1, 2, 3);
        List<Number> repeated = fab.<Number>repeat(2, source);
        java.util.Optional<Number> optional = fab.<Number>optional(1, source);
        Number choice = fab.<Number>choice(values);
        List<Number> sampled = fab.<Number>sample(values, 2);
        List<Number> shuffled = fab.<Number>shuffle(values);
        Unique<Number> unique = Unique.<Number>of(source);
        Unique<Number> budgeted = Unique.<Number>of(source, 5);
        Fake.use(fab);
        Number fakeChoice = Fake.<Number>choice(values);
        java.util.Optional<Number> fakeOptional = Fake.<Number>optional(1, source);
        assertThat(repeated).containsExactly(7, 7);
        assertThat(optional).contains(7);
        assertThat(choice).isIn(values);
        assertThat(sampled).hasSize(2).doesNotHaveDuplicates();
        assertThat(shuffled).containsExactlyInAnyOrder(1, 2, 3);
        assertThat(unique.get()).isEqualTo(7);
        assertThat(budgeted.get()).isEqualTo(7);
        assertThat(fakeChoice).isIn(values);
        assertThat(fakeOptional).contains(7);
    }

    @Test
    void choiceOverloadsKeepTheirDistinctLegacyRngCalls() {
        Fabricate fab = seeded();
        Fabricate expected = seeded();
        Fake.use(fab);
        String[] array = {"a", "b", "c", "d", "e"};
        List<String> list = List.of(array);
        Rng rng = new Rng(expected.random());
        for (int i = 0; i < 100; i++) {
            assertThat(fab.choice(array)).isEqualTo(array[LegacyProviders.numbers(expected).intBetween(0, 4)]);
            assertThat(Fake.choice(array)).isEqualTo(array[LegacyProviders.numbers(expected).intBetween(0, 4)]);
            assertThat(fab.choice(list)).isEqualTo(rng.pick(list));
            assertThat(Fake.choice(list)).isEqualTo(rng.pick(list));
        }
        assertThat(fab.random().nextLong()).isEqualTo(expected.random().nextLong());
    }

    @Test
    void cycleCopiesArrayAndStillRejectsNullElements() {
        String[] values = {"a", "b"};
        Sequence.Cycle<String> cycle = Sequence.cycle(values);
        values[0] = "changed";
        assertThat(List.of(cycle.next(), cycle.next(), cycle.next())).containsExactly("a", "b", "a");
        assertThatThrownBy(() -> Sequence.cycle("a", null)).isInstanceOf(NullPointerException.class);
    }

    @Test
    void weightedGeneratorsPreservePickSequenceAndAreLazy() {
        Fabricate actual = seeded();
        Fabricate expected = seeded();
        WeightedPicker<String> picker = actual.<String>weighted().add("a", 3).add("b", 1).build();
        Gen<String> gen = picker.gen();
        WeightedPicker<String> reference = expected.<String>weighted().add("a", 3).add("b", 1).build();
        assertThat(actual.random().nextLong()).isEqualTo(expected.random().nextLong());
        List<String> picks = new ArrayList<>();
        for (int i = 0; i < 100; i++) picks.add(reference.pick());
        assertThat(gen.list(100)).isEqualTo(picks);
        assertThat(actual.random().nextLong()).isEqualTo(expected.random().nextLong());
        assertThat(seeded().<String>weighted().add("a", 3).add("b", 1).gen().list(100))
                .isEqualTo(seeded().<String>weighted().add("a", 3).add("b", 1).build().gen().list(100));
    }

    @Test
    void weightedGeneratorsComposeWithMapOrNullAndUnique() {
        Fabricate fab = seeded();
        Fabricate reference = seeded();
        Gen<String> actual = fab.<String>weighted().add("a", 3).add("b", 1).gen()
                .map(String::toUpperCase).orNull(0.4);
        WeightedPicker<String> picker = reference.<String>weighted().add("a", 3).add("b", 1).build();
        for (int i = 0; i < 100; i++) {
            String expected = reference.random().nextDouble() < 0.4 ? null : picker.pick().toUpperCase();
            assertThat(actual.get()).isEqualTo(expected);
        }
        assertThat(fab.random().nextLong()).isEqualTo(reference.random().nextLong());
        Gen<String> unique = seeded().<String>weighted().add("a", 3).add("b", 1).gen().unique(100);
        assertThat(unique.list(2)).containsExactlyInAnyOrder("a", "b");
        assertThatThrownBy(unique::get).isInstanceOf(UniqueExhaustedException.class);
    }

    private static void expectNull(Runnable action, String parameter) {
        assertThatThrownBy(action::run).isInstanceOf(NullPointerException.class).hasMessage(parameter);
    }
}
