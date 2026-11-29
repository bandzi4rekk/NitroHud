package pl.nitromod.util;

/** Client-only entities get negative ids so they never collide with server entity ids. */
public final class FakeEntities {
    private static int next = -100000;
    private FakeEntities() {}
    public static int nextId() { return next--; }
}
