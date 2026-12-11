-- V3: dados de exemplo (seed) para desenvolvimento e para o vídeo de demonstração (03-Modelo de dados, seção 7).
-- Regra do Flyway: um arquivo que já rodou nunca é editado; mudanças viram um arquivo novo (V4, V5...).
-- Produtos e marcas são fictícios (PRD). Datas de validade sempre calculadas a partir do dia (D07).
-- Antes de gravar o vídeo, recriar o banco: docker compose down -v e docker compose up -d.

-- ===== Categorias: 5 grupos e 17 subcategorias (D01, D02) =====

INSERT INTO categoria (nome) VALUES
    ('Mercearia'), ('Bebidas'), ('Hortifrúti'), ('Laticínios'), ('Lanches');

INSERT INTO categoria (nome, categoria_pai_id)
SELECT sub.nome, pai.id
FROM (VALUES
    ('Mercearia',  'Café'),
    ('Mercearia',  'Arroz e feijão'),
    ('Mercearia',  'Massas'),
    ('Mercearia',  'Açúcar e adoçantes'),
    ('Bebidas',    'Sucos'),
    ('Bebidas',    'Refrigerantes'),
    ('Bebidas',    'Águas'),
    ('Bebidas',    'Chás prontos'),
    ('Hortifrúti', 'Frutas'),
    ('Hortifrúti', 'Legumes e verduras'),
    ('Laticínios', 'Leites'),
    ('Laticínios', 'Iogurtes'),
    ('Laticínios', 'Queijos'),
    ('Lanches',    'Biscoitos'),
    ('Lanches',    'Barras de cereal'),
    ('Lanches',    'Salgadinhos')
) AS sub (grupo, nome)
JOIN categoria pai ON pai.nome = sub.grupo AND pai.categoria_pai_id IS NULL;

-- ===== Alergênicos: lista fixa de 8 grupos (D03) =====

INSERT INTO alergenico (nome) VALUES
    ('Cereais com glúten'), ('Crustáceos'), ('Ovos'), ('Peixes'),
    ('Amendoim'), ('Soja'), ('Leite'), ('Castanhas e nozes');

-- ===== Produtos: 40, sempre numa subcategoria =====
-- Colunas da lista abaixo: subcategoria, nome, marca, descrição, preço, embalagem, unidade,
-- ingredientes, contém lactose, contém glúten, estoque, atributos, dias até a validade.
-- Estoque 0 = "Indisponível" (HU-02). Validade de 5 dias = perto do vencimento.

INSERT INTO produto (nome, marca, descricao, categoria_id, preco, quantidade_embalagem, unidade,
                     ingredientes, contem_lactose, contem_gluten, estoque, atributos, data_validade)
SELECT p.nome, p.marca, p.descricao, c.id, p.preco, p.emb, p.unidade,
       p.ingredientes, p.lactose, p.gluten, p.estoque, p.atributos::jsonb,
       CURRENT_DATE + p.dias_validade
