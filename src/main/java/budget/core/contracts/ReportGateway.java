package budget.core.contracts;

import budget.core.entity.Wallet;

public interface ReportGateway {
    void export(Wallet wallet, String format, String path);

    Wallet importFrom(Wallet current, String format, String path);
}
