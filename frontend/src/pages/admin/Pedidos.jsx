import { Fragment, useState } from "react";
import { Link, useLocation, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { api } from "../../api.js";
import { PedidoView } from "../../components/PedidoView.jsx";
import {
  Empty, ErrorAlert, Field, formatarData, Icon, Loading, Money, PageHeader, Situacao, SubmitButton, rotuloSituacao, useLoad, useSubmit,
} from "../../components/ui.jsx";
import { hojeISO, proximoNumero, SITUACOES } from "../../regras.js";

export default function Pedidos() {
  const [params, setParams] = useSearchParams();
  const clienteId = params.get("clienteId") ?? "";
  const situacao = params.get("situacao") ?? "";
  // A API ignora `situacao` quando recebe `clienteId`: um filtro por vez.
  const modo = clienteId ? "cliente" : situacao ? "situacao" : "todos";
  const lista = useLoad(() => api.pedidos.listar(clienteId ? { clienteId } : { situacao }), [clienteId, situacao]);
  const clientes = useLoad(() => api.clientes.listar(), []);
  const [criando, setCriando] = useState(false);
  const nomes = Object.fromEntries((clientes.data ?? []).map((c) => [c.id, c.nome]));

  const mudarModo = (novo) => setParams(novo === "todos" ? {} : novo === "cliente" ? { clienteId: clientes.data?.[0]?.id ?? "" } : { situacao: "ABERTO" });

  return (
    <>
      <PageHeader title="Pedidos">
        <button type="button" className="btn btn-primary" onClick={() => setCriando(true)} disabled={criando}>
          <Icon name="plus-lg" /> Novo pedido
        </button>
      </PageHeader>

      {criando && <NovoPedido clientes={clientes} onCancel={() => setCriando(false)} />}

      <form className="surface p-3 mb-3" onSubmit={(e) => e.preventDefault()} aria-label="Filtro de pedidos">
        <div className="row g-3 align-items-end">
        <fieldset className="col-md-6">
          <legend className="form-label">Filtrar</legend>
          <div className="btn-group" role="group">
            {[
              ["todos", "Todos"],
              ["situacao", "Por situação"],
              ["cliente", "Por cliente"],
            ].map(([valor, rotulo]) => (
              <Fragment key={valor}>
                <input type="radio" className="btn-check" name="modo-filtro" id={`modo-${valor}`} checked={modo === valor} onChange={() => mudarModo(valor)}
                  disabled={valor === "cliente" && !clientes.data?.length} />
                <label className="btn btn-outline-primary btn-sm" htmlFor={`modo-${valor}`}>{rotulo}</label>
              </Fragment>
            ))}
          </div>
        </fieldset>
        {modo === "situacao" && (
          <Field as="select" className="col-md-6" label="Situação" value={situacao} onChange={(e) => setParams({ situacao: e.target.value })}>
            {SITUACOES.map((s) => <option key={s} value={s}>{rotuloSituacao(s)}</option>)}
          </Field>
        )}
        {modo === "cliente" && (
          <Field as="select" className="col-md-6" label="Cliente" value={clienteId} onChange={(e) => setParams({ clienteId: e.target.value })}>
            {(clientes.data ?? []).map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </Field>
        )}
        </div>
      </form>

      {lista.loading ? (
        <Loading label="Carregando pedidos…" />
      ) : lista.error ? (
        <ErrorAlert error={lista.error} onRetry={lista.reload} />
      ) : lista.data.length === 0 ? (
        <Empty icon="receipt" title={modo === "todos" ? "Nenhum pedido ainda." : "Nenhum pedido neste filtro."}>
          {modo === "todos" && "Pedidos feitos pela loja ou criados aqui aparecem nesta lista."}
        </Empty>
      ) : (
        <div className="surface overflow-hidden">
          <div className="table-responsive">
            <table className="table table-hover align-middle">
              <caption className="visually-hidden">Pedidos</caption>
              <thead>
                <tr>
                  <th scope="col">Nº</th>
                  <th scope="col">Cliente</th>
                  <th scope="col">Data</th>
                  <th scope="col">Situação</th>
                  <th scope="col" className="num">Itens</th>
                  <th scope="col" className="num">Total</th>
                </tr>
              </thead>
              <tbody>
                {lista.data.map((p) => (
                  <tr key={p.id}>
                    <td>
                      <Link to={`/admin/pedidos/${p.id}`} className="fw-semibold">
                        {p.numero}
                      </Link>
                    </td>
                    <td>{nomes[p.clienteId] ?? `#${p.clienteId}`}</td>
                    <td className="num text-start">{formatarData(p.data)}</td>
                    <td><Situacao value={p.situacao} /></td>
                    <td className="num">{p.itens.length}</td>
                    <td className="num"><Money value={p.total} /></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </>
  );
}

function NovoPedido({ clientes, onCancel }) {
  const navigate = useNavigate();
  const [form, setForm] = useState({ clienteId: "", numero: "", data: hojeISO() });
  const { pending, error, run } = useSubmit();
  const sugestao = useLoad(() => api.pedidos.listar().then(proximoNumero), []);
  const campos = error?.campos ?? {};
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }));
  const numero = form.numero || (sugestao.data ? String(sugestao.data) : "");

  async function enviar(e) {
    e.preventDefault();
    const corpo = {
      numero: numero ? Number(numero) : null,
      clienteId: form.clienteId ? Number(form.clienteId) : null,
      data: form.data ? Number(form.data.replaceAll("-", "")) : null,
    };
    await run(async () => {
      const pedido = await api.pedidos.criar(corpo);
      navigate(`/admin/pedidos/${pedido.id}`, { state: { sucesso: `Pedido nº ${pedido.numero} criado. Inclua os itens.` } });
    });
  }

  return (
    <form onSubmit={enviar} noValidate className="surface p-3 p-md-4 mb-4" aria-labelledby="novo-pedido-titulo">
      <h2 id="novo-pedido-titulo" className="h5 mb-3">Novo pedido</h2>
      <ErrorAlert error={error} />
      {clientes.error && <ErrorAlert error={clientes.error} onRetry={clientes.reload} />}
      <fieldset className="row g-3" disabled={pending}>
        <Field as="select" className="col-md-6" label="Cliente" value={form.clienteId} onChange={set("clienteId")} error={campos.clienteId}>
          <option value="">{clientes.loading ? "Carregando…" : "Selecione…"}</option>
          {(clientes.data ?? []).map((c) => <option key={c.id} value={c.id}>{c.nome} — {c.email}</option>)}
        </Field>
        <Field className="col-6 col-md-3" type="number" min="1" label="Número" hint="Único. Sugerido: maior número + 1." value={numero} onChange={set("numero")} error={campos.numero} />
        <Field className="col-6 col-md-3" type="date" label="Data" value={form.data} onChange={set("data")} error={campos.data} />
      </fieldset>
      <div className="d-flex gap-2 mt-4">
        <SubmitButton pending={pending}>Criar pedido</SubmitButton>
        <button type="button" className="btn btn-outline-secondary" onClick={onCancel} disabled={pending}>Cancelar</button>
      </div>
    </form>
  );
}

export function PedidoDetalhe() {
  const { id } = useParams();
  const { state: aviso } = useLocation();
  return (
    <>
      <Link to="/admin/pedidos" className="d-inline-flex align-items-center gap-1 mb-3">
        <Icon name="arrow-left" /> Pedidos
      </Link>
      <PedidoView key={id} id={id} admin aviso={aviso} />
    </>
  );
}
