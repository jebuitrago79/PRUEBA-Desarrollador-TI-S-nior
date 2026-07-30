package com.seguros.polizas.domain;

/**
 * Tipo de póliza de arrendamiento.
 *
 * <p>La cardinalidad de riesgos vive aquí porque es la única regla que distingue
 * estructuralmente a los dos tipos: una individual asegura un inmueble; una colectiva,
 * la cartera de una inmobiliaria o administración.
 */
public enum TipoPoliza {

    INDIVIDUAL(1),
    COLECTIVA(Integer.MAX_VALUE);

    private final int maxRiesgosActivos;

    TipoPoliza(int maxRiesgosActivos) {
        this.maxRiesgosActivos = maxRiesgosActivos;
    }

    public int maxRiesgosActivos() {
        return maxRiesgosActivos;
    }
}
