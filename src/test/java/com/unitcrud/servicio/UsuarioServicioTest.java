package com.unitcrud.servicio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.unitcrud.dao.IDAOUsuario;
import com.unitcrud.modelo.Usuario;

@ExtendWith(MockitoExtension.class)
public class UsuarioServicioTest {

    @Mock
    private IDAOUsuario dao;

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    private Usuario usuarioExistente;

    @BeforeEach
    public void setUp() {
        usuarioExistente = new Usuario("Ana Lopez", "ana@correo.com", "password123", 1);
    }

    // 1. Crear un usuario - camino feliz
    @Test
    public void testCreateUserExitoso() {
        String nombre = "Carlos Ruiz";
        String email = "carlos@correo.com";
        String password = "password123";

        when(dao.findUserByEmail(email)).thenReturn(null);
        when(dao.save(any(Usuario.class))).thenReturn(10);

        Usuario creado = usuarioServicio.createUser(nombre, email, password);

        assertThat(creado).isNotNull();
        assertThat(creado.getId()).isEqualTo(10);
        assertThat(creado.getNombre()).isEqualTo(nombre);
        assertThat(creado.getEmail()).isEqualTo(email);
        assertThat(creado.getPassword()).isEqualTo(password);
        verify(dao).findUserByEmail(email);
        verify(dao).save(any(Usuario.class));
    }

    // 2. Crear usuario - con correo que ya existe - no feliz
    @Test
    public void testCreateUserCorreoExistente() {
        String email = "ana@correo.com";
        when(dao.findUserByEmail(email)).thenReturn(usuarioExistente);

        Usuario resultado = usuarioServicio.createUser("Otro Nombre", email, "password456");

        assertThat(resultado).isNotNull();
        assertThat(resultado.getId()).isEqualTo(1);
        assertThat(resultado.getNombre()).isEqualTo("Ana Lopez");
        assertThat(resultado.getEmail()).isEqualTo(email);
        verify(dao).findUserByEmail(email);
        verify(dao, never()).save(any(Usuario.class));
    }

    // 3. Borrar - camino feliz
    @Test
    public void testDeleteUserExitoso() {
        when(dao.findById(1)).thenReturn(usuarioExistente);
        when(dao.deleteById(1)).thenReturn(true);

        boolean eliminado = usuarioServicio.deleteUser(1);

        assertThat(eliminado).isTrue();
        verify(dao).findById(1);
        verify(dao).deleteById(1);
    }

    // 4. Borrar no feliz (no existe)
    @Test
    public void testDeleteUserNoExiste() {
        when(dao.findById(999)).thenReturn(null);

        boolean eliminado = usuarioServicio.deleteUser(999);

        assertThat(eliminado).isFalse();
        verify(dao).findById(999);
        verify(dao, never()).deleteById(999);
    }

    // 5. Actualizar password - camino feliz
    @Test
    public void testUpdatePasswordExitoso() {
        Usuario datosActualizar = new Usuario(null, "ana@correo.com", "nuevaClave123", 1);

        when(dao.findById(1)).thenReturn(usuarioExistente);
        when(dao.update(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Usuario actualizado = usuarioServicio.updateUser(datosActualizar);

        assertThat(actualizado).isNotNull();
        assertThat(actualizado.getId()).isEqualTo(1);
        assertThat(actualizado.getNombre()).isEqualTo("Ana Lopez");
        assertThat(actualizado.getPassword()).isEqualTo("nuevaClave123");
        verify(dao).findById(1);
        verify(dao).update(any(Usuario.class));
    }

    // 6. Actualizar password no feliz (no existe)
    @Test
    public void testUpdatePasswordNoExiste() {
        Usuario datosActualizar = new Usuario("Ana Lopez", "ana@correo.com", "nuevaClave123", 999);

        when(dao.findById(999)).thenReturn(null);

        assertThatThrownBy(() -> usuarioServicio.updateUser(datosActualizar))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("999");

        verify(dao).findById(999);
        verify(dao, never()).update(any(Usuario.class));
    }

    // 7. Buscar por email
    @Test
    public void testFindUserByEmail() {
        String email = "ana@correo.com";
        when(dao.findUserByEmail(email)).thenReturn(usuarioExistente);

        Usuario encontrado = usuarioServicio.findUserByEmail(email);

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(1);
        assertThat(encontrado.getNombre()).isEqualTo("Ana Lopez");
        assertThat(encontrado.getEmail()).isEqualTo(email);
        verify(dao).findUserByEmail(email);
    }

    // 8. Buscar por id
    @Test
    public void testFindUserById() {
        when(dao.findById(1)).thenReturn(usuarioExistente);

        Usuario encontrado = usuarioServicio.findUserById(1);

        assertThat(encontrado).isNotNull();
        assertThat(encontrado.getId()).isEqualTo(1);
        assertThat(encontrado.getNombre()).isEqualTo("Ana Lopez");
        assertThat(encontrado.getEmail()).isEqualTo("ana@correo.com");
        verify(dao).findById(1);
    }

    // 9. Buscar todos
    @Test
    public void testFindAllUsers() {
        Usuario segundoUsuario = new Usuario("Luis Perez", "luis@correo.com", "segura456", 2);
        when(dao.findAll()).thenReturn(Arrays.asList(usuarioExistente, segundoUsuario));

        List<Usuario> usuarios = usuarioServicio.findAllUsers();

        assertThat(usuarios).hasSize(2);
        assertThat(usuarios)
                .extracting(Usuario::getEmail)
                .containsExactly("ana@correo.com", "luis@correo.com");
        verify(dao).findAll();
    }
}
