package com.example.apontamento.controller;

import com.example.apontamento.Entity.Apontamentos;

import java.time.Duration;

public interface ValidationApontamentos {

    void validate(Apontamentos apontamentos);


/*
            if (ap.getHorarioInicio().isAfter(ap.getHorarioFim())) {
        model.addAttribute("error", "Horário de início não pode ser maior que o fim");
        return "index";
    }


    */
}
