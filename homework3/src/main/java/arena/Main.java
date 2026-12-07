package arena;

import java.util.Scanner;

public class Main {

    private static final int MAX_STAT_VALUE = 10000;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        Hero first = createHero(scanner, 1);
        Hero second = createHero(scanner, 2);

        Arena arena = new Arena(first, second);
        arena.startTournament();
    }

    private static Hero createHero(Scanner scanner, int number) {
        System.out.println();
        System.out.println("Создание персонажа №" + number);

        int type = readNumber(scanner, "Тип персонажа (1 - Воин, 2 - Маг): ", 1, 2);
        String name = readText(scanner, "Имя: ");
        int maxHealth = readNumber(scanner, "Максимальное здоровье: ", Hero.MIN_STAT_VALUE, MAX_STAT_VALUE);
        int baseAttack = readNumber(scanner, "Базовая атака: ", Hero.MIN_STAT_VALUE, MAX_STAT_VALUE);

        if (type == 1) {
            int armor = readNumber(scanner, "Броня: ", 0, MAX_STAT_VALUE);
            return new Warrior(name, maxHealth, baseAttack, armor);
        }
        int maxMana = readNumber(scanner, "Максимальный запас маны: ", Hero.MIN_STAT_VALUE, MAX_STAT_VALUE);
        return new Mage(name, maxHealth, baseAttack, maxMana);
    }

    private static String readLine(Scanner scanner) {
        if (!scanner.hasNextLine()) {
            System.out.println();
            System.out.println("Ввод завершён, программа остановлена.");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    private static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = readLine(scanner);
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("Значение не может быть пустым, попробуйте ещё раз.");
        }
    }

    private static int readNumber(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = readLine(scanner);
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                System.out.println("Введите число от " + min + " до " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Нужно ввести целое число.");
            }
        }
    }
}
