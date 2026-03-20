package com.gft.ms_pacientes.config;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.List;

public class MultiDateFormatDeserializer extends JsonDeserializer<LocalDate> {

    // Usamos List para garantir a ordem
    private static final List<DateTimeFormatter> FORMATTERS = Arrays.asList(
            DateTimeFormatter.ofPattern("dd/MM/yyyy"), // Tenta Brasileiro primeiro
            DateTimeFormatter.ofPattern("yyyy-MM-dd")  // Tenta ISO depois
    );

    @Override
    public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
        String date = p.getText();

        // Proteção contra Nulos ou Strings vazias
        if (date == null || date.trim().isEmpty()) {
            return null;
        }

        for (DateTimeFormatter formatter : FORMATTERS) {
            try {
                return LocalDate.parse(date, formatter);
            } catch (DateTimeParseException e) {
                // Falhou neste formato, tenta o próximo...
            }
        }

        // Se falhar em todos, lança erro
        throw new IOException("Data inválida: '" + date + "'. Esperado: dd/MM/yyyy ou yyyy-MM-dd");
    }
}
