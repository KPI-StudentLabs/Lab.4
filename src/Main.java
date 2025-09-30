import java.util.ArrayList;
import java.util.List;

/**
 * Клас для роботи з літерами
 */
class Letter {
    private char value;

    public Letter(char value) {
        this.value = value;
    }

    public char getValue() {
        return value;
    }

    public void setValue(char value) {
        this.value = value;
    }

    // перевірка чи літера дорівнює заданій
    public boolean equals(char c) {
        return Character.toLowerCase(this.value) == Character.toLowerCase(c);
    }

    @Override
    public String toString() {
        return String.valueOf(value);
    }
}

/**
 * Клас для розділових знаків
 */
class Punctuation {
    private char mark;

    public Punctuation(char mark) {
        this.mark = mark;
    }

    public char getMark() {
        return mark;
    }

    public void setMark(char mark) {
        this.mark = mark;
    }

    @Override
    public String toString() {
        return String.valueOf(mark);
    }
}

/**
 * Клас для слів - складається з масиву літер
 */
class Word {
    private Letter[] letters;

    public Word(String word) {
        letters = new Letter[word.length()];
        for (int i = 0; i < word.length(); i++) {
            letters[i] = new Letter(word.charAt(i));
        }
    }

    public Letter[] getLetters() {
        return letters;
    }

    // метод для отримання слова як рядок
    public String getValue() {
        String result = "";
        for (Letter letter : letters) {
            result += letter.toString();
        }
        return result;
    }

    // метод для пошуку підрядка між двома літерами
    public String findSubstring(char startChar, char endChar) {
        String word = getValue().toLowerCase();
        String longestSubstring = "";
        int maxLength = 0;

        for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) == Character.toLowerCase(startChar)) {
                for (int j = i + 1; j < word.length(); j++) {
                    if (word.charAt(j) == Character.toLowerCase(endChar)) {
                        int length = j - i + 1;
                        if (length > maxLength) {
                            maxLength = length;
                            longestSubstring = getValue().substring(i, j + 1);
                        }
                    }
                }
            }
        }
        return longestSubstring;
    }

    // метод для видалення підрядка
    public Word removeSubstring(String substring) {
        String currentValue = getValue();
        String newValue = currentValue.replace(substring, "");
        return new Word(newValue);
    }

    @Override
    public String toString() {
        return getValue();
    }
}

/**
 * Клас для речення - складається з масиву слів та розділових знаків
 */
class Sentence {
    private Object[] elements; // може містити Word або Punctuation

    public Sentence(String sentence) {
        // прибираю зайві пробіли та табуляції
        sentence = sentence.replaceAll("\\s+", " ").trim();

        List<Object> elementsList = new ArrayList<>();
        String currentWord = "";

        for (int i = 0; i < sentence.length(); i++) {
            char c = sentence.charAt(i);

            if (Character.isLetter(c)) {
                currentWord += c;
            } else {
                if (!currentWord.isEmpty()) {
                    elementsList.add(new Word(currentWord));
                    currentWord = "";
                }
                if (c != ' ') { // додаю тільки розділові знаки, не пробіли
                    elementsList.add(new Punctuation(c));
                }
            }
        }

        // додаю останнє слово якщо є
        if (!currentWord.isEmpty()) {
            elementsList.add(new Word(currentWord));
        }

        elements = elementsList.toArray();
    }

    public Object[] getElements() {
        return elements;
    }

    // метод для обробки речення - видаляє підрядки з слів
    public Sentence processSubstrings(char startChar, char endChar) {
        String result = "";
        boolean hasChanges = false;

        for (Object element : elements) {
            if (element instanceof Word) {
                Word word = (Word) element;
                String substring = word.findSubstring(startChar, endChar);

                if (!substring.isEmpty()) {
                    Word newWord = word.removeSubstring(substring);
                    result += newWord.toString();
                    hasChanges = true;
                    System.out.println("Зі слова \"" + word + "\" видалено \"" + substring +
                            "\" -> \"" + newWord + "\"");
                } else {
                    result += word.toString();
                }
                result += " "; // додаю пробіл після слова
            } else if (element instanceof Punctuation) {
                result += element.toString();
            }
        }

        if (!hasChanges) {
            System.out.println("У реченні не знайдено підрядків між '" + startChar + "' та '" + endChar + "'");
        }

        return new Sentence(result.trim());
    }

