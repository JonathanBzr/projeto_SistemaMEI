package br.edu.ifrn.demo01;

import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.repository.ClienteRepository;
import br.edu.ifrn.demo01.repository.ItemRepository;
import br.edu.ifrn.demo01.repository.UsuarioRepository;
import br.edu.ifrn.demo01.repository.VendaRepository;
import br.edu.ifrn.demo01.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RbacAuthorizationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private JwtService jwtService;

    private String tokenMei;
    private String tokenVendedor;
    private Long itemId;

    @BeforeEach
    void prepararDados() {
        vendaRepository.deleteAll();
        clienteRepository.deleteAll();
        itemRepository.deleteAll();
        usuarioRepository.deleteAll();

        tokenMei = criarUsuario("mei@example.test", Role.ROLE_MEI);
        tokenVendedor = criarUsuario("vendedor@example.test", Role.ROLE_VENDEDOR);

        Item item = new Item();
        item.setNome("Item de teste");
        item.setSku("SKU-TESTE");
        item.setPrecoVenda(new BigDecimal("10.00"));
        item.setCusto(new BigDecimal("5.00"));
        item.setQtdEstoque(5);
        item.setAtivo(true);
        itemId = itemRepository.save(item).getId();
    }

    @Test
    void vendedorPodeAcessarOperacoesDeAtendimento() throws Exception {
        mockMvc.perform(get("/api/itens")
                        .header("Authorization", bearer(tokenVendedor)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/clientes")
                        .header("Authorization", bearer(tokenVendedor)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/vendas")
                        .header("Authorization", bearer(tokenVendedor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itens\":[{\"itemId\":" + itemId + ",\"quantidade\":1}]}"))
                .andExpect(status().isCreated());
    }

    @Test
    void custoDoItemSoEExibidoParaMei() throws Exception {
        MvcResult listaVendedor = mockMvc.perform(get("/api/itens")
                        .header("Authorization", bearer(tokenVendedor)))
                .andExpect(status().isOk())
                .andReturn();
        assertNull(com.jayway.jsonpath.JsonPath.read(
                listaVendedor.getResponse().getContentAsString(), "$.content[0].custo"));

        MvcResult itemVendedor = mockMvc.perform(get("/api/itens/{id}", itemId)
                        .header("Authorization", bearer(tokenVendedor)))
                .andExpect(status().isOk())
                .andReturn();
        assertNull(com.jayway.jsonpath.JsonPath.read(
                itemVendedor.getResponse().getContentAsString(), "$.custo"));

        MvcResult listaMei = mockMvc.perform(get("/api/itens")
                        .header("Authorization", bearer(tokenMei)))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(5.0, ((Number) com.jayway.jsonpath.JsonPath.read(
                listaMei.getResponse().getContentAsString(), "$.content[0].custo")).doubleValue());

        MvcResult itemMei = mockMvc.perform(get("/api/itens/{id}", itemId)
                        .header("Authorization", bearer(tokenMei)))
                .andExpect(status().isOk())
                .andReturn();
        assertEquals(5.0, ((Number) com.jayway.jsonpath.JsonPath.read(
                itemMei.getResponse().getContentAsString(), "$.custo")).doubleValue());
    }

    @Test
    void vendedorListaSomenteSuasVendas() throws Exception {
        MvcResult vendaDoVendedor = mockMvc.perform(post("/api/vendas")
                        .header("Authorization", bearer(tokenVendedor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itens\":[{\"itemId\":" + itemId + ",\"quantidade\":1}]}"))
                .andExpect(status().isCreated())
                .andReturn();
        Number vendaDoVendedorId = com.jayway.jsonpath.JsonPath.read(
                vendaDoVendedor.getResponse().getContentAsString(), "$.id");

        String tokenOutroVendedor = criarUsuario("outro-vendedor@example.test", Role.ROLE_VENDEDOR);
        mockMvc.perform(post("/api/vendas")
                        .header("Authorization", bearer(tokenOutroVendedor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"itens\":[{\"itemId\":" + itemId + ",\"quantidade\":1}]}"))
                .andExpect(status().isCreated());

        MvcResult resultado = mockMvc.perform(get("/api/vendas/minhas")
                        .header("Authorization", bearer(tokenVendedor)))
                .andExpect(status().isOk())
                .andReturn();
        String vendas = resultado.getResponse().getContentAsString();
        assertEquals(1, ((Number) com.jayway.jsonpath.JsonPath.read(vendas, "$.content.length()")).intValue());
        assertEquals(vendaDoVendedorId.intValue(),
                ((Number) com.jayway.jsonpath.JsonPath.read(vendas, "$.content[0].id")).intValue());
    }

    @Test
    void requisicaoProtegidaSemTokenRetorna401Json() throws Exception {
        mockMvc.perform(get("/api/itens"))
        .andExpect(status().isUnauthorized())
        .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.status").value(401))
        .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.erro").value("Não autenticado"));
    }

    @Test
    void bearerTokenInvalidoRetorna401Json() throws Exception {
        mockMvc.perform(get("/api/itens")
                        .header("Authorization", bearer("token-invalido")))
                .andExpect(status().isUnauthorized())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$.status").value(401));
    }

    @Test
    void vendedorEmRotaAdministrativaRetorna403Json() throws Exception {
        mockMvc.perform(post("/api/itens")
                .header("Authorization", bearer(tokenVendedor))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Item proibido\",\"sku\":\"SKU-403\",\"precoVenda\":10,\"custo\":5,\"qtdEstoque\":1}"))
        .andExpect(status().isForbidden())
        .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.status").value(403))
        .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.erro").value("Acesso Negado"));
    }

    @Test
    void loginComSenhaIncorretaRetorna401Json() throws Exception {
        Usuario usuario = usuarioRepository.findByEmail("vendedor@example.test").orElseThrow();
        org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder =
        new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder();
        usuario.setSenha(encoder.encode("senha-correta"));
        usuarioRepository.save(usuario);

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"vendedor@example.test\",\"senha\":\"senha-incorreta\"}"))
        .andExpect(status().isUnauthorized())
        .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.status").value(401))
        .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.erro").value("Não autenticado"));
    }

    @Test
    void vendedorNaoPodeEmitirReciboDeOutroVendedor() throws Exception {
        mockMvc.perform(post("/api/vendas")
                .header("Authorization", bearer(tokenVendedor))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"itens\":[{\"itemId\":" + itemId + ",\"quantidade\":1}]}"))
        .andExpect(status().isCreated());

        Long idVendaOutroVendedor;
        MvcResult vendaOutro = mockMvc.perform(post("/api/vendas")
                .header("Authorization", bearer(criarUsuario(
                        "recibo-outro@example.test", Role.ROLE_VENDEDOR)))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"itens\":[{\"itemId\":" + itemId + ",\"quantidade\":1}]}"))
        .andExpect(status().isCreated())
        .andReturn();
        // JSON representa números inteiros sem garantir o tipo Java; convertemos por Number.
        idVendaOutroVendedor = ((Number) com.jayway.jsonpath.JsonPath.read(
        vendaOutro.getResponse().getContentAsString(), "$.id")).longValue();

        mockMvc.perform(get("/api/vendas/{id}/recibo", idVendaOutroVendedor)
                .header("Authorization", bearer(tokenVendedor)))
        .andExpect(status().isForbidden())
        .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                .jsonPath("$.status").value(403));
    }

    @Test
    void registroPublicoNaoPermiteEscolherRole() throws Exception {
        MvcResult resultado = mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Novo usuário\",\"email\":\"novo@example.test\",\"senha\":\"senha123\",\"role\":\"ROLE_MEI\"}"))
                .andExpect(status().isCreated())
                .andReturn();

        String token = com.jayway.jsonpath.JsonPath.read(
                resultado.getResponse().getContentAsString(), "$.token");
        assertEquals(Role.ROLE_VENDEDOR, jwtService.getRoleDoToken(token));

        mockMvc.perform(post("/api/itens")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Item\",\"sku\":\"SKU-REGISTRO\",\"precoVenda\":10,\"custo\":5,\"qtdEstoque\":1}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void vendedorNaoPodeExecutarOperacoesAdministrativas() throws Exception {
        String itemJson = "{\"nome\":\"Item\",\"sku\":\"SKU-NOVO\",\"precoVenda\":10,\"custo\":5,\"qtdEstoque\":1}";

        mockMvc.perform(post("/api/itens")
                        .header("Authorization", bearer(tokenVendedor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemJson))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/itens/{id}", itemId)
                        .header("Authorization", bearer(tokenVendedor))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemJson))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/itens/{id}", itemId)
                        .header("Authorization", bearer(tokenVendedor)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/vendas/faturamento")
                        .param("ano", "2026")
                        .header("Authorization", bearer(tokenVendedor)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/vendas")
                        .header("Authorization", bearer(tokenVendedor)))
                .andExpect(status().isForbidden());

        mockMvc.perform(put("/api/vendas/{id}/cancelar", 999L)
                        .header("Authorization", bearer(tokenVendedor)))
                .andExpect(status().isForbidden());
    }

    @Test
    void meiPodeAcessarOperacoesAdministrativas() throws Exception {
        mockMvc.perform(post("/api/itens")
                        .header("Authorization", bearer(tokenMei))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Item MEI\",\"sku\":\"SKU-MEI\",\"precoVenda\":10,\"custo\":5,\"qtdEstoque\":1}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/vendas/faturamento")
                        .param("ano", "2026")
                        .header("Authorization", bearer(tokenMei)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/vendas")
                        .header("Authorization", bearer(tokenMei)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/vendas/minhas")
                        .header("Authorization", bearer(tokenMei)))
                .andExpect(status().isForbidden());
    }

    @Test
    void cadastroDeItemRejeitaPrecoCustoOuEstoqueZero() throws Exception {
        mockMvc.perform(post("/api/itens")
                        .header("Authorization", bearer(tokenMei))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Item inválido\",\"sku\":\"SKU-ZERO\",\"precoVenda\":0,\"custo\":0,\"qtdEstoque\":0}"))
                .andExpect(status().isBadRequest());
    }

    private String criarUsuario(String email, Role role) {
        Usuario usuario = new Usuario();
        usuario.setNome(role.name());
        usuario.setEmail(email);
        usuario.setSenha("senha-de-teste");
        usuario.setRole(role);
        usuarioRepository.save(usuario);
        return jwtService.gerarToken(email, role);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}