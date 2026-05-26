package dev.ramar.money;

import java.util.Currency;

/// Common `Currency` constants and helpers.
///
/// Java provides `java.util.Currency`, but it does not provide constants like
/// `Currency.USD`. This class fills that convenience gap while still returning
/// normal JDK `Currency` instances.
public final class Currencies
{
    public static final Currency AUD = Currency.getInstance("AUD");
    public static final Currency USD = Currency.getInstance("USD");
    public static final Currency EUR = Currency.getInstance("EUR");
    public static final Currency GBP = Currency.getInstance("GBP");
    public static final Currency CAD = Currency.getInstance("CAD");
    public static final Currency NZD = Currency.getInstance("NZD");
    public static final Currency JPY = Currency.getInstance("JPY");

    private Currencies()
    {}

    /// Gets a JDK `Currency` by ISO 4217 currency code.
    ///
    /// @param currencyCode ISO 4217 currency code, such as `AUD` or `USD`.
    /// @return Matching JDK currency.
    public static Currency Get(String currencyCode)
    {
        if( currencyCode == null )
            return null;

        return Currency.getInstance(currencyCode);
    }

    /// Lowercase alias for `Get`, matching the style of Java time factories.
    ///
    /// @param currencyCode ISO 4217 currency code, such as `AUD` or `USD`.
    /// @return Matching JDK currency.
    public static Currency get(String currencyCode)
    {
        return Get(currencyCode);
    }
}
