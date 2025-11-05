package ar.edu.utn.frba.dds.models.entity.consenso;

public enum AlgoConsenso {
    MULTIPLES_MENCIONES, SIMPLE, MAYORIA, NINGUNO;

    public static AlgoConsenso fromString(String v){
        if (v == null) return null;
        String s = v.trim().toLowerCase();
        return switch (s) {
            case "multiplesmenciones", "multiples_menciones", "múltiplesmenciones" -> MULTIPLES_MENCIONES;
            case "mayoriasimple", "mayoria_simple", "simple" -> SIMPLE;
            case "absoluta", "mayoria", "mayoriaabsoluta", "mayoria_absoluta" -> MAYORIA;
            case "ninguno" -> NINGUNO;
            default -> throw new IllegalArgumentException("Algoritmo inválido: " + v);
        };
    }
}
