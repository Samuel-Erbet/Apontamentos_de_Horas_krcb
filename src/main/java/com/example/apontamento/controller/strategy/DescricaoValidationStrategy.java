package com.example.apontamento.controller.strategy;

import com.example.apontamento.Entity.Apontamentos;
import com.example.apontamento.controller.ValidationApontamentos;
import org.springframework.stereotype.Component;

@Component
public class DescricaoValidationStrategy implements ValidationApontamentos {


    @Override
    public void validate(Apontamentos ap) {
        if (ap.getDescricao() == null || ap.getDescricao().isBlank()) {
            throw new RuntimeException("erro, a descrição não pode estar vazia");
        }
    }
}
