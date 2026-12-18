package service;

import exception.EntityNotFoundException;
import exception.ValidationException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Appointment;
import model.AppointmentStatus;
import model.Doctor;
import repository.Repository;
import utility.IdGenerator;
import utility.Validator;

// SRP: this class only manages appointments (booking, slots, status changes, schedules).
// DIP:depends on Repository, IPatientService and IDoctorService interfaces.
// Also implements Member 3's AppointmentCompletionHandler, so the consultation
//module can mark an appointment completed without knowing this class.
public class AppointmentService implements IAppointmentService, AppointmentCompletionHandler {

    private static final String ID_PREFIX = "A"; // IDs look like A-101, A-102, ...

    private final Repository<Appointment, String> appointmentRepository;
    private final IPatientService patientService;
    private final IDoctorService doctorService;

    public AppointmentService(Repository<Appointment, String> appointmentRepository,
                              IPatientService patientService,
                              IDoctorService doctorService) {
        if (appointmentRepository == null || patientService == null || doctorService == null) {
            throw new IllegalArgumentException("AppointmentService dependencies cannot be null.");
        }
        this.appointmentRepository = appointmentRepository;
        this.patientService = patientService;
        this.doctorService = doctorService;
    }

    // Booking

    @Override
    public Appointment bookAppointment(String patientId, String doctorId, LocalDate date, LocalTime startTime) {
        // 1. Patient must exist
        if (!patientService.patientExists(patientId)) {
            throw new ValidationException("Cannot book: patient " + patientId + " does not exist.");
        }

        // 2. Doctor must exist and be active, and the slot must be valid and free
        Doctor doctor = getActiveDoctor(doctorId);
        validateSlot(doctor, patientId.trim(), date, startTime, null);

        // 3. Build the appointment (starts in BOOKED state)
        String newId = IdGenerator.generateNextIDFromEntities(ID_PREFIX, appointmentRepository.findAll());
        Appointment appointment = new Appointment.Builder()
                .appointmentId(newId)
                .patientId(patientId.trim())
                .doctorId(doctor.getId())
                .departmentId(doctor.getDepartmentId())
                .appointmentDate(date)
                .startTime(startTime)
                .endTime(startTime.plusMinutes(doctor.getSlotDurationMinutes()))
                .build();

        appointmentRepository.save(appointment);
        return appointment;
    }

    @Override
    public Appointment bookByDepartment(String patientId, String departmentId, LocalDate date, LocalTime startTime) {
        if (Validator.isEmpty(departmentId)) {
            throw new ValidationException("Please select a department.");
        }
        for (Doctor doctor : doctorService.getDoctorsByDepartment(departmentId.trim())) {
            if (doctor.getActiveStatus() && getFreeSlots(doctor.getId(), date).contains(startTime)) {
                return bookAppointment(patientId, doctor.getId(), date, startTime);
            }
        }
        throw new ValidationException("No doctor in this department is free on " + date + " at " + startTime + ".");
    }

    @Override
    public Appointment rescheduleAppointment(String appointmentId, LocalDate newDate, LocalTime newStartTime) {
        Appointment old = getAppointmentById(appointmentId);

        if (old.getStatus() != AppointmentStatus.BOOKED) {
            throw new ValidationException("Only BOOKED appointments can be rescheduled (this one is "
                    + old.getStatus() + ").");
        }

        Doctor doctor = getActiveDoctor(old.getDoctorId());
        // Ignore this appointment's own slot when checking if the new slot is free
        validateSlot(doctor, old.getPatientId(), newDate, newStartTime, old.getAppointmentId());

        Appointment updated = old.toBuilder()
                .appointmentDate(newDate)
                .startTime(newStartTime)
                .endTime(newStartTime.plusMinutes(doctor.getSlotDurationMinutes()))
                .build();

        appointmentRepository.save(updated); //same ID, so it replaces the old one
        return updated;
    }

    @Override
    public Appointment cancelAppointment(String appointmentId) {
        Appointment appointment = getAppointmentById(appointmentId);
        appointment.cancel(); // State pattern: throws ValidationException if not allowed
        appointmentRepository.save(appointment);
        return appointment;
    }

    
    // Slots

