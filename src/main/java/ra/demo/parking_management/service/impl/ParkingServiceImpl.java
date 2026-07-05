package ra.demo.parking_management.service.impl;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import ra.demo.parking_management.model.dto.request.TicketRequest;
import ra.demo.parking_management.model.dto.response.TicketResponse;
import ra.demo.parking_management.model.dto.response.TicketSummaryResponse;
import ra.demo.parking_management.model.entity.ParkingTicket;
import ra.demo.parking_management.model.entity.Vehicle;
import ra.demo.parking_management.model.entity.Zone;
import ra.demo.parking_management.repository.ParkingTicketRepository;
import ra.demo.parking_management.repository.VehicleRepository;
import ra.demo.parking_management.repository.ZoneRepository;
import ra.demo.parking_management.service.ParkingService;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ParkingServiceImpl implements ParkingService {

    private final VehicleRepository vehicleRepository;
    private final ZoneRepository zoneRepository;
    private final ParkingTicketRepository ticketRepository;

    public ParkingServiceImpl(VehicleRepository vehicleRepository,
                              ZoneRepository zoneRepository,
                              ParkingTicketRepository ticketRepository) {
        this.vehicleRepository = vehicleRepository;
        this.zoneRepository = zoneRepository;
        this.ticketRepository = ticketRepository;
    }

    @Override
    @Transactional
    public TicketResponse checkIn(TicketRequest request) {
        Vehicle vehicle = vehicleRepository.findById(request.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle không tồn tại"));

        Zone zone = zoneRepository.findById(request.getZoneId())
                .orElseThrow(() -> new RuntimeException("Zone không tồn tại"));

        if (zone.getOccupiedSpots() >= zone.getCapacity()) {
            throw new RuntimeException("Zone đã đầy");
        }

        boolean alreadyIn = ticketRepository.findByVehicleIdAndCheckOutTimeIsNull(vehicle.getId()).isPresent();
        if (alreadyIn) {
            throw new RuntimeException("Xe đang ở trong bãi");
        }

        ParkingTicket ticket = new ParkingTicket();
        ticket.setVehicle(vehicle);
        ticket.setZone(zone);
        ticket.setCheckInTime(LocalDateTime.now());
        ticket.setCheckOutTime(null);

        zone.setOccupiedSpots(zone.getOccupiedSpots() + 1);
        zoneRepository.save(zone);
        ParkingTicket saved = ticketRepository.save(ticket);

        return toTicketResponse(saved);
    }

    @Override
    @Transactional
    public TicketResponse checkOut(Long vehicleId) {
        Vehicle vehicle = vehicleRepository.findById(vehicleId)
                .orElseThrow(() -> new RuntimeException("Vehicle không tồn tại"));

        ParkingTicket ticket = ticketRepository.findByVehicleIdAndCheckOutTimeIsNull(vehicle.getId())
                .orElseThrow(() -> new RuntimeException("Xe không đang ở trong bãi"));

        ticket.setCheckOutTime(LocalDateTime.now());

        Zone zone = ticket.getZone();
        zone.setOccupiedSpots(zone.getOccupiedSpots() - 1);
        zoneRepository.save(zone);

        ParkingTicket saved = ticketRepository.save(ticket);
        return toTicketResponse(saved);
    }

    @Override
    public List<TicketSummaryResponse> getTodayTicketSummary() {
        return ticketRepository.findTodayTicketSummaries();
    }

    private TicketResponse toTicketResponse(ParkingTicket ticket) {
        return new TicketResponse(
                ticket.getId(),
                ticket.getVehicle().getLicensePlate(),
                ticket.getVehicle().getType(),
                ticket.getZone().getName(),
                ticket.getCheckInTime(),
                ticket.getCheckOutTime()
        );
    }
}
