package dev.hx;

public abstract class Setting {
    public final String name;

    protected Setting(String name) { this.name = name; }

    public abstract String save();
    public abstract void load(String text);

    public static final class Bool extends Setting {
        private boolean value;

        public Bool(String name, boolean def) { super(name); this.value = def; }

        public boolean get() { return value; }
        public void set(boolean v) { value = v; }
        public void toggle() { value = !value; }

        @Override public String save() { return Boolean.toString(value); }
        @Override public void load(String text) { value = Boolean.parseBoolean(text.trim()); }
    }

    public static final class Num extends Setting {
        public final double min, max, step;
        private double value;

        public Num(String name, double def, double min, double max, double step) {
            super(name);
            this.min = min; this.max = max; this.step = step;
            set(def);
        }

        public double get() { return value; }
        public int getInt() { return (int) Math.round(value); }

        public void set(double v) {
            double snapped = Math.round(v / step) * step;
            snapped = Math.round(snapped * 10000.0) / 10000.0;
            value = Math.max(min, Math.min(max, snapped));
        }

        public double fraction() { return max == min ? 0 : (value - min) / (max - min); }

        @Override public String save() { return Double.toString(value); }

        @Override public void load(String text) {
            try { set(Double.parseDouble(text.trim())); } catch (NumberFormatException ignored) { }
        }
    }
}
