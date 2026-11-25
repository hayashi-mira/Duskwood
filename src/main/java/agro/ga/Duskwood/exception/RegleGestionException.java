package agro.ga.Duskwood.exception;

/** Violation d'une règle de gestion métier (R1, R2, R3 et règles complémentaires). */
public class RegleGestionException extends RuntimeException {
    public RegleGestionException(String message) { super(message); }
}
