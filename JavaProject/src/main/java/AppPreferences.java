
public class AppPreferences {

    private int preferenceId;
    private String currency;
    private String theme;
    private boolean notificationsEnabled;

    public AppPreferences(int preferenceId, String currency,
                          String theme, boolean notificationsEnabled) {
        this.preferenceId = preferenceId;
        this.currency = currency;
        this.theme = theme;
        this.notificationsEnabled = notificationsEnabled;
    }

    public int getPreferenceId() {
        return preferenceId;
    }

    public String getCurrency() {
        return currency;
    }

    public String getTheme() {
        return theme;
    }

    public boolean isNotificationsEnabled() {
        return notificationsEnabled;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public void setNotificationsEnabled(boolean notificationsEnabled) {
        this.notificationsEnabled = notificationsEnabled;
    }
}
