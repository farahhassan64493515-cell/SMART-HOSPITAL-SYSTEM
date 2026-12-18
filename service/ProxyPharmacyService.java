package service;

import model.DispenseRecord;
import model.Medication;
import model.Prescription;
import model.Role;
import utility.SessionManager;

import java.math.BigDecimal;
import java.util.List;

/** Applies the pharmacy role check at the service boundary. */
public class ProxyPharmacyService implements IPharmacyService {
    private final IPharmacyService delegate;

    public ProxyPharmacyService(IPharmacyService delegate) {
        if (delegate == null) throw new IllegalArgumentException("Pharmacy service cannot be null.");
        this.delegate = delegate;
    }

    private void requirePharmacyRole() {
        SessionManager.requireRole(Role.ADMIN, Role.PHARMACIST);
    }

    @Override public Medication addMedication(String name, BigDecimal price, int stock, int threshold) {
        requirePharmacyRole(); return delegate.addMedication(name, price, stock, threshold);
    }
    @Override public List<Medication> getInventory() {
        requirePharmacyRole(); return delegate.getInventory();
    }
    @Override public List<Medication> getLowStockMedication() {
        requirePharmacyRole(); return delegate.getLowStockMedication();
    }
    @Override public Medication addStock(String id, int quantity) {
        requirePharmacyRole(); return delegate.addStock(id, quantity);
    }
    @Override public List<Prescription> getPendingPrescriptions() {
        requirePharmacyRole(); return delegate.getPendingPrescriptions();
    }
    @Override public DispenseRecord dispensePrescription(String id, int quantity) {
        requirePharmacyRole(); return delegate.dispensePrescription(id, quantity);
    }
    @Override public DispenseRecord rejectPrescription(String id, int quantity) {
        requirePharmacyRole(); return delegate.rejectPrescription(id, quantity);
    }
    @Override public List<DispenseRecord> getDispenseHistory() {
        requirePharmacyRole(); return delegate.getDispenseHistory();
    }
}
