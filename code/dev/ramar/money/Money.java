package dev.ramar.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/// Immutable money value with an optional currency.
///
/// `Money` stores a decimal value and a nullable JDK `Currency`. A `null`
/// currency represents currency-less money, useful for values that should not
/// yet be tied to a currency or for blind arithmetic.
public final class Money
{
    private final BigDecimal value;
    private final Currency currency;

    private Money(BigDecimal value, Currency currency)
    {
        if( value == null )
            throw new IllegalArgumentException("value cannot be null");

        this.value = value;
        this.currency = currency;
    }

    /* Factories
    --===----------
    */


    /// Creates a currency-less $0.00 money.
    ///
    /// @return New money instance.
    public static Money Zero()
    {
        return Money.Of("0", (Currency)null);
    }


    /// Creates a $0.00 money from a currency.
    ///
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money Zero(Currency currency)
    {
        return Money.Of("0", currency);
    }

    /// Creates a $0.00 money from a currency code.
    ///
    /// @param currencyCode ISO 4217 currency code, or `null` for currency-less money.
    /// @return New money instance.
    public static Money Zero(String currencyCode)
    {
        return Money.Of("0", Currencies.Get(currencyCode));
    }

    /// Creates currency-less money.
    ///
    /// @param value Decimal money value.
    /// @return New money instance.
    public static Money Of(BigDecimal value)
    {
        return new Money(value, null);
    }

    /// Creates money with a currency.
    ///
    /// @param value Decimal money value.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money Of(BigDecimal value, Currency currency)
    {
        return new Money(value, currency);
    }

    /// Creates currency-less money from a clean decimal string.
    ///
    /// @param value Decimal string.
    /// @return New money instance.
    public static Money Of(String value)
    {
        return Money.Of(new BigDecimal(value));
    }

    /// Creates money from a clean decimal string and currency.
    ///
    /// @param value Decimal string.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money Of(String value, Currency currency)
    {
        return Money.Of(new BigDecimal(value), currency);
    }

    /// Creates money from a clean decimal string and currency code.
    ///
    /// @param value Decimal string.
    /// @param currencyCode ISO 4217 currency code, or `null` for currency-less money.
    /// @return New money instance.
    public static Money Of(String value, String currencyCode)
    {
        return Money.Of(value, Currencies.Get(currencyCode));
    }

    /// Creates currency-less money from an integer value.
    ///
    /// @param value Whole money value.
    /// @return New money instance.
    public static Money Of(int value)
    {
        return Money.Of(BigDecimal.valueOf(value));
    }

    /// Creates money from an integer value and currency.
    ///
    /// @param value Whole money value.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money Of(int value, Currency currency)
    {
        return Money.Of(BigDecimal.valueOf(value), currency);
    }

    /// Creates currency-less money from a long value.
    ///
    /// @param value Whole money value.
    /// @return New money instance.
    public static Money Of(long value)
    {
        return Money.Of(BigDecimal.valueOf(value));
    }

    /// Creates money from a long value and currency.
    ///
    /// @param value Whole money value.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money Of(long value, Currency currency)
    {
        return Money.Of(BigDecimal.valueOf(value), currency);
    }

    /// Lowercase alias for `Of`, matching the style of Java time factories.
    ///
    /// @param value Decimal money value.
    /// @return New money instance.
    public static Money of(BigDecimal value)
    {
        return Money.Of(value);
    }

    /// Lowercase alias for `Of`, matching the style of Java time factories.
    ///
    /// @param value Decimal money value.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money of(BigDecimal value, Currency currency)
    {
        return Money.Of(value, currency);
    }

    /// Lowercase alias for `Of`, matching the style of Java time factories.
    ///
    /// @param value Decimal string.
    /// @return New money instance.
    public static Money of(String value)
    {
        return Money.Of(value);
    }

    /// Lowercase alias for `Of`, matching the style of Java time factories.
    ///
    /// @param value Decimal string.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money of(String value, Currency currency)
    {
        return Money.Of(value, currency);
    }

    /// Lowercase alias for `Of`, matching the style of Java time factories.
    ///
    /// @param value Decimal string.
    /// @param currencyCode ISO 4217 currency code, or `null` for currency-less money.
    /// @return New money instance.
    public static Money of(String value, String currencyCode)
    {
        return Money.Of(value, currencyCode);
    }

    /// Lowercase alias for `Of`, matching the style of Java time factories.
    ///
    /// @param value Whole money value.
    /// @return New money instance.
    public static Money of(int value)
    {
        return Money.Of(value);
    }

    /// Lowercase alias for `Of`, matching the style of Java time factories.
    ///
    /// @param value Whole money value.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money of(int value, Currency currency)
    {
        return Money.Of(value, currency);
    }