    @Override
    public List<LocalTime> getFreeSlots(String doctorId, LocalDate date) {
        List<LocalTime> free = new ArrayList<>();
        if (date == null || date.isBefore(LocalDate.now())) {
            return free; // no free slots in the past
        }
        // All slots inside the doctor's working hours (empty if inactive or not working that day)
        List<LocalTime> allSlots = doctorService.getAvailableTimeSlots(doctorId, date);
        Doctor doctor = doctorService.getDoctorById(doctorId);

        for (LocalTime slot : allSlots) {
            boolean inPast = LocalDateTime.of(date, slot).isBefore(LocalDateTime.now());
            LocalTime end = slot.plusMinutes(doctor.getSlotDurationMinutes());
            if (!inPast && !isDoctorBusy(doctorId, date, slot, end, null)) {
                free.add(slot);
            }
        }
        return free;
    }

    @Override
    public List<LocalTime> getOccupiedSlots(String doctorId, LocalDate date) {
        List<LocalTime> occupied = new ArrayList<>();
        for (Appointment a : getDoctorSchedule(doctorId, date)) {
            if (a.occupiesSlot()) {
                occupied.add(a.getStartTime());
            }
        }
        return occupied;
    }

    //Status changes (State pattern decides what is allowed)

    //Receptionist marks the patient as arrived; then Member 3's QueueService.checkIn(...) adds them to the queue
    @Override
    public Appointment checkIn(String appointmentId) {
        Appointment appointment = getAppointmentById(appointmentId);
        if (!appointment.getAppointmentDate().equals(LocalDate.now())) {
            throw new ValidationException("Patients can only check in on the day of their appointment ("
                    + appointment.getAppointmentDate() + ").");
        }
        appointment.checkIn();
        appointmentRepository.save(appointment);
        return appointment;
    }

    //Used by Member 3 for IN_PROGRESS / COMPLETED / NO_SHOW (hand-off table)
    @Override
    public Appointment updateStatus(String appointmentId, AppointmentStatus newStatus) {
        if (newStatus == null) {
            throw new ValidationException("New status cannot be empty.");
        }
        Appointment appointment = getAppointmentById(appointmentId);
        switch (newStatus) {
            case CHECKED_IN:
                appointment.checkIn();
                break;
            case IN_PROGRESS:
                appointment.startConsultation();
                break;
            case COMPLETED:
                appointment.complete();
                break;
            case CANCELLED:
                appointment.cancel();
                break;
            case NO_SHOW:
                appointment.markNoShow();
                break;
            default:
                throw new ValidationException("Cannot change an appointment back to " + newStatus + ".");
        }
        appointmentRepository.save(appointment);
        return appointment;
    }

    //Called by Member 3's ConsultationService when a visit is finished
    @Override
    public void markAppointmentCompleted(String appointmentId, String medicalRecordId) {
        Appointment appointment = getAppointmentById(appointmentId);
        //The consultation may finish without IN_PROGRESS being set first, so move it there first
        if (appointment.getStatus() == AppointmentStatus.CHECKED_IN) {
            appointment.startConsultation();
        }
        appointment.complete();
        appointmentRepository.save(appointment);
    }

    // Lookups & schedules

    @Override
    public Appointment getAppointmentById(String appointmentId) {
        if (Validator.isEmpty(appointmentId)) {
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        Appointment appointment = appointmentRepository.findById(appointmentId.trim());
        if (appointment == null) {
            throw new EntityNotFoundException("Appointment", appointmentId);
        }
        return appointment;
    }

    @Override
    public List<Appointment> getAllAppointments() {
        return sorted(appointmentRepository.findAll());
    }

    @Override
    public List<Appointment> getAppointmentsByPatient(String patientId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointmentRepository.findAll()) {
            if (a.getPatientId().equals(patientId)) {
                result.add(a);
            }
        }
        return sorted(result);
    }

