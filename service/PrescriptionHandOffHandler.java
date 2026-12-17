package service;

import model.Prescription;

public interface PrescriptionHandOffHandler {
    void onPrescriptionIssued(Prescription prescription);
}