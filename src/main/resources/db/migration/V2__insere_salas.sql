-- As quatro salas fixas da academia fazem parte da estrutura do sistema,
-- por isso são criadas por migration (em qualquer ambiente, inclusive produção).
-- As capacidades podem ser ajustadas depois pela API.
INSERT INTO salas (tipo, nome, capacidade) VALUES ('SPINNING', 'Spinning', 15);
INSERT INTO salas (tipo, nome, capacidade) VALUES ('MUSCULACAO', 'Musculação', 30);
INSERT INTO salas (tipo, nome, capacidade) VALUES ('FIT_DANCE', 'Fit Dance', 20);
INSERT INTO salas (tipo, nome, capacidade) VALUES ('PILATES', 'Pilates', 10);
