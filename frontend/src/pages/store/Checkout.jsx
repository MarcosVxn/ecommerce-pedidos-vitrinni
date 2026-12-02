import { Fragment, useRef, useState } from "react";
import { Link, Navigate, useNavigate } from "react-router-dom";
import { api } from "../../api.js";
import { useCart } from "../../cart.jsx";
import { CLIENTE_VAZIO, ClienteFields, formParaCliente } from "../../components/ClienteFields.jsx";
import { ErrorAlert, Field, Loading, Money, SubmitButton, useLoad, useSubmit } from "../../components/ui.jsx";
import { hojeNumero, proximoNumero } from "../../regras.js";

/** Cria o pedido no backend: POST /pedidos e depois um POST /itens por produto. Pagamento fica na página do pedido. */
export async function criarPedido(clienteId, itens) {
  let pedido;
  // `numero` é escolhido pelo cliente da API e é único: se outro pedido levar o número antes, recalcula uma vez.
  for (let tentativa = 1; !pedido; tentativa++) {
    const numero = proximoNumero(await api.pedidos.listar());
    try {
      pedido = await api.pedidos.criar({ numero, clienteId, data: hojeNumero() });
    } catch (e) {
      if (e.status !== 409 || tentativa === 2) throw e;
    }
  }
  const falhas = [];
  for (const item of itens) {
    try {
      pedido = await api.pedidos.adicionarItem(pedido.id, { produtoId: item.produtoId, quantidade: item.quantidade });
    } catch (e) {
      falhas.push(`“${item.nome}”: ${e.message.replace(/\.?$/, ".")}`);
    }
  }
  return { pedido, falhas };
}

