package pl.lab.roombooking.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * DTO żądania aktualizacji sali.
 */
public record UpdateRoomRequest(
        @NotBlank(message = "Nazwa sali jest wymagana")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Nazwa budynku jest wymagana")
        @Size(max = 100)
        String building,

        @Min(value = -2, message = "Piętro nie może być niższe niż -2")
        int floor,

        @Positive(message = "Pojemność sali musi być większa od zera")
        int capacity,

        boolean hasProjector,

        boolean available
) {
}