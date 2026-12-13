
public class StoreSettings {

    private int settingId;
    private String storeName;
    private String phone;
    private String email;
    private String address;

    public StoreSettings(int settingId, String storeName,
                         String phone, String email, String address) {
        this.settingId = settingId;
        this.storeName = storeName;
        this.phone = phone;
        this.email = email;
        this.address = address;
    }

    public int getSettingId() {
        return settingId;
    }

    public String getStoreName() {
        return storeName;
    }

    public String getPhone() {
        return phone;
    }

    public String getEmail() {
        return email;
    }

    public String getAddress() {
        return address;
    }

    public void setStoreName(String storeName) {
        this.storeName = storeName;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
