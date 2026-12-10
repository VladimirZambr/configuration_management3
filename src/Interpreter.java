import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Interpreter {
    private static final int WORD_BYTES = 5, REGISTER_COUNT = 16, ARG_COUNT = 4;
    private static final int LOAD = 0, READ = 7, STORE = 3, LE = 1;
    private static final int MAX_ADDRESS = (1 << 27) - 1;
    private final Map<Integer, Long> memory = new HashMap<>();
    private final long[] registers = new long[REGISTER_COUNT];

    public static void main(String[] args) {
        if (args.length != ARG_COUNT) {
            System.err.println("Формат: Interpreter program.bin dump.xml start end");
            System.exit(1);
        }
        try {
            Path binary = Path.of(args[0]);
            Path xml = Path.of(args[1]);
            int start = address(Long.parseLong(args[2]));
            int end = address(Long.parseLong(args[3]));
            if (start > end) {
                throw new IllegalArgumentException("Начало диапазона больше конца");
            }
            if (Files.exists(xml) && Files.isSameFile(binary, xml)) {
                throw new IllegalArgumentException("Дамп не должен заменять программу");
            }
            Interpreter vm = new Interpreter();
            int count = vm.loadProgram(Files.readAllBytes(binary));
            vm.run(count);
            vm.dump(xml, start, end);
        } catch (IOException | IllegalArgumentException error) {
            System.err.println("Ошибка: " + error.getMessage());
            System.exit(1);
        }
    }

    private static int address(long value) {
        if (value < 0 || value > MAX_ADDRESS) {
            throw new IllegalArgumentException("Адрес вне памяти: " + value);
        }
        return (int) value;
    }

    private int loadProgram(byte[] bytes) {
        if (bytes.length % WORD_BYTES != 0) {
            throw new IllegalArgumentException("Размер программы не кратен пяти байтам");
        }
        int count = bytes.length / WORD_BYTES;
        if (count > MAX_ADDRESS + 1) {
            throw new IllegalArgumentException("Программа не помещается в память");
        }
        for (int pc = 0; pc < count; pc++) {
            long word = 0;
            for (int i = 0; i < WORD_BYTES; i++) {
                long part = Byte.toUnsignedInt(bytes[pc * WORD_BYTES + i]);
                word |= part << (Byte.SIZE * i);
            }
            memory.put(pc, word);
        }
        return count;
    }

    private void run(int count) {
        for (int pc = 0; pc < count; pc++) {
            try {
                int[] instruction = decode(memory.get(pc));
                execute(instruction);
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException("Команда по адресу " + pc + ": " + error.getMessage());
            }
        }
    }

    private static int bits(long word, int start, int width) {
        return (int) ((word >>> start) & ((1L << width) - 1));
    }

    private static int[] decode(long word) {
        int a = bits(word, 0, 3);
        int b = bits(word, 3, 4);
        switch (a) {
            case LOAD: return new int[]{a, b, bits(word, 7, 11)};
            case READ: return new int[]{a, b, bits(word, 7, 27)};
            case STORE: return new int[]{a, b, bits(word, 7, 10), bits(word, 17, 4)};
            case LE: return new int[]{a, b, bits(word, 7, 4), bits(word, 11, 27)};
            default: throw new IllegalArgumentException("Неизвестный код операции: " + a);
        }
    }
    
    private void execute(int[] fields) {
        int b = fields[1];
        int c = fields[2];
        switch (fields[0]) {
            case LOAD: registers[b] = c; break;
            case READ: registers[b] = memory.getOrDefault(c, 0L); break;
            case STORE:
                int target = address(registers[fields[3]] + c);
                memory.put(target, registers[b]);
                break;
            case LE:
                int leftAddress = address(registers[c]);
                long leftValue = memory.getOrDefault(leftAddress, 0L);
                long rightValue = memory.getOrDefault(fields[3], 0L);

                registers[b] = (leftValue <= rightValue) ? 1L : 0L;
                break;
            default: throw new IllegalArgumentException("Команда не поддерживается");
        }
    }
    
    private void dump(Path path, int start, int end) throws IOException {
        try (BufferedWriter out = Files.newBufferedWriter(path)) {
            out.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<memory>\n");
            for (int i = start; i <= end; i++) {
                out.write("  <cell address=\"" + i + "\" value=\"" + memory.getOrDefault(i, 0L) + "\"/>\n");
            }
            out.write("</memory>\n");
        }
    }
}