package com.example.apontamento.controller.strategy;

import com.example.apontamento.Entity.Apontamentos;
import com.example.apontamento.controller.ValidationApontamentos;
import org.springframework.stereotype.Component;

@Component
public class HorarioValidationStrategy implements ValidationApontamentos {


    @Override
    public void validate(Apontamentos ap) {
        if (ap.getHorarioInicio() == null || ap.getHorarioFim() == null) {
            throw new RuntimeException("o horário está vazio");
        }
    }
}
