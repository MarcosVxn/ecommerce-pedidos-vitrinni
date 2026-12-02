import { useRef, useState } from "react";
import { api, ApiError } from "../../api.js";
import { ProductArt } from "../store/Catalogo.jsx";
import {
  ConfirmDialog, Empty, ErrorAlert, Field, Icon, Loading, Money, PageHeader, SubmitButton, SuccessAlert, useLoad, useSubmit,
} from "../../components/ui.jsx";

const VAZIO = { codigo: "", nome: "", descricao: "", preco: "", quantidadeEmEstoque: "", imagemUrl: "" };
// Só pré-visualiza o que a API aceitaria (http/https); o resto o backend recusa com erro no campo.
const URL_IMAGEM = /^https?:\/\/\S+$/i;
const numeroOuNull = (v) => (v === "" ? null : Number(v));

export default function Produtos() {
  const [busca, setBusca] = useState("");
  const [filtro, setFiltro] = useState("");
  const lista = useLoad(() => api.produtos.listar(filtro), [filtro]);
  const [editando, setEditando] = useState(null); // null = fechado, {} = novo, produto = edição
  const [inativar, setInativar] = useState(null);
  const [sucesso, setSucesso] = useState("");
  const inativacao = useSubmit();

  async function confirmarInativacao() {
    const ok = await inativacao.run(() => api.produtos.inativar(inativar.id));
    if (ok) {
      setSucesso(`“${inativar.nome}” foi inativado e saiu do catálogo.`);
      if (editando?.id === inativar.id) setEditando(null); // o PUT ainda acharia o inativo e diria "atualizado"
      setInativar(null);
      lista.reload();
    }
  }

  return (
    <>
      <PageHeader title="Produtos">
        <button type="button" className="btn btn-primary" onClick={() => setEditando({})}>
          <Icon name="plus-lg" /> Novo produto
        </button>
      </PageHeader>

      <SuccessAlert onClose={() => setSucesso("")}>{sucesso}</SuccessAlert>

      {editando && (
        <ProdutoForm
          key={editando.id ?? "novo"}
          produto={editando}
          onCancel={() => setEditando(null)}
          onSalvo={(p, novo) => {
            setEditando(null);
            setSucesso(novo ? `Produto “${p.nome}” cadastrado.` : `Produto “${p.nome}” atualizado.`);
            lista.reload();
          }}
        />
      )}

      <form className="d-flex gap-2 mb-3" role="search" onSubmit={(e) => (e.preventDefault(), setFiltro(busca.trim()))}>
        <label htmlFor="busca-produto" className="visually-hidden">Buscar produto por nome</label>
        <input id="busca-produto" className="form-control" type="search" placeholder="Buscar por nome" value={busca} onChange={(e) => setBusca(e.target.value)} />
        <button className="btn btn-outline-primary" type="submit">Buscar</button>
      </form>
      <p className="small text-secondary">A API lista apenas produtos ativos. Produtos inativados não aparecem aqui e não podem ser reativados pela interface.</p>

      {lista.loading ? (
        <Loading label="Carregando produtos…" />
      ) : lista.error ? (
        <ErrorAlert error={lista.error} onRetry={lista.reload} />
      ) : lista.data.length === 0 ? (
        <Empty icon="box-seam" title={filtro ? `Nenhum produto com “${filtro}”.` : "Nenhum produto cadastrado."}>
          {!filtro && "Use “Novo produto” para montar o catálogo da loja."}
        </Empty>
      ) : (
        <div className="surface overflow-hidden">
          <div className="table-responsive">
            <table className="table table-hover align-middle">
              <caption className="visually-hidden">Produtos ativos</caption>
              <thead>
                <tr>
                  <th scope="col">Código</th>
                  <th scope="col">Nome</th>
                  <th scope="col" className="num">Preço</th>
                  <th scope="col" className="num">Estoque</th>
                  <th scope="col"><span className="visually-hidden">Ações</span></th>
                </tr>
              </thead>
              <tbody>
                {lista.data.map((p) => (
                  <tr key={p.id}>
                    <td className="text-secondary">{p.codigo}</td>
                    <td>
                      <div className="d-flex align-items-center gap-3">
                        <ProductArt produto={p} variant="thumb" decorativa />
                        <div>
                          <span className="fw-semibold">{p.nome}</span>
                          {p.descricao && <span className="d-block small text-secondary product-desc">{p.descricao}</span>}
                        </div>
                      </div>
                    </td>
                    <td className="num"><Money value={p.preco} /></td>
                    <td className="num">{p.estoque === 0 ? <span className="badge badge-esgotado">Esgotado</span> : p.estoque}</td>
                    <td className="text-end text-nowrap">
                      <button type="button" className="btn btn-sm btn-outline-primary me-1" onClick={() => setEditando(p)}>
                        Editar<span className="visually-hidden"> {p.nome}</span>
                      </button>
                      <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => setInativar(p)}>
                        Inativar<span className="visually-hidden"> {p.nome}</span>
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
        open={!!inativar}
        title={`Inativar “${inativar?.nome ?? ""}”?`}
        confirmLabel="Inativar"
        danger
        pending={inativacao.pending}
        onConfirm={confirmarInativacao}
        onCancel={() => (setInativar(null), inativacao.setError(null))}
      >
        <ErrorAlert error={inativacao.error} />
        O produto sai do catálogo e desta lista. Pedidos antigos continuam com o histórico. Não há reativação pela API.
      </ConfirmDialog>
    </>
  );
}

function ProdutoForm({ produto, onSalvo, onCancel }) {
  const novo = produto.id === undefined;
  const [form, setForm] = useState(
    novo ? VAZIO : { codigo: produto.codigo, nome: produto.nome, descricao: produto.descricao ?? "", imagemUrl: produto.imagemUrl ?? "", preco: String(produto.preco), quantidadeEmEstoque: String(produto.estoque) },
  );
  const estoqueAoAbrir = useRef(produto.estoque);
  const { pending, error, run } = useSubmit();
  const campos = error?.campos ?? {};
  const set = (k) => (e) => setForm((f) => ({ ...f, [k]: e.target.value }));
  const urlPrevia = URL_IMAGEM.test(form.imagemUrl.trim()) ? form.imagemUrl.trim() : "";

  async function enviar(e) {
    e.preventDefault();
    const corpo = { ...form, codigo: form.codigo.trim(), nome: form.nome.trim(), imagemUrl: form.imagemUrl.trim() || null, preco: numeroOuNull(form.preco), quantidadeEmEstoque: numeroOuNull(form.quantidadeEmEstoque) };
    await run(async () => {
      if (!novo) {
        // O PUT regrava o estoque: se um pedido reservou unidades desde que o formulário abriu, não desfazer a venda.
        // shortcut: confere e grava em duas chamadas, uma venda no meio delas ainda passa; trocar por versão (@Version) no backend.
        const atual = await api.produtos.buscar(produto.id);
        if (atual.estoque !== estoqueAoAbrir.current) {
          estoqueAoAbrir.current = atual.estoque;
          setForm((f) => ({ ...f, quantidadeEmEstoque: String(atual.estoque) }));
          throw new ApiError(409, {
            erro: "Estoque alterado",
            mensagem: `O estoque mudou para ${atual.estoque} enquanto você editava (pedidos reservam estoque). O campo foi atualizado; confira e salve de novo.`,
          });
        }
      }
      onSalvo(novo ? await api.produtos.criar(corpo) : await api.produtos.atualizar(produto.id, corpo), novo);
    });
  }

  return (
    <form onSubmit={enviar} noValidate className="surface p-3 p-md-4 mb-4" aria-labelledby="produto-form-titulo">
      <h2 id="produto-form-titulo" className="h5 mb-3">{novo ? "Novo produto" : `Editar “${produto.nome}”`}</h2>
      <ErrorAlert error={error} />
      <fieldset className="row g-3" disabled={pending}>
        <Field className="col-sm-4" label="Código" value={form.codigo} onChange={set("codigo")} error={campos.codigo} autoFocus />
        <Field className="col-sm-8" label="Nome" value={form.nome} onChange={set("nome")} error={campos.nome} />
        <Field className="col-12" as="textarea" rows={2} label="Descrição (opcional)" value={form.descricao} onChange={set("descricao")} error={campos.descricao} />
        <Field className="col-sm-6" type="number" step="0.01" min="0.01" inputMode="decimal" label="Preço (R$)" value={form.preco} onChange={set("preco")} error={campos.preco} />
        <Field className="col-sm-6" type="number" min="0" step="1" label="Quantidade em estoque" value={form.quantidadeEmEstoque} onChange={set("quantidadeEmEstoque")} error={campos.quantidadeEmEstoque} />
        <div className="col-12">
          <div className="row g-3 align-items-start">
            <div className="col-md-8">
              <Field type="url" inputMode="url" autoComplete="off" spellCheck={false} label="URL da imagem (opcional)"
                hint="Endereço http(s) de uma foto já publicada. Deixe vazio para usar o monograma."
                placeholder="https://…" value={form.imagemUrl} onChange={set("imagemUrl")} error={campos.imagemUrl} />
              {form.imagemUrl && (
                <button type="button" className="btn btn-link btn-sm px-0 mt-1 text-danger" onClick={() => setForm((f) => ({ ...f, imagemUrl: "" }))}>
                  <Icon name="x-circle" /> Remover imagem
                </button>
              )}
            </div>
            <div className="col-md-4">
              <span className="form-label d-block" id="previa-imagem">Prévia</span>
              <div className="product-preview" aria-labelledby="previa-imagem">
                <ProductArt
                  key={urlPrevia}
                  produto={{ nome: form.nome || "Produto", codigo: form.codigo, imagemUrl: urlPrevia }}
                  variant="lg"
                />
              </div>
              {form.imagemUrl.trim() && !urlPrevia && <p className="small text-secondary mt-1 mb-0">A prévia aparece quando a URL começa com http:// ou https://.</p>}
            </div>
          </div>
        </div>
      </fieldset>
      <div className="d-flex gap-2 mt-4">
        <SubmitButton pending={pending}>{novo ? "Cadastrar produto" : "Salvar alterações"}</SubmitButton>
        <button type="button" className="btn btn-outline-secondary" onClick={onCancel} disabled={pending}>Cancelar</button>
      </div>
    </form>
  );
}
