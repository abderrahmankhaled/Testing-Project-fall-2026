package creditCheck;

public record CreditCheckResult (
        int creditScore,
        double dtiRatio,
        double balanceRatio,
        String status
) {}