FROM (VALUES
    -- Café
    ('Café', 'Café em Grãos Torra Média', 'Grão Nobre', 'Café 100% arábica em grãos, sabor equilibrado e notas de chocolate.', 38.90, 500, 'g', 'Café torrado em grãos.', false, false, 30, '{"tipo": "grãos", "torra": "média"}', 365),
    ('Café', 'Café em Grãos Torra Escura', 'Grão Nobre', 'Café em grãos de torra escura, encorpado e intenso.', 41.90, 500, 'g', 'Café torrado em grãos.', false, false, 25, '{"tipo": "grãos", "torra": "escura"}', 365),
    ('Café', 'Café Moído Torra Média', 'Serra Alta', 'Café moído para coador e cafeteira, sabor suave.', 29.90, 500, 'g', 'Café torrado e moído.', false, false, 50, '{"tipo": "moído", "torra": "média"}', 300),
    ('Café', 'Café Moído Especial Torra Clara', 'Serra Alta', 'Café especial de torra clara, com acidez frutada.', 34.90, 250, 'g', 'Café torrado e moído.', false, false, 20, '{"tipo": "moído", "torra": "clara"}', 300),
    ('Café', 'Café em Cápsulas Torra Média', 'Serra Alta', 'Cápsulas de café espresso de torra média, compatíveis com máquinas comuns.', 22.90, 10, 'un', 'Café torrado e moído.', false, false, 40, '{"tipo": "cápsula", "torra": "média"}', 365),
    -- Arroz e feijão
    ('Arroz e feijão', 'Arroz Branco Tipo 1', 'Bom Campo', 'Arroz branco agulhinha, tipo 1.', 27.90, 5, 'kg', 'Arroz branco.', false, false, 35, NULL, 365),
    ('Arroz e feijão', 'Arroz Integral', 'Bom Campo', 'Arroz integral, rico em fibras.', 7.99, 1, 'kg', 'Arroz integral.', false, false, 30, NULL, 300),
    ('Arroz e feijão', 'Feijão Carioca', 'Bom Campo', 'Feijão carioca tipo 1, cozimento rápido.', 8.49, 1, 'kg', 'Feijão carioca.', false, false, 45, NULL, 300),
    ('Arroz e feijão', 'Feijão Preto', 'Bom Campo', 'Feijão preto tipo 1.', 8.99, 1, 'kg', 'Feijão preto.', false, false, 0, NULL, 300),
    -- Massas
    ('Massas', 'Macarrão Espaguete', 'Massa Fina', 'Macarrão de sêmola tipo espaguete.', 5.49, 500, 'g', 'Sêmola de trigo enriquecida com ferro e ácido fólico.', false, true, 60, NULL, 365),
    ('Massas', 'Macarrão de Arroz', 'Massa Fina', 'Macarrão de arroz tipo parafuso, sem glúten.', 12.90, 500, 'g', 'Farinha de arroz.', false, false, 25, NULL, 365),
    -- Açúcar e adoçantes
    ('Açúcar e adoçantes', 'Açúcar Cristal', 'Doce Vida', 'Açúcar cristal de cana.', 4.99, 1, 'kg', 'Açúcar cristal.', false, false, 60, NULL, 730),
    ('Açúcar e adoçantes', 'Adoçante Líquido de Stévia', 'Doce Vida', 'Adoçante líquido à base de stévia.', 14.90, 80, 'ml', 'Água, edulcorante glicosídeos de esteviol e conservante sorbato de potássio.', false, false, 30, NULL, 540),
    -- Sucos
    ('Sucos', 'Suco de Uva Integral', 'Pomar Vivo', 'Suco de uva integral, sem adição de açúcar.', 15.90, 1, 'L', 'Suco de uva integral.', false, false, 30, '{"sabor": "uva"}', 365),
    ('Sucos', 'Suco de Laranja Integral', 'Pomar Vivo', 'Suco de laranja integral pasteurizado.', 11.90, 1, 'L', 'Suco de laranja integral.', false, false, 25, '{"sabor": "laranja"}', 60),
    -- Refrigerantes
    ('Refrigerantes', 'Refrigerante de Guaraná', 'Pomar Vivo', 'Refrigerante sabor guaraná.', 8.99, 2, 'L', 'Água gaseificada, açúcar, extrato de guaraná, acidulante ácido cítrico e conservante benzoato de sódio.', false, false, 40, '{"sabor": "guaraná"}', 180),
    ('Refrigerantes', 'Refrigerante de Cola Zero Açúcar', 'Pomar Vivo', 'Refrigerante sabor cola, sem açúcar.', 9.49, 2, 'L', 'Água gaseificada, extrato de noz-de-cola, cafeína, edulcorantes aspartame e acessulfame de potássio, acidulante ácido fosfórico e corante caramelo.', false, false, 40, '{"sabor": "cola"}', 180),
    -- Águas
    ('Águas', 'Água Mineral sem Gás', 'Fonte Clara', 'Água mineral natural sem gás.', 2.99, 1.5, 'L', 'Água mineral natural.', false, false, 80, NULL, 365),
    ('Águas', 'Água Mineral com Gás', 'Fonte Clara', 'Água mineral natural gaseificada.', 2.49, 500, 'ml', 'Água mineral natural e gás carbônico.', false, false, 60, NULL, 365),
    -- Chás prontos
    ('Chás prontos', 'Chá Mate com Limão', 'Folha Verde', 'Chá mate pronto para beber, sabor limão.', 7.49, 1.5, 'L', 'Água, açúcar, extrato de erva-mate, suco de limão e acidulante ácido cítrico.', false, false, 30, '{"sabor": "limão"}', 120),
    ('Chás prontos', 'Chá Verde com Gengibre', 'Folha Verde', 'Chá verde pronto para beber, com gengibre.', 8.90, 1, 'L', 'Água, açúcar, extrato de chá verde e extrato de gengibre.', false, false, 0, '{"sabor": "gengibre"}', 120),
    -- Frutas (ingredientes repetem o nome do produto)
    ('Frutas', 'Banana Prata', 'Sítio Aurora', 'Banana prata fresca, vendida por quilo.', 6.99, 1, 'kg', 'Banana prata.', false, false, 40, NULL, 7),
    ('Frutas', 'Maçã Gala', 'Sítio Aurora', 'Maçã gala fresca, vendida por quilo.', 11.90, 1, 'kg', 'Maçã gala.', false, false, 30, NULL, 15),
    ('Frutas', 'Morango', 'Sítio Aurora', 'Morango fresco em bandeja.', 9.90, 250, 'g', 'Morango.', false, false, 15, NULL, 5),
    -- Legumes e verduras
    ('Legumes e verduras', 'Tomate', 'Sítio Aurora', 'Tomate fresco, vendido por quilo.', 8.49, 1, 'kg', 'Tomate.', false, false, 35, NULL, 10),
    ('Legumes e verduras', 'Alface Crespa', 'Sítio Aurora', 'Alface crespa fresca, unidade.', 3.99, 1, 'un', 'Alface crespa.', false, false, 20, NULL, 7),
    -- Leites
    ('Leites', 'Leite Integral', 'Primavera', 'Leite UHT integral.', 5.49, 1, 'L', 'Leite integral.', true, false, 60, NULL, 120),
    ('Leites', 'Leite Sem Lactose', 'Primavera', 'Leite UHT integral zero lactose.', 6.49, 1, 'L', 'Leite integral e enzima lactase.', false, false, 40, NULL, 120),
    ('Leites', 'Bebida Vegetal de Amêndoas', 'Primavera', 'Bebida vegetal de amêndoas, sem lactose.', 16.90, 1, 'L', 'Água, amêndoas, sal e estabilizante goma gelana.', false, false, 20, NULL, 180),
    -- Iogurtes
    ('Iogurtes', 'Iogurte Natural Integral', 'Primavera', 'Iogurte natural integral, sem açúcar.', 3.49, 170, 'g', 'Leite integral e fermento lácteo.', true, false, 30, NULL, 15),
    ('Iogurtes', 'Iogurte Grego Zero Lactose', 'Primavera', 'Iogurte grego cremoso, zero lactose.', 4.99, 100, 'g', 'Leite, creme de leite, açúcar, enzima lactase e fermento lácteo.', false, false, 25, NULL, 15),
    -- Queijos
    ('Queijos', 'Queijo Mussarela Fatiado', 'Primavera', 'Queijo mussarela fatiado.', 9.90, 150, 'g', 'Leite, sal, fermento lácteo, coalho e cloreto de cálcio.', true, false, 25, NULL, 30),
    ('Queijos', 'Queijo Minas Frescal', 'Primavera', 'Queijo minas frescal.', 22.90, 500, 'g', 'Leite, sal, coalho e cloreto de cálcio.', true, false, 12, NULL, 5),
    -- Biscoitos
    ('Biscoitos', 'Biscoito Cream Cracker', 'Crocante', 'Biscoito salgado tipo cream cracker.', 5.49, 200, 'g', 'Farinha de trigo enriquecida com ferro e ácido fólico, gordura vegetal, sal e fermento.', false, true, 45, NULL, 240),
    ('Biscoitos', 'Biscoito de Polvilho', 'Crocante', 'Biscoito de polvilho assado, sem glúten.', 6.90, 100, 'g', 'Polvilho, óleo vegetal, ovos e sal.', false, false, 30, NULL, 180),
    ('Biscoitos', 'Cookies com Gotas de Chocolate', 'Crocante', 'Cookies amanteigados com gotas de chocolate.', 7.49, 120, 'g', 'Farinha de trigo, açúcar, gordura vegetal, gotas de chocolate, leite em pó e lecitina de soja.', true, true, 35, NULL, 240),
    -- Barras de cereal
    ('Barras de cereal', 'Barra de Cereal Banana e Aveia', 'Energia Natural', 'Barra de cereal com banana e aveia.', 2.79, 25, 'g', 'Aveia, banana desidratada, xarope de glicose e mel.', false, false, 60, NULL, 240),
    ('Barras de cereal', 'Barra de Proteína de Amendoim', 'Energia Natural', 'Barra de proteína sabor pasta de amendoim.', 8.90, 45, 'g', 'Proteína do leite, pasta de amendoim, cacau e edulcorante sucralose.', true, false, 0, NULL, 240),
    -- Salgadinhos
    ('Salgadinhos', 'Amendoim Torrado Salgado', 'Crocante', 'Amendoim torrado e salgado.', 6.49, 150, 'g', 'Amendoim, óleo vegetal e sal.', false, false, 40, NULL, 240),
    ('Salgadinhos', 'Batata Chips Original', 'Crocante', 'Batata chips sabor original.', 8.99, 100, 'g', 'Batata, óleo vegetal e sal.', false, false, 35, NULL, 180)
) AS p (subcategoria, nome, marca, descricao, preco, emb, unidade,
        ingredientes, lactose, gluten, estoque, atributos, dias_validade)
