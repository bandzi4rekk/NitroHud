package pl.nitromod.module;

public class ModuleOption {
    public final String name;
    public final String[] values;
    private int index;

    public ModuleOption(String name, String[] values, int defaultIndex) {
        this.name = name;
        this.values = values;
        this.index = defaultIndex;
    }

    public int get() { return index; }
    public void set(int i) { if (i >= 0 && i < values.length) index = i; }
    public void cycle() { index = (index + 1) % values.length; }
    public String current() { return values[index]; }
}
