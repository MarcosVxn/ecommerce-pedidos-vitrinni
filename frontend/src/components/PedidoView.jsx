import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { api } from "../api.js";
import { PagamentoForm } from "./PagamentoForm.jsx";
import {
  ConfirmDialog, Empty, ErrorAlert, Field, formatarData, Icon, Loading, Money, Situacao, SubmitButton, SuccessAlert, useLoad, useSubmit,
} from "./ui.jsx";

/**
 * Pedido como o backend o devolve. Ações só em ABERTO (regra do domínio);
 * cada resposta da API substitui o estado local, que nunca é editado à mão.
 */
export function PedidoView({ id, admin = false, aviso }) {
  const carga = useLoad(() => api.pedidos.buscar(id), [id]);
  const produtos = useLoad(() => api.produtos.listar(), []);
  const [pedido, setPedido] = useState(null);
  const [sucesso, setSucesso] = useState(aviso?.sucesso ?? "");
  const [avisoErro, setAvisoErro] = useState(aviso?.erro ?? null);
  const [confirmarCancelamento, setConfirmarCancelamento] = useState(false);
  const cancelamento = useSubmit();
  const navigate = useNavigate();
  const { pathname } = useLocation();
  // O aviso veio no history.state: limpa para não reaparecer ao recarregar a página.
  useEffect(() => {
    if (aviso) navigate(pathname, { replace: true, state: null });
  }, []);

  useEffect(() => setPedido(carga.data ?? null), [carga.data]);
  const cliente = useLoad(() => (pedido ? api.clientes.buscar(pedido.clienteId) : Promise.resolve(null)), [pedido?.clienteId]);

  if (carga.loading && !pedido) return <Loading label="Carregando pedido…" />;
  if (carga.error) return <ErrorAlert error={carga.error} onRetry={carga.reload} />;
  if (!pedido) return null;

  // GET /produtos só traz ativos: itens de produto inativado aparecem pelo id.
  const nomes = Object.fromEntries((produtos.data ?? []).map((p) => [p.id, p.nome]));
  const aberto = pedido.situacao === "ABERTO";

  const atualizar = (novo, mensagem) => {
    setPedido(novo);
    setSucesso(mensagem);
    setAvisoErro(null);
    produtos.reload();
  };

  async function cancelar() {
    const ok = await cancelamento.run(async () => atualizar(await api.pedidos.cancelar(pedido.id), "Pedido cancelado. O estoque dos itens foi devolvido."));
    if (ok) setConfirmarCancelamento(false);
  }

  return (
    <div className="d-grid gap-4">
      <div className="d-flex flex-wrap align-items-center gap-3">
        <h1 className="h3 mb-0">Pedido nº {pedido.numero}</h1>
        <Situacao value={pedido.situacao} />
      </div>

      <SuccessAlert onClose={() => setSucesso("")}>{sucesso}</SuccessAlert>
      <ErrorAlert error={avisoErro} />

      <div className="row g-4">
        <div className="col-lg-7 d-grid gap-4 align-content-start">
          <div className="surface p-3 p-md-4">
            <dl className="row g-2 mb-0 small">
              <dt className="col-5 col-sm-3 text-secondary fw-normal">Data</dt>
              <dd className="col-7 col-sm-9 mb-0">{formatarData(pedido.data)}</dd>
              <dt className="col-5 col-sm-3 text-secondary fw-normal">Cliente</dt>
              <dd className="col-7 col-sm-9 mb-0">{cliente.data ? `${cliente.data.nome} · ${cliente.data.email}` : `#${pedido.clienteId}`}</dd>
              <dt className="col-5 col-sm-3 text-secondary fw-normal">Código interno</dt>
              <dd className="col-7 col-sm-9 mb-0 num text-start">{pedido.id}</dd>
            </dl>
          </div>

          {pedido.itens.length === 0 ? (
            <Empty icon="cart-x" title="Este pedido ainda não tem itens.">
              {admin && aberto ? "Inclua produtos abaixo para poder pagá-lo." : null}
            </Empty>
          ) : (
            <div className="surface overflow-hidden">
              <div className="table-responsive">
                <table className="table align-middle">
                  <caption className="visually-hidden">Itens do pedido</caption>
                  <thead>
                    <tr>
                      <th scope="col">Produto</th>
                      <th scope="col" className="num">Qtd.</th>
                      <th scope="col" className="num">Preço</th>
                      <th scope="col" className="num">Total</th>
                    </tr>
                  </thead>
                  <tbody>
                    {pedido.itens.map((item) => (
                      <tr key={item.id}>
                        <td>{nomes[item.produtoId] ?? `Produto #${item.produtoId}`}</td>
                        <td className="num">{item.quantidade}</td>
                        <td className="num"><Money value={item.preco} /></td>
                        <td className="num"><Money value={item.total} /></td>
                      </tr>
                    ))}
                  </tbody>
                  <tfoot>
                    <tr>
                      <th scope="row" colSpan={3} className="text-end">Total do pedido</th>
                      <td className="num fw-bold fs-5"><Money value={pedido.total} /></td>
                    </tr>
                  </tfoot>
                </table>
              </div>
            </div>
          )}

          {admin && aberto && <AdicionarItem pedido={pedido} produtos={produtos} onAdicionado={(p) => atualizar(p, "Item incluído. O estoque foi reservado.")} />}
        </div>

        <div className="col-lg-5 d-grid gap-3 align-content-start">
          {aberto ? (
            <>
              <PagamentoForm pedido={pedido} onPago={(p) => atualizar(p, "Pagamento aprovado (demonstração). Pedido pago.")} />
              <div className="surface p-3 d-flex flex-wrap align-items-center justify-content-between gap-2">
                <span className="small text-secondary">Cancelar libera o estoque reservado pelos itens.</span>
                <button type="button" className="btn btn-outline-danger" onClick={() => setConfirmarCancelamento(true)}>
                  Cancelar pedido
                </button>
              </div>
            </>
          ) : (
            <div className="surface p-3 p-md-4">
              <p className="mb-0">
                <Icon name={pedido.situacao === "PAGO" ? "check2-circle" : "x-circle"} />{" "}
                {pedido.situacao === "PAGO" ? "Pedido pago. Não há mais ações disponíveis." : "Pedido cancelado. Não há mais ações disponíveis."}
              </p>
            </div>
          )}
        </div>
      </div>

      <ConfirmDialog
        open={confirmarCancelamento}
        title={`Cancelar o pedido nº ${pedido.numero}?`}
        confirmLabel="Cancelar pedido"
        danger
        pending={cancelamento.pending}
        onConfirm={cancelar}
        onCancel={() => setConfirmarCancelamento(false)}
      >
        <ErrorAlert error={cancelamento.error} />
        O pedido passa para Cancelado e não poderá ser pago nem alterado.
      </ConfirmDialog>
    </div>
  );
}

