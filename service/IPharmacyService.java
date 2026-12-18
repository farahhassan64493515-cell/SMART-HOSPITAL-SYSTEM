package service;

import model.DispenseRecord;
import model.Medication;
import model.Prescription;

import java.math.BigDecimal;
import java.util.List;

public interface IPharmacyService {
    Medication addMedication(String name, BigDecimal unitPrice, int initialStock, int reorderThreshold);
    List<Medication> getInventory();
    List<Medication> getLowStockMedication();
    Medication addStock(String medicationId, int quantity);
    List<Prescription> getPendingPrescriptions();
    DispenseRecord dispensePrescription(String prescriptionId, int requestedQuantity);
    DispenseRecord rejectPrescription(String prescriptionId, int requestedQuantity);
    List<DispenseRecord> getDispenseHistory();
}
