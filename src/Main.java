import java.util.*;

public class Main {
    private static final Scanner in = new Scanner(System.in);

    private static final int NAME_MIN = 2;
    private static final int NAME_MAX = 60;

    public static void main(String[] args) {
        Locale.setDefault(new Locale("ru", "RU"));

        TicketOffice office = TicketOffice.getInstance();

        while (true) {
            printMenu();
            int choice = readInt("Выберите пункт меню: ");
            switch (choice) {
                case 1 -> addOrUpdateTariff(office);
                case 2 -> registerPassenger(office);
                case 3 -> buyTickets(office);
                case 4 -> showPassengerTotal(office);
                case 5 -> showPassengersByDirection(office);
                case 6 -> listTariffs(office);
                case 7 -> listPassengers(office);
                case 8 -> listPurchases(office);
                case 0 -> {
                    office.close();
                    System.out.println("Выход...");
                    return;
                }
                default -> System.out.println("Нет такого пункта меню!");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== МЕНЮ КАССЫ ВОКЗАЛА ===");
        System.out.println("1. Добавить или изменить тариф");
        System.out.println("2. Зарегистрировать пассажира (паспорт + ФИО)");
        System.out.println("3. Купить билет(ы) (регистрация покупки)");
        System.out.println("4. Показать стоимость всех билетов пассажира (по паспорту)");
        System.out.println("5. По направлению вывести список пассажиров, купивших билет");
        System.out.println("6. Показать тарифы");
        System.out.println("7. Показать пассажиров");
        System.out.println("8. Показать покупки");
        System.out.println("0. Выход");
    }

    private static void addOrUpdateTariff(TicketOffice office) {
        String direction = readDirection("Введите направление (например, Москва-Рязань): ");
        TrainCategory category = readCategoryByNumber();
        double price = readDoubleInRange("Цена за 1 билет (руб): ", 0.01, 1_000_000.00);
        office.setTariff(direction, category, price);
        System.out.printf("Тариф сохранён: %s (%s) = %.2f руб/билет.%n",
                direction, category.label(), price);
    }

    private static void registerPassenger(TicketOffice office) {
        String passportId = readPassport("Паспорт (10 цифр, можно с пробелом): ");
        String fullName = readNameLimited("ФИО: ");

        Passenger p = office.addOrGetPassenger(passportId, fullName);
        System.out.println("Пассажир зарегистрирован: " + p.getFullName()
                + " (паспорт " + p.getPassportId() + ")");
    }

    private static void buyTickets(TicketOffice office) {
        String passportId = readPassport("Паспорт пассажира: ");
        if (office.getPassenger(passportId) == null) {
            System.out.println("Пассажир не найден. Сначала зарегистрируйте пассажира (пункт 2).");
            return;
        }

        String direction = readDirection("Направление: ");
        TrainCategory category = readCategoryByNumber();

        Tariff t = office.getTariff(direction, category);
        if (t == null) {
            System.out.println("Тариф для этого направления/категории отсутствует. Сначала добавьте тариф (пункт 1).");
            return;
        }

        int qty = readIntInRange("Количество билетов: ", 1, 1000);

        try {
            TicketPurchase p = office.buyTickets(passportId, direction, category, qty);
            System.out.printf("Покупка зарегистрирована. Итог: %.2f руб.%n", p.getTotalCost());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    private static void showPassengerTotal(TicketOffice office) {
        String passportId = readPassport("Паспорт пассажира: ");
        Passenger passenger = office.getPassenger(passportId);
        if (passenger == null) {
            System.out.println("Пассажир не найден.");
            return;
        }
        double total = office.calcTotalForPassenger(passportId);
        System.out.printf("Итого по пассажиру %s (паспорт %s): %.2f руб.%n",
                passenger.getFullName(), passenger.getPassportId(), total);
    }

    private static void showPassengersByDirection(TicketOffice office) {
        String direction = readDirection("Введите направление: ");
        List<Passenger> list = office.listPassengersByDirection(direction);
        System.out.println("Пассажиры, покупавшие билеты на направление \"" + direction + "\":");
        if (list.isEmpty()) {
            System.out.println("(пусто)");
            return;
        }
        for (Passenger p : list) {
            System.out.println(" - " + p.getFullName() + " (паспорт " + p.getPassportId() + ")");
        }
    }

    private static void listTariffs(TicketOffice office) {
        System.out.println("Тарифы:");
        Collection<Tariff> tariffs = office.listTariffs();
        if (tariffs.isEmpty()) {
            System.out.println("(пусто)");
            return;
        }
        for (Tariff t : tariffs) {
            System.out.printf(" - %s | %s | %.2f руб/билет%n",
                    t.getDirection(), t.getCategory().label(), t.getPricePerTicket());
        }
    }

    private static void listPassengers(TicketOffice office) {
        System.out.println("Пассажиры:");
        Collection<Passenger> passengers = office.listPassengers();
        if (passengers.isEmpty()) {
            System.out.println("(пусто)");
            return;
        }
        for (Passenger p : passengers) {
            System.out.println(" - " + p.getFullName() + " (паспорт " + p.getPassportId() + ")");
        }
    }

    private static void listPurchases(TicketOffice office) {
        System.out.println("Покупки:");
        List<TicketPurchase> purchases = office.listPurchases();
        if (purchases.isEmpty()) {
            System.out.println("(пусто)");
            return;
        }
        for (TicketPurchase p : purchases) {
            Tariff t = p.getTariff();
            System.out.printf(" - паспорт=%s, направление=%s, категория=%s, кол-во=%d, сумма=%.2f, дата=%s%n",
                    p.getPassengerPassportId(),
                    t.getDirection(),
                    t.getCategory().label(),
                    p.getQuantity(),
                    p.getTotalCost(),
                    p.getCreatedAt().toString());
        }
    }

    // ==========================
    // Ввод и валидация (вне классов предметной области)
    // ==========================

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(in.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести целое число.");
            }
        }
    }

    private static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int v = readInt(prompt);
            if (v >= min && v <= max) return v;
            System.out.printf("Ошибка: число должно быть от %d до %d.%n", min, max);
        }
    }

