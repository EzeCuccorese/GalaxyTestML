package com.cuccorese.galaxy.model;

public enum Weather {
    DROUGHT("Sequia: Los planets alineados juntos al sun"),
    RAINS("Lluvias: Triangulo entre los planets y el sun al medio"),
    HEAVY_RAINS("Lluvias Intensas: Triangulo entre los planets, el sun al medio y el perimetro es el mayor"),
    OPTIMAL_CONDITIONS("Condiciones optimas: Los 3 planets alineados entre si, pero no con el sun");

    private Weather(String description) {
        this.description = description;
    }

    String description;

    public String getDescription() {
        return this.description;
    }
}
