package budget.core.usecase.report;

import budget.core.contracts.ReportGateway;
import budget.core.contracts.WalletGateway;
import budget.core.entity.Wallet;

public class ImportWallet {
    private final ReportGateway reportGateway;
    private final WalletGateway walletGateway;

    public ImportWallet(ReportGateway reportGateway, WalletGateway walletGateway) {
        this.reportGateway = reportGateway;
        this.walletGateway = walletGateway;
    }

    public Wallet execute(Wallet current, String format, String path) {
        Wallet imported = reportGateway.importFrom(current, format, path);
        walletGateway.save(imported);
        return imported;
    }
}
