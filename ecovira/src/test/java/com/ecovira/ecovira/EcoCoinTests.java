package com.ecovira.ecovira;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.ecovira.ecovira.model.EcoCoin;

public class EcoCoinTests {

    // Testa se a utilização de créditos acima do saldo disponível é rejeitada.
    @Test
    public void naoDevePermitirSaldoInsuficiente() {

        EcoCoin saldo = new EcoCoin(50);
        EcoCoin valorUtilizado = new EcoCoin(80);

        assertThrows(
            IllegalArgumentException.class,
            () -> saldo.subtrair(valorUtilizado)
        );
    }
    // Testa se a criação de EcoCoins com quantidade negativa é rejeitada.
@Test
public void naoDevePermitirQuantidadeNegativa() {

    assertThrows(
        IllegalArgumentException.class,
        () -> new EcoCoin(-10)
    );
}
// Testa se operações com quantidade zero são rejeitadas.
@Test
public void naoDevePermitirOperacaoComQuantidadeZero() {

    EcoCoin saldo = new EcoCoin(100);
    EcoCoin quantidadeZero = new EcoCoin(0);

    assertThrows(
        IllegalArgumentException.class,
        () -> saldo.somar(quantidadeZero)
    );

    assertThrows(
        IllegalArgumentException.class,
        () -> saldo.subtrair(quantidadeZero)
    );
}
// Testa se a soma de EcoCoins retorna a quantidade correta.
@Test
public void deveSomarCreditosCorretamente() {

    EcoCoin saldo = new EcoCoin(100);
    EcoCoin quantidadeAdicionada = new EcoCoin(50);

    EcoCoin resultado = saldo.somar(quantidadeAdicionada);

    assertEquals(150, resultado.getQuantidade());
}
// Testa se a subtração de EcoCoins retorna a quantidade correta.
@Test
public void deveSubtrairCreditosCorretamente() {

    EcoCoin saldo = new EcoCoin(100);
    EcoCoin quantidadeUtilizada = new EcoCoin(30);
    // Subtrai 30 EcoCoins do saldo de 100 EcoCoins
    EcoCoin resultado = saldo.subtrair(quantidadeUtilizada);

    assertEquals(70, resultado.getQuantidade());
}
// Testa se a soma rejeita valores acima do limite de long.
@Test
public void naoDevePermitirEstouroNaSoma() {

    EcoCoin saldo = new EcoCoin(Long.MAX_VALUE);
    EcoCoin quantidadeAdicionada = new EcoCoin(1);

    assertThrows(
        ArithmeticException.class,
        () -> saldo.somar(quantidadeAdicionada)
    );
}
}