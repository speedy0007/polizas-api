package com.seguros.polizas.domain;

public enum TipoPoliza {
    /** Tomador y asegurado = arrendatario; beneficiario = arrendador. Un solo riesgo. */
    INDIVIDUAL,
    /** Tomador = inmobiliaria / administración. Uno o muchos riesgos. */
    COLECTIVA
}
