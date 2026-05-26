# dev.ramar.money

Small immutable money library for representing decimal values with an optional `java.util.Currency`.

## Existing Java / library situation

The JDK provides `java.util.Currency`, but that only represents the currency itself. It does not represent a money amount.

This package does not use third-party dependencies. It is intentionally built on standard JDK types:

- `BigDecimal` for the value.
- `java.util.Currency` for the optional currency.
- `RoundingMode` for explicit rounding operations.

## Package contents

```text
code/
  dev/ramar/money/
    Money.java
    CurrencyConverter.java
    Currencies.java

  dev/ramar/test/
    Test.java
    TestExecutor.java
    TestUtil.java
    Result.java

  test/ramar/money/
    MoneyTests.java
    ConversionTests.java
    Main.java
```

`dev.ramar.test` is included so the tests can run standalone with the provided JRunner-style test harness.

## Usage

```java
import dev.ramar.money.*;

Money plain = Money.of("3.0");
Money usd = plain.withCurrency(Currencies.USD);
Money aud = Money.FromDivisor("9993", "100", "AUD");

Money total = aud.add(Money.of("1.07", Currencies.AUD));
```

## Optional currency

A `Money` instance can have a `null` currency.

```java
Money value = Money.of("3.0");
value.currency();     // null
value.currencyCode(); // null
```

Naive arithmetic only works when both currency states match, including `null`:

```java
Money.of("10", Currencies.AUD).add(Money.of("5", Currencies.AUD)); // ok
Money.of("10").add(Money.of("5"));                                // ok
Money.of("10", Currencies.AUD).add(Money.of("5", Currencies.USD)); // throws
Money.of("10", Currencies.AUD).add(Money.of("5"));                 // throws
```

The exception for currency mismatch is `IllegalStateException`.

## Conversion

`CurrencyConverter` is explicit by design. `Money` does not contain exchange-rate logic.

```java
CurrencyConverter converter = (money, currency) -> money.withCurrency(currency);

Money nullCurrency = Money.of("3.0");
Money usd = converter.convert(nullCurrency, Currencies.USD);
```

`money.add(other, converter)` converts `other` into `money.currency()` first, then performs normal matching-currency addition.

If the receiving money has `null` currency, the converter receives `null` as the target currency.

## Blind currency changes

`withCurrency(...)` is a blind label change. It does not perform exchange-rate conversion.

```java
Money.of("3.0").withCurrency(Currencies.USD);       // 3.0 USD
Money.of("3.0", Currencies.AUD).withCurrency("USD"); // 3.0 USD
```

`blind()` strips the currency label:

```java
Money.of("3.0", Currencies.USD).blind(); // 3.0 with null currency
```

`strip()` is an alias for `blind()`.

## Divisor parsing

`FromDivisor` supports the JSON-style shape where a raw amount is divided by a divisor:

```java
Money money = Money.FromDivisor("9993", "100", "AUD");
// 99.93 AUD
```

Exact division is used by default. Non-terminating division throws `ArithmeticException`:

```java
Money.FromDivisor("1", "3", "AUD"); // throws
```

Use the rounding overload when required:

```java
Money.FromDivisor("1", "3", "AUD", 2, RoundingMode.HALF_UP); // 0.33 AUD
```

## Equality

`Money.equals` compares numeric `BigDecimal` values using `compareTo`, so scale does not matter:

```java
Money.of("1.0", Currencies.AUD).equals(Money.of("1.00", Currencies.AUD)); // true
```

`hashCode` is compatible with this equality behavior by using `stripTrailingZeros()`.

## Currency constants

The JDK does not provide `Currency.USD`. Use:

```java
Currencies.USD
Currencies.AUD
Currencies.Get("USD")
Currencies.get("USD")
```

## Compile / test report

Java version used here:

```text
javac 21.0.10
```

The project target default from the provided artifact requirements is Java 23. This code uses no Java 23-specific features and compiled successfully under Java 21.

Commands attempted from the archive root:

```sh
mkdir -p build/classes
find code -name '*.java' | sort > build/sources.list
javac -encoding UTF-8 -d build/classes @build/sources.list
java -ea -cp build/classes test.ramar.money.Main
```

Compilation succeeded.

Tests run:

- `test.ramar.money.MoneyTests`
- `test.ramar.money.ConversionTests`
- Aggregated through `test.ramar.money.Main`

All tests passed under `java -ea`.

## Known limitations

- No exchange-rate provider is included.
- No JSON parsing dependency is included.
- No formatting/localization API is included yet.
- `withCurrency(...)` is intentionally blind and should not be treated as a real conversion.
