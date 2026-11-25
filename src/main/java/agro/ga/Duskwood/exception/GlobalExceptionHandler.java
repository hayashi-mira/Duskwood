package agro.ga.Duskwood.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/** S5 : gestion centralisée des erreurs. */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String introuvable(RessourceIntrouvableException e, Model model) {
        model.addAttribute("titre", "Ressource introuvable");
        model.addAttribute("message", e.getMessage());
        return "error/erreur";
    }

    @ExceptionHandler(RegleGestionException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String regle(RegleGestionException e, Model model) {
        model.addAttribute("titre", "Opération refusée");
        model.addAttribute("message", e.getMessage());
        return "error/erreur";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String integrite(DataIntegrityViolationException e, Model model) {
        model.addAttribute("titre", "Opération impossible");
        model.addAttribute("message", "Cet élément est utilisé par d'autres données ou existe déjà.");
        return "error/erreur";
    }
}
