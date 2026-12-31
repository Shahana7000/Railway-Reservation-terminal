package com.shahana.railway.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Scanner;

public final class InputUtil {

    private static final Scanner SCANNER = new Scanner(System.in);

    private InputUtil() {
        // Prevent instantiation
    }

    public static String readString(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    public static String readNonEmptyString(String prompt) {
        while (true) {
            String input = readString(prompt);
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public static String readPassword(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine();
    }

    public static int readInt(String prompt) {
        while (true) {
            String input = readString(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException ex) {
                System.out.println("Invalid number. Please enter a valid integer.");
            }
        }
    }

    public static int readIntInRange(String prompt, int min, int max) {
        while (true) {
            int value = readInt(prompt);
            if (value >= min && value <= max) {
                return value;
            }
            System.out.println("Please enter a value between " + min + " and " + max + ".");
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            String input = readString(prompt);
            try {
                double value = Double.parseDouble(input);
                if (Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException ex) {
                // Handled below
            }
            System.out.println("Invalid amount. Please enter a valid decimal number.");
        }
    }

    public static double readDoublePositive(String prompt) {
        while (true) {
            double value = readDouble(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a number greater than 0.");
        }
    }

    public static boolean readBoolean(String prompt) {
        while (true) {
            String input = readString(prompt + " (y/n): ").toLowerCase();
            if (input.equals("y") || input.equals("yes")) {
                return true;
            }
            if (input.equals("n") || input.equals("no")) {
                return false;
            }
            System.out.println("Please enter 'y' or 'n'.");
        }
    }

    public static LocalDate readDate(String prompt) {
        while (true) {
            String input = readString(prompt + " (" + RailwayConstants.DATE_PATTERN + "): ");
            if (DateUtil.isValidDate(input)) {
                return DateUtil.parseDate(input);
            }
            System.out.println("Invalid date. Use format " + RailwayConstants.DATE_PATTERN + ".");
        }
    }

    public static LocalTime readTime(String prompt) {
        while (true) {
            String input = readString(prompt + " (" + RailwayConstants.TIME_PATTERN + "): ");
            if (DateUtil.isValidTime(input)) {
                return DateUtil.parseTime(input);
            }
            System.out.println("Invalid time. Use format " + RailwayConstants.TIME_PATTERN + ".");
        }
    }

    public static <E extends Enum<E>> E readEnum(String prompt, Class<E> enumType) {
        E[] values = enumType.getEnumConstants();
        System.out.println(prompt);
        for (int i = 0; i < values.length; i++) {
            System.out.println("  " + (i + 1) + ". " + values[i]);
        }
        int choice = readIntInRange("Select option: ", 1, values.length);
        return values[choice - 1];
    }

    public static void pressEnterToContinue() {
        System.out.print("Press Enter to continue...");
        SCANNER.nextLine();
    }
}
