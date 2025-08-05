package com.ejemplobasico.hugo.ejemplo_basico.config;

/*import com.ejemplobasico.hugo.ejemplo_basico.model.Cuarto;
import com.ejemplobasico.hugo.ejemplo_basico.repository.CuartoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final CuartoRepository cuartoRepository;

    public DataLoader(CuartoRepository cuartoRepository) {
        this.cuartoRepository = cuartoRepository;
    }

    @Override
    public void run(String... args) {
        if (cuartoRepository.count() == 0) {
            cuartoRepository.save(new Cuarto(101, "simple", 1, 500.0));
            cuartoRepository.save(new Cuarto(102, "doble", 2, 800.0));
            cuartoRepository.save(new Cuarto(201, "suite", 4, 1500.0));
            cuartoRepository.save(new Cuarto(202, "doble", 2, 850.0));
            cuartoRepository.save(new Cuarto(301, "suite", 3, 1800.0));

            cuartoRepository.save(new Cuarto(401, "triple", 3, 1200.0));
            cuartoRepository.save(new Cuarto(402, "triple", 3, 1300.0));

            System.out.println("✔️ Cuartos de prueba insertados");
        } else {
            System.out.println("Cuartos ya existentes, no se insertan duplicados");
        }
    }
}
*/