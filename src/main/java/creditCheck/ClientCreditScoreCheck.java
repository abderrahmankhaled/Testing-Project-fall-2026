package creditCheck;

public class ClientCreditScoreCheck {

    public CreditCheckResult checkClientCreditScore(
            double currentBalance,
            double monthlyIncome,
            double debt
    ) {
        if (!Double.isFinite(currentBalance) || !Double.isFinite(monthlyIncome) || !Double.isFinite(debt)
                || currentBalance < 0 || monthlyIncome <= 0 || debt < 0) {
            throw new IllegalArgumentException(
                    "Inputs must be finite, with balance and debt >= 0 and income > 0."
            );
        }

        double roundedDti = Math.round((debt / monthlyIncome) * 10000.0) / 10000.0; //round to 4 decimal places
        double roundedBalance = Math.round((currentBalance / monthlyIncome) * 10000.0) / 10000.0; //round to 4 decimal places

        int score = getScore(roundedBalance, roundedDti);

        if (score >= 700) {
            return new CreditCheckResult(
                    score, roundedDti, roundedBalance, "APPROVED"
            );
        } else if (score >= 600) {
            return new CreditCheckResult(
                    score, roundedDti, roundedBalance, "MANUAL_REVIEW"
            );
        } else {
            return new CreditCheckResult(
                    score, roundedDti, roundedBalance, "REJECTED"
            );
        }
    }

    private static int getScore(double balanceRatio, double dtiRatio) {
        int score = 600;

        if (balanceRatio >= 3.0) {
            score += 100;
        } else if (balanceRatio >= 1.0) {
            score += 50;
        } else if (balanceRatio > 0.0) {
            score += 20;
        }

        if (dtiRatio == 0.0) {
            score += 150;
        } else if (dtiRatio <= 0.20) {
            score += 100;
        } else if (dtiRatio <= 0.36) {
            score += 50;
        } else if (dtiRatio <= 0.50) {
            score -= 50;
        } else if (dtiRatio <= 1.00) {
            score -= 150;
        } else {
            score -= 350;
        }

        score = Math.clamp(score, 300, 850);
        return score;
    }
}
