-- Autor: gabri
-- V5: Expansão do sistema SUS

-- Criação da tabela de especialidades
CREATE TABLE especialidades (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL UNIQUE,
    descricao VARCHAR(255)
);

-- Criação da tabela de unidades de saúde
CREATE TABLE unidades_saude (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    cnes VARCHAR(7) NOT NULL UNIQUE,
    endereco VARCHAR(255) NOT NULL,
    telefone VARCHAR(20)
);

-- Criação da tabela de médicos
CREATE TABLE medicos (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(255) NOT NULL,
    crm VARCHAR(255) NOT NULL UNIQUE,
    telefone VARCHAR(255),
    especialidade_id BIGINT NOT NULL,
    unidade_saude_id BIGINT NOT NULL,

    CONSTRAINT fk_medicos_especialidades
        FOREIGN KEY (especialidade_id)
        REFERENCES especialidades(id),

    CONSTRAINT fk_medicos_unidades_saude
        FOREIGN KEY (unidade_saude_id)
        REFERENCES unidades_saude(id)
);

-- Criação da tabela de receitas
CREATE TABLE receitas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    medicamento VARCHAR(255) NOT NULL,
    dosagem VARCHAR(255) NOT NULL,
    instrucoes VARCHAR(255) NOT NULL,
    data_emissao DATE NOT NULL,
    consulta_id BIGINT NOT NULL,

    CONSTRAINT fk_receitas_consultas
        FOREIGN KEY (consulta_id)
        REFERENCES consultas(id)
);

-- Relacionamento entre usuário e paciente
ALTER TABLE usuarios
    ADD COLUMN paciente_id BIGINT,
    ADD CONSTRAINT uk_usuarios_paciente
        UNIQUE (paciente_id),
    ADD CONSTRAINT fk_usuarios_pacientes
        FOREIGN KEY (paciente_id)
        REFERENCES pacientes(id);

-- Relacionamento entre consulta e médico
ALTER TABLE consultas
    ADD COLUMN medico_id BIGINT,
    ADD CONSTRAINT fk_consultas_medicos
        FOREIGN KEY (medico_id)
        REFERENCES medicos(id);

-- Relacionamentos entre exame, paciente e unidade
ALTER TABLE exames
    ADD COLUMN paciente_id BIGINT,
    ADD COLUMN unidade_saude_id BIGINT,

    ADD CONSTRAINT fk_exames_pacientes
        FOREIGN KEY (paciente_id)
        REFERENCES pacientes(id),

    ADD CONSTRAINT fk_exames_unidades_saude
        FOREIGN KEY (unidade_saude_id)
        REFERENCES unidades_saude(id);
