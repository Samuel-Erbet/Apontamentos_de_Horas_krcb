package com.example.apontamento.controller;

import com.example.apontamento.Entity.Apontamentos;
import com.example.apontamento.Entity.ApontamentosForm;
import com.example.apontamento.Entity.Funcionario;
import com.example.apontamento.repository.ApontamentoRepository;
import com.example.apontamento.repository.FuncionariosRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import java.security.Principal;
import java.util.Collections;
import java.util.List;

// lógica que vai cuidar da parte das view das paginas
@Controller
public class View {

    @Autowired
    private ApontamentoRepository repository;

    @Autowired
    private FuncionariosRepository funcionariosRepository;

    @GetMapping("/apontamentos")

    // vai ser responsável por mostrar o formulário de apontamentos, utilizando o modelo index.html
    public ModelAndView mostrarFormulario(Authentication authentication) {

        ModelAndView mv = new ModelAndView("index");

        // vai ser autenticado a partir do email e lançar um erro caso não seja encontrado
        String email = authentication.getName();
        Funcionario funcionarioLogado = funcionariosRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario não encontrado"));

        // vai passar para a classe apontamentosForm o objeto do usuário
        var apontamentosForm = new ApontamentosForm();
        apontamentosForm.setFuncionario(funcionarioLogado);
        mv.addObject("apontamentos", apontamentosForm);

        return mv;
    }

    // vai ser responsável por passar o login do usuário utilizando o modelo login.html
    @GetMapping("/login")
    public ModelAndView login() {
        ModelAndView mv = new ModelAndView("login");
        return mv;
    }

    // vai passar a página que será acessada após login
    @GetMapping("/menu")
    public String menu(Model model, Principal principal) {

        // salva o email definido no Security
        String email = principal.getName();

        // Busca o funcionário para pegar o nome
            funcionariosRepository.findByEmail(email).ifPresent(func -> {
            model.addAttribute("nomeUsuario", func.getNome());
            model.addAttribute("matricula", func.getMatricula());
        });

        return "menu";
    }

    // vai mostrar todos os ultimos 60 apontamentos que o usuário tiver preenchido
    @GetMapping("/apontamentos/meus-apontamentos")
    public ModelAndView meusApontamentos(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()){
            return  new ModelAndView("redirect:/login");
        }

        String email = authentication.getName();

        Funcionario funcionario = funcionariosRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Funcionário não encontrado"));

        List<Apontamentos> lista = repository.findTop60ByFuncionarioMatriculaOrderByDataDescIdAsc(funcionario.getMatricula());

        // se a lista estiver vazia, sera setado uma colection vazia
        if (lista == null){
            lista = Collections.emptyList();
        }

        model.addAttribute("funcionario", funcionario);
        ModelAndView mv = new ModelAndView("meusApontamentos");
        mv.addObject("apontamentos", lista);
        mv.addObject("funcionario", funcionario);
        return mv;

    }
}
