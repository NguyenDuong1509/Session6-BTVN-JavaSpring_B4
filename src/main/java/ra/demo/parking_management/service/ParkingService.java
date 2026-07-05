package ra.demo.parking_management.service;

import org.springframework.stereotype.Service;
import ra.demo.parking_management.model.dto.request.TicketRequest;
import ra.demo.parking_management.model.dto.response.TicketResponse;

@Service
public interface ParkingService {
    TicketResponse checkIn(TicketRequest request);
    TicketResponse checkOut(Long vehicleId);
}
