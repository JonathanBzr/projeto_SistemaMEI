package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.dto.ItemVendaRequestDTO;
import br.edu.ifrn.demo01.dto.VendaRequestDTO;
import br.edu.ifrn.demo01.dto.VendaResponseDTO;
import br.edu.ifrn.demo01.exception.RegraNegocioException;
import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.model.Venda;
import br.edu.ifrn.demo01.pattern.factory.DtoFactory;
import br.edu.ifrn.demo01.pattern.factory.NotificadorEstoque;
import br.edu.ifrn.demo01.pattern.factory.NotificadorFactory;
import br.edu.ifrn.demo01.repository.ClienteRepository;
import br.edu.ifrn.demo01.repository.ItemRepository;
import br.edu.ifrn.demo01.repository.VendaRepository;
import br.edu.ifrn.demo01.pattern.strategy.DescontoVipStrategy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VendaServiceTests {

    @Mock
    private VendaRepository vendaRepository;

    @Mock
    private ItemRepository itemRepository;

    @Mock
    private ClienteRepository clienteRepository;

    private ItemService itemService;

    @Mock
    private DescontoVipStrategy descontoVipStrategy;

    @Mock
    private NotificadorFactory notificadorFactory;

    @Mock
    private NotificadorEstoque notificadorEstoque;

    private VendaService vendaService;

    @BeforeEach
    void configurarServicos() {
        itemService = new ItemService(itemRepository);
        vendaService = new VendaService(
                vendaRepository,
                itemRepository,
                clienteRepository,
                itemService,
                descontoVipStrategy,
                notificadorFactory
        );
    }

    @Test
    void registrarVendaComQuantidadeAcimaDoEstoqueNaoAlteraEstoqueNemPersisteVenda() {
        Item item = itemComEstoque(5);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        VendaRequestDTO dto = vendaRequest(6);

        assertThrows(RegraNegocioException.class, () -> vendaService.registrarVenda(dto, null));

        assertEquals(5, item.getQtdEstoque());
        verify(itemRepository, never()).save(any(Item.class));
        verify(vendaRepository, never()).save(any(Venda.class));
    }

    @Test
    void registrarVendaAbateEstoqueECancelarRestauraUmaUnicaVez() {
        Item item = itemComEstoque(5);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(descontoVipStrategy.calcularDesconto(any(BigDecimal.class))).thenReturn(BigDecimal.ZERO);
        when(notificadorFactory.criarNotificador()).thenReturn(notificadorEstoque);
        when(vendaRepository.save(any(Venda.class))).thenAnswer(invocation -> {
            Venda venda = invocation.getArgument(0);
            venda.setId(10L);
            return venda;
        });

        VendaResponseDTO registrada = vendaService.registrarVenda(vendaRequest(2), null);

        assertEquals(10L, registrada.id());
        assertEquals("REALIZADA", registrada.status());
        assertEquals(new BigDecimal("25.00"), registrada.valorTotal());
        assertEquals(BigDecimal.ZERO, registrada.desconto());
        assertEquals(new BigDecimal("25.00"), registrada.valorTotalComDesconto());
        assertEquals("NAO_INFORMADO", registrada.formaPagamento());
        assertEquals(3, item.getQtdEstoque());
        verify(notificadorEstoque).enviarAlerta("Produto de teste", 3);

        ArgumentCaptor<Venda> vendaCaptor = ArgumentCaptor.forClass(Venda.class);
        verify(vendaRepository).save(vendaCaptor.capture());
        when(vendaRepository.findById(registrada.id())).thenReturn(Optional.of(vendaCaptor.getValue()));

        VendaResponseDTO cancelada = vendaService.cancelarVenda(registrada.id());

        assertEquals("CANCELADA", cancelada.status());
        assertEquals(5, item.getQtdEstoque());
        assertThrows(RegraNegocioException.class, () -> vendaService.cancelarVenda(registrada.id()));
        assertEquals(5, item.getQtdEstoque());
        verify(itemRepository, times(2)).save(item);
    }

    @Test
    void registrarVendaAplicaDescontoVipEPersisteValorLiquido() {
        Item item = itemComEstoque(10);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(descontoVipStrategy.calcularDesconto(new BigDecimal("112.50")))
                .thenReturn(new BigDecimal("11.25"));
        when(notificadorFactory.criarNotificador()).thenReturn(notificadorEstoque);
        when(vendaRepository.save(any(Venda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VendaResponseDTO registrada = vendaService.registrarVenda(vendaRequest(9), null);

        ArgumentCaptor<Venda> vendaCaptor = ArgumentCaptor.forClass(Venda.class);
        verify(vendaRepository).save(vendaCaptor.capture());
        assertEquals(new BigDecimal("101.25"), vendaCaptor.getValue().getValorTotal());
        assertEquals(new BigDecimal("11.25"), vendaCaptor.getValue().getDesconto());
        assertEquals(new BigDecimal("112.50"), registrada.valorTotal());
        assertEquals(new BigDecimal("11.25"), registrada.desconto());
        assertEquals(new BigDecimal("101.25"), registrada.valorTotalComDesconto());
        verify(notificadorEstoque).enviarAlerta("Produto de teste", 1);
    }

    @Test
    void registrarVendaPersisteFormaDePagamentoInformada() {
        Item item = itemComEstoque(10);
        when(itemRepository.findById(1L)).thenReturn(Optional.of(item));
        when(descontoVipStrategy.calcularDesconto(any(BigDecimal.class))).thenReturn(BigDecimal.ZERO);
        when(vendaRepository.save(any(Venda.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VendaRequestDTO dto = new VendaRequestDTO(
                null,
                "PIX",
                List.of(new ItemVendaRequestDTO(1L, 1)));

        VendaResponseDTO registrada = vendaService.registrarVenda(dto, null);

        ArgumentCaptor<Venda> vendaCaptor = ArgumentCaptor.forClass(Venda.class);
        verify(vendaRepository).save(vendaCaptor.capture());
        assertEquals("PIX", vendaCaptor.getValue().getFormaPagamento());
        assertEquals("PIX", registrada.formaPagamento());
    }

    @Test
    void respostaDeVendaLegadaSemFormaDePagamentoUsaValorPadrao() {
        Venda vendaLegada = new Venda();
        vendaLegada.setFormaPagamento(null);

        assertEquals("NAO_INFORMADO", DtoFactory.criarVendaResponse(vendaLegada).formaPagamento());
    }

    @Test
    void listarTodasRetornaPaginaOrdenadaPorIdDecrescente() {
        Venda venda = new Venda();
        venda.setId(7L);
        venda.setStatus("REALIZADA");
        venda.setValorTotal(new BigDecimal("25.00"));
        var pageable = PageRequest.of(0, 10, Sort.by("id").descending());
        when(vendaRepository.findAllComClienteEVendedor(pageable))
                .thenReturn(new PageImpl<>(List.of(venda), pageable, 11));

        var resultado = vendaService.listarTodas(0, 10);

        assertEquals(11, resultado.getTotalElements());
        assertEquals(2, resultado.getTotalPages());
        assertEquals(7L, resultado.getContent().get(0).id());
        verify(vendaRepository).findAllComClienteEVendedor(pageable);
    }

    private Item itemComEstoque(int quantidade) {
        Item item = new Item();
        item.setId(1L);
        item.setNome("Produto de teste");
        item.setSku("SKU-TESTE");
        item.setPrecoVenda(new BigDecimal("12.50"));
        item.setCusto(new BigDecimal("5.00"));
        item.setQtdEstoque(quantidade);
        item.setAtivo(true);
        return item;
    }

    private VendaRequestDTO vendaRequest(int quantidade) {
        return new VendaRequestDTO(null, null, List.of(new ItemVendaRequestDTO(1L, quantidade)));
    }
}
