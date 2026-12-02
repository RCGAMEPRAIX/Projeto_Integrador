
package util;

import dto.UsuarioDTO;

public class Sessao {

    private static UsuarioDTO usuarioLogado;

    private Sessao() {
    }

    public static void iniciar(UsuarioDTO usuario) {
        usuarioLogado = usuario;
    }

    public static UsuarioDTO getUsuario() {
        return usuarioLogado;
    }

    public static String getNomeEmpresa() {

        if (usuarioLogado == null ||
                usuarioLogado.getEmpresa() == null) {
            return null;
        }

        return usuarioLogado.getEmpresa().getRazaoSocial();
    }

    public static String getCnpjEmpresa() {

        if (usuarioLogado == null ||
                usuarioLogado.getEmpresa() == null) {
            return null;
        }

        return usuarioLogado.getEmpresa().getCnpj();
    }

    public static boolean isAdmin() {
        return usuarioLogado != null &&
                usuarioLogado.getPerfil() == model.Perfil.ADMIN;
    }

    public static void encerrar() {
        usuarioLogado = null;
    }
}