    @Override
    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointmentRepository.findAll()) {
            if (doctorId != null && doctorId.equals(a.getDoctorId())) {
                result.add(a);
            }
        }
        return sorted(result);
    }

    @Override
    public List<Appointment> getDoctorSchedule(String doctorId, LocalDate date) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : getAppointmentsByDoctor(doctorId)) {
            if (a.getAppointmentDate().equals(date)) {
                result.add(a);
            }
        }
        return result; // already sorted
    }

    @Override
    public List<Appointment> getDailySchedule(LocalDate date) {
        List<Appointment> result = new ArrayList<>();
        for (Appointment a : appointmentRepository.findAll()) {
            if (a.getAppointmentDate().equals(date)) {
                result.add(a);
            }
        }
        return sorted(result);
    }

    @Override
    public Map<LocalDate, List<Appointment>> getWeeklySchedule(String doctorId, LocalDate weekStart) {
        if (weekStart == null) {
            throw new ValidationException("Week start date cannot be empty.");
        }
        Map<LocalDate, List<Appointment>> week = new LinkedHashMap<>(); // keeps days in order
        for (int i = 0; i < 7; i++) {
            LocalDate day = weekStart.plusDays(i);
            week.put(day, doctorId == null ? getDailySchedule(day) : getDoctorSchedule(doctorId, day));
        }
        return week;
    }

    // Private helpers

    private Doctor getActiveDoctor(String doctorId) {
        if (Validator.isEmpty(doctorId)) {
            throw new ValidationException("Please select a doctor.");
        }
        Doctor doctor = doctorService.getDoctorById(doctorId.trim()); // throws if not found
        if (doctor == null) {
            throw new EntityNotFoundException("Doctor", doctorId);
        }
        if (!doctor.getActiveStatus()) {
            throw new ValidationException("Cannot book with an inactive doctor.");
        }
        return doctor;
    }

    // Checks every booking rule for a date + start time.
    // ignoreAppointmentId lets rescheduling skip the appointment being moved.
    private void validateSlot(Doctor doctor, String patientId, LocalDate date, LocalTime startTime,
                              String ignoreAppointmentId) {
        if (date == null || startTime == null) {
            throw new ValidationException("Please select a date and time.");
        }
        if (LocalDateTime.of(date, startTime).isBefore(LocalDateTime.now())) {
            throw new ValidationException("Cannot book an appointment in the past.");
        }

        // Member 1's DoctorService returns the slots inside the doctor's working hours.
        // If the time is not one of them, it is outside working hours (or not on the slot grid).
        List<LocalTime> workingSlots = doctorService.getAvailableTimeSlots(doctor.getId(), date);
        if (workingSlots.isEmpty()) {
            throw new ValidationException("Dr. " + doctor.getName() + " does not work on "
                    + date.getDayOfWeek() + ".");
        }
        if (!workingSlots.contains(startTime)) {
            throw new ValidationException("Time " + startTime + " is outside Dr. " + doctor.getName()
                    + "'s working hours or not a valid slot.");
        }

        LocalTime endTime = startTime.plusMinutes(doctor.getSlotDurationMinutes());

        if (isDoctorBusy(doctor.getId(), date, startTime, endTime, ignoreAppointmentId)) {
            throw new ValidationException("This slot is already booked. Please choose another time.");
        }
        if (isPatientBusy(patientId, date, startTime, endTime, ignoreAppointmentId)) {
            throw new ValidationException("This patient already has an appointment at that time.");
        }
    }

    private boolean isDoctorBusy(String doctorId, LocalDate date, LocalTime start, LocalTime end,
                                 String ignoreAppointmentId) {
        for (Appointment a : appointmentRepository.findAll()) {
            if (doctorId.equals(a.getDoctorId()) && overlaps(a, date, start, end, ignoreAppointmentId)) {
                return true;
            }
        }
        return false;
    }

    private boolean isPatientBusy(String patientId, LocalDate date, LocalTime start, LocalTime end,
                                  String ignoreAppointmentId) {
        for (Appointment a : appointmentRepository.findAll()) {
            if (a.getPatientId().equals(patientId) && overlaps(a, date, start, end, ignoreAppointmentId)) {
                return true;
            }
        }
        return false;
    }

    // Two time ranges overlap if one starts before the other ends.
    // Cancelled / no-show appointments do not hold their slot.
    private boolean overlaps(Appointment a, LocalDate date, LocalTime start, LocalTime end,
                             String ignoreAppointmentId) {
        if (a.getAppointmentId().equals(ignoreAppointmentId)) return false;
        if (!a.occupiesSlot()) return false;
        if (!a.getAppointmentDate().equals(date)) return false;
        return start.isBefore(a.getEndTime()) && a.getStartTime().isBefore(end);
    }

    //Sorts by date, then start time
    private List<Appointment> sorted(List<Appointment> list) {
        List<Appointment> copy = new ArrayList<>(list);
        copy.sort(Comparator.comparing(Appointment::getAppointmentDate)
                .thenComparing(Appointment::getStartTime));
        return copy;
    }
}