export default function Checkout() {
  const navigate = useNavigate();
  const cart = useCart();
  const [modo, setModo] = useState("existente");
  const [cliente, setCliente] = useState(null);
  const criacao = useSubmit();
  // navigate() roda como transição: sem esta marca, o carrinho vazio redirecionaria para /carrinho antes.
  const concluido = useRef(false);

  if (cart.itens.length === 0 && !criacao.pending && !concluido.current) return <Navigate to="/carrinho" replace />;

  async function finalizar() {
    await criacao.run(async () => {
      const { pedido, falhas } = await criarPedido(cliente.id, cart.itens);
      const incluidos = new Set(pedido.itens.map((i) => i.produtoId));
      concluido.current = true;
      cart.manterSomente(cart.itens.filter((i) => !incluidos.has(i.produtoId)).map((i) => i.produtoId));
      // Erros viajam como objeto simples: o history.state não preserva instâncias de ApiError.
      const aviso = falhas.length
        ? { erro: { titulo: "Pedido criado, mas nem todos os itens entraram", message: `${falhas.join(" ")} Esses itens continuam no carrinho. Você pode pagar o que entrou ou cancelar o pedido.` } }
        : { sucesso: "Pedido criado e estoque reservado. Escolha a forma de pagamento para concluir." };
      navigate(`/pedido/${pedido.id}`, { state: aviso });
    });
  }

  return (
    <>
      <h1 className="h2 mb-4">Finalizar pedido</h1>
      <div className="row g-4">
        <section className="col-lg-7" aria-labelledby="passo-cliente">
          <div className="surface p-3 p-md-4">
            <h2 id="passo-cliente" className="h5">1. Quem está comprando</h2>
            <p className="small text-secondary">Não há login nesta versão: escolha um cliente cadastrado ou cadastre um novo.</p>
            {cliente ? (
              <div className="d-flex flex-wrap align-items-center justify-content-between gap-2 demo-note rounded p-3">
                <span>
                  <strong>{cliente.nome}</strong>
                  <span className="d-block small">{cliente.email}</span>
                </span>
                <button type="button" className="btn btn-sm btn-outline-primary" onClick={() => setCliente(null)} disabled={criacao.pending}>
                  Trocar
                </button>
              </div>
            ) : (
              <>
                <div className="btn-group mb-3" role="group" aria-label="Como identificar o cliente">
                  {[["existente", "Já tenho cadastro"], ["novo", "Novo cadastro"]].map(([v, r]) => (
                    <Fragment key={v}>
                      <input type="radio" className="btn-check" name="modo-cliente" id={`modo-${v}`} checked={modo === v} onChange={() => setModo(v)} />
                      <label className="btn btn-outline-primary" htmlFor={`modo-${v}`}>{r}</label>
                    </Fragment>
                  ))}
                </div>
                {modo === "existente" ? <EscolherCliente onEscolher={setCliente} /> : <NovoCliente onCriado={setCliente} />}
              </>
            )}
          </div>
        </section>

        <aside className="col-lg-5" aria-labelledby="passo-resumo">
          <div className="surface p-3 p-md-4">
            <h2 id="passo-resumo" className="h5">2. Confirme os itens</h2>
            <ul className="list-unstyled small mb-3">
              {cart.itens.map((i) => (
                <li key={i.produtoId} className="d-flex justify-content-between gap-2 py-1 border-bottom">
                  <span>{i.quantidade} × {i.nome}</span>
                  <Money value={i.quantidade * Number(i.preco)} />
                </li>
              ))}
            </ul>
            <div className="d-flex justify-content-between align-items-baseline mb-2">
              <span>Subtotal estimado</span>
              <strong className="fs-5"><Money value={cart.subtotal} /></strong>
            </div>
            <p className="small text-secondary">Ao criar o pedido, o estoque é reservado e a API calcula o total oficial. O pagamento vem a seguir.</p>
            <ErrorAlert error={criacao.error} />
            <button type="button" className="btn btn-primary btn-lg w-100" onClick={finalizar} disabled={!cliente || criacao.pending}>
              {criacao.pending && <span className="spinner-border spinner-border-sm me-2" aria-hidden="true" />}
              {criacao.pending ? "Criando pedido…" : "Criar pedido"}
            </button>
            {!cliente && <p className="small text-secondary mt-2 mb-0">Identifique o cliente para continuar.</p>}
            <Link to="/carrinho" className="btn btn-link w-100 mt-1">Voltar ao carrinho</Link>
          </div>
        </aside>
      </div>
    </>
  );
}

function EscolherCliente({ onEscolher }) {
  const { data, loading, error, reload } = useLoad(() => api.clientes.listar(), []);
  const [id, setId] = useState("");
  if (loading) return <Loading label="Carregando clientes…" />;
  if (error) return <ErrorAlert error={error} onRetry={reload} />;
  if (data.length === 0) return <p>Nenhum cliente cadastrado ainda. Use “Novo cadastro”.</p>;
  return (
    <form className="row g-2 align-items-end" onSubmit={(e) => (e.preventDefault(), id && onEscolher(data.find((c) => String(c.id) === id)))}>
      <Field as="select" className="col-sm-8" label="Cliente" value={id} onChange={(e) => setId(e.target.value)}>
        <option value="">Selecione…</option>
        {data.map((c) => <option key={c.id} value={c.id}>{c.nome} — {c.email}</option>)}
      </Field>
      <div className="col-sm-4">
        <button type="submit" className="btn btn-outline-primary w-100" disabled={!id}>Continuar</button>
      </div>
    </form>
  );
}

function NovoCliente({ onCriado }) {
  const [form, setForm] = useState(CLIENTE_VAZIO);
  const { pending, error, run } = useSubmit();
  return (
    <form noValidate onSubmit={async (e) => (e.preventDefault(), await run(async () => onCriado(await api.clientes.criar(formParaCliente(form)))))}>
      <ErrorAlert error={error} />
      <ClienteFields form={form} setForm={setForm} campos={error?.campos} disabled={pending} />
      <SubmitButton pending={pending} className="btn btn-primary mt-3">Cadastrar e continuar</SubmitButton>
    </form>
  );
}
