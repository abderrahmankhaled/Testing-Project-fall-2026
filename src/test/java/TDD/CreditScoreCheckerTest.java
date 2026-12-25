package TDD;

import creditCheck.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class CreditScoreCheckerTest {

    private static final double RATIO_TOLERANCE = 0.00001;

    private ClientCreditScoreCheck checker;

    @BeforeEach
    void setUp() {
        checker = new ClientCreditScoreCheck();
    }

    @Test
    void tc01_approvedMaxScore_highBalanceZeroDebt() {
        CreditCheckResult result = checker.checkClientCreditScore(15000.0, 5000.0, 0.0);

        assertEquals(850, result.creditScore());
        assertEquals(0.0, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(3.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("APPROVED", result.status());
    }

    @Test
    void tc02_approvedStrongScore_moderateBalanceLowDebt() {
        CreditCheckResult result = checker.checkClientCreditScore(10000.0, 5000.0, 1000.0);

        assertEquals(750, result.creditScore());
        assertEquals(0.2, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(2.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("APPROVED", result.status());
    }

    @Test
    void tc03_boundaryApprovedFloor_exact700() {
        CreditCheckResult result = checker.checkClientCreditScore(5000.0, 5000.0, 1800.0);

        assertEquals(700, result.creditScore());
        assertEquals(0.36, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(1.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("APPROVED", result.status());
    }

    @Test
    void tc04_boundaryDtiJustAbove036_manualReview() {
        CreditCheckResult result = checker.checkClientCreditScore(15000.0, 5000.0, 1850.0);

        assertEquals(650, result.creditScore());
        assertEquals(0.37, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(3.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("MANUAL_REVIEW", result.status());
    }

    @Test
    void tc05_boundaryManualReviewFloor_exact600() {
        CreditCheckResult result = checker.checkClientCreditScore(5000.0, 5000.0, 2500.0);

        assertEquals(600, result.creditScore());
        assertEquals(0.5, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(1.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("MANUAL_REVIEW", result.status());
    }

    @Test
    void tc06_rejectedLowReserveAt50PercentDti() {
        CreditCheckResult result = checker.checkClientCreditScore(2000.0, 5000.0, 2500.0);

        assertEquals(570, result.creditScore());
        assertEquals(0.5, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(0.4, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("REJECTED", result.status());
    }

    @Test
    void tc07_boundaryDtiJustAbove050_rejected() {
        CreditCheckResult result = checker.checkClientCreditScore(15000.0, 5000.0, 3000.0);

        assertEquals(550, result.creditScore());
        assertEquals(0.6, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(3.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("REJECTED", result.status());
    }

    @Test
    void tc08_boundaryDtiExact100Percent_rejected() {
        CreditCheckResult result = checker.checkClientCreditScore(5000.0, 5000.0, 5000.0);

        assertEquals(500, result.creditScore());
        assertEquals(1.0, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(1.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("REJECTED", result.status());
    }

    @Test
    void tc09_rejectedClampedAtMinimum300() {
        CreditCheckResult result = checker.checkClientCreditScore(0.0, 5000.0, 6000.0);

        assertEquals(300, result.creditScore());
        assertEquals(1.2, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(0.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("REJECTED", result.status());
    }

    @Test
    void tc10_boundaryZeroBalanceWithLowDebt_exact700() {
        CreditCheckResult result = checker.checkClientCreditScore(0.0, 5000.0, 1000.0);

        assertEquals(700, result.creditScore());
        assertEquals(0.2, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(0.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("APPROVED", result.status());
    }

    @Test
    void tc11_boundaryJustAboveZeroBalance_adds20Points() {
        CreditCheckResult result = checker.checkClientCreditScore(1.0, 5000.0, 1000.0);

        assertEquals(720, result.creditScore());
        assertEquals(0.2, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(0.0002, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("APPROVED", result.status());
    }

    @Test
    void tc12_boundaryDtiJustAbove020_reducesTo50Adjustment() {
        CreditCheckResult result = checker.checkClientCreditScore(5000.0, 5000.0, 1050.0);

        assertEquals(700, result.creditScore());
        assertEquals(0.21, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(1.0, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("APPROVED", result.status());
    }

    @Test
    void tc13_invalidNegativeCurrentBalance_throwsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> checker.checkClientCreditScore(-1.0, 5000.0, 1000.0)
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -500.0})
    void tc14_invalidZeroOrNegativeMonthlyIncome_throwsException(double badIncome) {
        assertThrows(
                IllegalArgumentException.class,
                () -> checker.checkClientCreditScore(5000.0, badIncome, 1000.0)
        );
    }

    @Test
    void tc15_invalidNegativeDebt_throwsException() {
        assertThrows(
                IllegalArgumentException.class,
                () -> checker.checkClientCreditScore(5000.0, 5000.0, -100.0)
        );
    }

    @ParameterizedTest
    @ValueSource(doubles = {Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY})
    void tc16_invalidNonFiniteInputs_throwsException(double badValue) {
        assertThrows(
                IllegalArgumentException.class,
                () -> checker.checkClientCreditScore(badValue, 5000.0, 1000.0)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> checker.checkClientCreditScore(5000.0, badValue, 1000.0)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> checker.checkClientCreditScore(5000.0, 5000.0, badValue)
        );
    }

    @Test
    void tc17_roundingRatiosToFourDecimals() {
        CreditCheckResult result = checker.checkClientCreditScore(5000.0, 6000.0, 1000.0);

        assertEquals(720, result.creditScore());
        assertEquals(0.1667, result.dtiRatio(), RATIO_TOLERANCE);
        assertEquals(0.8333, result.balanceRatio(), RATIO_TOLERANCE);
        assertEquals("APPROVED", result.status());
    }
}
