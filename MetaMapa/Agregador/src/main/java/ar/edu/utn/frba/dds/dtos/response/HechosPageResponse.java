package ar.edu.utn.frba.dds.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@RequiredArgsConstructor
public class HechosPageResponse {
    private List<HechoOutputDTO> content;
    private long totalElements;
}