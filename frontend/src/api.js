// Único ponto de acesso HTTP. Contrato: back-end/ecommerce-pedidos-vitrinni/docs/GUIA_API_FRONTEND.md
const BASE = import.meta.env.VITE_API_BASE_URL ?? "/api";

export class ApiError extends Error {
  constructor(status, body) {
    super(mensagemSegura(status, body?.mensagem));
    this.status = status;
    this.titulo = body?.erro;
    // Só erros de Bean Validation trazem `campos`; vira { "endereco.cep": "mensagem" }.
    this.campos = Object.fromEntries((body?.campos ?? []).map((c) => [c.campo, c.mensagem]));
  }
}

// O backend devolve o texto cru do banco em violações de integridade (409): SQL e nomes de constraints
// não devem chegar à tela.
const TEXTO_DE_BANCO = /could not execute statement|constraint|SQL|integrity/i;

function mensagemSegura(status, mensagem) {
  if (mensagem && TEXTO_DE_BANCO.test(mensagem))
    return "A operação conflita com dados já existentes (registro duplicado ou ainda em uso por outro cadastro).";
  return mensagem || mensagemPadrao(status);
}

function mensagemPadrao(status) {
  if (status === 0) return "Não foi possível conectar à API. Verifique se o backend está rodando.";
  if (status >= 500) return `A API não respondeu corretamente (HTTP ${status}). Verifique se o backend está rodando.`;
  return `Falha na requisição (HTTP ${status}).`;
}

export async function request(path, { method = "GET", body } = {}) {
  let response;
  try {
    response = await fetch(`${BASE}${path}`, {
      method,
      headers: body === undefined ? undefined : { "Content-Type": "application/json" },
      body: body === undefined ? undefined : JSON.stringify(body),
    });
  } catch {
    throw new ApiError(0);
  }
  // 204 e respostas sem corpo (ou não-JSON, ex.: proxy sem backend) não passam por JSON.parse.
  const text = response.status === 204 ? "" : await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      // Sucesso sem JSON = não é a API (ex.: VITE_API_BASE_URL errado devolve o index.html do Vite).
      if (response.ok)
        throw new ApiError(response.status, { mensagem: "A API devolveu uma resposta inesperada. Confira VITE_API_BASE_URL." });
    }
  }
  if (!response.ok) throw new ApiError(response.status, data);
  return data;
}

const query = (params) => {
  const qs = new URLSearchParams(Object.entries(params).filter(([, v]) => v !== undefined && v !== ""));
  const s = qs.toString();
  return s ? `?${s}` : "";
};

export const api = {
  produtos: {
    listar: (nome) => request(`/produtos${query({ nome })}`),
    buscar: (id) => request(`/produtos/${id}`),
    criar: (produto) => request("/produtos", { method: "POST", body: produto }),
    atualizar: (id, produto) => request(`/produtos/${id}`, { method: "PUT", body: produto }),
    inativar: (id) => request(`/produtos/${id}`, { method: "DELETE" }),
  },
  clientes: {
    listar: () => request("/clientes"),
    buscar: (id) => request(`/clientes/${id}`),
    criar: (cliente) => request("/clientes", { method: "POST", body: cliente }),
    atualizar: (id, cliente) => request(`/clientes/${id}`, { method: "PUT", body: cliente }),
    alterarEmail: (id, email) => request(`/clientes/${id}`, { method: "PATCH", body: { email } }),
    excluir: (id) => request(`/clientes/${id}`, { method: "DELETE" }),
  },
  pedidos: {
    // O backend ignora `situacao` quando `clienteId` é enviado: a UI usa um filtro por vez.
    listar: ({ clienteId, situacao } = {}) => request(`/pedidos${query({ clienteId, situacao })}`),
    buscar: (id) => request(`/pedidos/${id}`),
    criar: (pedido) => request("/pedidos", { method: "POST", body: pedido }),
    adicionarItem: (id, item) => request(`/pedidos/${id}/itens`, { method: "POST", body: item }),
    pagar: (id, pagamento) => request(`/pedidos/${id}/pagamento`, { method: "POST", body: pagamento }),
    cancelar: (id) => request(`/pedidos/${id}/cancelamento`, { method: "POST" }),
  },
};