JOIN categoria c ON c.nome = p.subcategoria AND c.categoria_pai_id IS NOT NULL;

-- ===== Alergênicos dos produtos: "Contém" e "Pode conter" (D04) =====

INSERT INTO produto_alergenico (produto_id, alergenico_id, tipo)
SELECT pr.id, al.id, x.tipo
FROM (VALUES
    ('Macarrão Espaguete',             'Cereais com glúten', 'CONTEM'),
    ('Macarrão Espaguete',             'Ovos',               'PODE_CONTER'),
    ('Leite Integral',                 'Leite',              'CONTEM'),
    ('Leite Sem Lactose',              'Leite',              'CONTEM'),
    ('Bebida Vegetal de Amêndoas',     'Castanhas e nozes',  'CONTEM'),
    ('Iogurte Natural Integral',       'Leite',              'CONTEM'),
    ('Iogurte Grego Zero Lactose',     'Leite',              'CONTEM'),
    ('Queijo Mussarela Fatiado',       'Leite',              'CONTEM'),
    ('Queijo Minas Frescal',           'Leite',              'CONTEM'),
    ('Biscoito Cream Cracker',         'Cereais com glúten', 'CONTEM'),
    ('Biscoito Cream Cracker',         'Leite',              'PODE_CONTER'),
    ('Biscoito Cream Cracker',         'Soja',               'PODE_CONTER'),
    ('Biscoito de Polvilho',           'Ovos',               'CONTEM'),
    ('Biscoito de Polvilho',           'Leite',              'PODE_CONTER'),
    ('Cookies com Gotas de Chocolate', 'Cereais com glúten', 'CONTEM'),
    ('Cookies com Gotas de Chocolate', 'Leite',              'CONTEM'),
    ('Cookies com Gotas de Chocolate', 'Soja',               'CONTEM'),
    ('Cookies com Gotas de Chocolate', 'Castanhas e nozes',  'PODE_CONTER'),
    ('Barra de Cereal Banana e Aveia', 'Cereais com glúten', 'PODE_CONTER'),
    ('Barra de Proteína de Amendoim',  'Amendoim',           'CONTEM'),
    ('Barra de Proteína de Amendoim',  'Leite',              'CONTEM'),
    ('Amendoim Torrado Salgado',       'Amendoim',           'CONTEM')
) AS x (produto, alergenico, tipo)
JOIN produto pr ON pr.nome = x.produto
JOIN alergenico al ON al.nome = x.alergenico;

