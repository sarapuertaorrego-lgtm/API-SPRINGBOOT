package diasfestivos.api.controller;

import diasfestivos.api.model.TipoFestivo;
import diasfestivos.api.repository.TipoFestivoRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tipos")
public class TipoFestivoController {

    private final TipoFestivoRepository tipoRepo;

    public TipoFestivoController(TipoFestivoRepository tipoRepo) {
        this.tipoRepo = tipoRepo;
    }

    @GetMapping
    public List<TipoFestivo> getAll() {
        return tipoRepo.findAll();
    }

    @GetMapping("/{id}")
    public TipoFestivo getById(@PathVariable Integer id) {
        return tipoRepo.findById(id).orElse(null);
    }

    @PostMapping
    public TipoFestivo create(@RequestBody TipoFestivo tipo) {
        return tipoRepo.save(tipo);
    }

    @PutMapping("/{id}")
    public TipoFestivo update(@PathVariable Integer id, @RequestBody TipoFestivo tipo) {
        tipo.setId(id);
        return tipoRepo.save(tipo);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Integer id) {
        tipoRepo.deleteById(id);
    }
}
