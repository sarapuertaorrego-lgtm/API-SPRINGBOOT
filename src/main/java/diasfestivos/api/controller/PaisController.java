package diasfestivos.api.controller;

import diasfestivos.api.model.Pais;
import diasfestivos.api.repository.PaisRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/paises")
public class PaisController {

    private final PaisRepository paisRepository;

    public PaisController(PaisRepository paisRepository) {
        this.paisRepository = paisRepository;
    }

    // Obtener todos los países
    @GetMapping
    public List<Pais> getAll() {
        return paisRepository.findAll();
    }

    // Obtener un país por ID
    @GetMapping("/{id}")
    public Pais getById(@PathVariable Integer id) {
        return paisRepository.findById(id).orElse(null);
    }

    // Crear un nuevo país
    @PostMapping
    public Pais create(@RequestBody Pais pais) {
        return paisRepository.save(pais);
    }

    // Actualizar un país existente
    @PutMapping("/{id}")
    public Pais update(@PathVariable Integer id, @RequestBody Pais pais) {
        pais.setId(id);
        return paisRepository.save(pais);
    }

    // Eliminar un país
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        paisRepository.deleteById(id);
    }
}
