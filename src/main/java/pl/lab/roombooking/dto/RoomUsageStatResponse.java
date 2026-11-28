package pl.lab.roombooking.dto;

/**
 * DTO odpowiedzi z raportem liczby potwierdzonych rezerwacji dla sali.
 */
public record RoomUsageStatResponse(
        Long roomId,
        String roomName,
        long confirmedReservationsCount
) {
}