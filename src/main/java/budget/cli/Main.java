package budget.cli;

import budget.infra.file.FileReportGateway;
import budget.infra.file.UserFileGateway;
import budget.infra.file.WalletFileGateway;

import java.nio.file.Path;
import java.util.Scanner;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Path dataDir = Path.of("data");
        AppServices services = new AppServices(
                new UserFileGateway(dataDir),
                new WalletFileGateway(dataDir),
                new FileReportGateway()
        );
        try (Scanner scanner = new Scanner(System.in)) {
            new CommandLoop(services).run(scanner);
        }
    }
}
