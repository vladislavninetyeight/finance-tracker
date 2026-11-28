package budget.core.usecase.report;

import budget.core.contracts.ReportGateway;
import budget.core.entity.Wallet;

public class ExportWallet {
    private final ReportGateway reportGateway;

    public ExportWallet(ReportGateway reportGateway) {
        this.reportGateway = reportGateway;
    }

    public void execute(Wallet wallet, String format, String path) {
        reportGateway.export(wallet, format, path);
    }
}
