package edu.jhcp.springboot.commerce;

import edu.jhcp.springboot.commerce.service.WelcomeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

// El escaneo incluye controller y service porque son subpaquetes de este paquete.
@SpringBootApplication
public class DemoApplication {

    private static final Logger logger = LoggerFactory.getLogger(DemoApplication.class);

    public static void main(String[] args) {
        // El contexto crea y conecta los beans: este es el contenedor de IoC.
        ConfigurableApplicationContext context = SpringApplication.run(DemoApplication.class, args);

        // Consulta exclusivamente didáctica. En los controllers usamos DI, no getBean().
        WelcomeService first = context.getBean(WelcomeService.class);
        WelcomeService second = context.getBean(WelcomeService.class);
        logger.info("¿El contexto entrega el mismo WelcomeService? {}", first == second);
        // El alcance por defecto es singleton: una instancia por definición de bean y contexto.
    }
}
