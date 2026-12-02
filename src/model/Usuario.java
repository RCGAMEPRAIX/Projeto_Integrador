
package model;

public class Usuario {
    private String login;
    private String senhaHash;
    private Perfil perfil;
    private Empresa empresa;

    // Construtor exclusivo para ADMIN
    public Usuario(String login, String senhaHash, Perfil perfil) {
        if (perfil != Perfil.ADMIN) {
            throw new IllegalArgumentException(
                    "Este construtor é exclusivo para usuários ADMIN.");
        }

        this.login = login;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
        this.empresa = null;
    }

    // Construtor exclusivo para CLIENTE
    public Usuario(String login, String senhaHash, Perfil perfil, Empresa empresa) {
        if (perfil != Perfil.CLIENTE) {
            throw new IllegalArgumentException(
                    "Este construtor é exclusivo para usuários CLIENTE.");
        }

        if (empresa == null) {
            throw new IllegalArgumentException(
                    "O usuário CLIENTE precisa estar vinculado a uma empresa.");
        }

        this.login = login;
        this.senhaHash = senhaHash;
        this.perfil = perfil;
        this.empresa = empresa;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = senhaHash;
    }

    public Perfil getPerfil() {
        return perfil;
    }

    public Empresa getEmpresa() {
        return empresa;
    }

    public boolean isAdmin() {
        return perfil == Perfil.ADMIN;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "login='" + login + '\'' +
                ", perfil=" + perfil +
                ", empresa=" + (empresa != null
                        ? empresa.getRazaoSocial()
                        : "Sem empresa vinculada") +
                '}';
    }
}
