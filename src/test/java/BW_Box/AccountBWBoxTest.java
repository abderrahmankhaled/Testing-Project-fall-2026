package BW_Box;

import app.Account;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


class AccountBWBoxTest {


    // ---------- Equivalence partitioning ----------

    // Negative deposit is invalid
    @Test
    void deposit_negative_fails() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.deposit(-100.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Withdraw within the balance
    @Test
    void withdraw_withinBalance_succeeds() {
        Account acc = new Account(100.0, "Verified");
        assertTrue(acc.withdraw(50.0));
        assertEquals(50.0, acc.getBalance(), 0.001);
    }

    // Overdraft prevention
    @Test
    void withdraw_overdraft_fails() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.withdraw(500.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Valid deposit
    @Test
    void deposit_positive_succeeds() {
        Account acc = new Account(100.0, "Verified");
        assertTrue(acc.deposit(50.0));
        assertEquals(150.0, acc.getBalance(), 0.001);
    }

    // Negative withdraw is invalid (assumption)
    @Test
    void withdraw_negative_shouldFail() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.withdraw(-50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Suspended is view only
    @Test
    void suspended_deposit_shouldFail() {
        Account acc = new Account(100.0, "Suspended");
        assertFalse(acc.deposit(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Suspended is view only
    @Test
    void suspended_withdraw_fails() {
        Account acc = new Account(100.0, "Suspended");
        assertFalse(acc.withdraw(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Closed is view only
    @Test
    void closed_deposit_fails() {
        Account acc = new Account(100.0, "Closed");
        assertFalse(acc.deposit(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Closed is view only
    @Test
    void closed_withdraw_fails() {
        Account acc = new Account(100.0, "Closed");
        assertFalse(acc.withdraw(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Unverified cannot deposit (assumption)
    @Test
    void unverified_deposit_shouldFail() {
        Account acc = new Account(100.0, "Unverified");
        assertFalse(acc.deposit(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Unverified cannot withdraw (assumption)
    @Test
    void unverified_withdraw_shouldFail() {
        Account acc = new Account(100.0, "Unverified");
        assertFalse(acc.withdraw(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // ---------- Boundary value analysis: deposit around 0 ----------

    // Just below 0
    @Test
    void deposit_justBelowZero_fails() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.deposit(-0.01));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Exactly 0
    @Test
    void deposit_zero_fails() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.deposit(0.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Just above 0
    @Test
    void deposit_justAboveZero_succeeds() {
        Account acc = new Account(100.0, "Verified");
        assertTrue(acc.deposit(0.01));
        assertEquals(100.01, acc.getBalance(), 0.001);
    }

    // ---------- Boundary value analysis: withdraw around 0 ----------

    // Just below 0 (assumption)
    @Test
    void withdraw_justBelowZero_shouldFail() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.withdraw(-0.01));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Exactly 0 (assumption)
    @Test
    void withdraw_zero_shouldFail() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.withdraw(0.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Just above 0
    @Test
    void withdraw_justAboveZero_succeeds() {
        Account acc = new Account(100.0, "Verified");
        assertTrue(acc.withdraw(0.01));
        assertEquals(99.99, acc.getBalance(), 0.001);
    }

    // ---------- Boundary value analysis: withdraw around the balance ----------

    // Just below the balance
    @Test
    void withdraw_justBelowBalance_succeeds() {
        Account acc = new Account(100.0, "Verified");
        assertTrue(acc.withdraw(99.99));
        assertEquals(0.01, acc.getBalance(), 0.001);
    }

    // Exactly the balance
    @Test
    void withdraw_exactBalance_succeeds() {
        Account acc = new Account(100.0, "Verified");
        assertTrue(acc.withdraw(100.0));
        assertEquals(0.0, acc.getBalance(), 0.001);
    }

    // Just above the balance
    @Test
    void withdraw_justAboveBalance_fails() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.withdraw(100.01));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }


    // ---------- deposit() paths ----------

    // Covers D1 true: D2 is never evaluated
    @Test
    void deposit_D1true() {
        Account acc = new Account(100.0, "Closed");
        assertFalse(acc.deposit(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Covers D1 false, D2 true: amount is rejected
    @Test
    void deposit_D1false_D2true() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.deposit(-1.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Covers D1 false, D2 false: balance is updated
    @Test
    void deposit_D1false_D2false() {
        Account acc = new Account(100.0, "Verified");
        assertTrue(acc.deposit(25.0));
        assertEquals(125.0, acc.getBalance(), 0.001);
    }

    // ---------- withdraw() paths ----------

    // Covers W1 true: W2 and W3 are never evaluated
    @Test
    void withdraw_W1true() {
        Account acc = new Account(100.0, "Closed");
        assertFalse(acc.withdraw(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Covers W1 false, W2 true: W3 is never evaluated
    @Test
    void withdraw_W1false_W2true() {
        Account acc = new Account(100.0, "Suspended");
        assertFalse(acc.withdraw(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Covers W1 false, W2 false, W3 true: overdraft is rejected
    @Test
    void withdraw_W1false_W2false_W3true() {
        Account acc = new Account(100.0, "Verified");
        assertFalse(acc.withdraw(150.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // Covers W1 false, W2 false, W3 false: balance is updated
    @Test
    void withdraw_allFalse() {
        Account acc = new Account(100.0, "Verified");
        acc.setStatus("Verified"); //just for the coverage
        assertTrue(acc.withdraw(30.0));
        assertEquals(70.0, acc.getBalance(), 0.001);
    }
}
