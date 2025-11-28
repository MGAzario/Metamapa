package ar.edu.utn.frba.dds.models.dtos.inputs;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
public class CatedraDesastresWrapper {
    @JsonProperty("current_page")
    private int currentPage;

    @JsonProperty("last_page")
    private int lastPage;

    private List<HechoInputDTOCatedra> data; // La lista real está aquí
}