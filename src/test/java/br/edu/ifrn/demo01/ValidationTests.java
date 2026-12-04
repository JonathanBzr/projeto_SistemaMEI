package br.edu.ifrn.demo01;

import br.edu.ifrn.demo01.model.Cliente;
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
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ValidationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private VendaRepository vendaRepository;

    @Autowired
    private JwtService jwtService;

    private String tokenMei;

    @BeforeEach
    void prepararDados() {
        vendaRepository.deleteAll();
        clienteRepository.deleteAll();
        itemRepository.deleteAll();
        usuarioRepository.deleteAll();

        Usuario mei = new Usuario();
        mei.setNome("MEI de teste");
        mei.setEmail("mei-validation@example.test");
        mei.setSenha("senha-de-teste");
        mei.setRole(Role.ROLE_MEI);
        usuarioRepository.save(mei);
        tokenMei = jwtService.gerarToken(mei.getEmail(), mei.getRole());
    }

    @Test
    void registroRejeitaNomeVazioComErroEstruturado() throws Exception {
        mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"\",\"email\":\"novo@example.test\",\"senha\":\"senha-segura-123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0].campo").value("nome"))
                .andExpect(jsonPath("$.detalhes[0].mensagem").isNotEmpty());
    }

    @Test
    void loginRejeitaEmailInvalido() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"email-invalido\",\"senha\":\"senha123\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0].campo").value("email"));
    }

    @Test
    void registroRejeitaSenhaCurta() throws Exception {
        mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Pessoa Teste\",\"email\":\"novo@example.test\",\"senha\":\"12345\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0].campo").value("senha"));
    }

    @Test
    void cadastroDeItemRejeitaPrecoNegativo() throws Exception {
        mockMvc.perform(post("/api/itens")
                        .header("Authorization", bearer(tokenMei))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Item teste\",\"sku\":\"SKU-NEGATIVO\",\"precoVenda\":-1,\"custo\":0,\"qtdEstoque\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detalhes[0].campo").value("precoVenda"));
    }

    @Test
    void cadastroDeItemAceitaEstoqueZero() throws Exception {
        mockMvc.perform(post("/api/itens")
                        .header("Authorization", bearer(tokenMei))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Item sem estoque\",\"sku\":\"SKU-ZERO\",\"precoVenda\":10,\"custo\":0,\"qtdEstoque\":0}"))
                .andExpect(status().isCreated());
    }

    @Test
    void clienteDuplicadoRetornaBadRequest() throws Exception {
        Cliente existente = new Cliente();
        existente.setNome("Cliente existente");
        existente.setCpfCnpj("12345678901");
        clienteRepository.save(existente);

        mockMvc.perform(post("/api/clientes")
                        .header("Authorization", bearer(tokenMei))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Cliente duplicado\",\"cpfCnpj\":\"12345678901\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void jsonMalformadoRetornaBadRequestAmigavel() throws Exception {
        mockMvc.perform(post("/api/auth/registrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("JSON inválido"))
                .andExpect(jsonPath("$.mensagem").isNotEmpty());
    }

    @Test
    void faturamentoRejeitaMesForaDoIntervalo() throws Exception {
        mockMvc.perform(get("/api/vendas/faturamento")
                        .header("Authorization", bearer(tokenMei))
                        .param("ano", "2026")
                        .param("mes", "13"))
                .andExpect(status().isBadRequest());
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }
}