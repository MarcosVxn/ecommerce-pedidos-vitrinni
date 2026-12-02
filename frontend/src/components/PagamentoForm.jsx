import { useState } from "react";
import { api } from "../api.js";
import { BANDEIRAS, montarPagamento, TIPOS_CHAVE_PIX, TIPOS_PAGAMENTO } from "../regras.js";
import { ErrorAlert, Field, formatarMoeda, Icon, SubmitButton, useSubmit } from "./ui.jsx";

const INICIAL = { tipo: "PIX", tipoChavePix: "EMAIL", chavePix: "", codigoDeBarras: "", dataDeVencimento: "", numeroCartao: "", bandeira: "", parcelas: "1" };

/** Pagamento demonstrativo de um pedido ABERTO. O valor é sempre o total devolvido pelo backend. */
export function PagamentoForm({ pedido, onPago }) {
  const [form, setForm] = useState(INICIAL);
  const [erros, setErros] = useState({});
  const { pending, error, run } = useSubmit();
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }));
  const semItens = pedido.itens.length === 0;

  async function enviar(e) {
    e.preventDefault();
    const { payload, erros: novos } = montarPagamento(form, pedido.total);
    setErros(novos);
    if (!payload) return;
    await run(async () => onPago(await api.pedidos.pagar(pedido.id, payload)));
  }

  return (
    <form onSubmit={enviar} noValidate className="surface p-3 p-md-4">
      <h2 className="h5 mb-1">Pagamento</h2>
      <p className="small text-secondary mb-3">
        <Icon name="info-circle" /> Demonstração: o autorizador do backend é didático e aprova automaticamente. Não use dados reais.
      </p>
      <ErrorAlert error={error} />
      {semItens && <div className="alert alert-warning">O pedido não tem itens; a API não permite pagá-lo.</div>}

      <fieldset className="mb-3" disabled={pending}>
        <legend className="form-label">Forma de pagamento</legend>
        <div className="d-flex flex-wrap gap-2">
          {Object.entries(TIPOS_PAGAMENTO).map(([valor, rotulo]) => (
            <div key={valor}>
              <input type="radio" className="btn-check" name="tipo" id={`tipo-${valor}`} value={valor} checked={form.tipo === valor} onChange={set("tipo")} />
              <label className="btn btn-outline-primary" htmlFor={`tipo-${valor}`}>
                {rotulo}
              </label>
            </div>
          ))}
        </div>
      </fieldset>

      <fieldset className="row g-3 mb-3" disabled={pending}>
        {form.tipo === "PIX" && (
          <>
            <Field as="select" className="col-sm-5" label="Tipo de chave" value={form.tipoChavePix} onChange={set("tipoChavePix")} error={erros.tipoChavePix}>
              {Object.entries(TIPOS_CHAVE_PIX).map(([v, r]) => (
                <option key={v} value={v}>
                  {r}
                </option>
              ))}
            </Field>
            <Field className="col-sm-7" label="Chave Pix" value={form.chavePix} onChange={set("chavePix")} error={erros.chavePix} />
          </>
        )}
        {form.tipo === "BOLETO" && (
          <>
            <Field className="col-12" label="Código de barras" inputMode="numeric" hint="44 dígitos." value={form.codigoDeBarras} onChange={set("codigoDeBarras")} error={erros.codigoDeBarras} />
            <Field className="col-sm-6" type="date" label="Vencimento" value={form.dataDeVencimento} onChange={set("dataDeVencimento")} error={erros.dataDeVencimento} />
          </>
        )}
        {form.tipo === "CARTAO" && (
          <>
            <Field className="col-12" label="Número do cartão" inputMode="numeric" autoComplete="off" hint="16 dígitos. Ambiente de demonstração." value={form.numeroCartao} onChange={set("numeroCartao")} error={erros.numeroCartao} />
            <Field as="select" className="col-sm-7" label="Bandeira" value={form.bandeira} onChange={set("bandeira")} error={erros.bandeira}>
              <option value="">Selecione…</option>
              {Object.entries(BANDEIRAS).map(([v, r]) => (
                <option key={v} value={v}>
                  {r}
                </option>
              ))}
            </Field>
            <Field as="select" className="col-sm-5" label="Parcelas" value={form.parcelas} onChange={set("parcelas")} error={erros.parcelas}>
              {Array.from({ length: 12 }, (_, i) => (
                <option key={i + 1} value={i + 1}>
                  {i + 1}x
                </option>
              ))}
            </Field>
          </>
        )}
      </fieldset>

      <div className="d-flex flex-wrap align-items-center justify-content-between gap-2">
        <span>
          Valor: <strong>{formatarMoeda(pedido.total)}</strong>
        </span>
        <SubmitButton pending={pending} disabled={pending || semItens}>
          Pagar {formatarMoeda(pedido.total)}
        </SubmitButton>
      </div>
    </form>
  );
}
