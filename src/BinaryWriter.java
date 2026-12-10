import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.StringJoiner;

final class BinaryWriter {
    private static final int SIZE = 5;
    private static final int STORE = 3;
    private static final int LE = 1;

    static byte[] encode(int[] fields) {
        long word = fields[0] | ((long) fields[1] << 3) | ((long) fields[2] << 7);
        switch (fields[0]) {
            case STORE: word |= (long) fields[3] << 17; break;
            case LE:    word |= (long) fields[3] << 11; break;
            default:    break;
        }
        byte[] bytes = new byte[SIZE];
        for (int i = 0; i < SIZE; i++) {
            bytes[i] = (byte) (word >>> (Byte.SIZE * i));
        }
        return bytes;
    }

    static void write(Path path, List<int[]> program, boolean test) throws IOException {
        try (OutputStream out = Files.newOutputStream(path)) {
            for (int[] fields : program) {
                byte[] bytes = encode(fields);
                out.write(bytes);
                if (test) {
                    System.out.println(format(bytes));
                }
            }
        }
    }

    static String format(byte[] bytes) {
        StringJoiner line = new StringJoiner(", ");
        for (byte value : bytes) {
            line.add(String.format("0x%02X", Byte.toUnsignedInt(value)));
        }
        return line.toString();
    }
}
