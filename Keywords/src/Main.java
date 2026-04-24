import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

public class Main {

    public static void main(String[] args) throws IOException {

        String wordsFilePath = "src\\WORDS.txt";
        String textFilePath = "src\\article.txt";

        if (!Files.exists(Paths.get(textFilePath))) {
            System.out.println("ERR: article.txt не найден в папке src");
            return;
        }
        if (!Files.exists(Paths.get(wordsFilePath))) {
            System.out.println("ERR: WORDS.txt не найден в папке src");
            return;
        }

        String text = Files.readString(Paths.get(textFilePath)).toLowerCase();
        List<String> keywords = Files.readAllLines(Paths.get(wordsFilePath));

        Map<String, Integer> stats = new LinkedHashMap<>();
        int total = 0;

        for (String word : keywords) {
            word = word.trim(); // Убирает пробелы в начале и конце
            if (word.isEmpty()) continue;

            String searchWord = word.toLowerCase();
            int count = 0;

            if (searchWord.contains(" ")) {
                // Словосочетания ищем как подстроку
                int index = 0;
                while ((index = text.indexOf(searchWord, index)) != -1) {
                    count++;
                    index += searchWord.length();
                }
            } else {
                // Просто слова ищем с проверкой границ вручную
                Pattern pattern = Pattern.compile(
                        "(?<=[^а-яёa-z0-9]|^)" + Pattern.quote(searchWord) + "(?=[^а-яёa-z0-9]|$)"
                );
                // ^ Вот это значит "Слева либо НЕ буква/цифра, либо начало строки"
                // + Искомое слово
                // + "Не буква или конец строки"
                Matcher matcher = pattern.matcher(text);
                while (matcher.find()) {
                    count++;
                }
            }

            stats.put(word, count);
            total += count;
        }

        System.out.printf("%-25s %8s %10s%n", "Слово", "Найдено", "Процент");
        System.out.println("---------------------------------------------");
        // Я это подглядел в интернете, это для выравнивания строки
        // "Первый элемент прижат влево и всего 25 символов" (т.е. "Слово" и 20 пробелов)
        // "Следующий прижат вправо и 8 элементов ("Найдено" и 1 пробел)
        // ("Процент" и 3 пробела)

        for (Map.Entry<String, Integer> entry : stats.entrySet()) {
            String word = entry.getKey();
            int count = entry.getValue();
            double percent = total > 0 ? (count * 100.0) / total : 0;
            System.out.printf("%-25s %8d %9.1f%%%n", word, count, percent);
        }

        System.out.println("---------------------------------------------");
        System.out.printf("%-25s %8d%n", "ВСЕГО:", total);
    }
}