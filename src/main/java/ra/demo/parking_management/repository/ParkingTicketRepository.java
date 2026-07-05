package ra.demo.parking_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ra.demo.parking_management.model.dto.response.TicketSummaryResponse;
import ra.demo.parking_management.model.entity.ParkingTicket;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParkingTicketRepository extends JpaRepository<ParkingTicket, Long> {
    Optional<ParkingTicket> findByVehicleIdAndCheckOutTimeIsNull(Long vehicleId);

    @Query("SELECT new ra.demo.parking_management.model.dto.response.TicketSummaryResponse(" +
            "t.id, v.licensePlate, z.name, t.checkInTime, t.checkOutTime) " +
            "FROM ParkingTicket t " +
            "JOIN t.vehicle v " +
            "JOIN t.zone z " +
            "WHERE CAST(t.checkInTime AS date) = CURRENT_DATE")
    List<TicketSummaryResponse> findTodayTicketSummaries();
}
