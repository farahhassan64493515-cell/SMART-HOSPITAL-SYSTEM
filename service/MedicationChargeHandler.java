package service;

import model.DispenseRecord;
import model.Medication;

public interface MedicationChargeHandler {
    void updateMedicationCharge(DispenseRecord record, Medication medication);
}
