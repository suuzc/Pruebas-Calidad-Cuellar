package com.unitcrud.servicio;

import com.unitcrud.dao.IDAOUsuario;
import com.unitcrud.modelo.Usuario;

public class LoginService {
    private IDAOUsuario dao;

    public LoginService(IDAOUsuario d) {
        this.dao = d;
    }
    
    public boolean login(String email, String pass) {
        Usuario u = dao.findUserByEmail(email);
        if (u != null) {
            if (u.getPassword().equals(pass)) {
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }
}
