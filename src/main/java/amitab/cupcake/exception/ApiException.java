package amitab.cupcake.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {

    @Getter private HttpStatus status;
    @Getter private String message;

    public ApiException(String message) {
        super(message);
    }

    public ApiException(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    public ApiException(int status, String message) {
        this.status = HttpStatus.resolve(status);
        this.message = message;
    }
}
