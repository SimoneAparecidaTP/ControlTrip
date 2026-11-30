package br.edu.unoesc.controltrip;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Inicia a API e serve a página do MVP ControlTrip. */
@SpringBootApplication
public class Application {
    /** Cria a classe de entrada da aplicação. */
    public Application() {
    }

    /**
     * Inicializa a aplicação Spring Boot.
     * @param args argumentos opcionais de configuração da execução
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
