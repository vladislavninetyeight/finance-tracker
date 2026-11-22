package budget.core.dto;

import budget.core.entity.Operation;
import budget.core.entity.Wallet;

import java.util.ArrayList;
import java.util.List;

public class OperationResult {
    private final Wallet wallet;
    private final Operation operation;
    private final List<String> alerts = new ArrayList<>();

    public OperationResult(Wallet wallet, Operation operation) {
        this.wallet = wallet;
        this.operation = operation;
    }

    public Wallet getWallet() {
        return wallet;
    }

    public Operation getOperation() {
        return operation;
    }

    public List<String> getAlerts() {
        return alerts;
    }
}
