// observer/ConsultationListener.java
package observer;

import model.MedicalRecord;
import model.Prescription;

public interface ConsultationListener {
    void onConsultationCompleted(MedicalRecord record, Prescription prescription);
}