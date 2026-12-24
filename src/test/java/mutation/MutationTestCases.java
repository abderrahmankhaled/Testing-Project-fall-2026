package mutation;

import app.Account;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MutationTestCases {
    @Test
    void ValidDepositTestCase(){
        Account acc = new Account(1000,"Verified");

        assertTrue(acc.deposit(100));
    }

    @Test
    void ValidWithdrawTestCase(){
        Account acc = new Account(1000,"Verified");

        assertTrue(acc.withdraw(100));
    }

    @Test
    void ZeroDepositTestCase(){
        Account acc = new Account(1000,"Verified");

        assertFalse(acc.deposit(0));
    }

    @Test
    void NegativeDepositTestCase(){
        Account acc = new Account(1000,"Verified");

        assertFalse(acc.deposit(-50));
    }

    @Test
    void GreaterWithdrawTestCase(){
        Account acc = new Account(1000,"Verified");

        assertFalse(acc.withdraw(1500));
    }

    @Test
    void SuspendedWithdrawTestCase(){
        Account acc = new Account(1000,"Suspended");

        assertFalse(acc.withdraw(100));
    }

    @Test
    void ClosedDepositTestCase(){
        Account acc = new Account(1000,"Closed");

        assertFalse(acc.deposit(100));
    }

    @Test
    void ClosedWithdrawTestCase(){
        Account acc = new Account(1000,"Closed");

        assertFalse(acc.withdraw(100));
    }

    @Test
    void EqualWithdrawTestCase(){
        Account acc = new Account(1000,"Verified");

        assertTrue(acc.withdraw(1000));
    }

    @Test
    void BalanceAfterDepositTestCase(){
        Account acc = new Account(1000,"Verified");

        acc.deposit(100);

        assertEquals(1100, acc.getBalance());
    }

    @Test
    void BalanceAfterWithdrawTestCase(){
        Account acc = new Account(1000,"Verified");

        acc.withdraw(100);

        assertEquals(900, acc.getBalance());
    }
}
