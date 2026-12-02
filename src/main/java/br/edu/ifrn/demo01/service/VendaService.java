package br.edu.ifrn.demo01.service;

import br.edu.ifrn.demo01.dto.FaturamentoResponseDTO;
import br.edu.ifrn.demo01.dto.ItemVendaRequestDTO;
import br.edu.ifrn.demo01.dto.VendaRequestDTO;
import br.edu.ifrn.demo01.dto.VendaResponseDTO;
import br.edu.ifrn.demo01.exception.RegraNegocioException;
import br.edu.ifrn.demo01.pattern.factory.DtoFactory;
import br.edu.ifrn.demo01.pattern.factory.NotificadorFactory;
import br.edu.ifrn.demo01.model.Cliente;
import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.model.ItemVenda;
import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.model.Venda;
import br.edu.ifrn.demo01.pattern.strategy.DescontoStrategy;
import br.edu.ifrn.demo01.repository.ClienteRepository;
import br.edu.ifrn.demo01.repository.ItemRepository;
import br.edu.ifrn.demo01.repository.VendaRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Camada de regra de negócio de vendas, independente do protocolo HTTP.
 * Calcula subtotais, aplica estratégia de desconto, atualiza estoque e prepara relatórios.
 * @Transactional garante que a venda e as alterações de estoque sejam confirmadas ou
 * revertidas em conjunto quando ocorre uma falha.
 */
@Slf4j
@Service
public class VendaService {

    private final VendaRepository vendaRepository;
    private final ItemRepository itemRepository;
    private final ClienteRepository clienteRepository;
    private final ItemService itemService;
    private final DescontoStrategy descontoStrategy;
    private final NotificadorFactory notificadorFactory;

    public VendaService(
            VendaRepository vendaRepository,
            ItemRepository itemRepository,
            ClienteRepository clienteRepository,
            ItemService itemService,
            @Qualifier("descontoVipStrategy") DescontoStrategy descontoStrategy,
            NotificadorFactory notificadorFactory) {
        this.vendaRepository = vendaRepository;
        this.itemRepository = itemRepository;
        this.clienteRepository = clienteRepository;
        this.itemService = itemService;
        this.descontoStrategy = descontoStrategy;
        this.notificadorFactory = notificadorFactory;
    }

    /**
     * Registra a venda de forma atômica: valida e abate o estoque, calcula cada subtotal,
     * aplica a estratégia de desconto e persiste o resultado.
     */
    // Se uma regra falhar durante o fluxo, a transação reverte estoque e venda para não deixar dados parciais.
    @Transactional
    public VendaResponseDTO registrarVenda(VendaRequestDTO dto, Usuario vendedor) {
        log.info("[SERVICE] Iniciando registro de venda");
        Venda venda = new Venda();
        venda.setDataHora(LocalDateTime.now());
        venda.setVendedor(vendedor);
        venda.setFormaPagamento(dto.formaPagamento() != null && !dto.formaPagamento().isBlank()
                ? dto.formaPagamento()
                : "NAO_INFORMADO");

        if (dto.clienteId() != null) {
            Cliente cliente = clienteRepository.findById(dto.clienteId())
                    .orElseThrow(() -> new RegraNegocioException("Cliente não encontrado com o ID: " + dto.clienteId()));
            venda.setCliente(cliente);
        }

        BigDecimal valorTotal = BigDecimal.ZERO;

        for (ItemVendaRequestDTO itemDto : dto.itens()) {
            Item item = itemRepository.findById(itemDto.itemId())
                    .filter(Item::getAtivo)
                    .orElseThrow(() -> new RegraNegocioException("Item com ID " + itemDto.itemId() + " não encontrado ou está inativo"));

            itemService.abaterEstoque(itemDto.itemId(), itemDto.quantidade());
            if (item.getQtdEstoque() < 5) {
                notificadorFactory.criarNotificador()
                        .enviarAlerta(item.getNome(), item.getQtdEstoque());
            }

            ItemVenda iv = new ItemVenda();
            iv.setItem(item);
            iv.setQuantidade(itemDto.quantidade());
            iv.setPrecoVendido(item.getPrecoVenda());
            iv.setCustoNoMomentoDaVenda(item.getCusto());

            // Cada subtotal usa o preço vigente do item multiplicado pela quantidade vendida.
            BigDecimal subTotal = item.getPrecoVenda().multiply(BigDecimal.valueOf(itemDto.quantidade()));
            iv.setSubTotal(subTotal);
            iv.setVenda(venda);

            venda.getItens().add(iv);
            valorTotal = valorTotal.add(subTotal);
        }

        // A estratégia encapsula a política de desconto sem ramificações no fluxo da venda.
        BigDecimal desconto = descontoStrategy.calcularDesconto(valorTotal);
        venda.setDesconto(desconto);
        venda.setValorTotal(valorTotal.subtract(desconto));
        venda.setStatus("REALIZADA");

        Venda vendaSalva = vendaRepository.save(venda);
        return DtoFactory.criarVendaResponse(vendaSalva);
    }

