package it.unibo.tevla.viewstate;

import java.util.Objects;

/**
 * Stato visualizzabile di un'area speciale del tavoliere.
 */
public final class AreaViewState {

    private final String label;
    private final String ownerText;
    private final String checkerStyleClass;
    private final int checkerCount;
    private final boolean sourceSelectable;
    private final boolean selected;

    /**
     * Crea lo stato visualizzabile di un'area speciale senza esporre tipi del Model alla View.
     *
     * @param label etichetta dell'area
     * @param ownerText proprietario presentabile dell'area
     * @param checkerStyleClass classe CSS delle pedine di quest'area
     * @param checkerCount numero di pedine nell'area
     * @param sourceSelectable {@code true} se l'area puo' essere scelta come sorgente
     * @param selected {@code true} se l'area e' la sorgente selezionata
     * @throws NullPointerException se etichetta, proprietario o classe CSS sono nulli
     * @throws IllegalArgumentException se il numero di pedine e' negativo
     */
    public AreaViewState(
        final String label,
        final String ownerText,
        final String checkerStyleClass,
        final int checkerCount,
        final boolean sourceSelectable,
        final boolean selected
    ) {
        this.label = Objects.requireNonNull(label, "L'etichetta dell'area non puo' essere nulla.");
        this.ownerText = Objects.requireNonNull(ownerText, "Il proprietario dell'area non puo' essere nullo.");
        this.checkerStyleClass = Objects.requireNonNull(
            checkerStyleClass,
            "La classe CSS delle pedine non puo' essere nulla."
        );
        if (checkerCount < 0) {
            throw new IllegalArgumentException("Il numero di pedine non puo' essere negativo.");
        }
        this.checkerCount = checkerCount;
        this.sourceSelectable = sourceSelectable;
        this.selected = selected;
    }

    public String getLabel() {
        return label;
    }

    public String getOwnerText() {
        return ownerText;
    }

    public String getCheckerStyleClass() {
        return checkerStyleClass;
    }

    public int getCheckerCount() {
        return checkerCount;
    }

    public boolean isSourceSelectable() {
        return sourceSelectable;
    }

    public boolean isSelected() {
        return selected;
    }

    public boolean hasCheckers() {
        return checkerCount > 0;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AreaViewState area)) {
            return false;
        }
        return checkerCount == area.checkerCount
            && sourceSelectable == area.sourceSelectable
            && selected == area.selected
            && label.equals(area.label)
            && ownerText.equals(area.ownerText)
            && checkerStyleClass.equals(area.checkerStyleClass);
    }

    @Override
    public int hashCode() {
        return Objects.hash(label, ownerText, checkerStyleClass, checkerCount, sourceSelectable, selected);
    }

    @Override
    public String toString() {
        return "AreaViewState{label=" + label
            + ", ownerText=" + ownerText
            + ", checkerStyleClass=" + checkerStyleClass
            + ", checkerCount=" + checkerCount
            + ", sourceSelectable=" + sourceSelectable
            + ", selected=" + selected
            + "}";
    }
}
