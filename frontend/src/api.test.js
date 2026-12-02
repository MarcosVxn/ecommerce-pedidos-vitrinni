import { afterEach, describe, expect, it, vi } from "vitest";
import { api, ApiError, request } from "./api.js";

const resposta = (status, body, headers = {}) =>
  new Response(body === undefined ? null : typeof body === "string" ? body : JSON.stringify(body), { status, headers });

afterEach(() => vi.unstubAllGlobals());

describe("request", () => {
  it("devolve null em 204 sem tentar ler JSON", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(resposta(204)));
    await expect(api.produtos.inativar(3)).resolves.toBeNull();
    expect(fetch).toHaveBeenCalledWith("/api/produtos/3", expect.objectContaining({ method: "DELETE" }));
  });

  it("envia JSON e devolve o corpo em sucesso", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(resposta(201, { id: 1, nome: "Caneca" })));
    await expect(api.produtos.criar({ nome: "Caneca" })).resolves.toEqual({ id: 1, nome: "Caneca" });
    const [, opcoes] = fetch.mock.calls[0];
    expect(opcoes.headers).toEqual({ "Content-Type": "application/json" });
    expect(opcoes.body).toBe('{"nome":"Caneca"}');
  });

  it("converte ErroResponse com campos em ApiError", async () => {
    const corpo = {
      status: 400,
      erro: "Dados inválidos",
      mensagem: "Há campos inválidos na requisição",
      campos: [{ campo: "endereco.cep", mensagem: "não deve estar em branco" }],
    };
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(resposta(400, corpo)));
    const erro = await request("/clientes", { method: "POST", body: {} }).catch((e) => e);
    expect(erro).toBeInstanceOf(ApiError);
    expect(erro.status).toBe(400);
    expect(erro.titulo).toBe("Dados inválidos");
    expect(erro.message).toBe("Há campos inválidos na requisição");
    expect(erro.campos).toEqual({ "endereco.cep": "não deve estar em branco" });
  });

  it("trata falha de rede e resposta sem JSON", async () => {
    vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError("Failed to fetch")));
    const rede = await request("/produtos").catch((e) => e);
    expect(rede.status).toBe(0);
    expect(rede.message).toMatch(/backend está rodando/);

    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(resposta(502, "Bad Gateway")));
    const proxy = await request("/produtos").catch((e) => e);
    expect(proxy.status).toBe(502);
    expect(proxy.campos).toEqual({});
  });

  it("acusa sucesso que não é JSON (URL da API errada)", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(resposta(200, "<!doctype html><html></html>")));
    const erro = await request("/produtos").catch((e) => e);
    expect(erro).toBeInstanceOf(ApiError);
    expect(erro.message).toMatch(/VITE_API_BASE_URL/);
  });

  it("não mostra texto cru do banco em conflitos de integridade", async () => {
    const corpo = { status: 409, erro: "Conflito", mensagem: "could not execute statement [Referential integrity constraint violation: FK...]" };
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(resposta(409, corpo)));
    const erro = await api.clientes.excluir(1).catch((e) => e);
    expect(erro.status).toBe(409);
    expect(erro.message).not.toMatch(/constraint|statement/i);
  });

  it("monta filtros só com valores preenchidos", async () => {
    vi.stubGlobal("fetch", vi.fn(async () => resposta(200, [])));
    await api.pedidos.listar({ situacao: "PAGO", clienteId: "" });
    await api.produtos.listar("café com leite");
    expect(fetch.mock.calls[0][0]).toBe("/api/pedidos?situacao=PAGO");
    expect(fetch.mock.calls[1][0]).toBe("/api/produtos?nome=caf%C3%A9+com+leite");
  });
});
