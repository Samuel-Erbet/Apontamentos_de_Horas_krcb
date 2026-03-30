package com.example.apontamento.controller;

import com.example.apontamento.Entity.Apontamentos;
import com.example.apontamento.Entity.ApontamentosForm;
import com.example.apontamento.Entity.Funcionario;
import com.example.apontamento.repository.ApontamentoRepository;
import com.example.apontamento.repository.FuncionariosRepository;
import com.example.apontamento.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import java.time.Duration;
import java.util.List;

@Controller
public class ApontamentoController {

    @Autowired
    private ApontamentoRepository repository;

    @Autowired
    private EmailService enviarEmail;

    @Autowired
    private FuncionariosRepository funcionarioRepository;

    // lista das validações do strategy
    @Autowired
    private List<ValidationApontamentos> validacoes;


    @PostMapping("apontamentos/form/save")
    public String saveAPontamento(@ModelAttribute("apontamentos") ApontamentosForm list,
                                  Authentication authentication,
                                  Model model,
                                  BindingResult result
                                  ) {
        //vai armazenar o valor do email logado
        String emailLogado = authentication.getName();

        // vai procurar o user pelo email
        Funcionario funcionario = funcionarioRepository.findByEmail(emailLogado)
                .orElseThrow(() -> new RuntimeException("erro ao buscar funcionário"));

        // vai armazenar o gestor
        Funcionario gestor = funcionario.getGestor();

        // valores de unidade e data
        var unidade = list.getItens().get(0).getUnidade();
        var data = list.getItens().get(0).getData();

        // se unidade e data forem deixadas vazias ele não conseguira salvar o form
        if (unidade == null || unidade.isBlank() || data == null) {
            model.addAttribute("error", "preencha a UNIDADE e a DATA ");
            return "index";
        }

        // vai guardar os apontamentos em uma váriavel
        List<Apontamentos> itensParaSalvar = list.getItens().stream()
                .toList();


        // valor que representa a soma de horas que o usuário preenche
        double totalMinutos = 0;

        // vai percorrer cada linha que o user preencheu e vai fazer as validações
        try {
            for (Apontamentos ap : itensParaSalvar) {
                for (ValidationApontamentos validacao : validacoes) {
                    // vai pular a validacao dos minutos porque ela pode ser validada no final
                        validacao.validate(ap);
                }

                // Atribuições básicas
                ap.setUnidade(unidade);
                ap.setData(data);
                ap.setFuncionario(funcionario);

                // Soma os minutos para a validação final
                totalMinutos += Duration.between(ap.getHorarioInicio(), ap.getHorarioFim()).toMinutes();
            }

            // se o total de horas for menor que 480 retorna para o form
            if (totalMinutos < 480) {
                throw new RuntimeException("A soma das horas deu " + totalMinutos + " min. Precisa de pelo menos 480 (8h)");
            }

            // vai salvar se passar na validação
            repository.saveAll(itensParaSalvar);
            validateEmail(gestor, list);
            return "redirect:/success";

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("apontamentos", list);
            return "index";
        }
    }

    // página que o user será enviado caso de certo
    @GetMapping("/success")
    public String sucesso(){
        return "success";
    }


    // lógica que pega o usuário do gestor e envia a menssagem pelo email dele
    //  valida se o gestor existe
    public void validateEmail(Funcionario gestor, ApontamentosForm list){
        if(gestor != null){

            String emailGestor = gestor.getEmail();

            // valida se o seu email é válido
            if(emailGestor != null && emailGestor.contains("@")){
                try {
                    enviarEmail.enviarEmail(list, emailGestor);
                } catch (Exception e) {
                    System.err.println("erro ao enviar email");
                }
            } else {
                System.err.println("o gestor possui email mas é invalido");
            }
        } else {
            System.err.println("o usuário não possui gestor");
        }
    }

}
