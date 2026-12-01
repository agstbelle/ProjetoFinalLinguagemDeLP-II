
package com.ecovira.ecovira;
import java.util.List;
import com.ecovira.ecovira.model.TipoTransacao;
import org.mockito.ArgumentCaptor;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;


import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecovira.ecovira.model.Pessoa;
import com.ecovira.ecovira.model.Carteira;
import com.ecovira.ecovira.repository.PessoaRepository;
import com.ecovira.ecovira.repository.CarteiraRepository;
import com.ecovira.ecovira.repository.TransacaoCreditoRepository;
import com.ecovira.ecovira.service.CarteiraService;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.any;
import com.ecovira.ecovira.model.EcoCoin;
import com.ecovira.ecovira.model.TransacaoCredito;
import static org.mockito.Mockito.doThrow;

// Permite utilizar o Mockito nos testes
@ExtendWith(MockitoExtension.class)
public class CarteiraServiceTests {

    
    @Mock
    private PessoaRepository pessoaRepository;

   
    @Mock
    private CarteiraRepository carteiraRepository;

    
    @Mock
    private TransacaoCreditoRepository transacaoCreditoRepository;

    @Mock
    private Pessoa pessoa;

    @Mock
    private Carteira carteira;

   
    @InjectMocks
    private CarteiraService carteiraService;

//teste para consultar o saldo da carteira de uma pessoa
    @Test
    public void deveConsultarSaldoDaCarteira() {

        // Simula a busca de uma pessoa com ID 1
        when(pessoaRepository.findById(1L))
            .thenReturn(Optional.of(pessoa));

        // Simula o acesso à carteira dessa pessoa
        when(pessoa.getCarteira())
            .thenReturn(carteira);

        // Define que o saldo da carteira será de 150 EcoCoins
        when(carteira.consultarSaldo())
            .thenReturn(150L);

        // Executa o método que queremos testar
        long saldo = carteiraService.consultarSaldo(1L);

        // Verifica se o saldo retornado é igual a 150
        assertEquals(150L, saldo);
    }
//testes para adicionar créditos à carteira
    @Test
public void deveAdicionarCreditosNaCarteira() {

    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.of(pessoa));

    when(pessoa.getCarteira())
        .thenReturn(carteira);

    carteiraService.adicionarCreditos(1L, 100L, "Reciclagem");

    verify(carteira).adicionarCreditos(any(EcoCoin.class));

    verify(carteiraRepository).save(carteira);

    ArgumentCaptor<TransacaoCredito> captor =
    ArgumentCaptor.forClass(TransacaoCredito.class);

verify(transacaoCreditoRepository).save(captor.capture());

TransacaoCredito transacao = captor.getValue();
// Verifica se os valores da transação estão corretos
assertEquals(100L, transacao.getValor().getQuantidade());
assertEquals(TipoTransacao.ENTRADA, transacao.getTipo());
assertEquals("Reciclagem", transacao.getDescricao());
assertEquals(carteira, transacao.getCarteira());
}
//testa a utilização de créditos da carteira de uma pessoa e registra a transação no histórico.
@Test
public void deveUtilizarCreditosDaCarteira() {

    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.of(pessoa));

    when(pessoa.getCarteira())
        .thenReturn(carteira);

    carteiraService.utilizarCreditos(1L, 50L, "Compra de produto");

    verify(carteira).utilizarCreditos(any(EcoCoin.class));

    verify(carteiraRepository).save(carteira);

    ArgumentCaptor<TransacaoCredito> captor =
    ArgumentCaptor.forClass(TransacaoCredito.class);

verify(transacaoCreditoRepository).save(captor.capture());

TransacaoCredito transacao = captor.getValue();
// Verifica se os valores da transação estão corretos
assertEquals(50L, transacao.getValor().getQuantidade());
assertEquals(TipoTransacao.SAIDA, transacao.getTipo());
assertEquals("Compra de produto", transacao.getDescricao());
assertEquals(carteira, transacao.getCarteira());
}

