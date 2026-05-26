package test.ramar.money;

import dev.ramar.test.*;

public class Main
{
    public static final TestExecutor EXECUTOR = TestExecutor.Combine("test.ramar.money",
        MoneyTests.EXECUTOR,
        ConversionTests.EXECUTOR
    );

    public static void main(String... args)
    {
        TestUtil.Test(Main.class);
    }
}
