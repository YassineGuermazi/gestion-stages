package tn.iit.stages.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.ui.Model;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Gestionnaire global des exceptions SSR (Spring MVC / Thymeleaf).
 * Strictement scopé sur {@code tn.iit.stages.controller.mvc} afin de ne jamais
 * interférer avec les réponses JSON de l'API REST ({@code /api/**}).
 */
@ControllerAdvice(basePackages = "tn.iit.stages.controller.mvc")
public class GlobalMvcExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalMvcExceptionHandler.class);

    @ExceptionHandler(ResourceNotFoundException.class)
    public String handleResourceNotFound(
            ResourceNotFoundException ex,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {
        return renderError(
                response,
                model,
                HttpStatus.NOT_FOUND,
                "Ressource introuvable",
                ex.getMessage(),
                request.getRequestURI(),
                "error/404");
    }

    @ExceptionHandler({
            BusinessRuleException.class,
            IllegalArgumentException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class
    })
    public String handleBadRequest(
            Exception ex,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {
        String detail = ex.getMessage();
        if (ex instanceof MethodArgumentTypeMismatchException mismatch) {
            detail = String.format("Le paramètre '%s' a une valeur invalide.", mismatch.getName());
        } else if (ex instanceof MissingServletRequestParameterException missing) {
            detail = String.format("Le paramètre obligatoire '%s' est manquant.", missing.getParameterName());
        } else if (detail == null || detail.isBlank()) {
            detail = "La requête envoyée est invalide ou ne respecte pas une règle métier.";
        }
        return renderError(
                response,
                model,
                HttpStatus.BAD_REQUEST,
                "Requête invalide",
                detail,
                request.getRequestURI(),
                "error/400");
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public String handleDuplicateResource(
            DuplicateResourceException ex,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {
        return renderError(
                response,
                model,
                HttpStatus.CONFLICT,
                "Conflit de données",
                ex.getMessage(),
                request.getRequestURI(),
                "error/400");
    }

    @ExceptionHandler(Exception.class)
    public String handleUnexpectedException(
            Exception ex,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) throws Exception {
        if (ex instanceof AccessDeniedException || ex instanceof AuthenticationException) {
            throw ex;
        }
        log.error("Erreur interne SSR sur {}", request.getRequestURI(), ex);
        return renderError(
                response,
                model,
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Erreur interne du serveur",
                "Une erreur inattendue s'est produite. Veuillez réessayer ultérieurement.",
                request.getRequestURI(),
                "error/500");
    }

    private String renderError(
            HttpServletResponse response,
            Model model,
            HttpStatus status,
            String errorTitle,
            String errorDetail,
            String requestPath,
            String viewName) {
        response.setStatus(status.value());
        model.addAttribute("activePage", "");
        model.addAttribute("statusCode", status.value());
        model.addAttribute("errorTitle", errorTitle);
        model.addAttribute("errorDetail", errorDetail);
        model.addAttribute("requestPath", requestPath);
        return viewName;
    }
}
