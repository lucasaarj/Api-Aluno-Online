package br.com.alunoonline.api.controller;

import br.com.alunoonline.api.infra.TratadorDeErros;
import br.com.alunoonline.api.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;

class TratadorDeErrosTest {

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        UsuarioService usuarioService = mock(UsuarioService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new UsuarioController(usuarioService))
                .setControllerAdvice(new TratadorDeErros())
                .build();
    }

    @Test
    void deveRetornarBadRequestComDetalhesDosCamposInvalidos() throws Exception {
        mockMvc.perform(post("/usuarios")
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                    "login": "email-invalido",
                                    "senha": "123",
                                    "alunoId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$[0].campo").exists())
                .andExpect(jsonPath("$[0].mensagem").exists());
    }
}
