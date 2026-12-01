package util;

import java.math.BigDecimal;
import java.util.Scanner;

/** Shared, loop-based console input validation (no Java 8 APIs). */
public final class InputUtil {
    private InputUtil() { }

    public static String readText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            if (value.length() > 0) {
                return value;
            }
            System.out.println("Input cannot be empty. Please try again.");
        }
    }

    public static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    public static int readInt(Scanner scanner, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                int result = Integer.parseInt(value);
                if (result >= min && result <= max) {
                    return result;
                }
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }

    public static long readLong(Scanner scanner, String prompt, long min, long max) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                long result = Long.parseLong(value);
                if (result >= min && result <= max) {
                    return result;
                }
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a valid number from " + min + " to " + max + ".");
        }
    }

    public static BigDecimal readDecimal(Scanner scanner, String prompt, BigDecimal min, BigDecimal max) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                BigDecimal result = new BigDecimal(value);
                if (result.compareTo(min) >= 0 && result.compareTo(max) <= 0) {
                    return result.setScale(2, java.math.RoundingMode.HALF_UP);
                }
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a valid amount from " + min.toPlainString() + " to " + max.toPlainString() + ".");
        }
    }

    public static boolean readYesNo(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt + " (Y/N): ");
            String answer = scanner.nextLine().trim();
            if ("Y".equalsIgnoreCase(answer) || "YES".equalsIgnoreCase(answer)) {
                return true;
            }
            if ("N".equalsIgnoreCase(answer) || "NO".equalsIgnoreCase(answer)) {
                return false;
            }
            System.out.println("Enter Y or N.");
        }
    }

    public static String readPassword(Scanner scanner, String prompt) {
        // Scanner keeps this portable across command prompts and IDE terminals. Some terminals
        // display typed characters; the application never prints or stores the plain password.
        return readLine(scanner, prompt);
    }
}
