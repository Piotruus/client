package pl.flare.core;

import java.util.List;

/** Migawka stanu gry dla modułów HUD. */
public interface GameInfo {
    record Effect(String name, int level, int secondsLeft) {}
    record ArmorPiece(int durability, int max) {}

    boolean inWorld();
    int fps();
    int pingMs();
    double x();
    double y();
    double z();
    float yaw();
    double speedBlocksPerSecond();
    long nowMs();
    long usedMemMb();
    long maxMemMb();
    boolean key(Key k);
    int cpsLeft();
    int cpsRight();
    List<Effect> effects();
    /** null, gdy slot pusty. */
    ArmorPiece armor(int slot);
}