    @Override
    public String toString() {
        String result = "";
        for (int i = 0; i < elements.length; i++) {
            result += elements[i].toString();
            // додаю пробіл після слова, якщо наступний елемент теж слово
            if (i < elements.length - 1 && elements[i] instanceof Word &&
                    elements[i + 1] instanceof Word) {
                result += " ";
            } else if (i < elements.length - 1 && elements[i] instanceof Word) {
                // нічого не додаю, розділовий знак йде одразу
            } else if (i < elements.length - 1 && elements[i] instanceof Punctuation) {
                result += " "; // пробіл після розділового знаку
            }
        }
        return result;
    }
}

/**
 * Клас для тексту - складається з масиву речень
 */
class Text {
    private Sentence[] sentences;

    public Text(String text) {
        // ділю текст на речення
        String[] sentenceParts = text.split("[.!?]");
        List<Sentence> sentenceList = new ArrayList<>();

        for (String part : sentenceParts) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                sentenceList.add(new Sentence(trimmed));
            }
        }

        sentences = sentenceList.toArray(new Sentence[0]);
    }

    public Sentence[] getSentences() {
        return sentences;
    }

    // головний метод для обробки тексту
    public Text processText(char startChar, char endChar) {
        System.out.println("Обробляю кожне речення:");
        System.out.println();

        String result = "";

        for (int i = 0; i < sentences.length; i++) {
            System.out.println("Речення " + (i + 1) + ": \"" + sentences[i] + "\"");
            Sentence processedSentence = sentences[i].processSubstrings(startChar, endChar);

            if (i > 0) {
                result += " ";
            }
            result += processedSentence.toString();

            // додаю крапку в кінці речення
            if (i == sentences.length - 1) {
                result += ".";
            } else {
                result += ".";
            }
            System.out.println();
        }

        return new Text(result);
    }

    @Override
    public String toString() {
        String result = "";
        for (int i = 0; i < sentences.length; i++) {
            result += sentences[i].toString();
            if (i < sentences.length - 1) {
                result += ". ";
            } else {
                result += ".";
            }
        }
        return result;
    }
}

/**
 * Головний клас з виконавчим методом
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("=== Лабораторна робота №4 ===");

        try {
            // використую дані з лаб роботи №2
            int studentNumber = 10;
            int C3 = studentNumber % 3;   // 1 - тип String
            int C17 = studentNumber % 17; // 10 - видалити підрядки

            System.out.println("Порядковий номер: " + studentNumber);
            System.out.println("C3 = " + C3 + " (String), C17 = " + C17 + " (видалити підрядки)");
            System.out.println();

            // тестовий текст
            String inputText = "Lorem Ipsum is simply dummy text of the printing and typesetting industry. Lorem Ipsum has been the industry's standard dummy text ever since the 1500s, when an unknown printer took a galley of type and scrambled it to make a type specimen book. It has survived not only five centuries, but also the leap into electronic typesetting, remaining essentially unchanged.";

            // літери для пошуку підрядків
            char startChar = 'a';
            char endChar = 'e';

            System.out.println("Початковий текст:");
            System.out.println(inputText);
            System.out.println();
            System.out.println("Шукаю підрядки між літерами '" + startChar + "' та '" + endChar + "'");
            System.out.println();

            // створюю об'єкт тексту з створених класів
            Text text = new Text(inputText);

            System.out.println("Текст розбито на " + text.getSentences().length + " речення");
            System.out.println();

            // обробляю текст згідно завдання з лаб №2
            Text processedText = text.processText(startChar, endChar);

            System.out.println("РЕЗУЛЬТАТ:");
            System.out.println(processedText.toString());

        } catch (Exception e) {
            System.out.println("Помилка: " + e.getMessage());
        }
    }
}