package com.fca.calidad;

import com.unitcrud.dao.DAOUsuarioMySQL;
import com.unitcrud.dao.IDAOUsuario;
import com.unitcrud.modelo.Usuario;

/**
 * Hello world!
 *
 */
public class App {
    public static void main(String[] args) {
        System.out.println("Iniciando insercion en la base de datos MySQL...");

        // 1. Instanciar el DAO de MySQL
        IDAOUsuario dao = new DAOUsuarioMySQL();

        // 2. Crear el objeto Usuario con los datos a insertar
        Usuario nuevoUsuario = new Usuario("Carlos Mendoza", "carlos.mendoza@correo.com", "password123");

        try {
            // 3. Insertar el usuario en la base de datos
            int idGenerado = dao.save(nuevoUsuario);
            nuevoUsuario.setId(idGenerado);

            System.out.println("Usuario insertado correctamente:");
            System.out.println("ID generado: " + nuevoUsuario.getId());
            System.out.println("Nombre: " + nuevoUsuario.getNombre());
            System.out.println("Email: " + nuevoUsuario.getEmail());
        } catch (Exception e) {
            System.err.println("Error al insertar el usuario: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

