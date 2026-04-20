package microservice.user.reactive.login.domain.service;

import microservice.user.reactive.login.domain.config.Const;
import org.springframework.stereotype.Component;

@Component
public class DniValidationService {

    // Validación para DNI (Cédula Colombiana)
    // Requiere: Solo números, entre 6 y 10 dígitos, sin ceros a la izquierda
    public boolean isValidDni(String dni) {
        return dni != null && Const.PATTERN_DNI.matcher(dni).matches();
    }
}
