package budget.cli;

import budget.core.contracts.ReportGateway;
import budget.core.contracts.UserGateway;
import budget.core.contracts.WalletGateway;
import budget.core.service.BudgetAlertService;
import budget.core.service.PasswordHasher;
import budget.core.usecase.auth.LoginUser;
import budget.core.usecase.auth.RegisterUser;
import budget.core.usecase.auth.SaveWallet;
import budget.core.usecase.report.ExportWallet;
import budget.core.usecase.report.GetStats;
import budget.core.usecase.report.ImportWallet;
import budget.core.usecase.wallet.AddCategory;
import budget.core.usecase.wallet.AddOperation;
import budget.core.usecase.wallet.RenameCategory;
import budget.core.usecase.wallet.SetBudget;

public class AppServices {
    public final RegisterUser registerUser;
    public final LoginUser loginUser;
    public final SaveWallet saveWallet;
    public final AddOperation addOperation;
    public final AddCategory addCategory;
    public final RenameCategory renameCategory;
    public final SetBudget setBudget;
    public final GetStats getStats;
    public final ExportWallet exportWallet;
    public final ImportWallet importWallet;

    public AppServices(UserGateway userGateway, WalletGateway walletGateway, ReportGateway reportGateway) {
        PasswordHasher hasher = new PasswordHasher();
        BudgetAlertService alerts = new BudgetAlertService();
        this.registerUser = new RegisterUser(userGateway, walletGateway, hasher);
        this.loginUser = new LoginUser(userGateway, walletGateway, hasher);
        this.saveWallet = new SaveWallet(walletGateway);
        this.addOperation = new AddOperation(walletGateway, alerts);
        this.addCategory = new AddCategory(walletGateway);
        this.renameCategory = new RenameCategory(walletGateway);
        this.setBudget = new SetBudget(walletGateway);
        this.getStats = new GetStats(alerts);
        this.exportWallet = new ExportWallet(reportGateway);
        this.importWallet = new ImportWallet(reportGateway, walletGateway);
    }
}
