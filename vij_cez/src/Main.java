import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== ГЛАВНОЕ МЕНЮ ===");
            System.out.println("1. Шифр Виженера (Шифрование/Дешифрование)");
            System.out.println("2. Шифр Цезаря (Работа с файлами)");
            System.out.println("0. Выход");
            System.out.print("Выберите пункт: ");

            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    vigenereMenu(scanner);
                    break;
                case "2":
                    caesarMenu(scanner);
                    break;
                case "0":
                    System.out.println("Выход...");
                    return;
                default:
                    System.out.println("Неверный ввод.");
            }
        }
    }

    // Шифр виженера
    private static void vigenereMenu(Scanner scanner) {
        System.out.println("\n--- ШИФР ВИЖЕНЕРА ---");
        System.out.println("1. Зашифровать текст");
        System.out.println("2. Расшифровать текст");
        System.out.print("Выбор: ");
        String mode = scanner.nextLine();

        System.out.print("Введите текст (только заглавные латинские буквы): ");
        String text = scanner.nextLine().toUpperCase();

        System.out.print("Введите ключевое слово (только заглавные латинские буквы): ");
        String key = scanner.nextLine().toUpperCase();

        if (!key.matches("[A-Z]+")) {
            System.out.println("Ошибка: Ключ должен содержать только буквы A-Z.");
            return;
        }

        if (mode.equals("1")) {
            System.out.println("Результат: " + vigenereEncrypt(text, key));
        } else if (mode.equals("2")) {
            System.out.println("Результат: " + vigenereDecrypt(text, key));
        } else {
            System.out.println("Неверный режим.");
        }
    }

    // Логика Виженера
    public static String vigenereEncrypt(String plaintext, String key) {
        StringBuilder result = new StringBuilder();
        int keyIndex = 0;

        for (char c : plaintext.toCharArray()) {
            if (Character.isLetter(c)) {
                // Сдвиг на основе буквы ключа (A=0, B=1...)
                int shift = key.charAt(keyIndex % key.length()) - 'A';
                // Шифрование
                char encryptedChar = (char) (((c - 'A' + shift) % 26) + 'A');
                result.append(encryptedChar);
                keyIndex++;
            } else {
                // Сохраняем пробелы и знаки препинания
                result.append(c);
            }
        }
        return result.toString();
    }

    public static String vigenereDecrypt(String ciphertext, String key) {
        StringBuilder result = new StringBuilder();
        int keyIndex = 0;

        for (char c : ciphertext.toCharArray()) {
            if (Character.isLetter(c)) {
                int shift = key.charAt(keyIndex % key.length()) - 'A';
                // Дешифрование
                char decryptedChar = (char) (((c - 'A' - shift + 26) % 26) + 'A');
                result.append(decryptedChar);
                keyIndex++;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    // Шифр цезаря
    private static void caesarMenu(Scanner scanner) {
        System.out.println("\n--- ШИФР ЦЕЗАРЯ ---");
        System.out.println("1. Зашифровать файл");
        System.out.println("2. Расшифровать файл (с ключом)");
        System.out.println("3. Brute Force (перебор)");
        System.out.println("4. Статистический анализ (авто-взлом)");
        System.out.print("Выбор: ");
        String mode = scanner.nextLine();

        System.out.print("Путь к входному файлу: ");
        String inputFile = scanner.nextLine();

        if (!Files.exists(Paths.get(inputFile))) {
            System.out.println("Ошибка: Файл не найден!");
            return;
        }

        System.out.print("Путь к выходному файлу: ");
        String outputFile = scanner.nextLine();

        try {
            String content = new String(Files.readAllBytes(Paths.get(inputFile)));

            if (mode.equals("1")) {
                System.out.print("Введите ключ (целое число): ");
                int key = Integer.parseInt(scanner.nextLine());
                if (key < 0) key = (key % 26 + 26) % 26; // Нормализация ключа
                String result = caesarProcess(content, key, true);
                Files.write(Paths.get(outputFile), result.getBytes());
                System.out.println("Файл зашифрован.");
            } else if (mode.equals("2")) {
                System.out.print("Введите ключ (целое число): ");
                int key = Integer.parseInt(scanner.nextLine());
                String result = caesarProcess(content, key, false);
                Files.write(Paths.get(outputFile), result.getBytes());
                System.out.println("Файл расшифрован.");
            } else if (mode.equals("3")) {
                System.out.println("Перебор всех ключей (вывод в консоль и файл):");
                try (PrintWriter writer = new PrintWriter(outputFile)) {
                    for (int i = 0; i < 26; i++) {
                        String variant = caesarProcess(content, i, false);
                        writer.println("--- КЛЮЧ " + i + " ---");
                        writer.println(variant);
                        System.out.println("Проверен ключ: " + i);
                    }
                }
                System.out.println("Результаты записаны в файл.");
            } else if (mode.equals("4")) {
                System.out.println("Статистический анализ...");
                int bestKey = findCaesarKeyByFrequency(content);
                System.out.println("Наиболее вероятный сдвиг: " + bestKey);
                String result = caesarProcess(content, bestKey, false);
                Files.write(Paths.get(outputFile), result.getBytes());
                System.out.println("Файл расшифрован и сохранен.");
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }
    }

    // Логика Цезаря для английского алфавита
    private static String caesarProcess(String text, int shift, boolean encrypt) {
        StringBuilder result = new StringBuilder();
        int effectiveShift = encrypt ? shift : -shift;
        // Нормализация сдвига
        effectiveShift = (effectiveShift % 26 + 26) % 26;

        for (char c : text.toCharArray()) {
            if (Character.isUpperCase(c)) {
                result.append((char) ((c - 'A' + effectiveShift) % 26 + 'A'));
            } else if (Character.isLowerCase(c)) {
                result.append((char) ((c - 'a' + effectiveShift) % 26 + 'a'));
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }

    // Статистический анализ: ищем ключ, при котором чаще всего встречается 'E' или ' ' (пробел)
    // Упрощенная версия для реализации в рамках задачи
    private static int findCaesarKeyByFrequency(String text) {
        int bestKey = 0;
        int maxMatches = -1;

        // Предполагаем, что в английском тексте пробел и буква E встречаются чаще всего
        // При дешифровке мы хотим, чтобы зашифрованные символы стали пробелами или E.

        for (int key = 0; key < 26; key++) {
            int matches = 0;
            for (char c : text.toCharArray()) {
                if (Character.isLetter(c)) {
                    // Пробуем расшифровать символ
                    char decrypted = (char) ((c - 'a' - key + 26) % 26 + 'a');
                    if (decrypted == 'e') { // Проверяем на самую частую букву
                        matches++;
                    }
                }
            }
            if (matches > maxMatches) {
                maxMatches = matches;
                bestKey = key;
            }
        }
        return bestKey;
    }


