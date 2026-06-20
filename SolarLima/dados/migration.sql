-- Adicionar coluna id_cliente à tabela simulacao (para associar simulações ao cliente)
ALTER TABLE simulacao ADD COLUMN IF NOT EXISTS id_cliente INTEGER REFERENCES cliente(id_cliente);

-- Tabela de pedidos de simulação (feitos pelo cliente, concluídos pelo admin)
CREATE TABLE IF NOT EXISTS pedido_simulacao (
    id_pedido_simulacao INTEGER PRIMARY KEY,
    data_pedido DATE NOT NULL,
    localizacao VARCHAR(255) NOT NULL,
    observacoes TEXT,
    estado VARCHAR(30) NOT NULL DEFAULT 'Pendente',
    id_cliente INTEGER REFERENCES cliente(id_cliente)
);

-- Tabela de pedidos de manutenção (feitos pelo cliente, concluídos pelo admin)
CREATE TABLE IF NOT EXISTS pedido_manutencao (
    id_pedido_manutencao INTEGER PRIMARY KEY,
    data_pedido DATE NOT NULL,
    tipo_manutencao VARCHAR(50) NOT NULL,
    prioridade VARCHAR(20) NOT NULL DEFAULT 'Média',
    descricao TEXT,
    estado VARCHAR(30) NOT NULL DEFAULT 'Pendente',
    id_cliente INTEGER REFERENCES cliente(id_cliente)
);

-- Tabela de manutenções registadas (gestão do admin)
CREATE TABLE IF NOT EXISTS manutencao (
    id_manutencao INTEGER PRIMARY KEY,
    data_manutencao DATE NOT NULL,
    tipo_manutencao VARCHAR(50) NOT NULL,
    descricao TEXT,
    prioridade VARCHAR(20) NOT NULL DEFAULT 'Média',
    estado VARCHAR(30) NOT NULL DEFAULT 'Agendada',
    id_cliente INTEGER REFERENCES cliente(id_cliente)
);
