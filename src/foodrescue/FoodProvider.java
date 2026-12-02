package foodrescue;

/**
 *
 * @author Scott McKeon
 */
public class FoodProvider {

    private String providerId;
    private String providerName;
    private String providerType;
    private String address;
    private String phone;

    //this creates a provider and adds all the details. Id, name, type
    public FoodProvider(String providerId, String providerName, String providerType,
                        String address, String phone) {
        this.providerId = providerId;
        this.providerName = providerName;
        this.providerType = providerType;
        this.address = address;
        this.phone = phone;
    }

    public String getProviderId() {
        return providerId;
    }

    public String getProviderName() {
        return providerName;
    }

    public String getProviderType() {
        return providerType;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    // this returns all the information about the provider
    public String displayDetails() {
        return "Provider ID: " + providerId + "\nName: " + providerName + "\nType: " + providerType + "\nAddress: " + address + "\nPhone: " + phone;
    }

    @Override
    public String toString() {
        return providerName;
    }
}
