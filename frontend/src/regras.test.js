import { describe, expect, it } from "vitest";
import { hojeISO, hojeNumero, montarPagamento, proximoNumero } from "./regras.js";

const HOJE = "2026-12-01";

describe("montarPagamento", () => {
  it("Pix por CPF limpa a pontuação e usa o total do backend", () => {
    const { payload, erros } = montarPagamento({ tipo: "PIX", tipoChavePix: "CPF", chavePix: "123.456.789-00" }, 70.5, HOJE);
    expect(erros).toEqual({});
    expect(payload).toEqual({ tipo: "PIX", valor: 70.5, dataDoPagamento: HOJE, tipoChavePix: "CPF", chavePix: "12345678900" });
  });

  it("rejeita CPF curto e e-mail sem @", () => {
    expect(montarPagamento({ tipo: "PIX", tipoChavePix: "CPF", chavePix: "123" }, 1, HOJE).erros).toHaveProperty("chavePix");
    expect(montarPagamento({ tipo: "PIX", tipoChavePix: "EMAIL", chavePix: "ana" }, 1, HOJE).erros).toHaveProperty("chavePix");
    expect(montarPagamento({ tipo: "PIX", chavePix: "x" }, 1, HOJE).erros).toHaveProperty("tipoChavePix");
  });

  it("boleto exige 44 dígitos e vencimento a partir de hoje", () => {
    const codigo = "1".repeat(44);
    expect(montarPagamento({ tipo: "BOLETO", codigoDeBarras: codigo, dataDeVencimento: HOJE }, 1, HOJE).payload)
      .toMatchObject({ codigoDeBarras: codigo, dataDeVencimento: HOJE });
    const { erros } = montarPagamento({ tipo: "BOLETO", codigoDeBarras: "123", dataDeVencimento: "2026-11-30" }, 1, HOJE);
    expect(Object.keys(erros).sort()).toEqual(["codigoDeBarras", "dataDeVencimento"]);
  });

  it("cartão exige 16 dígitos, bandeira e parcelas de 1 a 12", () => {
    const ok = montarPagamento({ tipo: "CARTAO", numeroCartao: "4111 1111 1111 1111", bandeira: "VISA", parcelas: "3" }, 9, HOJE);
    expect(ok.payload).toMatchObject({ numeroCartao: "4111111111111111", bandeira: "VISA", parcelas: 3 });
    const { erros } = montarPagamento({ tipo: "CARTAO", numeroCartao: "4111", parcelas: "13" }, 9, HOJE);
    expect(Object.keys(erros).sort()).toEqual(["bandeira", "numeroCartao", "parcelas"]);
  });
});

describe("datas e número do pedido", () => {
  it("formata a data local", () => {
    const d = new Date(2026, 0, 5);
    expect(hojeISO(d)).toBe("2026-01-05");
    expect(hojeNumero(d)).toBe(20260105);
  });

  it("sugere o próximo número", () => {
    expect(proximoNumero([])).toBe(1);
    expect(proximoNumero([{ numero: 1001 }, { numero: 7 }])).toBe(1002);
  });
});
