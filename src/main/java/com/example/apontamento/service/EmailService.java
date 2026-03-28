package com.example.apontamento.service;

import com.example.apontamento.Entity.Apontamentos;
import com.example.apontamento.Entity.ApontamentosForm;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

// Essa classe vai ser responsável por disparar um email toda vez que um apontamento for feito
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Async
    public void enviarEmail(ApontamentosForm form, String emailGestor) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            String nomeFuncionario = form.getFuncionario().getNome();
            String dataTitulo = form.getItens().isEmpty() ? "N/A" : form.getItens().get(0).getData().toString();

            // Montagem do HTML (Mantenha sua lógica de StringBuilder aqui)
            StringBuilder linhasTabela = new StringBuilder();
            for (Apontamentos item : form.getItens()) {
                linhasTabela.append(String.format(
                        "<tr>" +
                                "<td style='border: 1px solid #ddd; padding: 8px;'>%s</td>" +
                                "<td style='border: 1px solid #ddd; padding: 8px;'>%s</td>" +
                                "<td style='border: 1px solid #ddd; padding: 8px;'>%s</td>" +
                                "<td style='border: 1px solid #ddd; padding: 8px;'>%s</td>" +
                                "<td style='border: 1px solid #ddd; padding: 8px;'>%s</td>" +
                                "<td style='border: 1px solid #ddd; padding: 8px;'>%s</td>" +
                                "<td style='border: 1px solid #ddd; padding: 8px;'>%s</td>" +
                                "</tr>",
                        form.getFuncionario().getMatricula(), item.getData(), item.getCodigoParada(),
                        item.getNumeroOs(), item.getDescricao(), item.getHorarioInicio(), item.getHorarioFim()
                ));
            }

            String corpoHtml = "<html>... seu html aqui com " + linhasTabela.toString() + " ...</html>";

            helper.setFrom("apontamentoskrcb@gmail.com", "Sistema KRCB");
            helper.setTo(emailGestor);
            helper.setSubject("Apontamento: " + nomeFuncionario + " | " + dataTitulo);
            helper.setText(corpoHtml, true); // true indica que é HTML

            mailSender.send(message);

        } catch (Exception e) {
            System.err.println("erro no envio: " + e.getMessage());
        }
    }
}