package apuntes.service;

import java.util.List;

/*
 *  Lo que devuelve el service al importar: cuántos entraron y qué errores hubo.
 *  Un record es perfecto para "devolver varios datos juntos".
 */
public record ResultadoImportacion(int importados, List<String> errores) {

    public boolean correcto() {
        return errores.isEmpty();
    }
}
