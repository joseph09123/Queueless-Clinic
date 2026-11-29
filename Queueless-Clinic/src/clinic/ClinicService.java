package clinic;

public class ClinicService {
    private int serviceID;
    private String serviceName;
    private String description;

    public ClinicService(int serviceID, String serviceName, String description) {
        this.serviceID = serviceID;
        this.serviceName = serviceName;
        this.description = description;
    }

    public int getServiceID() {
        return serviceID;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getDescription() {
        return description;
    }

    public void updateService(String serviceName, String description) {
        this.serviceName = serviceName;
        this.description = description;
    }
}