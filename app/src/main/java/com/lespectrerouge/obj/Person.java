package com.lespectrerouge.obj;

public record Person(
    String name,
    String xUsername,
    String campaign
) {
    @Override
    public String toString() {
        return String.format(
            "%-40s | %-25s | %s",
            name != null ? name : "",
            xUsername != null ? xUsername : "",
            campaign != null ? campaign : ""
        );
    }
}