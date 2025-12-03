package tracking.data;
import java.time.Instant;

public class LocationEntity {    
    public long id;
    public double latitude;
    public double longitude;
    public double accuracy;
    public double speed;
    public double bearing;
    public String provider = "fused";
    public String locDateTime;
    public boolean sent = false;
    public int retries = 0;
}