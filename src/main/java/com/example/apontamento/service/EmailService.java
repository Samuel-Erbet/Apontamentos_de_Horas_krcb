package com.example.apontamento.service;

import com.example.apontamento.Entity.Apontamentos;
import com.example.apontamento.Entity.ApontamentosForm;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

// Essa classe vai ser responsável por disparar um email toda vez que um apontamento for feito
@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${EMAIL_SENDER}")
    private String email;

    @Async // Executa o envio em segundo plano para não travar a tela do usuário
    public void enviarEmail(ApontamentosForm form, String emailGestor) {
        try {
            // Cria a estrutura básica da mensagem de e-mail (MIME)
            MimeMessage message = mailSender.createMimeMessage();

            // Helper para configurar o e-mail com suporte a HTML e codificação UTF-8
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            // Captura o nome do funcionário e a data do primeiro item (se existir) para o título
            String nomeFuncionario = form.getFuncionario().getNome();
            String dataTitulo = form.getItens().isEmpty() ? "N/A" : form.getItens().get(0).getData().toString();

            // 1. MONTAGEM DINÂMICA DAS LINHAS DA TABELA
            StringBuilder linhasTabela = new StringBuilder();

            // Percorre a lista de apontamentos para criar uma linha (TR) para cada tarefa
            for (Apontamentos item : form.getItens()) {
                linhasTabela.append(String.format(
                        """
                        <tr>
                            <td style='border: 1px solid #ddd; padding: 8px;'>%s</td> 
                            <td style='border: 1px solid #ddd; padding: 8px;'>%s</td>
                            <td style='border: 1px solid #ddd; padding: 8px;'>%s</td>
                            <td style='border: 1px solid #ddd; padding: 8px;'>%s</td>
                            <td style='border: 1px solid #ddd; padding: 8px;'>%s</td>
                            <td style='border: 1px solid #ddd; padding: 8px;'>%s</td>
                            <td style='border: 1px solid #ddd; padding: 8px;'>%s</td>
                        </tr>
                        """,
                        form.getFuncionario().getMatricula(), // %s -> Matrícula
                        item.getData(),                        // %s -> Data do item
                        item.getCodigoParada(),               // %s -> Cód. Parada
                        (item.getNumeroOs() == null ? "" : item.getNumeroOs()),   // Trata Nulo na OS
                        (item.getDescricao() == null ? "" : item.getDescricao()), // Trata Nulo na Descrição
                        item.getHorarioInicio(),              // %s -> Hora Início
                        item.getHorarioFim()                  // %s -> Hora Fim
                ));
            }

            // 2. ESTRUTURA VISUAL DO E-MAIL (HTML + CSS INLINE)
            String corpoHtml = String.format("""
        <html>
        <body style='font-family: Arial, sans-serif; color: #333;'>
            <h2 style='color: #1a73e8;'>Relatório de Apontamento</h2>
            <p><strong>Funcionário:</strong> %s</p>
            <p><strong>Data:</strong> %s</p>
            <hr style='border: 0; border-top: 1px solid #eee;'>
            <table style='width: 100%%; border-collapse: collapse; margin-top: 15px;'>
                <thead>
                    <tr style='background-color: #f8f9fa;'>
                        <th style='border: 1px solid #ddd; padding: 10px; text-align: left;'>Matrícula</th>
                        <th style='border: 1px solid #ddd; padding: 10px; text-align: left;'>Data</th>
                        <th style='border: 1px solid #ddd; padding: 10px; text-align: left;'>Cód. Parada</th>
                        <th style='border: 1px solid #ddd; padding: 10px; text-align: left;'>OS</th>
                        <th style='border: 1px solid #ddd; padding: 10px; text-align: left;'>Descrição</th>
                        <th style='border: 1px solid #ddd; padding: 10px; text-align: left;'>Início</th>
                        <th style='border: 1px solid #ddd; padding: 10px; text-align: left;'>Fim</th>
                    </tr>
                </thead>
                <tbody>
                    %s 
                </tbody>
            </table>
            <br>
            <p style='font-size: 11px; color: #777;'>Gerado automaticamente pelo Sistema de Apontamentos KRCB.</p>
        </body>
        </html>
        """, nomeFuncionario, dataTitulo, linhasTabela.toString()); // Injeta os dados no template

            // 3. CONFIGURAÇÕES DO ENVELOPE DO E-MAIL
            helper.setFrom(email, "Sistema KRCB"); // Remetente (e-mail configurado + nome amigável)
            helper.setTo(emailGestor);              // Destinatário (E-mail do Gestor vindo do banco)
            helper.setSubject("Apontamento: " + nomeFuncionario + " | " + dataTitulo); // Assunto dinâmico
            helper.setText(corpoHtml, true);        // Define o conteúdo como HTML (true)

            // Tenta realizar o envio real através do servidor SMTP configurado
            mailSender.send(message);

        } catch (Exception e) {
            // Caso ocorra qualquer erro (timeout, senha errada), imprime no log sem derrubar o sistema
            System.err.println("Erro no envio: " + e.getMessage());
            e.printStackTrace();
        }
    }

}