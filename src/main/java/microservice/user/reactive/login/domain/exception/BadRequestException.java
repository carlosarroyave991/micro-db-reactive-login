package microservice.user.reactive.login.domain.exception;


import lombok.AllArgsConstructor;
import lombok.Builder;
import microservice.user.reactive.login.domain.exception.error.CommonErrorCode;
import microservice.user.reactive.login.domain.exception.error.ErrorCode;
import org.springframework.http.HttpStatus;

/**
 * Exception for invalid request data
 */
@AllArgsConstructor
@Builder
public class BadRequestException extends BusinessException {
    private static final ErrorCode DEFAULT_ERROR_CODE = CommonErrorCode.INVALID_INPUT;
    private static final String DEFAULT_CODE = DEFAULT_ERROR_CODE.getCode();
    private static final int STATUS_CODE = HttpStatus.BAD_REQUEST.value();

    public BadRequestException(String message) {
        super(DEFAULT_ERROR_CODE, message);
    }

    public BadRequestException(ErrorCode errorCode) {
        super(errorCode);
    }

    public BadRequestException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public BadRequestException(String code, String message) {
        super(code, message, STATUS_CODE);
    }
}
