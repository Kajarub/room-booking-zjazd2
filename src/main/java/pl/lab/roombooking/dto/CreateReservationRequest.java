package pl.lab.roombooking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

/**
 * DTO żądania utworzenia nowej rezerwacji sali (POST /api/reservations).
 */
public record CreateReservationRequest(
        @NotNull(message = "Identyfikator sali jest wymagany")
        Long roomId,

        @NotBlank(message = "Imię i nazwisko rezerwującego jest wymagane")
        @Size(min = 3, max = 120, message = "Dane rezerwującego muszą mieć od 3 do 120 znaków")
        String reservedBy,

        @NotBlank(message = "Adres e-mail jest wymagany")
        @Email(message = "Niepoprawny format adresu e-mail")
        String contactEmail,

        @NotBlank(message = "Cel rezerwacji jest wymagany")
        @Size(min = 3, max = 250, message = "Cel rezerwacji musi mieć od 3 do 250 znaków")
        String purpose,

        @NotNull(message = "Czas rozpoczęcia jest wymagany")
        @Future(message = "Czas rozpoczęcia musi być w przyszłości")
        LocalDateTime startTime,

        @NotNull(message = "Czas zakończenia jest wymagany")
        @Future(message = "Czas zakończenia musi być w przyszłości")
        LocalDateTime endTime
) {
}