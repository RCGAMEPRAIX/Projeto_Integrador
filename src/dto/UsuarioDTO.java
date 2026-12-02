package dto;

import model.Perfil;
import model.Empresa;

public class UsuarioDTO {

    private String login;
    private String senha;
    private Perfil perfil;
    private Empresa empresa;

    public UsuarioDTO(String login, String senha, Perfil perfil) {
        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
        this.empresa = null;
    }

    public UsuarioDTO(String login, String senha, Perfil perfil, Empresa empresa) {
        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
        this.empresa = empresa;
    }

    public String getLogin(){
        return login;
    }

    public String getSenha(){
        return senha;
    }

    public Perfil getPerfil(){
        return perfil;
    }

    public Empresa getEmpresa(){
        return empresa;
    }
}