-- Clientes de exemplo (dados inventados), carregados ao ligar a aplicação
INSERT INTO clientes (nome, cpf, telefone, email, plano, ativo) VALUES ('Ana Souza', '11122233344', '38999990001', 'ana@email.com', 'MENSAL', true);
INSERT INTO clientes (nome, cpf, telefone, email, plano, ativo) VALUES ('Bruno Lima', '22233344455', '38999990002', 'bruno@email.com', 'DIARIA', true);
INSERT INTO clientes (nome, cpf, telefone, email, plano, ativo) VALUES ('Carla Mendes', '33344455566', '38999990003', 'carla@email.com', 'MENSAL', true);

-- As quatro salas fixas da academia (capacidades de exemplo, ajustáveis pela API)
INSERT INTO salas (tipo, nome, capacidade) VALUES ('SPINNING', 'Spinning', 15);
INSERT INTO salas (tipo, nome, capacidade) VALUES ('MUSCULACAO', 'Musculação', 30);
INSERT INTO salas (tipo, nome, capacidade) VALUES ('FIT_DANCE', 'Fit Dance', 20);
INSERT INTO salas (tipo, nome, capacidade) VALUES ('PILATES', 'Pilates', 10);

-- Produtos de exemplo da lanchonete e da loja (o suco começa abaixo do estoque mínimo)
INSERT INTO produtos (nome, setor, preco, quantidade_estoque, estoque_minimo, ativo) VALUES ('Água mineral 500 ml', 'LANCHONETE', 3.00, 48, 12, true);
INSERT INTO produtos (nome, setor, preco, quantidade_estoque, estoque_minimo, ativo) VALUES ('Barra de proteína', 'LANCHONETE', 8.50, 20, 5, true);
INSERT INTO produtos (nome, setor, preco, quantidade_estoque, estoque_minimo, ativo) VALUES ('Açaí 300 ml', 'LANCHONETE', 14.00, 15, 5, true);
INSERT INTO produtos (nome, setor, preco, quantidade_estoque, estoque_minimo, ativo) VALUES ('Suco natural 400 ml', 'LANCHONETE', 9.00, 3, 5, true);
INSERT INTO produtos (nome, setor, preco, quantidade_estoque, estoque_minimo, ativo) VALUES ('Garrafa squeeze', 'LOJA', 25.00, 10, 3, true);
INSERT INTO produtos (nome, setor, preco, quantidade_estoque, estoque_minimo, ativo) VALUES ('Toalha de academia', 'LOJA', 35.00, 6, 2, true);
INSERT INTO produtos (nome, setor, preco, quantidade_estoque, estoque_minimo, ativo) VALUES ('Luva de treino', 'LOJA', 49.90, 4, 2, true);
