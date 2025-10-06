package diasfestivos.api.repository;

import diasfestivos.api.model.Festivo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface FestivoRepository extends JpaRepository<Festivo, Integer> {

    // Buscar todos los festivos por país
    List<Festivo> findByPais_Id(Integer paisId);

    // Verificar si una fecha es festiva en un país (nota el guion bajo "_")
    boolean existsByPais_IdAndDiaAndMes(Integer paisId, int dia, int mes);

    // Buscar por mes (opcional)
    List<Festivo> findByMes(Integer mes);
}
