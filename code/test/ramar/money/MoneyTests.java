package test.ramar.money;

import dev.ramar.money.*;
import dev.ramar.test.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class MoneyTests
{
    public static final TestExecutor EXECUTOR = TestUtil.Build("test.ramar.money",
        MoneyTests::StringFactoryCreatesCurrencylessMoney,
        MoneyTests::StringFactoryCreatesCurrencyMoney,
        MoneyTests::IntegerFactoriesCreateWholeMoney,
        MoneyTests::FromDivisorCreatesExactMoney,
        MoneyTests::FromDivisorThrowsWhenDivisionIsNotExact,
        MoneyTests::FromDivisorSupportsRounding,
        MoneyTests::AddSupportsMatchingCurrency,
        MoneyTests::AddSupportsMatchingNullCurrency,
        MoneyTests::AddRejectsMismatchedCurrencies,
        MoneyTests::AddRejectsNullVsCurrency,
        MoneyTests::SubtractSupportsMatchingCurrency,
        MoneyTests::MultiplyPreservesCurrency,
        MoneyTests::RoundUsesExplicitScale,
        MoneyTests::RoundUsesCurrencyFractionDigits,
        MoneyTests::RoundRejectsCurrencylessDefaultScale,
        MoneyTests::BlindStripsCurrency,
        MoneyTests::WithCurrencyBlindLabelsValue,
        MoneyTests::EqualityIgnoresBigDecimalScale,
        MoneyTests::ToStringIncludesCurrencyWhenPresent
    );

    public static void main(String... args)
    {
        TestUtil.Test(MoneyTests.class);
    }

    /* Tests
    --===---
    */

    public static void StringFactoryCreatesCurrencylessMoney()
    {
        Money money = Money.of("3.0");

        assert money.value().compareTo(new BigDecimal("3.0")) == 0 : "Expected value 3.0";
        assert money.currency() == null : "Expected null currency";
        assert money.currencyCode() == null : "Expected null currency code";
        assert !money.hasCurrency() : "Expected currency-less money";
    }

    public static void StringFactoryCreatesCurrencyMoney()
    {
        Money money = Money.of("99.93", Currencies.AUD);

        assert money.value().compareTo(new BigDecimal("99.93")) == 0 : "Expected value 99.93";
        assert money.currency().equals(Currencies.AUD) : "Expected AUD";
        assert "AUD".equals(money.currencyCode()) : "Expected AUD code";
        assert money.hasCurrency() : "Expected currency";
    }

    public static void IntegerFactoriesCreateWholeMoney()
    {
        Money intMoney = Money.of(12, Currencies.USD);
        Money longMoney = Money.of(34L);

        assert intMoney.equals(Money.of("12", Currencies.USD)) : "Expected int factory to match decimal factory";
        assert longMoney.equals(Money.of("34")) : "Expected long factory to match decimal factory";
    }

    public static void FromDivisorCreatesExactMoney()
    {
        Money money = Money.FromDivisor("9993", "100", "AUD");

        assert money.equals(Money.of("99.93", Currencies.AUD)) : "Expected 9993 / 100 to produce 99.93 AUD";
    }

    public static void FromDivisorThrowsWhenDivisionIsNotExact()
    {
        boolean thrown = Throws(() -> Money.FromDivisor("1", "3", "AUD"), ArithmeticException.class);

        assert thrown : "Expected exact FromDivisor to reject non-terminating division";
    }

    public static void FromDivisorSupportsRounding()
    {
        Money money = Money.FromDivisor("1", "3", "AUD", 2, RoundingMode.HALF_UP);

        assert money.equals(Money.of("0.33", Currencies.AUD)) : "Expected rounded divisor result";
    }

    public static void AddSupportsMatchingCurrency()
    {
        Money result = Money.of("10.00", Currencies.AUD).add(Money.of("5.50", Currencies.AUD));

        assert result.equals(Money.of("15.50", Currencies.AUD)) : "Expected AUD addition";
    }

    public static void AddSupportsMatchingNullCurrency()
    {
        Money result = Money.of("10.00").add(Money.of("5.50"));

        assert result.equals(Money.of("15.50")) : "Expected currency-less addition";
    }

    public static void AddRejectsMismatchedCurrencies()
    {
        boolean thrown = Throws(() -> Money.of("10.00", Currencies.AUD).add(Money.of("5.50", Currencies.USD)), IllegalStateException.class);

        assert thrown : "Expected add to reject AUD + USD without converter";
    }

    public static void AddRejectsNullVsCurrency()
    {
        boolean thrown = Throws(() -> Money.of("10.00", Currencies.AUD).add(Money.of("5.50")), IllegalStateException.class);

        assert thrown : "Expected add to reject AUD + null currency without converter";
    }

    public static void SubtractSupportsMatchingCurrency()
    {
        Money result = Money.of("10.00", Currencies.AUD).subtract(Money.of("4.25", Currencies.AUD));

        assert result.equals(Money.of("5.75", Currencies.AUD)) : "Expected AUD subtraction";
    }

    public static void MultiplyPreservesCurrency()
    {
        Money result = Money.of("2.50", Currencies.AUD).multiply(4);

        assert result.equals(Money.of("10.00", Currencies.AUD)) : "Expected multiplication to preserve AUD";
    }

    public static void RoundUsesExplicitScale()
    {
        Money result = Money.of("1.235", Currencies.AUD).round(2, RoundingMode.HALF_UP);

        assert result.equals(Money.of("1.24", Currencies.AUD)) : "Expected explicit rounding to 2 decimals";
    }

    public static void RoundUsesCurrencyFractionDigits()
    {
        Money result = Money.of("1.235", Currencies.AUD).round(RoundingMode.HALF_UP);

        assert result.equals(Money.of("1.24", Currencies.AUD)) : "Expected AUD rounding to 2 decimals";
    }

    public static void RoundRejectsCurrencylessDefaultScale()
    {
        boolean thrown = Throws(() -> Money.of("1.235").round(RoundingMode.HALF_UP), IllegalStateException.class);

        assert thrown : "Expected currency-less default rounding to fail";
    }

    public static void BlindStripsCurrency()
    {
        Money money = Money.of("3.0", Currencies.USD).blind();

        assert money.equals(Money.of("3.0")) : "Expected blind to strip currency";
    }

    public static void WithCurrencyBlindLabelsValue()
    {
        Money money = Money.of("3.0").withCurrency(Currencies.USD);

        assert money.equals(Money.of("3.0", Currencies.USD)) : "Expected withCurrency to attach USD without changing value";
    }

    public static void EqualityIgnoresBigDecimalScale()
    {
        Money one = Money.of("1.0", Currencies.AUD);
        Money two = Money.of("1.00", Currencies.AUD);

        assert one.equals(two) : "Expected equal numeric values with different scale to be equal";
        assert one.hashCode() == two.hashCode() : "Expected equal money to share hash code";
    }

    public static void ToStringIncludesCurrencyWhenPresent()
    {
        assert "1.25 AUD".equals(Money.of("1.25", Currencies.AUD).toString()) : "Expected currency in toString";
        assert "1.25".equals(Money.of("1.25").toString()) : "Expected no currency in currency-less toString";
    }

    /* Helpers
    --===----
    */

    public static boolean Throws(Runnable runnable, Class<? extends Throwable> expected)
    {
        try
        {
            runnable.run();
            return false;
        }
        catch(Throwable ex)
        {
            return expected.isInstance(ex);
        }
    }
}
