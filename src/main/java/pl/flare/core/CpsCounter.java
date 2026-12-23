package pl.flare.core;

import java.util.ArrayDeque;

/** Kliknięcia na sekundę – okno przesuwne 1 s, osobno dla lewego i prawego przycisku. Wątkowo bezpieczny. */
public final class CpsCounter {
    private final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();

    public synchronized void click(boolean leftButton, long nowMs) { (leftButton ? left : right).addLast(nowMs); trim(nowMs); }

    public synchronized int cps(boolean leftButton, long nowMs) { trim(nowMs); return (leftButton ? left : right).size(); }

    private void trim(long now) {
        while (!left.isEmpty() && now - left.peekFirst() >= 1000) left.pollFirst();
        while (!right.isEmpty() && now - right.peekFirst() >= 1000) right.pollFirst();
    }
}
