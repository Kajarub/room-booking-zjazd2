package pl.lab.roombooking.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.lab.roombooking.dto.CreateReservationRequest;
import pl.lab.roombooking.dto.ReservationResponse;
import pl.lab.roombooking.dto.RoomUsageStatResponse;
import pl.lab.roombooking.exception.BookingConflictException;
import pl.lab.roombooking.exception.ResourceNotFoundException;
import pl.lab.roombooking.model.Reservation;
import pl.lab.roombooking.model.ReservationStatus;
import pl.lab.roombooking.model.Room;
import pl.lab.roombooking.repository.ReservationRepository;
import pl.lab.roombooking.repository.RoomRepository;

import java.util.List;

/**
 * Warstwa logiki biznesowej zarządzająca rezerwacjami sal.
 * Adnotacja @Transactional gwarantuje atomowość operacji zapisu w bazie danych
 * oraz utrzymuje aktywną sesję Hibernate podczas odczytu relacji LAZY (reservation.getRoom()).
 */
@Service
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;

    public ReservationService(ReservationRepository reservationRepository, RoomRepository roomRepository) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
    }

    public List<ReservationResponse> getAllReservations(ReservationStatus status) {
        // TODO (Zadanie 4): Jeśli status != null, zwróć tylko rezerwacje o podanym statusie
        // (wykorzystaj metodę pochodną z ReservationRepository).
        if (status != null) {
            return reservationRepository.findByStatusOrderByStartTimeAsc(status).stream()
                    .map(ReservationResponse::from)
                    .toList();
        }
        return reservationRepository.findAll(Sort.by(Sort.Direction.ASC, "startTime")).stream()
                .map(ReservationResponse::from)
                .toList();
    }

    public List<RoomUsageStatResponse> getRoomUsageStats() {
        return reservationRepository.countConfirmedReservationsPerRoom().stream()
                .map(row -> new RoomUsageStatResponse(
                        (Long) row[0],
                        (String) row[1],
                        (Long) row[2]
                ))
                .toList();
    }
    // TODO (Zadanie 1): Pobierz wszystkie rezerwacje dla wskazanej sali (roomId).
    // Najpierw sprawdź, czy sala istnieje (roomRepository.existsById(roomId)) — jeśli nie, rzuć ResourceNotFoundException!
    public List<ReservationResponse> getReservationsForRoom(Long roomId) {
        if (!roomRepository.existsById(roomId)) {
            throw new ResourceNotFoundException("Nie znaleziono sali o ID: " + roomId);
        }
        return reservationRepository.findByRoomIdOrderByStartTimeAsc(roomId).stream()
                .map(ReservationResponse::from)
                .toList();
    }

    // TODO (Zadanie 2): Utwórz nową rezerwację z pełną walidacją biznesową:
    // 1. Sprawdź, czy startTime.isBefore(endTime) — w przeciwnym razie rzuć IllegalArgumentException.
    // 2. Pobierz salę po request.roomId() lub rzuć ResourceNotFoundException.
    // 3. Sprawdź, czy sala jest dostępna (room.isAvailable()) — jeśli nie, rzuć BookingConflictException.
    // 4. Sprawdź, czy nie ma kolizji terminów (existsOverlappingReservation) — jeśli jest, rzuć BookingConflictException.
    // 5. Zapisz nową rezerwację i zwróć ReservationResponse.
    @Transactional
    public ReservationResponse createReservation(CreateReservationRequest request) {
        if (!request.startTime().isBefore(request.endTime())) {
            throw new IllegalArgumentException("Czas rozpoczęcia rezerwacji musi być wcześniejszy niż czas zakończenia.");
        }

        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono sali o ID: " + request.roomId()));

        if (!room.isAvailable()) {
            throw new BookingConflictException("Sala '" + room.getName() + "' jest obecnie wyłączona z rezerwacji.");
        }

        boolean conflict = reservationRepository.existsOverlappingReservation(
                room.getId(),
                request.startTime(),
                request.endTime()
        );
        if (conflict) {
            throw new BookingConflictException("Sala '" + room.getName() + "' jest już zarezerwowana w podanym terminie.");
        }

        Reservation reservation = new Reservation(
                room,
                request.reservedBy(),
                request.contactEmail(),
                request.purpose(),
                request.startTime(),
                request.endTime()
        );

        Reservation saved = reservationRepository.save(reservation);
        return ReservationResponse.from(saved);
    }

    // TODO (Zadanie 3): Pobierz pojedynczą rezerwację po ID (lub rzuć ResourceNotFoundException).
    public ReservationResponse getReservationById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono rezerwacji o ID: " + id));
        return ReservationResponse.from(reservation);
    }

    // TODO (Zadanie 3): Anuluj rezerwację o podanym ID:
    // - Jeśli nie istnieje -> rzuć ResourceNotFoundException.
    // - Jeśli ma już status CANCELLED -> rzuć BookingConflictException.
    // - Zmień status na CANCELLED, zapisz i zwróć ReservationResponse.
    @Transactional
    public ReservationResponse cancelReservation(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nie znaleziono rezerwacji o ID: " + id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BookingConflictException("Rezerwacja o ID " + id + " została już wcześniej anulowana.");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        return ReservationResponse.from(reservation);
    }
}
