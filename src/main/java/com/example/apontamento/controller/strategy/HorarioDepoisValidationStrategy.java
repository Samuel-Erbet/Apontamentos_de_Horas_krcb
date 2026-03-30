package com.example.apontamento.controller.strategy;

import com.example.apontamento.Entity.Apontamentos;
import com.example.apontamento.controller.ValidationApontamentos;
import org.springframework.stereotype.Component;

@Component
public class HorarioDepoisValidationStrategy implements ValidationApontamentos {

    @Override
    public void validate(Apontamentos ap) {
        if (ap.getHorarioInicio().isAfter(ap.getHorarioFim())) {
            throw new RuntimeException("Horário de início não pode ser maior que o horário final");
        }
    }
}
