package io.github.opencubicchunks.cubicchunks;

public interface MarkableAsCubic {
    void cc_setCubic();

    default boolean cc_isCubic() {
        return false;
    }
}