    /// Lowercase alias for `Of`, matching the style of Java time factories.
    ///
    /// @param value Whole money value.
    /// @return New money instance.
    public static Money of(long value)
    {
        return Money.Of(value);
    }

    /// Lowercase alias for `Of`, matching the style of Java time factories.
    ///
    /// @param value Whole money value.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money of(long value, Currency currency)
    {
        return Money.Of(value, currency);
    }

    /* Divisor factories
    --===------------------
    */

    /// Creates currency-less money by dividing `amount` by `divisor` exactly.
    ///
    /// @param amount Raw amount string.
    /// @param divisor Divisor string.
    /// @return New money instance.
    public static Money FromDivisor(String amount, String divisor)
    {
        return Money.FromDivisor(amount, divisor, (Currency) null);
    }

    /// Creates money by dividing `amount` by `divisor` exactly.
    ///
    /// @param amount Raw amount string.
    /// @param divisor Divisor string.
    /// @param currencyCode ISO 4217 currency code, or `null` for currency-less money.
    /// @return New money instance.
    public static Money FromDivisor(String amount, String divisor, String currencyCode)
    {
        return Money.FromDivisor(amount, divisor, Currencies.Get(currencyCode));
    }

    /// Creates money by dividing `amount` by `divisor` exactly.
    ///
    /// @param amount Raw amount string.
    /// @param divisor Divisor string.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @return New money instance.
    public static Money FromDivisor(String amount, String divisor, Currency currency)
    {
        BigDecimal rawAmount = new BigDecimal(amount);
        BigDecimal rawDivisor = new BigDecimal(divisor);

        return Money.Of(rawAmount.divide(rawDivisor), currency);
    }

    /// Creates currency-less money by dividing `amount` by `divisor` with rounding.
    ///
    /// @param amount Raw amount string.
    /// @param divisor Divisor string.
    /// @param scale Decimal scale for the result.
    /// @param roundingMode Rounding mode for non-terminating division.
    /// @return New money instance.
    public static Money FromDivisor(String amount, String divisor, int scale, RoundingMode roundingMode)
    {
        return Money.FromDivisor(amount, divisor, (Currency) null, scale, roundingMode);
    }

    /// Creates money by dividing `amount` by `divisor` with rounding.
    ///
    /// @param amount Raw amount string.
    /// @param divisor Divisor string.
    /// @param currencyCode ISO 4217 currency code, or `null` for currency-less money.
    /// @param scale Decimal scale for the result.
    /// @param roundingMode Rounding mode for non-terminating division.
    /// @return New money instance.
    public static Money FromDivisor(String amount, String divisor, String currencyCode, int scale, RoundingMode roundingMode)
    {
        return Money.FromDivisor(amount, divisor, Currencies.Get(currencyCode), scale, roundingMode);
    }

    /// Creates money by dividing `amount` by `divisor` with rounding.
    ///
    /// @param amount Raw amount string.
    /// @param divisor Divisor string.
    /// @param currency JDK currency, or `null` for currency-less money.
    /// @param scale Decimal scale for the result.
    /// @param roundingMode Rounding mode for non-terminating division.
    /// @return New money instance.
    public static Money FromDivisor(String amount, String divisor, Currency currency, int scale, RoundingMode roundingMode)
    {
        BigDecimal rawAmount = new BigDecimal(amount);
        BigDecimal rawDivisor = new BigDecimal(divisor);

        return Money.Of(rawAmount.divide(rawDivisor, scale, roundingMode), currency);
    }



    /* Accessors
    --===----------
    */

    /// Gets the decimal money value.
    ///
    /// @return Decimal money value.
    public BigDecimal value()
    {
        return this.value;
    }

    /// Gets the currency.
    ///
    /// @return JDK currency, or `null` when currency-less.
    public Currency currency()
    {
        return this.currency;
    }

    /// Gets the ISO 4217 currency code.
    ///
    /// @return Currency code, or `null` when currency-less.
    public String currencyCode()
    {
        if( this.currency == null )
            return null;

        return this.currency.getCurrencyCode();
    }

    /// Checks whether this money has a currency.
    ///
    /// @return `true` when a currency is attached.
    public boolean hasCurrency()
    {
        return this.currency != null;
    }

    /* Arithmetic
    --===-----------
    */

    /// Adds money with exactly matching currency state.
    ///
    /// Currency state must match, including `null`. Use the converter overload when
    /// currency conversion should be allowed.
    ///
    /// @param other Money to add.
    /// @return Sum.
    public Money add(Money other)
    {
        this.requireMatchingCurrency(other, "add");

        return Money.Of(this.value.add(other.value), this.currency);
    }

