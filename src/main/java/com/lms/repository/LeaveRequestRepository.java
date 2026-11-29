package com.lms.repository;

import com.lms.model.LeaveRequest;
import com.lms.model.LeaveStatus;
import com.lms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByApplicantOrderByAppliedOnDesc(User applicant);

    List<LeaveRequest> findAllByOrderByAppliedOnDesc();

    long countByStatus(LeaveStatus status);

    long countByApplicantAndStatus(User applicant, LeaveStatus status);

    /** True if the user already has a leave (in the given statuses) that overlaps from..to. */
    @Query("select case when count(l) > 0 then true else false end from LeaveRequest l where l.applicant = :user " +
           "and l.status in :statuses and l.fromDate <= :to and l.toDate >= :from")
    boolean existsOverlap(@Param("user") User user,
                          @Param("from") LocalDate from,
                          @Param("to") LocalDate to,
                          @Param("statuses") Collection<LeaveStatus> statuses);
}
