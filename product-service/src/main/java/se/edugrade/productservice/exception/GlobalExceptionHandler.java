package se.edugrade.productservice.exception;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import se.edugrade.productservice.productimport.CsvParsingException;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception e) throws Exception {
        // Spring inbyggt
        if (e instanceof AuthenticationException || e instanceof AccessDeniedException) {
            throw e;
        }
        log.error("Oväntat fel i product-service", e);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Ett oväntat fel inträffade i product-service.");
        problem.setProperty("code", "INTERNAL_ERROR");
        return problem;
    }

    // Den uppladdade avtalslistan gick inte att läsa. Den gamla listan är orörd
    @ExceptionHandler(CsvParsingException.class)
    public ProblemDetail handleInvalidProductList(CsvParsingException exception) {
        log.warn("Ogiltig avtalslista: {}", exception.getMessage());
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Importen stoppades: " + exception.getMessage() + ". Listan är oförändrad.");
        problem.setProperty("code", "INVALID_PRODUCT_LIST");
        return problem;
    }

}