    /**
     * Cancela uma venda uma única vez e devolve ao estoque as quantidades previamente abatidas.
     */
    @Transactional
    public VendaResponseDTO cancelarVenda(Long id) {
        log.info("[SERVICE] Iniciando cancelamento de venda");
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Venda não encontrada com ID: " + id));

        if ("CANCELADA".equals(venda.getStatus())) {
            throw new RegraNegocioException("Venda já está cancelada");
        }

        for (ItemVenda iv : venda.getItens()) {
            Item item = iv.getItem();
            item.setQtdEstoque(item.getQtdEstoque() + iv.getQuantidade());
            itemRepository.save(item);
        }

        venda.setStatus("CANCELADA");
        Venda vendaSalva = vendaRepository.save(venda);
        return DtoFactory.criarVendaResponse(vendaSalva);
    }

    // PageRequest busca somente a página solicitada; Page também fornece total de elementos e páginas.
    @Transactional(readOnly = true)
    public Page<VendaResponseDTO> listarTodas(int page, int size) {
        log.info("[SERVICE] Listando todas as vendas");
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return vendaRepository.findAllComClienteEVendedor(pageable)
                .map(DtoFactory::criarVendaResponse);
    }

    // A paginação evita carregar todas as vendas do vendedor na memória de uma só vez.
    @Transactional(readOnly = true)
    public Page<VendaResponseDTO> listarPorVendedor(Usuario vendedor, int page, int size) {
        log.info("[SERVICE] Listando vendas do vendedor");
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        return vendaRepository.findAllComClienteEVendedorByVendedorId(vendedor.getId(), pageable)
                .map(DtoFactory::criarVendaResponse);
    }

    public String gerarRecibo(Long id, Usuario usuarioAutenticado) {
        log.info("[SERVICE] Gerando recibo de venda");
        Venda venda = vendaRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException("Venda não encontrada com ID: " + id));

        // Verifica a propriedade do recurso antes de montar dados sensíveis do recibo.
        boolean vendedorDono =
                venda.getVendedor() != null
                        && venda.getVendedor().getId().equals(usuarioAutenticado.getId());
        boolean usuarioMei = usuarioAutenticado.getRole() == Role.ROLE_MEI;

        if (!usuarioMei && !vendedorDono) {
            throw new AccessDeniedException("A venda pertence a outro usuário");
        }

        StringBuilder recibo = new StringBuilder();
        recibo.append("=========================================\n");
        recibo.append("          RECIBO DE VENDA - MEI          \n");
        recibo.append("=========================================\n");
        recibo.append("Venda Nº: ").append(venda.getId()).append("\n");
        recibo.append("Data/Hora: ").append(venda.getDataHora()).append("\n");
        recibo.append("Cliente: ").append(venda.getCliente() != null ? venda.getCliente().getNome() : "Não informado").append("\n");
        if (venda.getCliente() != null && venda.getCliente().getCpfCnpj() != null) {
            recibo.append("CPF/CNPJ: ").append(venda.getCliente().getCpfCnpj()).append("\n");
        }
        recibo.append("Status: ").append(venda.getStatus()).append("\n");
        recibo.append("Operador: ").append(venda.getVendedor() != null ? venda.getVendedor().getNome() : "Não informado").append("\n");
        recibo.append("-----------------------------------------\n");
        recibo.append("ITENS:\n");

        for (ItemVenda iv : venda.getItens()) {
            recibo.append(String.format("- %s x%d | R$ %.2f = R$ %.2f\n",
                    iv.getItem().getNome(),
                    iv.getQuantidade(),
                    iv.getPrecoVendido(),
                    iv.getSubTotal()));
        }

        recibo.append("-----------------------------------------\n");
        BigDecimal desconto = venda.getDesconto() != null ? venda.getDesconto() : BigDecimal.ZERO;
        recibo.append(String.format("DESCONTO: R$ %.2f\n", desconto));
        recibo.append(String.format("VALOR TOTAL: R$ %.2f\n", venda.getValorTotal()));
        recibo.append("=========================================\n");
        recibo.append("       Obrigado pela preferência!       \n");

        return recibo.toString();
    }

    /**
     * Calcula faturamento, quantidade de vendas, ticket médio e percentual do limite anual do MEI.
     * Quando não há vendas no período, o ticket médio é zero para evitar divisão por zero.
     */
    public FaturamentoResponseDTO obterRelatorioFaturamento(int ano, Integer mes) {
        log.info("[SERVICE] Calculando relatório de faturamento");
        BigDecimal faturamentoTotal = vendaRepository.somarFaturamentoPorAnoEMes(ano, mes);
        Long qtdVendas = vendaRepository.contarVendasPorAnoEMes(ano, mes);

        BigDecimal ticketMedio = qtdVendas > 0
                ? faturamentoTotal.divide(BigDecimal.valueOf(qtdVendas), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal limiteMEI = new BigDecimal("81000.00");
        BigDecimal percentualAtingido = faturamentoTotal.multiply(new BigDecimal("100"))
                .divide(limiteMEI, 2, RoundingMode.HALF_UP);

        return new FaturamentoResponseDTO(
                ano,
                mes,
                faturamentoTotal,
                qtdVendas,
                ticketMedio,
                limiteMEI,
                percentualAtingido
        );
    }
}