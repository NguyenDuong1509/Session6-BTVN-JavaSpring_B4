package ra.demo.parking_management.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ra.demo.parking_management.model.dto.request.TicketRequest;
import ra.demo.parking_management.model.dto.response.ApiResponse;
import ra.demo.parking_management.model.dto.response.TicketResponse;
import ra.demo.parking_management.model.dto.response.TicketSummaryResponse;
import ra.demo.parking_management.service.ParkingService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tickets")
public class TicketController {

    private final ParkingService parkingService;

    public TicketController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @PostMapping("/check-in")
    public ResponseEntity<TicketResponse> checkIn(@RequestBody TicketRequest request) {
        TicketResponse response = parkingService.checkIn(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/check-out/{vehicleId}")
    public ResponseEntity<TicketResponse> checkOut(@PathVariable Long vehicleId) {
        TicketResponse response = parkingService.checkOut(vehicleId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<List<TicketSummaryResponse>>> getSummary() {
        List<TicketSummaryResponse> summary = parkingService.getTodayTicketSummary();
        return ResponseEntity.ok(new ApiResponse<>(true, "OK", summary));
    }
}