function AdicionarItem({ pedido, produtos, onAdicionado }) {
  const [form, setForm] = useState({ produtoId: "", quantidade: "1" });
  const { pending, error, run } = useSubmit();
  const lista = produtos.data ?? [];

  async function enviar(e) {
    e.preventDefault();
    const item = { produtoId: form.produtoId ? Number(form.produtoId) : null, quantidade: form.quantidade ? Number(form.quantidade) : null };
    const ok = await run(async () => onAdicionado(await api.pedidos.adicionarItem(pedido.id, item)));
    if (ok) setForm({ produtoId: "", quantidade: "1" });
  }

  return (
    <form onSubmit={enviar} noValidate className="surface p-3 p-md-4">
      <h2 className="h5">Incluir item</h2>
      <p className="small text-secondary">O preço é copiado do produto e o estoque é baixado na hora. Repetir um produto cria outra linha.</p>
      <ErrorAlert error={error} />
      {produtos.error && <ErrorAlert error={produtos.error} onRetry={produtos.reload} />}
      <fieldset className="row g-3 align-items-end" disabled={pending}>
        <Field as="select" className="col-sm-7" label="Produto" value={form.produtoId} onChange={(e) => setForm((f) => ({ ...f, produtoId: e.target.value }))} error={error?.campos?.produtoId}>
          <option value="">{produtos.loading ? "Carregando…" : "Selecione…"}</option>
          {lista.map((p) => (
            <option key={p.id} value={p.id} disabled={p.estoque === 0}>
              {p.nome} — {p.estoque} em estoque
            </option>
          ))}
        </Field>
        <Field className="col-6 col-sm-2" type="number" min="1" label="Qtd." value={form.quantidade} onChange={(e) => setForm((f) => ({ ...f, quantidade: e.target.value }))} error={error?.campos?.quantidade} />
        <div className="col-6 col-sm-3">
          <SubmitButton pending={pending} className="btn btn-outline-primary w-100">
            Incluir
          </SubmitButton>
        </div>
      </fieldset>
    </form>
  );
}