// Testa a consulta do histórico de transações da carteira.
@Test
public void deveConsultarHistoricoDaCarteira() {

    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.of(pessoa));

    when(pessoa.getCarteira())
        .thenReturn(carteira);

    when(carteira.getId())
        .thenReturn(1L);

    List<TransacaoCredito> historicoEsperado =
        List.of(
            new TransacaoCredito(
                new EcoCoin(100),
                TipoTransacao.ENTRADA,
                "Reciclagem",
                carteira
            )
        );

    when(transacaoCreditoRepository
        .findByCarteiraIdOrderByDataHoraDesc(1L))
        .thenReturn(historicoEsperado);

    List<TransacaoCredito> historico =
        carteiraService.consultarHistorico(1L);

    assertEquals(1, historico.size());
    assertEquals(
        "Reciclagem",
        historico.get(0).getDescricao()
    );
}
// Testa se a tentativa de adicionar créditos para uma pessoa inexistente lança a exceção correta.
@Test
public void naoDeveAdicionarCreditosParaPessoaInexistente() {
    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.empty());

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.adicionarCreditos(1L, 100L, "Reciclagem")
    );

    assertEquals("Pessoa não encontrada.", excecao.getMessage());
}
// Testa se a tentativa de adicionar créditos para uma pessoa sem carteira lança a exceção correta.
@Test
public void naoDeveAdicionarCreditosParaPessoaSemCarteira() {
    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.of(pessoa));

    when(pessoa.getCarteira()).thenReturn(null);

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.adicionarCreditos(1L, 100L, "Reciclagem")
    );

    assertEquals("Pessoa não possui carteira.", excecao.getMessage());
}
// Testa se a tentativa de adicionar créditos com quantidade negativa lança a exceção correta.
@Test
public void naoDeveAdicionarQuantidadeZero() {
    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.adicionarCreditos(1L, 0L, "Reciclagem")
    );

    assertEquals(
        "A quantidade deve ser maior que zero.",
        excecao.getMessage()
    );
}
// Testa se a tentativa de utilizar créditos com quantidade negativa lança a exceção correta.
@Test
public void naoDeveAdicionarQuantidadeNegativa() {
    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.adicionarCreditos(1L, -50L, "Reciclagem")
    );

    assertEquals(
        "A quantidade deve ser maior que zero.",
        excecao.getMessage()
    );
}
// Testa se a tentativa de utilizar créditos para uma pessoa inexistente lança a exceção correta.
@Test
public void naoDeveUtilizarQuantidadeZero() {
    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.utilizarCreditos(1L, 0L, "Compra de produto")
    );

    assertEquals(
        "A quantidade deve ser maior que zero.",
        excecao.getMessage()
    );
}
// Testa se a tentativa de utilizar créditos para uma pessoa inexistente lança a exceção correta.
@Test
public void naoDeveUtilizarCreditosComSaldoInsuficiente() {
    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.of(pessoa));

    when(pessoa.getCarteira()).thenReturn(carteira);

    doThrow(new IllegalArgumentException(
        "Quantidade de EcoCoins insuficiente."
    )).when(carteira).utilizarCreditos(any(EcoCoin.class));

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.utilizarCreditos(
            1L, 80L, "Compra de produto"
        )
    );

    assertEquals(
        "Quantidade de EcoCoins insuficiente.",
        excecao.getMessage()

    );
    verify(carteiraRepository, never()).save(any(Carteira.class));

verify(transacaoCreditoRepository, never())
    .save(any(TransacaoCredito.class));
}
// Testa se a tentativa de consultar o saldo de uma pessoa inexistente lança a exceção correta.
@Test
public void naoDeveConsultarSaldoDePessoaInexistente() {

    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.empty());

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.consultarSaldo(1L)
    );

    assertEquals(
        "Pessoa não encontrada.",
        excecao.getMessage()
    );
}
// Testa se a tentativa de consultar o saldo de uma pessoa sem carteira lança a exceção correta.
@Test
public void naoDeveConsultarSaldoDePessoaSemCarteira() {

    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.of(pessoa));

    when(pessoa.getCarteira())
        .thenReturn(null);

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.consultarSaldo(1L)
    );

    assertEquals(
        "Pessoa não possui carteira.",
        excecao.getMessage()
    );
}
// Testa se a tentativa de consultar o histórico de uma pessoa sem carteira lança a exceção correta.
@Test
public void naoDeveConsultarHistoricoDePessoaInexistente() {

    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.empty());

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.consultarHistorico(1L)
    );

    assertEquals(
        "Pessoa não encontrada.",
        excecao.getMessage()
    );
}
// Testa se a tentativa de consultar o histórico de uma pessoa sem carteira lança a exceção correta.
@Test
public void naoDeveConsultarHistoricoDePessoaSemCarteira() {

    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.of(pessoa));

    when(pessoa.getCarteira())
        .thenReturn(null);

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.consultarHistorico(1L)
    );

    assertEquals(
        "Pessoa não possui carteira.",
        excecao.getMessage()
    );
}
@Test
public void naoDeveUtilizarQuantidadeNegativa() {

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.utilizarCreditos(
            1L, -50L, "Compra de produto"
        )
    );

    assertEquals(
        "A quantidade deve ser maior que zero.",
        excecao.getMessage()
    );
}
@Test
public void naoDeveUtilizarCreditosParaPessoaInexistente() {

    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.empty());

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.utilizarCreditos(
            1L, 50L, "Compra de produto"
        )
    );

    assertEquals(
        "Pessoa não encontrada.",
        excecao.getMessage()
    );
}
@Test
public void naoDeveUtilizarCreditosParaPessoaSemCarteira() {

    when(pessoaRepository.findById(1L))
        .thenReturn(Optional.of(pessoa));

    when(pessoa.getCarteira())
        .thenReturn(null);

    IllegalArgumentException excecao = assertThrows(
        IllegalArgumentException.class,
        () -> carteiraService.utilizarCreditos(
            1L, 50L, "Compra de produto"
        )
    );

    assertEquals(
        "Pessoa não possui carteira.",
        excecao.getMessage()
    );
}
}

