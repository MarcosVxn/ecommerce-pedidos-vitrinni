-- Dados de exemplo para a apresentação. Idempotente (ON CONFLICT / NOT EXISTS): rodar de novo não duplica.
-- As fotos são do Unsplash (precisam de internet no navegador); o VT-108 fica sem foto de propósito
-- para mostrar o monograma. O estoque já desconta as unidades reservadas pelos pedidos abaixo.

INSERT INTO produto (codigo, nome, descricao, preco, quantidade_estoque, ativo, imagem_url) VALUES
 ('VT-101', 'Fone de ouvido over-ear', 'Conchas acolchoadas e arco ajustável, para ouvir por horas sem cansar.', 349.90, 14, TRUE,
  'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&q=75&auto=format&fit=crop'),
 ('VT-102', 'Caneca de cerâmica', 'Cerâmica branca fosca, 300 ml. Vai ao micro-ondas e à lava-louças.', 59.90, 38, TRUE,
  'https://images.unsplash.com/photo-1514228742587-6b1558fcca3d?w=800&q=75&auto=format&fit=crop'),
 ('VT-103', 'Relógio minimalista', 'Caixa de 40 mm com pulseira de silicone branca e mostrador limpo.', 289.00, 8, TRUE,
  'https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800&q=75&auto=format&fit=crop'),
 ('VT-104', 'Ecobag de lona', 'Lona natural resistente, alças reforçadas. Cabe as compras da semana.', 45.00, 22, TRUE,
  'https://images.unsplash.com/photo-1544816155-12df9643f363?w=800&q=75&auto=format&fit=crop'),
 ('VT-105', 'Óculos de sol clássicos', 'Armação preta em acetato e lentes com proteção UV400.', 219.90, 5, TRUE,
  'https://images.unsplash.com/photo-1572635196237-14b3f281503f?w=800&q=75&auto=format&fit=crop'),
 ('VT-106', 'Sérum facial 30 ml', 'Frasco âmbar com conta-gotas. Textura leve, absorção rápida.', 119.00, 0, TRUE,
  'https://images.unsplash.com/photo-1608571423902-eed4a5ad8108?w=800&q=75&auto=format&fit=crop'),
 ('VT-107', 'Tênis de corrida', 'Cabedal em malha respirável e entressola macia para o dia a dia.', 499.00, 10, TRUE,
  'https://images.unsplash.com/photo-1491553895911-0055eca6402d?w=800&q=75&auto=format&fit=crop'),
 ('VT-108', 'Vela aromática de soja', 'Sem foto cadastrada: mostra o monograma local no lugar da imagem.', 79.90, 18, TRUE, NULL)
ON CONFLICT (codigo) DO NOTHING;

INSERT INTO cliente (nome, documento, email, telefone, logradouro, numero, bairro, cidade, estado, cep) VALUES
 ('Ana Souza', '12345678909', 'ana@exemplo.com', '11987654321', 'Rua das Flores', '120', 'Centro', 'São Paulo', 'SP', '01001-000'),
 ('Bruno Lima', '98765432100', 'bruno@exemplo.com', '21987654321', 'Avenida Atlântica', '120', 'Centro', 'Rio de Janeiro', 'RJ', '22010-000')
ON CONFLICT (documento) DO NOTHING;

-- Pedido 1001 (Ana, pago): fone + 2 canecas = R$ 469,70.
INSERT INTO pedido (numero, cliente_id, data_pedido, situacao)
SELECT 1001, id, 20261201, 'PAGO' FROM cliente WHERE documento = '12345678909'
ON CONFLICT (numero) DO NOTHING;
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco)
SELECT p.id, pr.id, v.qtd, pr.preco
FROM pedido p, (VALUES ('VT-101', 1), ('VT-102', 2)) AS v(codigo, qtd), produto pr
WHERE p.numero = 1001 AND pr.codigo = v.codigo
  AND NOT EXISTS (SELECT 1 FROM item_pedido i WHERE i.pedido_id = p.id);

-- Pedido 1002 (Bruno, aberto): óculos + 3 ecobags = R$ 354,90.
INSERT INTO pedido (numero, cliente_id, data_pedido, situacao)
SELECT 1002, id, 20261202, 'ABERTO' FROM cliente WHERE documento = '98765432100'
ON CONFLICT (numero) DO NOTHING;
INSERT INTO item_pedido (pedido_id, produto_id, quantidade, preco)
SELECT p.id, pr.id, v.qtd, pr.preco
FROM pedido p, (VALUES ('VT-105', 1), ('VT-104', 3)) AS v(codigo, qtd), produto pr
WHERE p.numero = 1002 AND pr.codigo = v.codigo
  AND NOT EXISTS (SELECT 1 FROM item_pedido i WHERE i.pedido_id = p.id);