    /// Adds money after converting `other` into this money's currency.
    ///
    /// @param other Money to add.
    /// @param converter Converter used for `other`.
    /// @return Sum.
    public Money add(Money other, CurrencyConverter converter)
    {
        if( other == null )
            throw new IllegalArgumentException("other cannot be null");

        if( converter == null )
            throw new IllegalArgumentException("converter cannot be null");

        Money converted = converter.convert(other, this.currency);

        return this.add(converted);
    }

    /// Subtracts money with exactly matching currency state.
    ///
    /// @param other Money to subtract.
    /// @return Difference.
    public Money subtract(Money other)
    {
        this.requireMatchingCurrency(other, "subtract");

        return Money.Of(this.value.subtract(other.value), this.currency);
    }

    /// Subtracts money after converting `other` into this money's currency.
    ///
    /// @param other Money to subtract.
    /// @param converter Converter used for `other`.
    /// @return Difference.
    public Money subtract(Money other, CurrencyConverter converter)
    {
        if( other == null )
            throw new IllegalArgumentException("other cannot be null");

        if( converter == null )
            throw new IllegalArgumentException("converter cannot be null");

        Money converted = converter.convert(other, this.currency);

        return this.subtract(converted);
    }

    /// Multiplies this money value.
    ///
    /// @param multiplier Decimal multiplier.
    /// @return Product.
    public Money multiply(BigDecimal multiplier)
    {
        if( multiplier == null )
            throw new IllegalArgumentException("multiplier cannot be null");

        return Money.Of(this.value.multiply(multiplier), this.currency);
    }

    /// Multiplies this money value.
    ///
    /// @param multiplier Whole-number multiplier.
    /// @return Product.
    public Money multiply(int multiplier)
    {
        return this.multiply(BigDecimal.valueOf(multiplier));
    }

    /// Multiplies this money value.
    ///
    /// @param multiplier Whole-number multiplier.
    /// @return Product.
    public Money multiply(long multiplier)
    {
        return this.multiply(BigDecimal.valueOf(multiplier));
    }

    /// Rounds this money value to a specific scale.
    ///
    /// @param scale Decimal scale for the result.
    /// @param roundingMode Rounding mode.
    /// @return Rounded money.
    public Money round(int scale, RoundingMode roundingMode)
    {
        return Money.Of(this.value.setScale(scale, roundingMode), this.currency);
    }

    /// Rounds this money value to the currency's default fraction digits.
    ///
    /// Currency-less money cannot use this method because no default fraction digits
    /// are known.
    ///
    /// @param roundingMode Rounding mode.
    /// @return Rounded money.
    public Money round(RoundingMode roundingMode)
    {
        if( this.currency == null )
            throw new IllegalStateException("Cannot round to currency fraction digits without a currency");

        return this.round(this.currency.getDefaultFractionDigits(), roundingMode);
    }

    /* Currency labels
    --===----------------
    */

    /// Returns the same value with a different currency label.
    ///
    /// This is a blind label change. It does not perform exchange-rate conversion.
    ///
    /// @param currency New currency, or `null` for currency-less money.
    /// @return New money instance.
    public Money withCurrency(Currency currency)
    {
        return Money.Of(this.value, currency);
    }

    /// Returns the same value with a different currency label.
    ///
    /// This is a blind label change. It does not perform exchange-rate conversion.
    ///
    /// @param currencyCode ISO 4217 currency code, or `null` for currency-less money.
    /// @return New money instance.
    public Money withCurrency(String currencyCode)
    {
        return this.withCurrency(Currencies.Get(currencyCode));
    }

    /// Returns the same value without a currency label.
    ///
    /// @return Currency-less money instance.
    public Money blind()
    {
        return this.withCurrency((Currency) null);
    }

    /// Alias for `blind`.
    ///
    /// @return Currency-less money instance.
    public Money strip()
    {
        return this.blind();
    }

    /* Object
    --===-------
    */

    @Override
    public boolean equals(Object other)
    {
        if( this == other )
            return true;

        if( !(other instanceof Money) )
            return false;

        Money money = (Money) other;

        return this.value.compareTo(money.value) == 0
            && Objects.equals(this.currency, money.currency)
        ;
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(this.value.stripTrailingZeros(), this.currency);
    }

    @Override
    public String toString()
    {
        if( this.currency == null )
            return this.value.toPlainString();

        return this.value.toPlainString() + " " + this.currency.getCurrencyCode();
    }

    private void requireMatchingCurrency(Money other, String operation)
    {
        if( other == null )
            throw new IllegalArgumentException("other cannot be null");

        if( Objects.equals(this.currency, other.currency) )
            return;

        throw new IllegalStateException(
            "Cannot " + operation + " money with different currencies: "
                + this.currencyCode() + " vs " + other.currencyCode()
        );
    }
}