    private static double readDoubleInRange(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim().replace(',', '.');
            try {
                double val = Double.parseDouble(s);
                if (val >= min && val <= max) return val;
                System.out.printf("Ошибка: число должно быть от %.2f до %.2f.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: нужно ввести число (например 250.50).");
            }
        }
    }

    private static TrainCategory readCategoryByNumber() {
        TrainCategory[] all = TrainCategory.values();
        System.out.println("Выберите категорию поезда:");
        for (int i = 0; i < all.length; i++) {
            System.out.println((i + 1) + ". " + all[i].label());
        }
        int n = readIntInRange("Номер: ", 1, all.length);
        return all[n - 1];
    }

    private static String readDirection(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine();
            s = (s == null) ? "" : s.trim();
            s = s.replaceAll("\\s+", " ");

            if (s.length() < 2 || s.length() > 60) {
                System.out.println("Ошибка: направление должно быть длиной 2..60 символов.");
                continue;
            }

            // Разрешаем буквы/цифры/пробел/дефис/точка
            if (!s.matches("[\\p{L}\\d .-]+")) {
                System.out.println("Ошибка: недопустимые символы в направлении.");
                continue;
            }

            return s;
        }
    }

    private static String readNameLimited(String prompt) {
        while (true) {
            System.out.print(prompt);
            String raw = in.nextLine();
            String s = normalizeSpaces(raw);

            if (s.length() < NAME_MIN || s.length() > NAME_MAX) {
                System.out.printf("Ошибка: %d-%d символов.%n", NAME_MIN, NAME_MAX);
                continue;
            }

            // ФИО: буквы + разделители пробел/дефис
            if (!s.matches("\\p{L}+(?:[ -]\\p{L}+)*")) {
                System.out.println("Ошибка: только буквы; разделители — один пробел или один дефис.");
                continue;
            }

            return s;
        }
    }

    private static String readPassport(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine();
            s = (s == null) ? "" : s.trim();
            s = s.replaceAll("\\s+", "");

            if (!s.matches("\\d{10}")) {
                System.out.println("Ошибка: паспорт должен содержать ровно 10 цифр (4 серия + 6 номер).");
                continue;
            }

            return s.substring(0, 4) + " " + s.substring(4);
        }
    }

    private static String normalizeSpaces(String s) {
        String t = (s == null) ? "" : s.trim();
        t = t.replaceAll("\\s+", " ");
        t = t.replaceAll("\\s*-\\s*", "-");
        t = t.replaceAll("-{2,}", "-");
        return t;
    }
}
