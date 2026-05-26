package test.ramar.money;

import dev.ramar.money.*;
import dev.ramar.test.*;

import java.util.Currency;

public class ConversionTests
{
    public static final TestExecutor EXECUTOR = TestUtil.Build("test.ramar.money",
        ConversionTests::CurrenciesProvidesConvenienceConstants,
        ConversionTests::ConverterCanAttachCurrencyToCurrencylessMoney,
        ConversionTests::AddWithConverterConvertsOtherIntoThisCurrency,
        ConversionTests::AddWithConverterSupportsCurrencylessTarget,
        ConversionTests::AddWithConverterRejectsBadConverterOutput,
        ConversionTests::SubtractWithConverterConvertsOtherIntoThisCurrency
    );

    public static void main(String... args)
    {
        TestUtil.Test(ConversionTests.class);
    }

    /* Tests
    --===---
    */

    public static void CurrenciesProvidesConvenienceConstants()
    {
        Currency usd = Currencies.USD;

        assert usd.equals(Currency.getInstance("USD")) : "Expected Currencies.USD to match JDK USD";
        assert Currencies.Get("AUD").equals(Currencies.AUD) : "Expected Currencies.Get(AUD)";
        assert Currencies.get("USD").equals(Currencies.USD) : "Expected lowercase Currencies.get(USD)";
    }

    public static void ConverterCanAttachCurrencyToCurrencylessMoney()
    {
        CurrencyConverter converter = (money, currency) -> money.withCurrency(currency);

        Money nullCurrency = Money.of("3.0");
        Money usd = converter.convert(nullCurrency, Currencies.USD);

        assert usd.equals(Money.of("3.0", Currencies.USD)) : "Expected converter to attach USD";
    }

    public static void AddWithConverterConvertsOtherIntoThisCurrency()
    {
        CurrencyConverter converter = (money, currency) -> money.withCurrency(currency);

        Money result = Money.of("10.00", Currencies.AUD).add(Money.of("5.00", Currencies.USD), converter);

        assert result.equals(Money.of("15.00", Currencies.AUD)) : "Expected blind converted USD to add as AUD";
    }

    public static void AddWithConverterSupportsCurrencylessTarget()
    {
        CurrencyConverter converter = (money, currency) -> money.withCurrency(currency);

        Money result = Money.of("10.00").add(Money.of("5.00", Currencies.USD), converter);

        assert result.equals(Money.of("15.00")) : "Expected converter to strip other currency for currency-less target";
    }

    public static void AddWithConverterRejectsBadConverterOutput()
    {
        CurrencyConverter converter = (money, currency) -> money.withCurrency(Currencies.USD);

        boolean thrown = MoneyTests.Throws(() -> Money.of("10.00", Currencies.AUD).add(Money.of("5.00", Currencies.USD), converter), IllegalStateException.class);

        assert thrown : "Expected add to reject converter output with wrong currency";
    }

    public static void SubtractWithConverterConvertsOtherIntoThisCurrency()
    {
        CurrencyConverter converter = (money, currency) -> money.withCurrency(currency);

        Money result = Money.of("10.00", Currencies.AUD).subtract(Money.of("5.00", Currencies.USD), converter);

        assert result.equals(Money.of("5.00", Currencies.AUD)) : "Expected blind converted USD subtraction as AUD";
    }
}
