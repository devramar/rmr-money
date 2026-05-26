package dev.ramar.money;

import java.util.Currency;

/// Converts `Money` values into a requested target currency.
///
/// Implementations decide where exchange rates come from, whether null-currency
/// input is allowed, and how rounding should be handled.
public interface CurrencyConverter
{
    /// Converts `money` into `currency`.
    ///
    /// A `null` target currency means the caller is requesting a currency-less
    /// value. Implementations may either support that or throw.
    ///
    /// @param money Source money value.
    /// @param currency Target currency, or `null` for currency-less output.
    /// @return Converted money value.
    public Money convert(Money money, Currency currency);
}
