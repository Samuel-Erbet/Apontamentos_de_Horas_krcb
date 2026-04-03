# Apontamentos KRCB Online


## 1. Descrição 


Este projeto é um formulário que serve para a utilização de apontamentos de hora 
para oficinas. O intuito dele é otimizar o processo reduzindo a utilização de folhas de papel e facilitar 
o acesso a essas informações, além de evitar perda de dados importantes durante seu armazenamento e transporte.

## 2. Por quê usar?


* Permite otimizar seu tempo para tarefas mais importantes dentro de uma oficina.
* Reduz a quantidade de papel consumida, o que é benéfico para seu bolso e para o meio ambiente.
* Maior facilidade de gerenciar dados. Além de reduzir grandemente a perca de dados.
* Redução de armazenamento. Não será mais necessário cuidar de caixas e caixas de papel. 


## 3. Funcionalidades


* Sistema de login
* Possibilidade de consultar os apontamentos feitos
* Formulário para criação de apontamento
* Envio de uma notificação para os supervisores 



## 4. Tecnologias


Esse projeto foi construído utilizando as seguintes tecnologias:
* linguagens: 
  * Java
  * Java Script
  * HTML
  * CSS
  <br></br>
* Banco de dados:
  * MySQL
  <br></br>
* Frameworks:
  * Spring Boot
  <br></br>
* Bibliotecas:
  * Spring Security
  * Spring Web
  * Spring Data JPA
  * Thymeleaf
  * FlyWay
  <br></br>

## 5. Pré-requisitos


Pré requisitos de versão das tecnologias usadas.

```
    IntelliJ IDEA Community Edition : 2025.2.5 ou superior
    Java :                 21.0.9
    MySQL-connector :      9.5.0
    MySQL :                9.4
    Spring-boot :          4.0.1
    Spring-boot-jpa:       4.0.1
    Spring-boot-security:  4.0.1
    Spring-boot-thymeleaf: 4.0.1
    Spring-boot-webmvc:    4.0.1
    Spring-web:            7.0.2
```

## 7. Análise de Dados e Relatórios

### Interface de Consulta no Excel
A extração e filtragem das informações são feitas diretamente pelo Excel, utilizando uma tabela dinâmica chamada 
"Filtros". Esta tabela funciona como o painel de controle do usuário, onde são inseridos três parâmetros essenciais:

* Unidade: Define a sede ou localidade específica da empresa.

* Data Início e Data Final: Delimitam o período exato para a análise dos apontamentos.

O sistema é flexível, permitindo a inclusão futura de novos filtros, como número de matrícula ou categorias específicas,
conforme a necessidade da operação.

### Segurança e Acesso
A conexão é estabelecida através da função "Obter Dados" do MySQL, utilizando o endereço do servidor e o banco de dados 
hospedado. Por questões de segurança, o acesso é feito obrigatoriamente pelo usuário leitor_excel. Este usuário possui 
permissões restritas apenas para leitura (consultas SQL), o que impede qualquer alteração ou exclusão acidental dos
dados originais por parte do usuário final.

### Automação do Filtro (Power Query)
Para que o Excel "converse" com o banco de dados e entenda os filtros aplicados, utilizamos o código abaixo no Editor 
Avançado. Ele é responsável por capturar o que foi digitado na tabela "Filtros", tratar as informações 
(como converter textos para minúsculo para evitar erros de digitação) e buscar no servidor apenas os registros que 
batem com os critérios:


