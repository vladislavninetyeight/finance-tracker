package budget.core.dto;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Set;

public class StatsIn {
    private final LocalDate from;
    private final LocalDate to;
    private final Set<String> categories;

    public StatsIn(LocalDate from, LocalDate to, Set<String> categories) {
        this.from = from;
        this.to = to;
        this.categories = categories == null ? Collections.emptySet() : categories;
    }

    public LocalDate getFrom() {
        return from;
    }

    public LocalDate getTo() {
        return to;
    }

    public Set<String> getCategories() {
        return categories;
    }
}
