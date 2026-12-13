package io.github.opencubicchunks.cubicchunks.core.debug;

import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/debug/Dbg.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class Dbg {
    private static PrintWriter pw;

    static {
        if (!CubicChunks.DEBUG_ENABLED) {
            pw = null;
        } else {
            restart();
        }
    }

    public static void restart() {
        if (pw != null) {
            pw.close();
        }
        try {
            PrintWriter p = new PrintWriter(new File("DEBUG_" + System.currentTimeMillis()));
            pw = p;
            Runtime runtime = Runtime.getRuntime();
            PrintWriter printWriter = pw;
            printWriter.getClass();
            runtime.addShutdownHook(new Thread(printWriter::close));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static void p(String format, Object... objs) {
        if (!CubicChunks.DEBUG_ENABLED) {
            return;
        }
        pw.printf(format, objs);
    }

    public static void l(String format, Object... objs) {
        if (!CubicChunks.DEBUG_ENABLED) {
            return;
        }
        p("[%s] ", Thread.currentThread().getName());
        p(format, objs);
        pw.println();
    }
}
