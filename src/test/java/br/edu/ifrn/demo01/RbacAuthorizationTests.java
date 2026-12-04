package br.edu.ifrn.demo01;

import br.edu.ifrn.demo01.model.Item;
import br.edu.ifrn.demo01.model.Role;
import br.edu.ifrn.demo01.model.Usuario;
import br.edu.ifrn.demo01.repository.ClienteRepository;
import br.edu.ifrn.demo01.repository.ItemRepository;
import br.edu.ifrn.demo01.repository.UsuarioRepository;
import br.edu.ifrn.demo01.repository.VendaRepository;
import br.edu.ifrn.demo01.security.JwtService;
import br.edu.ifrn.demo01.security.OAuth2LoginCodeService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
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
import java.time.Instant;
import java.util.List;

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

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private OAuth2LoginCodeService loginCodeService;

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
    void tokenExpiradoRetorna401() throws Exception {
        Instant now = Instant.now();
        String expired = jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder()
                        .subject("vendedor@example.test")
                        .issuedAt(now.minusSeconds(120))
                        .expiresAt(now.minusSeconds(60))
                        .claim("role", Role.ROLE_VENDEDOR.name())
                        .build()
        )).getTokenValue();

        mockMvc.perform(get("/api/itens").header("Authorization", bearer(expired)))
                .andExpect(status().isUnauthorized())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void apiIgnoraSessaoOAuth2EExigeBearerToken() throws Exception {
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                usuarioRepository.findByEmail("vendedor@example.test").orElseThrow(),
                null,
                List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority(
                        Role.ROLE_VENDEDOR.name()))
        ));
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        mockMvc.perform(get("/api/itens").session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void trocaOAuth2EmiteTokenUmaUnicaVez() throws Exception {
        String code = loginCodeService.issue("vendedor@example.test");
        String payload = "{\"code\":\"" + code + "\"}";

        mockMvc.perform(post("/api/auth/oauth2/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Cache-Control", org.hamcrest.Matchers.containsString("no-store")))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$.token").isNotEmpty());

        mockMvc.perform(post("/api/auth/oauth2/exchange")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void corsAceitaOrigemConfiguradaERejeitaOrigemDesconhecida() throws Exception {
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .options("/api/itens")
                        .header("Origin", "http://localhost:5500")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().string("Access-Control-Allow-Origin", "http://localhost:5500"));

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .options("/api/itens")
                        .header("Origin", "https://fora.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void loginLimitaTentativasPorEnderecoRemoto() throws Exception {
        for (int attempt = 0; attempt < 10; attempt++) {
            mockMvc.perform(post("/api/auth/login")
                            .with(request -> {
                                request.setRemoteAddr("192.0.2.77");
                                return request;
                            })
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"email\":\"inexistente@example.test\",\"senha\":\"senha-incorreta\"}"))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/auth/login")
                        .with(request -> {
                            request.setRemoteAddr("192.0.2.77");
                            return request;
                        })
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"inexistente@example.test\",\"senha\":\"senha-incorreta\"}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .header().exists("Retry-After"))
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$.status").value(429));
    }

    @Test
    void consoleH2PermaneceBloqueada() throws Exception {
        mockMvc.perform(get("/h2-console/"))
                .andExpect(status().isForbidden());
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
                        .content("{\"nome\":\"Novo usuário\",\"email\":\"novo@example.test\",\"senha\":\"senha-segura-123\",\"role\":\"ROLE_MEI\"}"))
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