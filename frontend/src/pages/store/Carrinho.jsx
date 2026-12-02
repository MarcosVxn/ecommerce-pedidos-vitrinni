import { Link } from "react-router-dom";
import { useCart } from "../../cart.jsx";
import { Empty, Icon, Money } from "../../components/ui.jsx";

export default function Carrinho() {
  const { itens, subtotal, alterar, remover } = useCart();

  if (itens.length === 0)
    return (
      <>
        <h1 className="h2 mb-4">Carrinho</h1>
        <Empty icon="bag" title="Seu carrinho está vazio.">
          <Link to="/" className="btn btn-primary mt-2">Ver catálogo</Link>
        </Empty>
      </>
    );

  return (
    <>
      <h1 className="h2 mb-4">Carrinho</h1>
      <div className="row g-4">
        <div className="col-lg-8">
          <ul className="list-unstyled surface mb-0">
            {itens.map((item) => (
              <li key={item.produtoId} className="d-flex flex-wrap align-items-center gap-3 p-3 border-bottom">
                <div className="flex-grow-1" style={{ minWidth: "12rem" }}>
                  <Link to={`/produto/${item.produtoId}`} className="fw-semibold text-body">{item.nome}</Link>
                  <span className="d-block small text-secondary">
                    <Money value={item.preco} /> cada · até {item.estoque} em estoque
                  </span>
                </div>
                <div className="input-group" style={{ width: "8.5rem" }} role="group" aria-label={`Quantidade de ${item.nome}`}>
                  <button type="button" className="btn btn-outline-secondary" onClick={() => alterar(item.produtoId, item.quantidade - 1)} disabled={item.quantidade <= 1} aria-label="Diminuir">
                    <Icon name="dash" />
                  </button>
                  <output className="form-control text-center num" aria-live="polite">{item.quantidade}</output>
                  <button type="button" className="btn btn-outline-secondary" onClick={() => alterar(item.produtoId, item.quantidade + 1)} disabled={item.quantidade >= item.estoque} aria-label="Aumentar">
                    <Icon name="plus" />
                  </button>
                </div>
                <span className="fw-semibold" style={{ minWidth: "6.5rem", textAlign: "right" }}>
                  <Money value={item.quantidade * Number(item.preco)} />
                </span>
                <button type="button" className="btn btn-link text-danger p-0" onClick={() => remover(item.produtoId)}>
                  <Icon name="trash3" /> <span className="visually-hidden">Remover {item.nome}</span>
                </button>
              </li>
            ))}
          </ul>
        </div>
        <aside className="col-lg-4">
          <div className="surface p-3 p-md-4">
            <div className="d-flex justify-content-between align-items-baseline">
              <span>Subtotal estimado</span>
              <strong className="fs-4"><Money value={subtotal} /></strong>
            </div>
            <p className="small text-secondary mt-2">
              Preços e estoque são do momento em que você adicionou os produtos. O total oficial e a reserva do estoque são confirmados pela API ao criar o pedido.
            </p>
            <Link to="/checkout" className="btn btn-primary btn-lg w-100">Finalizar pedido</Link>
            <Link to="/" className="btn btn-link w-100 mt-1">Continuar comprando</Link>
          </div>
        </aside>
      </div>
    </>
  );
}
