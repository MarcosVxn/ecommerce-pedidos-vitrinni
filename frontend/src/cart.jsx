import { createContext, useContext, useEffect, useMemo, useState } from "react";

// Carrinho só existe no navegador: preço e estoque são uma fotografia do catálogo.
// O total oficial e a reserva de estoque acontecem no backend ao incluir os itens no pedido.
const CHAVE = "vitrinni.carrinho";
const CartContext = createContext(null);

function lerSalvo() {
  try {
    const itens = JSON.parse(localStorage.getItem(CHAVE));
    return Array.isArray(itens) ? itens : [];
  } catch {
    return [];
  }
}

export function CartProvider({ children }) {
  const [itens, setItens] = useState(lerSalvo);
  useEffect(() => localStorage.setItem(CHAVE, JSON.stringify(itens)), [itens]);

  const valor = useMemo(() => {
    const limitar = (qtd, estoque) => Math.max(1, Math.min(qtd, estoque));
    return {
      itens,
      quantidadeTotal: itens.reduce((s, i) => s + i.quantidade, 0),
      subtotal: itens.reduce((s, i) => s + i.quantidade * Number(i.preco), 0),
      adicionar(produto, quantidade = 1) {
        setItens((atual) => {
          const existente = atual.find((i) => i.produtoId === produto.id);
          const base = { produtoId: produto.id, nome: produto.nome, preco: produto.preco, estoque: produto.estoque };
          if (!existente) return [...atual, { ...base, quantidade: limitar(quantidade, produto.estoque) }];
          return atual.map((i) => (i === existente ? { ...base, quantidade: limitar(i.quantidade + quantidade, produto.estoque) } : i));
        });
      },
      alterar(produtoId, quantidade) {
        setItens((atual) => atual.map((i) => (i.produtoId === produtoId ? { ...i, quantidade: limitar(quantidade, i.estoque) } : i)));
      },
      remover(produtoId) {
        setItens((atual) => atual.filter((i) => i.produtoId !== produtoId));
      },
      manterSomente(produtoIds) {
        setItens((atual) => atual.filter((i) => produtoIds.includes(i.produtoId)));
      },
    };
  }, [itens]);

  return <CartContext.Provider value={valor}>{children}</CartContext.Provider>;
}

export const useCart = () => useContext(CartContext);
