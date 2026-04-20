package microservice.user.reactive.login.domain.service;

import org.springframework.stereotype.Component;


import static microservice.user.reactive.login.domain.config.Const.PATTERN_PHONE;


@Component
public class PhoneValidationService {
    // El patrón definido requiere: entre 6 a 10 numeros
    public boolean isValidPhone(String phone) {
        return phone != null && PATTERN_PHONE.matcher(phone).matches();
    }
}
