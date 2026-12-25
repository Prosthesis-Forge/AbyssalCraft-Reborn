package com.shinoow.abyssalcraft.content.guide.client;

import com.shinoow.abyssalcraft.content.guide.NecronomiconBook;

/** The colours of what a Necronomicon draws on its pages. They match the picture of the book. */
public record BookColors(int button, int buttonUnderMouse, int buttonText, int grid, int arrow) {

    private static final BookColors BROWN = new BookColors(0xFF491A12, 0xFF6F332B, 0xFFEFE5CD, 0xFF917969, 0xFF5A3020);
    private static final BookColors GREEN = new BookColors(0xFF202C23, 0xFF374B3A, 0xFFEAE9D2, 0xFF7F8A68, 0xFF1F4A36);
    private static final BookColors RED = new BookColors(0xFF510000, 0xFF78181D, 0xFFF1E3D0, 0xFF94625A, 0xFF6A1414);
    private static final BookColors PURPLE = new BookColors(0xFF332352, 0xFF574582, 0xFFEBE5EA, 0xFF7E6E8A, 0xFF43286E);
    private static final BookColors GRAY = new BookColors(0xFF202024, 0xFF3A3A41, 0xFFE7E9F3, 0xFF6F7683, 0xFF1D4A50);

    public static BookColors of(NecronomiconBook book) {
        return switch (book) {
            case NECRONOMICON -> BROWN;
            case ABYSSAL_WASTELAND_NECRONOMICON -> GREEN;
            case DREADLANDS_NECRONOMICON -> RED;
            case OMOTHOL_NECRONOMICON -> PURPLE;
            case ABYSSALNOMICON -> GRAY;
        };
    }

    /** Behind the line of a list that is under the mouse. */
    int mark() {
        return button & 0xFFFFFF | 0x30000000;
    }
}
