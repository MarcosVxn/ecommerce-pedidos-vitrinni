import { useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../../api.js";
import { useCart } from "../../cart.jsx";
import { ErrorAlert, Icon, Loading, Money, SuccessAlert, useLoad } from "../../components/ui.jsx";
import { ProductArt } from "./Catalogo.jsx";

export default function Produto() {
  const { id } = useParams();
  const { data: produto, loading, error, reload } = useLoad(() => api.produtos.buscar(id), [id]);
  const { adicionar, itens } = useCart();
  const [quantidade, setQuantidade] = useState(1);
  const [adicionado, setAdicionado] = useState("");

  if (loading) return <Loading label="Carregando produto…" />;
  if (error)
    return (
      <>
        <ErrorAlert error={error} onRetry={error.status === 404 ? undefined : reload} />
        <Link to="/">Voltar ao catálogo</Link>
      </>
    );

  const noCarrinho = itens.find((i) => i.produtoId === produto.id)?.quantidade ?? 0;
  const disponivel = produto.estoque - noCarrinho;

  return (
    <>
      <nav aria-label="Trilha" className="mb-3">
        <Link to="/" className="d-inline-flex align-items-center gap-1"><Icon name="arrow-left" /> Catálogo</Link>
      </nav>
      <div className="row g-4 g-lg-5">
        <div className="col-md-6">
          <ProductArt produto={produto} variant="lg" />
        </div>
        <div className="col-md-6">
          <h1 className="h2 mb-1">{produto.nome}</h1>
          <p className="text-secondary small">Código {produto.codigo}</p>
          <p className="display-6 fw-bold"><Money value={produto.preco} /></p>
          {produto.descricao && <p className="lead" style={{ maxWidth: "65ch" }}>{produto.descricao}</p>}
          <p className="text-secondary">
            {produto.estoque === 0 ? "Sem estoque no momento." : `${produto.estoque} em estoque`}
            {noCarrinho > 0 && ` · ${noCarrinho} no seu carrinho`}
          </p>

          <SuccessAlert onClose={() => setAdicionado("")}>
            {adicionado && <>{adicionado} <Link to="/carrinho">Ver carrinho</Link></>}
          </SuccessAlert>

          {disponivel > 0 && (
            <form
              className="d-flex flex-wrap gap-2 align-items-end"
              onSubmit={(e) => {
                e.preventDefault();
                adicionar(produto, quantidade);
                setAdicionado(`${Math.min(quantidade, disponivel)} × ${produto.nome} no carrinho.`);
                setQuantidade(1);
              }}
            >
              <div>
                <label htmlFor="qtd" className="form-label">Quantidade</label>
                <input id="qtd" type="number" className="form-control" style={{ width: "6rem" }} min="1" max={disponivel} value={quantidade}
                  onChange={(e) => setQuantidade(Math.max(1, Math.min(disponivel, Number(e.target.value) || 1)))} />
              </div>
              <button type="submit" className="btn btn-primary btn-lg">
                <Icon name="bag-plus" /> Adicionar ao carrinho
              </button>
            </form>
          )}
          {produto.estoque > 0 && disponivel <= 0 && <p className="fw-semibold">Todo o estoque disponível já está no seu carrinho.</p>}
        </div>
      </div>
    </>
  );
}
