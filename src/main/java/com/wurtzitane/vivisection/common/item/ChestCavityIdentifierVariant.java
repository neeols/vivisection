package com.wurtzitane.vivisection.common.item;

public enum ChestCavityIdentifierVariant {
    NORMAL(false),
    LUMINOUS(true);

    private final boolean revealsAuthorOnLabel;

    ChestCavityIdentifierVariant(boolean revealsAuthorOnLabel) {
        this.revealsAuthorOnLabel = revealsAuthorOnLabel;
    }

    public boolean revealsAuthorOnLabel() {
        return revealsAuthorOnLabel;
    }
}
