import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class Assembler {
    private static final Pattern ROW = Pattern.compile("- +\\[([^\\[\\]]*)\\]");
    private static final String[] FIELDS = {"A", "B", "C", "D"};
    private static final int REGISTER = 15, ADDRESS = 134217727;
    private static final int CONSTANT = 2047, OFFSET = 1023;
    private static final int REQUIRED_ARGS = 2, TEST_ARGS = 3;

    public static void main(String[] args) {
        boolean test = args.length == TEST_ARGS && args[REQUIRED_ARGS].equals("--test");
        if (args.length != REQUIRED_ARGS && !test) {
            System.err.println("Формат: Assembler исходник.yaml результат.bin [--test]");
            System.exit(1);
        }
        try {
            List<int[]> program = readProgram(Path.of(args[0]));
            if (test) {
                for (int[] command : program) {
                    System.out.println(format(command));
                }
            } else {
                System.out.println("Команд разобрано: " + program.size());
            }
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("Ошибка: " + error.getMessage());
            System.exit(1);
        }
    }

    static List<int[]> readProgram(Path path) throws IOException {
        List<int[]> program = new ArrayList<>();
        int number = 0;
        for (String line : Files.readAllLines(path)) {
            number++;
            String text = line.replaceFirst("(^|\\s+)#.*$", "").stripTrailing();
            if (text.isBlank()) {
                continue;
            }
            try {
                program.add(parse(text));
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException("Строка " + number + ": " + error.getMessage());
            }
        }
        return program;
    }

    static int[] parse(String text) {
        Matcher match = ROW.matcher(text);
        if (!match.matches()) {
            throw new IllegalArgumentException("Ожидалась запись - [команда, операнды]");
        }
        String[] words = match.group(1).split(",", -1);
        switch (words[0].trim()) {
            case "load":  return fields(words, 0, REGISTER, CONSTANT);
            case "read":  return fields(words, 7, REGISTER, ADDRESS);
            case "store": return fields(words, 3, REGISTER, OFFSET, REGISTER);
            case "le":    return fields(words, 1, REGISTER, REGISTER, ADDRESS);
            default: throw new IllegalArgumentException("Неизвестная команда: " + words[0]);
        }
    }

    static int[] fields(String[] words, int opcode, int... limits) {
        if (words.length != limits.length + 1) {
            throw new IllegalArgumentException("Нужно операндов: " + limits.length);
        }
        int[] result = new int[words.length];
        result[0] = opcode;
        for (int i = 0; i < limits.length; i++) {
            String token = words[i + 1].trim();
            if (!token.matches("0|[1-9][0-9]*")) {
                throw new IllegalArgumentException("Ожидалось неотрицательное целое: " + token);
            }
            int value = Integer.parseInt(token);
            if (value > limits[i]) {
                throw new IllegalArgumentException(FIELDS[i + 1] + " вне диапазона 0.." + limits[i]);
            }
            result[i + 1] = value;
        }
        return result;
    }

    static String format(int[] command) {
        StringJoiner text = new StringJoiner(", ", "(", ")");
        for (int i = 0; i < command.length; i++) {
            text.add(FIELDS[i] + "=" + command[i]);
        }
        return text.toString();
    }
}
