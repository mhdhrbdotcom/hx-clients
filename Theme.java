package dev.hx;

import java.util.List;

public record Theme(String name, int bg, int panel, int panelHi, int accent, int text, int dim, int[] flag) {

    public static final List<Theme> ALL = List.of(
        new Theme("Ciemny",   0xF0121216, 0xF01C1C22, 0xF02A2A33, 0xFF7C5CFF, 0xFFF0F0F5, 0xFF9A9AA8, new int[]{0xFF7C5CFF}),
        new Theme("Neon",     0xF0080812, 0xF0101022, 0xF01B1B38, 0xFF00F0FF, 0xFFE8FFFF, 0xFF7FA6B0, new int[]{0xFF00F0FF, 0xFFFF2BD6}),
        new Theme("Polska",   0xF0141418, 0xF01E1E24, 0xF02C2C34, 0xFFDC143C, 0xFFF4F4F4, 0xFF9C9CA6, new int[]{0xFFFFFFFF, 0xFFDC143C}),
        new Theme("USA",      0xF010142A, 0xF0171D3A, 0xF0242C52, 0xFFE0344A, 0xFFF5F6FF, 0xFF9AA2C8, new int[]{0xFFB22234, 0xFFFFFFFF, 0xFF3C3B6E}),
        new Theme("Niemcy",   0xF0111111, 0xF01B1B1B, 0xF02A2A2A, 0xFFFFCE00, 0xFFF2F2F2, 0xFFA0A0A0, new int[]{0xFF000000, 0xFFDD0000, 0xFFFFCE00}),
        new Theme("Ukraina",  0xF00C1626, 0xF0122238, 0xF01C3454, 0xFFFFD500, 0xFFF2F6FF, 0xFF8FA6C4, new int[]{0xFF0057B7, 0xFFFFD500}),
        new Theme("Brazylia", 0xF0101A12, 0xF0172619, 0xF0223823, 0xFFFFDF00, 0xFFF2FFF4, 0xFF93AE97, new int[]{0xFF009C3B, 0xFFFFDF00, 0xFF002776}),
        new Theme("Włochy",   0xF0141414, 0xF01E1E1E, 0xF02C2C2C, 0xFF2BB673, 0xFFF4F4F4, 0xFF9C9C9C, new int[]{0xFF009246, 0xFFFFFFFF, 0xFFCE2B37})
    );

    public static Theme byName(String name) {
        for (Theme t : ALL) if (t.name().equals(name)) return t;
        return ALL.get(0);
    }

}
