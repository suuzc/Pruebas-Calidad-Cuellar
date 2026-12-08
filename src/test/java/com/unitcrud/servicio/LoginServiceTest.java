package com.unitcrud.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.unitcrud.dao.IDAOUsuario;
import com.unitcrud.modelo.Usuario;

@ExtendWith(MockitoExtension.class)
public class LoginServiceTest {

    @Mock
    private IDAOUsuario dao;

    @InjectMocks
    private LoginService loginService;

    private Usuario usuario;

    @BeforeEach
    public void setUp() {
        usuario = new Usuario();
        usuario.setNombre("Gabriel");
        usuario.setEmail("gabriel@correo.com");
        usuario.setPassword("12345");
    }

    @Test
    public void testLoginExitoso() {
        // Arrange (Preparación)
        String email = "gabriel@correo.com";
        String pass = "12345";
        boolean resultadoEsperado = true;

        when(dao.findUserByEmail(email)).thenReturn(usuario);

        // Act (Ejecución)
        boolean resultadoReal = loginService.login(email, pass);

        // Assert (Verificación)
        assertThat(resultadoReal).isEqualTo(resultadoEsperado);
        verify(dao).findUserByEmail(email);
    }

    @Test
    public void testLoginPasswordIncorrecto() {
        // Arrange (Preparación)
        String email = "gabriel@correo.com";
        String passIncorrecto = "password_invalido";
        boolean resultadoEsperado = false;

        when(dao.findUserByEmail(email)).thenReturn(usuario);

        // Act (Ejecución)
        boolean resultadoReal = loginService.login(email, passIncorrecto);

        // Assert (Verificación)
        assertThat(resultadoReal).isEqualTo(resultadoEsperado);
        verify(dao).findUserByEmail(email);
    }

    @Test
    public void testLoginUsuarioNoExiste() {
        // Arrange (Preparación)
        String emailNoExiste = "noexiste@correo.com";
        String pass = "12345";
        boolean resultadoEsperado = false;

        when(dao.findUserByEmail(emailNoExiste)).thenReturn(null);

        // Act (Ejecución)
        boolean resultadoReal = loginService.login(emailNoExiste, pass);

        // Assert (Verificación)
        assertThat(resultadoReal).isEqualTo(resultadoEsperado);
        verify(dao).findUserByEmail(emailNoExiste);
    }
}
