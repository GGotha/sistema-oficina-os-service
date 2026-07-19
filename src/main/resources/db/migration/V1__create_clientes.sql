CREATE TABLE clientes (
    id UUID PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    telefone VARCHAR(20),
    cpf VARCHAR(14) UNIQUE,
    cnpj VARCHAR(18) UNIQUE,
    dt_criacao TIMESTAMP NOT NULL,
    dt_atualizacao TIMESTAMP,
    dt_exclusao TIMESTAMP
);
