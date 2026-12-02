package dto;

import model.Empresa;

public class EmpresaDTO {
    private int id;
    private String cnpj;
    private String razaoSocial;
    private String telefone;
    private String email;
    private boolean ativo;

    public EmpresaDTO(String cnpj, String razaoSocial, String telefone, String email, boolean ativo){
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
        this.telefone = telefone;
        this.email = email;
        this.ativo = ativo;
    }

    //atenção
    public EmpresaDTO(Empresa empresa) {

        this.id = empresa.getId();
        this.cnpj = empresa.getCnpj();
        this.razaoSocial = empresa.getRazaoSocial();
        this.telefone = empresa.getTelefone();
        this.email = empresa.getEmail();
        this.ativo = empresa.isAtivo();
    }

    public int getId(){
        return id;
    }


    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) {
        this.cnpj = cnpj;
    }

    public String getRazaoSocial() {
        return razaoSocial;
    }

    public void setRazaoSocial(String razaoSocial) {
        this.razaoSocial = razaoSocial;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public Empresa toEntity(){
        return new Empresa(id,cnpj, razaoSocial, telefone, email, ativo);
    }    
    
}
