package ar.edu.utn.frba.dds.front.models.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HechosPageResponse {
    private List<HechoDTO> content;
    private long totalElements;
}