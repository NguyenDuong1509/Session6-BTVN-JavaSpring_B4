package ra.demo.parking_management.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ra.demo.parking_management.model.dto.request.TicketRequest;
import ra.demo.parking_management.model.dto.response.TicketResponse;
import ra.demo.parking_management.model.entity.VehicleType;
import ra.demo.parking_management.service.ParkingService;

@Controller
@RequestMapping("/")
public class ParkingController {

    private final ParkingService parkingService;

    public ParkingController(ParkingService parkingService) {
        this.parkingService = parkingService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "index";
    }

    @PostMapping("/check-in")
    public String checkIn(
            @RequestParam Long vehicleId,
            @RequestParam Long zoneId,
            Model model) {
        try {
            TicketRequest request = new TicketRequest(vehicleId, zoneId);
            TicketResponse ticket = parkingService.checkIn(request);
            model.addAttribute("message", "Check-in thành công!");
            model.addAttribute("ticket", ticket);
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "index";
    }

    @PostMapping("/check-out")
    public String checkOut(
            @RequestParam Long vehicleId,
            Model model) {
        try {
            TicketResponse ticket = parkingService.checkOut(vehicleId);
            model.addAttribute("message", "Check-out thành công!");
            model.addAttribute("ticket", ticket);
        } catch (RuntimeException ex) {
            model.addAttribute("error", ex.getMessage());
        }
        model.addAttribute("vehicleTypes", VehicleType.values());
        return "index";
    }
}