-- ===== Usuário fixo de teste: "Ana", a persona do PRD =====

INSERT INTO usuario (nome, email) VALUES ('Ana', 'ana@exemplo.com');

-- ===== Pedidos antigos, um por status (HU-09) =====
-- O total é a soma dos itens. Nome e preço dos itens são cópias do momento da compra (D09).
-- O status RECEBIDO aparece nos pedidos novos feitos durante os testes.

INSERT INTO pedido (usuario_id, status, total, criado_em, status_atualizado_em)
SELECT u.id, x.status, x.total, now() - x.criado_ha, now() - x.atualizado_ha
FROM (VALUES
    ('ENTREGUE',          99.73, INTERVAL '20 days', INTERVAL '18 days'),
    ('CANCELADO',         17.98, INTERVAL '10 days', INTERVAL '10 days'),
    ('SAIU_PARA_ENTREGA', 44.88, INTERVAL '1 day',   INTERVAL '2 hours'),
    ('EM_SEPARACAO',      51.88, INTERVAL '3 hours', INTERVAL '1 hour')
) AS x (status, total, criado_ha, atualizado_ha)
CROSS JOIN usuario u
WHERE u.email = 'ana@exemplo.com';

INSERT INTO item_pedido (pedido_id, produto_id, nome_produto, preco_unitario, quantidade)
SELECT pe.id, pr.id, pr.nome, pr.preco, x.quantidade
FROM (VALUES
    ('ENTREGUE',          'Café Moído Torra Média',    2),  -- 59,80
    ('ENTREGUE',          'Leite Integral',            6),  -- 32,94
    ('ENTREGUE',          'Banana Prata',              1),  --  6,99 -> total 99,73
    ('CANCELADO',         'Refrigerante de Guaraná',   2),  -- 17,98 -> total 17,98
    ('SAIU_PARA_ENTREGA', 'Arroz Branco Tipo 1',       1),  -- 27,90
    ('SAIU_PARA_ENTREGA', 'Feijão Carioca',            2),  -- 16,98 -> total 44,88
    ('EM_SEPARACAO',      'Café em Grãos Torra Média', 1),  -- 38,90
    ('EM_SEPARACAO',      'Leite Sem Lactose',         2)   -- 12,98 -> total 51,88
) AS x (status, produto, quantidade)
JOIN pedido pe ON pe.status = x.status
JOIN produto pr ON pr.nome = x.produto;
