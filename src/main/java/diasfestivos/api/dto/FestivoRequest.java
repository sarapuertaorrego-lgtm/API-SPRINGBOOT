package diasfestivos.api.dto;

import lombok.Getter;
import lombok.Setter;

@Getter @Setter
public class FestivoRequest {
    private String nombre;
    private Integer dia;
    private Integer mes;
    private Integer diaspascua;
    private Integer paisId;
    private Integer tipoId;
}
