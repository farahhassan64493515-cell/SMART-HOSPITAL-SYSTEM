package service;

import exception.ValidationException;
import model.PriorityLevel;
import model.QueueEntry;
import model.QueueStatus;
import observer.QueueListener;
import strategy.PriorityFirstStrategy;
import strategy.QueueOrderingStrategy;
import utility.Validator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QueueService {
    private final List<QueueEntry> waitingQueue = new ArrayList<>();
    private final List<QueueListener> listeners = new ArrayList<>();
    private QueueOrderingStrategy strategy;
    private int tokenSequence = 1;

    public QueueService() {
        this.strategy = new PriorityFirstStrategy();
    }

    public QueueService(QueueOrderingStrategy initialStrategy) {
        if (initialStrategy == null) {
            throw new ValidationException("Queue ordering strategy cannot be null.");
        }
        this.strategy = initialStrategy;
    }

    public void addListener(QueueListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public void removeListener(QueueListener listener) {
        listeners.remove(listener);
    }

    public QueueOrderingStrategy getStrategy() {
        return strategy;
    }

    public void setStrategy(QueueOrderingStrategy strategy) {
        if (strategy == null) {
            throw new ValidationException("Queue ordering strategy cannot be null.");
        }
        this.strategy = strategy;
        resortAndNotify();
    }

    public QueueEntry checkIn(String patientId,
                              String patientName,
                              String appointmentId,
                              String doctorId,
                              PriorityLevel priority,
                              int patientAge) {
        if (Validator.isEmpty(patientId)) {
            throw new ValidationException("Patient ID cannot be empty.");
        }
        if (Validator.isEmpty(patientName)) {
            throw new ValidationException("Patient name cannot be empty.");
        }
        if (Validator.isEmpty(appointmentId)) {
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        if (Validator.isEmpty(doctorId)) {
            throw new ValidationException("Doctor ID cannot be empty.");
        }
        if (priority == null) {
            throw new ValidationException("Priority level cannot be null.");
        }
        if (!Validator.isValidAge(patientAge)) {
            throw new ValidationException("Patient age must be between 0 and 135.");
        }

        String token = String.format("A-%03d", tokenSequence++);
        QueueEntry entry = new QueueEntry(
                token,
                patientId.trim(),
                patientName.trim(),
                appointmentId.trim(),
                doctorId.trim(),
                priority,
                patientAge,
                LocalDateTime.now(),
                QueueStatus.WAITING
        );

        waitingQueue.add(entry);
        resortAndNotify();
        return entry;
    }

    public QueueEntry callNext() {
        if (waitingQueue.isEmpty()) {
            throw new ValidationException("No patients are currently waiting in the queue.");
        }
        waitingQueue.sort(strategy);
        QueueEntry next = waitingQueue.remove(0);
        next.setStatus(QueueStatus.CALLED);
        notifyListeners();
        return next;
    }

    public void markNoShow(QueueEntry entry) {
        if (entry == null) {
            throw new ValidationException("Queue entry cannot be null.");
        }
        entry.setStatus(QueueStatus.NO_SHOW);
        waitingQueue.remove(entry);
        notifyListeners();
    }

    public List<QueueEntry> getWaitingQueue() {
        return Collections.unmodifiableList(new ArrayList<>(waitingQueue));
    }

    private void resortAndNotify() {
        waitingQueue.sort(strategy);
        notifyListeners();
    }

    private void notifyListeners() {
        List<QueueEntry> snapshot = getWaitingQueue();
        for (QueueListener listener : listeners) {
            listener.onQueueUpdated(snapshot);
        }
    }
}