package io.github.opencubicchunks.cubicchunks.core.util;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import javax.annotation.ParametersAreNonnullByDefault;
import mcp.MethodsReturnNonnullByDefault;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/util/Mappings.class */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class Mappings {
    private static boolean IS_DEV;
    private static final Map<String, String> srgToMcp;
    static final /* synthetic */ boolean $assertionsDisabled;

    static {
        $assertionsDisabled = !Mappings.class.desiredAssertionStatus();
        srgToMcp = new HashMap();
        String location = System.getProperty("net.minecraftforge.gradle.GradleStart.srg.srg-mcp");
        IS_DEV = location != null;
        if (IS_DEV) {
            initMappings(location);
        }
    }

    public static String getNameFromSrg(String srgName) {
        if (IS_DEV) {
            String result = srgToMcp.get(srgName);
            return result == null ? srgName : result;
        }
        return srgName;
    }

    private static void initMappings(String property) {
        try {
            Scanner scanner = new Scanner(new File(property));
            Throwable th = null;
            while (scanner.hasNextLine()) {
                try {
                    try {
                        String line = scanner.nextLine();
                        parseLine(line);
                    } catch (Throwable th2) {
                        th = th2;
                        throw th2;
                    }
                } catch (Throwable th3) {
                    if (scanner != null) {
                        if (th != null) {
                            try {
                                scanner.close();
                            } catch (Throwable th4) {
                                th.addSuppressed(th4);
                            }
                        } else {
                            scanner.close();
                        }
                    }
                    throw th3;
                }
            }
            if (scanner != null) {
                if (0 != 0) {
                    try {
                        scanner.close();
                    } catch (Throwable th5) {
                        th.addSuppressed(th5);
                    }
                } else {
                    scanner.close();
                }
            }
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    private static void parseLine(String line) {
        if (line.startsWith("FD: ")) {
            parseField(line.substring("FD: ".length()));
        }
        if (line.startsWith("MD: ")) {
            parseMethod(line.substring("MD: ".length()));
        }
    }

    private static void parseMethod(String substring) {
        String[] s = substring.split(" ");
        int lastIndex = s[0].lastIndexOf(47) + 1;
        if (lastIndex < 0) {
            lastIndex = 0;
        }
        s[0] = s[0].substring(lastIndex);
        int lastIndex2 = s[2].lastIndexOf("/") + 1;
        if (lastIndex2 < 0) {
            lastIndex2 = 0;
        }
        s[2] = s[2].substring(lastIndex2);
        srgToMcp.put(s[0], s[2]);
    }

    private static void parseField(String str) {
        if (!str.contains(" ")) {
            return;
        }
        String[] s = str.split(" ");
        if (!$assertionsDisabled && s.length != 2) {
            throw new AssertionError();
        }
        int lastIndex = s[0].lastIndexOf(47) + 1;
        if (lastIndex < 0) {
            lastIndex = 0;
        }
        s[0] = s[0].substring(lastIndex);
        int lastIndex2 = s[1].lastIndexOf("/") + 1;
        if (lastIndex2 < 0) {
            lastIndex2 = 0;
        }
        s[1] = s[1].substring(lastIndex2);
        srgToMcp.put(s[0], s[1]);
    }
}
