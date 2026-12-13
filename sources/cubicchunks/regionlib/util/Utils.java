package cubicchunks.regionlib.util;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ByteChannel;
import java.nio.channels.GatheringByteChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.Arrays;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:cubicchunks/regionlib/util/Utils.class */
public class Utils {
    public static void createDirectories(Path dir) throws IOException {
        if (Files.isDirectory(dir, new LinkOption[0])) {
            return;
        }
        createDirectories(dir.getParent());
        Files.createDirectory(dir, new FileAttribute[0]);
    }

    public static void readFully(ByteChannel src, ByteBuffer data) throws IOException {
        while (data.hasRemaining()) {
            src.read(data);
        }
    }

    public static void writeFully(ByteChannel dst, ByteBuffer data) throws IOException {
        while (data.hasRemaining()) {
            dst.write(data);
        }
    }

    public static void writeFully(GatheringByteChannel dst, ByteBuffer[] data) throws IOException {
        long totalRemaining = Arrays.stream(data).mapToLong((v0) -> {
            return v0.remaining();
        }).sum();
        long jWrite = 0;
        while (true) {
            long totalWritten = jWrite;
            if (totalWritten < totalRemaining) {
                jWrite = totalWritten + dst.write(data);
            } else {
                return;
            }
        }
    }
}
