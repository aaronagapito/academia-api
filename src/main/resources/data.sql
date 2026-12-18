-- Clientes de exemplo (dados inventados), carregados ao ligar a aplicação
INSERT INTO clientes (nome, cpf, telefone, email, plano, ativo) VALUES ('Ana Souza', '11122233344', '38999990001', 'ana@email.com', 'MENSAL', true);
INSERT INTO clientes (nome, cpf, telefone, email, plano, ativo) VALUES ('Bruno Lima', '22233344455', '38999990002', 'bruno@email.com', 'DIARIA', true);
INSERT INTO clientes (nome, cpf, telefone, email, plano, ativo) VALUES ('Carla Mendes', '33344455566', '38999990003', 'carla@email.com', 'MENSAL', true);

-- As quatro salas fixas da academia (capacidades de exemplo, ajustáveis pela API)
INSERT INTO salas (tipo, nome, capacidade) VALUES ('SPINNING', 'Spinning', 15);
INSERT INTO salas (tipo, nome, capacidade) VALUES ('MUSCULACAO', 'Musculação', 30);
INSERT INTO salas (tipo, nome, capacidade) VALUES ('FIT_DANCE', 'Fit Dance', 20);
INSERT INTO salas (tipo, nome, capacidade) VALUES ('PILATES', 'Pilates', 10);
