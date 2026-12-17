// observer/QueueListener.java
package observer;

import model.QueueEntry;
import java.util.List;

public interface QueueListener {
    void onQueueUpdated(List<QueueEntry> currentQueue);
}