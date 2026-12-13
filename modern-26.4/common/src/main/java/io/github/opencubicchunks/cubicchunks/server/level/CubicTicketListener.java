package io.github.opencubicchunks.cubicchunks.server.level;

/** Called whenever the effective loading/simulation level of a CloPos changes. */
@FunctionalInterface
public interface CubicTicketListener {
    void onTicketLevelChanged(long cloPos, int newLoadingLevel, int newSimulationLevel);
}
