package pl.lab.roombooking.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pl.lab.roombooking.dto.CreateReservationRequest;
import pl.lab.roombooking.dto.ReservationResponse;
import pl.lab.roombooking.model.ReservationStatus;
import pl.lab.roombooking.service.ReservationService;

import java.util.List;
import java.net.URI;

/**
 * Kontroler REST obsługujący rezerwacje sal (/api/reservations).
 */
@RestController
@RequestMapping("/api/reservations")
@Tag(name = "Reservations", description = "Zarządzanie rezerwacjami sal")
public class ReservationController {

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @GetMapping
    @Operation(summary = "Pobiera listę wszystkich rezerwacji (z opcjonalnym filtrowaniem po statusie)")
    public ResponseEntity<List<ReservationResponse>> getAllReservations(
            @RequestParam(required = false) ReservationStatus status
    ) {
        return ResponseEntity.ok(reservationService.getAllReservations(status));
    }

    // TODO (Zadanie 2 i 5): Dodaj endpoint POST /api/reservations
    // - Odbierz @Valid @RequestBody CreateReservationRequest.
    // - Zwróć 201 Created z nagłówkiem Location (/api/reservations/{id}) oraz ciałem ReservationResponse.
    @PostMapping
    @Operation(summary = "Tworzy nową rezerwację")
    public ResponseEntity<ReservationResponse> createReservation(@Valid @RequestBody CreateReservationRequest request) {
        ReservationResponse created = reservationService.createReservation(request);
        return ResponseEntity
                .created(URI.create("/api/reservations/" + created.id()))
                .body(created);
    }

    // TODO (Zadanie 3): Dodaj endpoint GET /api/reservations/{id}
    // - Zwróć 200 OK z obiektem ReservationResponse (gdy nie istnieje, serwis rzuci ResourceNotFoundException -> 404).

    // TODO (Zadanie 3): Dodaj endpoint PATCH /api/reservations/{id}/cancel
    // - Wywołaj reservationService.cancelReservation(id) i zwróć 200 OK ze zaktualizowanym ReservationResponse.
    @GetMapping("/{id}")
    @Operation(summary = "Pobiera rezerwację po ID")
    public ResponseEntity<ReservationResponse> getReservationById(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Anuluje rezerwację")
    public ResponseEntity<ReservationResponse> cancelReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.cancelReservation(id));
    }
}
