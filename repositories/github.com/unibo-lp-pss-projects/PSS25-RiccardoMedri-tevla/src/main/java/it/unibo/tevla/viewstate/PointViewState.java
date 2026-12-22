package it.unibo.tevla.viewstate;

import java.util.Objects;

/**
 * Stato visualizzabile di un punto del tavoliere.
 */
public final class PointViewState {

    private static final int FIRST_POINT_IDENTIFIER = 1;
    private static final int LAST_POINT_IDENTIFIER = 24;

    private final int identifier;
    private final String ownerText;
    private final String checkerStyleClass;
    private final int checkerCount;
    private final boolean sourceSelectable;
    private final boolean selected;
    private final boolean legalDestination;

    /**
     * Crea lo stato visualizzabile di un punto senza esporre tipi del Model alla View.
     *
     * @param identifier identificativo del punto, da 1 a 24
     * @param ownerText proprietario presentabile, oppure stringa vuota se il punto e' vuoto
     * @param checkerStyleClass classe CSS delle pedine, oppure stringa vuota se il punto e' vuoto
     * @param checkerCount numero di pedine sul punto
     * @param sourceSelectable {@code true} se la View puo' notificare questo punto come sorgente
     * @param selected {@code true} se il punto e' la sorgente selezionata
     * @throws IllegalArgumentException se identificativo, conteggio o coerenza proprietario/conteggio non sono validi
     */
    public PointViewState(
        final int identifier,
        final String ownerText,
        final String checkerStyleClass,
        final int checkerCount,
        final boolean sourceSelectable,
        final boolean selected
    ) {
        this(identifier, ownerText, checkerStyleClass, checkerCount, sourceSelectable, selected, false);
    }

    /**
     * Crea lo stato visualizzabile di un punto includendo l'eventuale evidenziazione
     * come destinazione legale.
     *
     * @param identifier identificativo del punto, da 1 a 24
     * @param ownerText proprietario presentabile, oppure stringa vuota se il punto e' vuoto
     * @param checkerStyleClass classe CSS delle pedine, oppure stringa vuota se il punto e' vuoto
     * @param checkerCount numero di pedine sul punto
     * @param sourceSelectable {@code true} se la View puo' notificare questo punto come sorgente
     * @param selected {@code true} se il punto e' la sorgente selezionata
     * @param legalDestination {@code true} se il punto e' destinazione legale per la sorgente selezionata
     * @throws IllegalArgumentException se identificativo, conteggio o coerenza proprietario/conteggio non sono validi
     */
    public PointViewState(
        final int identifier,
        final String ownerText,
        final String checkerStyleClass,
        final int checkerCount,
        final boolean sourceSelectable,
        final boolean selected,
        final boolean legalDestination
    ) {
        validateIdentifier(identifier);
        if (checkerCount < 0) {
            throw new IllegalArgumentException("Il numero di pedine non puo' essere negativo.");
        }
        if (checkerCount == 0 && !isBlank(ownerText)) {
            throw new IllegalArgumentException("Un punto vuoto non puo' avere un proprietario.");
        }
        if (checkerCount > 0 && isBlank(ownerText)) {
            throw new IllegalArgumentException("Un punto occupato deve avere un proprietario.");
        }
        this.identifier = identifier;
        this.ownerText = normalize(ownerText);
        this.checkerStyleClass = normalize(checkerStyleClass);
        this.checkerCount = checkerCount;
        this.sourceSelectable = sourceSelectable;
        this.selected = selected;
        this.legalDestination = legalDestination;
    }

    public int getIdentifier() {
        return identifier;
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

    public boolean isLegalDestination() {
        return legalDestination;
    }

    public boolean hasCheckers() {
        return checkerCount > 0;
    }

    @Override
    public boolean equals(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PointViewState point)) {
            return false;
        }
        return identifier == point.identifier
            && checkerCount == point.checkerCount
            && sourceSelectable == point.sourceSelectable
            && selected == point.selected
            && legalDestination == point.legalDestination
            && ownerText.equals(point.ownerText)
            && checkerStyleClass.equals(point.checkerStyleClass);
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            identifier,
            ownerText,
            checkerStyleClass,
            checkerCount,
            sourceSelectable,
            selected,
            legalDestination
        );
    }

    @Override
    public String toString() {
        return "PointViewState{identifier=" + identifier
            + ", ownerText=" + ownerText
            + ", checkerStyleClass=" + checkerStyleClass
            + ", checkerCount=" + checkerCount
            + ", sourceSelectable=" + sourceSelectable
            + ", selected=" + selected
            + ", legalDestination=" + legalDestination
            + "}";
    }

    private static String normalize(final String value) {
        return value == null ? "" : value;
    }

    private static boolean isBlank(final String value) {
        return value == null || value.isEmpty();
    }

    private static void validateIdentifier(final int identifier) {
        if (identifier < FIRST_POINT_IDENTIFIER || identifier > LAST_POINT_IDENTIFIER) {
            throw new IllegalArgumentException("L'identificativo del punto deve essere compreso tra 1 e 24.");
        }
    }
}
