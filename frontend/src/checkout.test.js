import { afterEach, expect, it, vi } from "vitest";
import { criarPedido } from "./pages/store/Checkout.jsx";

const json = (status, body) => new Response(JSON.stringify(body), { status });
afterEach(() => vi.unstubAllGlobals());

it("tenta outro número após 409 e segue incluindo itens quando um falha", async () => {
  const pedido = { id: 7, numero: 3, itens: [] };
  const comCaneca = { ...pedido, itens: [{ id: 1, produtoId: 1, quantidade: 2 }] };
  const respostas = [
    json(200, [{ numero: 1 }]), // GET /pedidos
    json(409, { status: 409, erro: "Conflito", mensagem: "could not execute statement" }), // número 2 já usado
    json(200, [{ numero: 1 }, { numero: 2 }]), // GET /pedidos de novo
    json(201, pedido), // POST /pedidos com número 3
    json(201, comCaneca), // item 1 ok
    json(409, { status: 409, erro: "Conflito", mensagem: "Estoque insuficiente para Luminária" }), // item 2 falha
  ];
  vi.stubGlobal("fetch", vi.fn(async () => respostas.shift()));

  const { pedido: final, falhas } = await criarPedido(5, [
    { produtoId: 1, nome: "Caneca", quantidade: 2 },
    { produtoId: 2, nome: "Luminária", quantidade: 2 },
  ]);

  const criacoes = fetch.mock.calls.filter(([url, o]) => url === "/api/pedidos" && o.method === "POST").map(([, o]) => JSON.parse(o.body).numero);
  expect(criacoes).toEqual([2, 3]);
  expect(final).toEqual(comCaneca);
  expect(falhas).toEqual(["“Luminária”: Estoque insuficiente para Luminária."]);
});

it("desiste após o segundo 409 na criação", async () => {
  vi.stubGlobal("fetch", vi.fn(async (url, o) => (o?.method === "POST" ? json(409, { mensagem: "duplicado" }) : json(200, []))));
  await expect(criarPedido(5, [])).rejects.toMatchObject({ status: 409 });
  expect(fetch.mock.calls.filter(([, o]) => o?.method === "POST")).toHaveLength(2);
});
