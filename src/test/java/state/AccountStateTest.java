package state;

import app.Account;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccountStateTest {

    // ---------------- STATE COVERAGE (4/4 states) ----------------
    // ST01 // Unverified -> Verify -> Verified // covers Unverified & Verified
        // not implemented in sample Account.java

    // ST08 // Verified -> Violation -> Suspended // covers Suspended
        // not implemented in sample Account.java

    // ST11 // Suspended -> AdminAction -> Closed // covers Closed
        // not implemented in sample Account.java


    // ---------------- EVENT COVERAGE (8/8 events) ----------------
    // ST01 // Unverified -> Verify -> Verified // covers Verify
        // not implemented in sample Account.java

    // ST08 // Verified -> Violation -> Suspended // covers Violation
        // not implemented in sample Account.java

    // ST10 // Suspended -> Appeal -> Verified // covers Appeal
        // not implemented in sample Account.java

    // ST09 // Verified -> AdminAction -> Closed // covers AdminAction
        // not implemented in sample Account.java

    // ST06 // Verified -> Deposit(100) // covers Deposit
        // should succeed
    @Test
    void st06_verified_deposit_succeeds() {
        Account acc = new Account(100.0, "Verified");
        assertTrue(acc.deposit(100.0));
        assertEquals(200.0, acc.getBalance(), 0.001);
    }

    // ST07 // Verified -> Withdraw(50) // covers Withdraw
        // should succeed
    @Test
    void st07_verified_withdraw_succeeds() {
        Account acc = new Account(100.0, "Verified");
        assertTrue(acc.withdraw(50.0));
        assertEquals(50.0, acc.getBalance(), 0.001);
    }

    // ST14 // Suspended -> Transfer(50) // covers Transfer
        // not implemented in sample Account.java

    // ST18 // Suspended / Closed -> View Statement // covers View Statement
        // not implemented in sample Account.java


    // ---------------- TRANSITION COVERAGE: VALID ----------------
    // ST01 // Unverified -> Verify -> Verified
        // not implemented in sample Account.java

    // ST02 // Unverified -> Violation -> Suspended
        // not implemented in sample Account.java

    // ST03 // Unverified -> AdminAction -> Closed
        // not implemented in sample Account.java

    // ST06 // Verified -> Deposit(100) -> Verified
        // covered by st06_verified_deposit_succeeds() above

    // ST07 // Verified -> Withdraw(50) -> Verified
        // covered by st07_verified_withdraw_succeeds() above

    // ST08 // Verified -> Violation -> Suspended
        // not implemented in sample Account.java

    // ST09 // Verified -> AdminAction -> Closed
        // not implemented in sample Account.java

    // ST10 // Suspended -> Appeal -> Verified
        // not implemented in sample Account.java

    // ST11 // Suspended -> AdminAction -> Closed
        // not implemented in sample Account.java

    // ST18 // Suspended / Closed -> View Statement -> Same state
        // not implemented in sample Account.java


    // ---------------- TRANSITION COVERAGE: ILLEGAL / BLOCKED ----------------
    // ST04 // Unverified -> Appeal -> Unverified // Illegal / rejected
        // not implemented in sample Account.java

    // ST05 // Unverified -> Deposit(100) / Withdraw(50)
        // should fail (EXPECTED TO FAIL: no "Unverified" check)
    @Test
    void st05_unverified_depositAndWithdraw_shouldFail() {
        Account acc = new Account(100.0, "Unverified");
        assertFalse(acc.deposit(100.0), "Spec expects Unverified deposit to fail");
        assertFalse(acc.withdraw(50.0), "Spec expects Unverified withdraw to fail");
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // ST12 // Suspended -> Withdraw(50)
        // should fail
    @Test
    void st12_suspended_withdraw_fails() {
        Account acc = new Account(100.0, "Suspended");
        assertFalse(acc.withdraw(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // ST13 // Suspended -> Deposit(50)
        // should fail (EXPECTED TO FAIL: deposit() only checks "Closed")
    @Test
    void st13_suspended_deposit_shouldFail() {
        Account acc = new Account(100.0, "Suspended");
        assertFalse(acc.deposit(50.0), "Spec says Suspended is View only, but code allows deposit()");
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // ST14 // Suspended -> Transfer(50) // blocked
        // not implemented in sample Account.java

    // ST15 // Closed -> Deposit(50)
        // should fail
    @Test
    void st15_closed_deposit_fails() {
        Account acc = new Account(100.0, "Closed");
        assertFalse(acc.deposit(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // ST16 // Closed -> Withdraw(50)
        // should fail
    @Test
    void st16_closed_withdraw_fails() {
        Account acc = new Account(100.0, "Closed");
        assertFalse(acc.withdraw(50.0));
        assertEquals(100.0, acc.getBalance(), 0.001);
    }

    // ST17 // Closed -> Appeal -> Closed // Illegal / rejected
        // not implemented in sample Account.java
}