package model;

import java.io.Serializable;
import java.math.BigDecimal;

/** A billable amount; decorators can adjust or add to the wrapped charge. */
public interface Charge extends Serializable {
    String getDescription();
    BigDecimal getAmount();
}