```
Sub GerarRelatorioSimples()
    ' Declaração de objetos para conexão (ADODB) e variáveis de controle
    Dim conn As Object, rs As Object
    Dim dataInicio As String, dataFim As String, unidade As String
    Dim sql As String, strConn As String
    
    ' Altera o cursor para "ampulheta" indicando processamento ao usuário
    Application.Cursor = xlWait

    ' --- CAPTURA E FORMATAÇÃO DE FILTROS ---
    ' Captura os valores das células da aba MENU e formata as datas para o padrão SQL (Ano-Mês-Dia)
    On Error Resume Next
    dataInicio = Format(Sheets("MENU").Range("A2").Value, "yyyy-mm-dd")
    dataFim = Format(Sheets("MENU").Range("B2").Value, "yyyy-mm-dd")
    unidade = Sheets("MENU").Range("C2").Value
    On Error GoTo 0

    ' Validação de preenchimento: impede a execução se houver campos vazios
    If dataInicio = "" Or dataFim = "" Or unidade = "" Then
        Application.Cursor = xlDefault
        MsgBox "Por favor, preencha as DATAS e a UNIDADE antes de gerar!", vbExclamation, "Atenção"
        Exit Sub
    End If

    ' --- CONFIGURAÇÃO DA CONEXÃO ---
    ' Inicializa os objetos de banco de dados
    Set conn = CreateObject("ADODB.Connection")
    Set rs = CreateObject("ADODB.Recordset")
    
    ' String de Conexão: Define Driver ODBC, Servidor, Porta, Banco, Usuário e Senha
    strConn = "DRIVER={MySQL ODBC 9.6 Unicode Driver};" & _
              "SERVER=XXXXXXX;" & _
              "PORT=XXXXX;" & _
              "DATABASE=XXXXX;" & _
              "USER=XXXXXX;" & _
              "PASSWORD=XXXXX;" & _
              "OPTION=3;"

    ' Tenta abrir a conexão com o banco; em caso de falha, pula para o rótulo ErroConexao
    On Error GoTo ErroConexao
    conn.Open strConn

    ' --- CONSTRUÇÃO DA QUERY SQL ---
    ' Seleciona as colunas da tabela 'apontamentos' filtrando pelo intervalo de datas
    sql = "SELECT data, funcionario_matricula, unidade, numero_os, descricao, " & _
          "horario_inicio, horario_fim, codigo_parada " & _
          "FROM apontamentos " & _
          "WHERE DATE(data) >= '" & dataInicio & "' AND DATE(data) <= '" & dataFim & "'"
    
    ' Adiciona filtro de Unidade caso o usuário não tenha selecionado "TODAS"
    If UCase(Trim(unidade)) <> "TODAS" Then
        sql = sql & " AND UPPER(TRIM(unidade)) = '" & UCase(Trim(unidade)) & "'"
    End If
    
    ' Ordenação cronológica para facilitar a leitura do relatório
    sql = sql & " ORDER BY data ASC, horario_inicio ASC"

    ' --- PROCESSAMENTO DOS DADOS NO EXCEL ---
    With Sheets("RELATORIO")
        .Cells.Clear ' Limpa a aba de relatório antes de inserir novos dados
        
        ' Configura o cursor do banco para permitir contagem de registros e abre a consulta
        rs.CursorLocation = 3
        rs.Open sql, conn
        
        ' Validação: Se o banco retornar vazio, encerra o processo
        If rs.EOF Then
            Application.Cursor = xlDefault
            MsgBox "Nenhum apontamento encontrado para este período/unidade.", vbInformation, "Busca Vazia"
            GoTo FecharConexao
        End If

        ' Inserção Dinâmica de Cabeçalhos baseada nos nomes das colunas do banco
        Dim j As Integer
        For j = 0 To rs.Fields.Count - 1
            .Cells(1, j + 1).Value = UCase(rs.Fields(j).Name)
        Next j
        
        ' Descarrega o conjunto de resultados (Recordset) a partir da linha 2
        .Range("A2").CopyFromRecordset rs
        
        ' --- FORMATAÇÃO VISUAL ---
        .Columns.AutoFit ' Ajusta largura das colunas
        .Range("A1").CurrentRegion.Borders.LineStyle = 1 ' Aplica bordas em tudo
        .Range("A1:H1").Interior.Color = RGB(15, 76, 110) ' Define cor de fundo do cabeçalho (Azul)
        .Range("A1:H1").Font.Color = RGB(255, 255, 255)  ' Cor da fonte (Branco)
        .Range("A1:H1").Font.Bold = True               ' Texto em Negrito
    End With

    ' Retorna o cursor ao normal e avisa o sucesso
    Application.Cursor = xlDefault
    MsgBox "Relatório gerado com sucesso!", vbInformation, "Sistema KRCB"

' --- ENCERRAMENTO SEGURO ---
FecharConexao:
    If rs.State = 1 Then rs.Close
    If conn.State = 1 Then conn.Close
    Application.Cursor = xlDefault
    Exit Sub

' --- TRATAMENTO DE ERROS ---
ErroConexao:
    Application.Cursor = xlDefault
    MsgBox "Erro de Conexão com o Banco de Dados: " & Err.Description, vbCritical, "Falha Técnica"
    If Not conn Is Nothing Then
        If conn.State = 1 Then conn.Close
    End If
End Sub



```



### Resultado Final
Após a configuração inicial, o processo de uso é imediato: o usuário altera os valores de unidade ou data na planilha e 
clica em Atualizar. O sistema processa a requisição na nuvem e retorna o relatório filtrado instantaneamente, garantindo
uma análise rápida, segura e sem burocracia técnica.

# Apontamentos_de_Horas_krcb
# Apontamentos_de_Horas_krcb
