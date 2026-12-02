import { useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../../api.js";
import { CLIENTE_VAZIO, ClienteFields, clienteParaForm, formParaCliente } from "../../components/ClienteFields.jsx";
import {
  ConfirmDialog, Empty, ErrorAlert, Field, Icon, Loading, PageHeader, SubmitButton, SuccessAlert, useLoad, useSubmit,
} from "../../components/ui.jsx";

export default function Clientes() {
  const lista = useLoad(() => api.clientes.listar(), []);
  const [editando, setEditando] = useState(null);
  const [excluir, setExcluir] = useState(null);
  const [sucesso, setSucesso] = useState("");
  const exclusao = useSubmit();

  const salvo = (mensagem) => {
    setEditando(null);
    setSucesso(mensagem);
    lista.reload();
  };

  async function confirmarExclusao() {
    const ok = await exclusao.run(() => api.clientes.excluir(excluir.id));
    if (ok) {
      setSucesso(`Cliente “${excluir.nome}” excluído.`);
      setExcluir(null);
      lista.reload();
    }
  }

  return (
    <>
      <PageHeader title="Clientes">
        <button type="button" className="btn btn-primary" onClick={() => setEditando({})}>
          <Icon name="person-plus" /> Novo cliente
        </button>
      </PageHeader>

      <SuccessAlert onClose={() => setSucesso("")}>{sucesso}</SuccessAlert>
      {editando && <ClienteForm key={editando.id ?? "novo"} cliente={editando} onSalvo={salvo} onCancel={() => setEditando(null)} />}

      {lista.loading ? (
        <Loading label="Carregando clientes…" />
      ) : lista.error ? (
        <ErrorAlert error={lista.error} onRetry={lista.reload} />
      ) : lista.data.length === 0 ? (
        <Empty icon="people" title="Nenhum cliente cadastrado.">Clientes também podem se cadastrar pela loja, ao finalizar um pedido.</Empty>
      ) : (
        <div className="surface overflow-hidden">
          <div className="table-responsive">
            <table className="table table-hover align-middle">
              <caption className="visually-hidden">Clientes cadastrados</caption>
              <thead>
                <tr>
                  <th scope="col">Nome</th>
                  <th scope="col">Documento</th>
                  <th scope="col">Contato</th>
                  <th scope="col">Cidade</th>
                  <th scope="col"><span className="visually-hidden">Ações</span></th>
                </tr>
              </thead>
              <tbody>
                {lista.data.map((c) => (
                  <tr key={c.id}>
                    <td className="fw-semibold">{c.nome}</td>
                    <td className="text-secondary">{c.documento}</td>
                    <td>
                      {c.email}
                      <span className="d-block small text-secondary">{c.telefone}</span>
                    </td>
                    <td>{c.endereco ? `${c.endereco.cidade}/${c.endereco.estado}` : "—"}</td>
                    <td className="text-end text-nowrap">
                      <Link to={`/admin/pedidos?clienteId=${c.id}`} className="btn btn-sm btn-link">
                        Pedidos<span className="visually-hidden"> de {c.nome}</span>
                      </Link>
                      <button type="button" className="btn btn-sm btn-outline-primary me-1" onClick={() => setEditando(c)}>
                        Editar<span className="visually-hidden"> {c.nome}</span>
                      </button>
                      <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => setExcluir(c)}>
                        Excluir<span className="visually-hidden"> {c.nome}</span>
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <ConfirmDialog
        open={!!excluir}
        title={`Excluir “${excluir?.nome ?? ""}”?`}
        confirmLabel="Excluir cliente"
        danger
        pending={exclusao.pending}
        onConfirm={confirmarExclusao}
        onCancel={() => (setExcluir(null), exclusao.setError(null))}
      >
        <ErrorAlert error={exclusao.error} />
        A exclusão é definitiva. Se o cliente tiver pedidos, a API recusa a operação.
      </ConfirmDialog>
    </>
  );
}

function ClienteForm({ cliente, onSalvo, onCancel }) {
  const novo = cliente.id === undefined;
  const [form, setForm] = useState(novo ? CLIENTE_VAZIO : clienteParaForm(cliente));
  const { pending, error, run } = useSubmit();

  async function enviar(e) {
    e.preventDefault();
    const corpo = formParaCliente(form);
    await run(async () => {
      const salvo = novo ? await api.clientes.criar(corpo) : await api.clientes.atualizar(cliente.id, corpo);
      onSalvo(novo ? `Cliente “${salvo.nome}” cadastrado.` : `Cliente “${salvo.nome}” atualizado.`);
    });
  }

  return (
    <div className="surface p-3 p-md-4 mb-4">
      <form onSubmit={enviar} noValidate aria-labelledby="cliente-form-titulo">
        <h2 id="cliente-form-titulo" className="h5 mb-3">{novo ? "Novo cliente" : `Editar “${cliente.nome}”`}</h2>
        <ErrorAlert error={error} />
        <ClienteFields form={form} setForm={setForm} campos={error?.campos} disabled={pending} />
        <div className="d-flex gap-2 mt-4">
          <SubmitButton pending={pending}>{novo ? "Cadastrar cliente" : "Salvar cadastro completo"}</SubmitButton>
          <button type="button" className="btn btn-outline-secondary" onClick={onCancel} disabled={pending}>Cancelar</button>
        </div>
      </form>
      {!novo && <AlterarEmail cliente={cliente} onSalvo={onSalvo} />}
    </div>
  );
}

/** PATCH /clientes/{id}: a API só aceita alterar o e-mail por esta via. */
function AlterarEmail({ cliente, onSalvo }) {
  const [email, setEmail] = useState(cliente.email);
  const { pending, error, run } = useSubmit();

  async function enviar(e) {
    e.preventDefault();
    await run(async () => {
      await api.clientes.alterarEmail(cliente.id, email.trim());
      onSalvo(`E-mail de “${cliente.nome}” alterado.`);
    });
  }

  return (
    <form onSubmit={enviar} noValidate className="border-top mt-4 pt-4">
      <h3 className="h6">Alterar somente o e-mail</h3>
      <ErrorAlert error={error?.campos?.email ? null : error} />
      <fieldset className="row g-2 align-items-end" disabled={pending}>
        <Field className="col-sm-8" type="email" label="Novo e-mail" value={email} onChange={(e) => setEmail(e.target.value)} error={error?.campos?.email} />
        <div className="col-sm-4">
          <SubmitButton pending={pending} className="btn btn-outline-primary w-100">Alterar e-mail</SubmitButton>
        </div>
      </fieldset>
    </form>
  );
}
