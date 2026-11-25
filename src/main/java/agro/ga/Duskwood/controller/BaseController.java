package agro.ga.Duskwood.controller;

import agro.ga.Duskwood.exception.RegleGestionException;
import agro.ga.Duskwood.exception.RessourceIntrouvableException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Exécute une action et prépare le message flash (succès ou erreur) avant la redirection. */
public abstract class BaseController {
    protected String action(Runnable operation, String messageSucces, RedirectAttributes ra, String redirection) {
        try {
            operation.run();
            ra.addFlashAttribute("succes", messageSucces);
        } catch (RegleGestionException | RessourceIntrouvableException e) {
            ra.addFlashAttribute("erreur", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("erreur", "Opération impossible : cet élément est utilisé par d'autres données.");
        }
        return "redirect:" + redirection;
    }
}
