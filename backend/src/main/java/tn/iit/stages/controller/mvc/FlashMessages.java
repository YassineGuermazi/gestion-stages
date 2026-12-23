package tn.iit.stages.controller.mvc;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Utilitaire standardisant les clés de messages flash (pattern Post/Redirect/Get)
 * consommées par {@code templates/fragments/alerts.html}.
 */
public final class FlashMessages {

    public static final String SUCCESS = "successMessage";
    public static final String ERROR = "errorMessage";
    public static final String WARNING = "warningMessage";
    public static final String INFO = "infoMessage";

    private FlashMessages() {
    }

    public static void addSuccess(RedirectAttributes redirectAttributes, String message) {
        redirectAttributes.addFlashAttribute(SUCCESS, message);
    }

    public static void addError(RedirectAttributes redirectAttributes, String message) {
        redirectAttributes.addFlashAttribute(ERROR, message);
    }

    public static void addWarning(RedirectAttributes redirectAttributes, String message) {
        redirectAttributes.addFlashAttribute(WARNING, message);
    }

    public static void addInfo(RedirectAttributes redirectAttributes, String message) {
        redirectAttributes.addFlashAttribute(INFO, message);
    }
}
