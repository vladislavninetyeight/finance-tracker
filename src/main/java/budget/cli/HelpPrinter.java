package budget.cli;

public final class HelpPrinter {
    private HelpPrinter() {
    }

    public static void print() {
        System.out.println("""
                Команды:
                  register <login> <password>     — регистрация
                  login <login> <password>        — вход (загружает кошелёк)
                  logout                          — выход с сохранением
                  exit                            — сохранить и завершить

                  category add <name>
                  category rename <old> <new>
                  category list
                  budget set <category> <limit>
                  budget edit <category> <limit>

                  add income <sum> <category> [YYYY-MM-DD]
                  add expense <sum> <category> [YYYY-MM-DD]

                  stats [--from YYYY-MM-DD] [--to YYYY-MM-DD] [--category a,b]
                  export json|csv <path>
                  import json|csv <path>
                  balance
                  help
                """);
    }
}
