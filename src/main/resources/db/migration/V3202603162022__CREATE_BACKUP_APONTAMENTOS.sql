CREATE TABLE if not exists funcionario_backup (
    idbkp INT AUTO_INCREMENT PRIMARY KEY,
    matricula BIGINT,
    cargo VARCHAR(255),
    cidade VARCHAR(255),
    estado VARCHAR(255),
    nome VARCHAR(255),
    turno VARCHAR(255),
    acesso VARCHAR(255),
    senha VARCHAR(255),
    email VARCHAR(255),
    gestor_matricula BIGINT
);

CREATE TABLE if not exists apontamentos_backup (
    idbkp INT AUTO_INCREMENT PRIMARY KEY,
    id BIGINT,
    codigo_parada VARCHAR(255),
    data DATE,
    descricao TEXT,
    horario_fim TIME,
    horario_inicio TIME,
    numero_os VARCHAR(255),
    unidade VARCHAR(255),
    funcionario_matricula BIGINT,
    ultima_alteracao DATETIME
);

CREATE TRIGGER if not exists backup_funcionarios
AFTER INSERT ON funcionario
FOR EACH ROW
BEGIN
    INSERT INTO funcionario_backup (matricula, cargo, cidade, estado, nome, turno, acesso, senha, email, gestor_matricula)
    VALUES (NEW.matricula, NEW.cargo, NEW.cidade, NEW.estado, NEW.nome, NEW.turno, NEW.acesso, NEW.senha, NEW.email, NEW.gestor_matricula);
END;

CREATE TRIGGER if not exists backup_apontamentos
AFTER INSERT ON apontamentos
FOR EACH ROW
BEGIN
    INSERT INTO apontamentos_backup (id, codigo_parada, data, descricao, horario_fim, horario_inicio, numero_os, unidade, funcionario_matricula, ultima_alteracao)
    VALUES (NEW.id, NEW.codigo_parada, NEW.data, NEW.descricao, NEW.horario_fim, NEW.horario_inicio, NEW.numero_os, NEW.unidade, NEW.funcionario_matricula, NOW());
END;