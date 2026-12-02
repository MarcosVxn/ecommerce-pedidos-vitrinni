import { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api } from "../../api.js";
import { useCart } from "../../cart.jsx";
import { Empty, ErrorAlert, Icon, Money, useLoad } from "../../components/ui.jsx";

/**
 * Foto do produto (`imagemUrl`) num quadro de proporção fixa, que reserva o espaço antes de a imagem chegar.
 * Sem URL ou se ela falhar: monograma do nome sobre o azul da paleta (ver docs/DESIGN.md).
 * `decorativa`: no card o nome vem logo abaixo, então a imagem fica fora da árvore de acessibilidade.
 * Para trocar de URL na mesma instância (prévia do formulário), use `key={url}` para reiniciar a falha.
 */
export function ProductArt({ produto, variant, decorativa = false }) {
  const [falhou, setFalhou] = useState(false);
  const classe = `product-art${variant ? ` ${variant}` : ""}`;
  const nome = produto.nome?.trim() || "Produto";
  if (produto.imagemUrl && !falhou)
    return (
      <div className={classe}>
        <img src={produto.imagemUrl} alt={decorativa ? "" : nome} loading="lazy" decoding="async"
          referrerPolicy="no-referrer" onError={() => setFalhou(true)} />
      </div>
    );
  return (
    <div className={classe} {...(decorativa ? { "aria-hidden": true } : { role: "img", "aria-label": `${nome} — sem foto` })}>
      <span>{nome.charAt(0).toUpperCase()}</span>
      {variant !== "thumb" && <small>{produto.codigo}</small>}
    </div>
  );
}

export default function Catalogo() {
  const [params, setParams] = useSearchParams();
  const nome = params.get("nome") ?? "";
  const [busca, setBusca] = useState(nome);
  const lista = useLoad(() => api.produtos.listar(nome), [nome]);
  const { adicionar, itens } = useCart();

  return (
    <>
      <section className="mb-4 mb-md-5" aria-labelledby="titulo-catalogo">
        <div className="row g-3 align-items-end">
          <div className="col-lg-7">
            <h1 id="titulo-catalogo" className="display-6 fw-bold mb-2">Catálogo</h1>
            <p className="lead text-secondary mb-0">Escolha os produtos, monte o carrinho e finalize o pedido.</p>
          </div>
          <form className="col-lg-5 d-flex gap-2" role="search" onSubmit={(e) => (e.preventDefault(), setParams(busca.trim() ? { nome: busca.trim() } : {}))}>
            <label htmlFor="busca" className="visually-hidden">Buscar produtos por nome</label>
            <input id="busca" type="search" className="form-control form-control-lg" placeholder="Buscar por nome" value={busca} onChange={(e) => setBusca(e.target.value)} />
            <button type="submit" className="btn btn-primary btn-lg" aria-label="Buscar">
              <Icon name="search" />
            </button>
          </form>
        </div>
      </section>

      {lista.loading ? (
        <div className="row row-cols-1 row-cols-sm-2 row-cols-lg-3 row-cols-xl-4 g-4" aria-busy="true" aria-label="Carregando produtos">
          {Array.from({ length: 4 }, (_, i) => (
            <div className="col" key={i}>
              <div className="surface placeholder-glow">
                <div className="product-art placeholder w-100" />
                <div className="p-3">
                  <span className="placeholder col-8 mb-2" />
                  <span className="placeholder col-4" />
                </div>
              </div>
            </div>
          ))}
        </div>
      ) : lista.error ? (
        <ErrorAlert error={lista.error} onRetry={lista.reload} />
      ) : lista.data.length === 0 ? (
        <Empty icon="search" title={nome ? `Nada encontrado para “${nome}”.` : "O catálogo ainda está vazio."}>
          {nome ? (
            <button type="button" className="btn btn-link" onClick={() => (setBusca(""), setParams({}))}>Ver todos os produtos</button>
          ) : (
            <>Cadastre produtos no <Link to="/admin/produtos">painel</Link>.</>
          )}
        </Empty>
      ) : (
        <>
          {nome && <p className="text-secondary">{lista.data.length} resultado(s) para “{nome}”.</p>}
          <ul className="row row-cols-1 row-cols-sm-2 row-cols-lg-3 row-cols-xl-4 g-4 list-unstyled">
            {lista.data.map((p) => {
              const noCarrinho = itens.find((i) => i.produtoId === p.id)?.quantidade ?? 0;
              const esgotado = p.estoque === 0;
              const limite = noCarrinho >= p.estoque;
              return (
                <li className="col" key={p.id}>
                  <article className="surface product-card position-relative">
                    <ProductArt produto={p} decorativa />
                    <div className="p-3 d-flex flex-column flex-grow-1">
                      <h2 className="h6 mb-1">
                        <Link to={`/produto/${p.id}`} className="stretched-link text-body text-decoration-none">{p.nome}</Link>
                      </h2>
                      {p.descricao && <p className="small text-secondary product-desc mb-2">{p.descricao}</p>}
                      <div className="mt-auto d-flex align-items-center justify-content-between gap-2 pt-2">
                        <span className="fs-5 fw-bold"><Money value={p.preco} /></span>
                        {esgotado ? (
                          <span className="badge badge-esgotado">Esgotado</span>
                        ) : (
                          <button
                            type="button"
                            className="btn btn-sm btn-primary position-relative"
                            style={{ zIndex: 2 }}
                            onClick={() => adicionar(p)}
                            disabled={limite}
                          >
                            <Icon name="bag-plus" /> {limite ? "No limite" : "Adicionar"}
                            <span className="visually-hidden"> {p.nome} ao carrinho</span>
                          </button>
                        )}
                      </div>
                      <span className="small text-secondary mt-1">
                        {esgotado ? "Sem estoque" : `${p.estoque} em estoque`}
                        {noCarrinho > 0 && ` · ${noCarrinho} no carrinho`}
                      </span>
                    </div>
                  </article>
                </li>
              );
            })}
          </ul>
        </>
      )}
    </>
  );
}
