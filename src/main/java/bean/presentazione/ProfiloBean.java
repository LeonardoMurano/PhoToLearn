package bean.presentazione;

import java.time.LocalDate;

public class ProfiloBean {

    private String username;
    private String nome;
    private String cognome;
    private String email;
    private LocalDate dataNascita;
    private String password;


    // Costruttore nuovo oggetto ProfiloBean
    public ProfiloBean(
            String username,
            String nome,
            String cognome,
            LocalDate dataNascita,
            String email,
            String password
    ) {
        this.username = username;
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
        this.dataNascita = dataNascita;
        this.password = password;
    }

    // Costruttore di copia ProfiloBean
    public ProfiloBean(ProfiloBean profiloBean) {
        this.username = profiloBean.getUsername();
        this.nome = profiloBean.getNome();
        this.cognome = profiloBean.getCognome();
        this.dataNascita = profiloBean.getDataNascita();
        this.email = profiloBean.getEmail();
        this.password = profiloBean.getPassword();
    }


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getEmail () {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public void setDataNascita(LocalDate dataNascita) {
        this.dataNascita = dataNascita;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
