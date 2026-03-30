package com.example.apontamento.controller.strategy;

import com.example.apontamento.Entity.Apontamentos;
import com.example.apontamento.controller.ValidationApontamentos;
import org.springframework.stereotype.Component;

@Component
public class CodigoParadaValidationStrategy implements ValidationApontamentos {
    @Override
    public void validate(Apontamentos ap) {
        if (ap.getCodigoParada() == null || ap.getCodigoParada().isBlank()) {
            throw new RuntimeException("faltou o código de parada");
        } else if (ap.getCodigoParada() == "1B" || ap.getCodigoParada() == "1A") {
                throw new RuntimeException("Faltou o número da OS");
        }
    }
}
