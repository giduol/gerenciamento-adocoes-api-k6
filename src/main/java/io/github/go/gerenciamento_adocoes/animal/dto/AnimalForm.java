package io.github.go.gerenciamento_adocoes.animal.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.NotBlank;

public record AnimalForm(@NotBlank(message = "Campo obrigatório")
                         String name,
                         @NotBlank(message = "Campo obrigatório")
                         String species,
                         LocalDate birthDate,
                         String breed,
                         String specialCharacteristics,
                         String knownDiseases) {


}
